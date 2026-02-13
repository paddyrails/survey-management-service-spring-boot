package com.surveyplatform.surveymanagement.service;

import com.surveyplatform.surveymanagement.domain.entity.Question;
import com.surveyplatform.surveymanagement.domain.entity.QuestionOption;
import com.surveyplatform.surveymanagement.domain.entity.Survey;
import com.surveyplatform.surveymanagement.domain.enums.SurveyStatus;
import com.surveyplatform.surveymanagement.domain.event.SurveyCreatedEvent;
import com.surveyplatform.surveymanagement.domain.event.SurveyDeletedEvent;
import com.surveyplatform.surveymanagement.domain.event.SurveyPublishedEvent;
import com.surveyplatform.surveymanagement.dto.request.CreateQuestionRequest;
import com.surveyplatform.surveymanagement.dto.request.CreateSurveyRequest;
import com.surveyplatform.surveymanagement.dto.request.UpdateSurveyRequest;
import com.surveyplatform.surveymanagement.dto.response.QuestionResponse;
import com.surveyplatform.surveymanagement.dto.response.SurveyResponse;
import com.surveyplatform.surveymanagement.exception.SurveyNotFoundException;
import com.surveyplatform.surveymanagement.exception.ValidationException;
import com.surveyplatform.surveymanagement.mapper.SurveyMapper;
import com.surveyplatform.surveymanagement.repository.QuestionRepository;
import com.surveyplatform.surveymanagement.repository.SurveyRepository;
import com.surveyplatform.surveymanagement.security.JwtUserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SurveyServiceImpl implements SurveyService {

    private final SurveyRepository surveyRepository;
    private final QuestionRepository questionRepository;
    private final SurveyMapper surveyMapper;
    private final KafkaEventPublisher kafkaEventPublisher;

    @Override
    public SurveyResponse createSurvey(CreateSurveyRequest request, String correlationId) {
        log.info("Creating survey with title: {}", request.getTitle());

        JwtUserPrincipal currentUser = getCurrentUser();

        if (surveyRepository.existsByTitleAndCreatedBy(request.getTitle(), currentUser.getUserId())) {
            throw new ValidationException("Survey with this title already exists");
        }

        Survey survey = surveyMapper.toEntity(request);
        survey.setCreatedBy(currentUser.getUserId());

        if (request.getQuestions() != null && !request.getQuestions().isEmpty()) {
            for (CreateQuestionRequest questionRequest : request.getQuestions()) {
                Question question = createQuestionEntity(questionRequest);
                survey.addQuestion(question);
            }
        }

        Survey savedSurvey = surveyRepository.save(survey);
        log.info("Survey created with ID: {}", savedSurvey.getId());

        SurveyCreatedEvent event = SurveyCreatedEvent.from(
                savedSurvey.getId(),
                savedSurvey.getTitle(),
                savedSurvey.getDescription(),
                savedSurvey.getCreatedBy(),
                savedSurvey.getQuestions().size(),
                correlationId
        );
        kafkaEventPublisher.publishSurveyCreated(event);

        return surveyMapper.toResponse(savedSurvey);
    }

    @Override
    @Transactional(readOnly = true)
    public SurveyResponse getSurveyById(String id) {
        Survey survey = findSurveyOrThrow(id);
        return surveyMapper.toResponse(survey);
    }

    @Override
    @Transactional(readOnly = true)
    public SurveyResponse getSurveyWithQuestions(String id) {
        Survey survey = surveyRepository.findByIdWithQuestionsAndOptions(id)
                .orElseThrow(() -> new SurveyNotFoundException(id));
        return surveyMapper.toResponse(survey);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SurveyResponse> getAllSurveys(Pageable pageable) {
        return surveyRepository.findAll(pageable)
                .map(surveyMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SurveyResponse> getSurveysByStatus(String status, Pageable pageable) {
        SurveyStatus surveyStatus = SurveyStatus.valueOf(status.toUpperCase());
        return surveyRepository.findByStatus(surveyStatus, pageable)
                .map(surveyMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SurveyResponse> getMySurveys(Pageable pageable) {
        String currentUserId = getCurrentUser().getUserId();
        return surveyRepository.findByCreatedBy(currentUserId, pageable)
                .map(surveyMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SurveyResponse> searchSurveys(String status, String searchTerm, Pageable pageable) {
        SurveyStatus surveyStatus = SurveyStatus.valueOf(status.toUpperCase());
        return surveyRepository.searchByStatusAndTerm(surveyStatus, searchTerm, pageable)
                .map(surveyMapper::toResponse);
    }

    @Override
    public SurveyResponse updateSurvey(String id, UpdateSurveyRequest request, String correlationId) {
        log.info("Updating survey with ID: {}", id);

        Survey survey = findSurveyOrThrow(id);
        verifyOwnershipOrAdmin(survey);

        if (survey.getStatus() != SurveyStatus.DRAFT) {
            throw new ValidationException("Only draft surveys can be updated");
        }

        Optional.ofNullable(request.getTitle()).ifPresent(survey::setTitle);
        Optional.ofNullable(request.getDescription()).ifPresent(survey::setDescription);
        Optional.ofNullable(request.getStartDate()).ifPresent(survey::setStartDate);
        Optional.ofNullable(request.getEndDate()).ifPresent(survey::setEndDate);
        Optional.ofNullable(request.getMaxResponses()).ifPresent(survey::setMaxResponses);
        Optional.ofNullable(request.getIsAnonymous()).ifPresent(survey::setIsAnonymous);

        Survey updatedSurvey = surveyRepository.save(survey);
        log.info("Survey updated: {}", id);

        return surveyMapper.toResponse(updatedSurvey);
    }

    @Override
    public void deleteSurvey(String id, String correlationId) {
        log.info("Deleting survey with ID: {}", id);

        Survey survey = findSurveyOrThrow(id);
        JwtUserPrincipal currentUser = getCurrentUser();

        if (!currentUser.getRoles().contains("ADMIN")) {
            throw new AccessDeniedException("Only administrators can delete surveys");
        }

        surveyRepository.delete(survey);
        log.info("Survey deleted: {}", id);

        SurveyDeletedEvent event = SurveyDeletedEvent.from(
                id,
                currentUser.getUserId(),
                correlationId
        );
        kafkaEventPublisher.publishSurveyDeleted(event);
    }

    @Override
    public SurveyResponse publishSurvey(String id, String correlationId) {
        log.info("Publishing survey with ID: {}", id);

        Survey survey = surveyRepository.findByIdWithQuestions(id)
                .orElseThrow(() -> new SurveyNotFoundException(id));
        verifyOwnershipOrAdmin(survey);

        survey.publish();

        Survey publishedSurvey = surveyRepository.save(survey);
        log.info("Survey published: {}", id);

        SurveyPublishedEvent event = SurveyPublishedEvent.from(
                publishedSurvey.getId(),
                publishedSurvey.getTitle(),
                publishedSurvey.getPublishedAt(),
                publishedSurvey.getStartDate(),
                publishedSurvey.getEndDate(),
                publishedSurvey.getMaxResponses(),
                correlationId
        );
        kafkaEventPublisher.publishSurveyPublished(event);

        return surveyMapper.toResponse(publishedSurvey);
    }

    @Override
    public SurveyResponse closeSurvey(String id, String correlationId) {
        log.info("Closing survey with ID: {}", id);

        Survey survey = findSurveyOrThrow(id);
        verifyOwnershipOrAdmin(survey);

        survey.close();

        Survey closedSurvey = surveyRepository.save(survey);
        log.info("Survey closed: {}", id);

        return surveyMapper.toResponse(closedSurvey);
    }

    @Override
    public QuestionResponse addQuestion(String surveyId, CreateQuestionRequest request) {
        log.info("Adding question to survey: {}", surveyId);

        Survey survey = surveyRepository.findByIdWithQuestions(surveyId)
                .orElseThrow(() -> new SurveyNotFoundException(surveyId));
        verifyOwnershipOrAdmin(survey);

        if (survey.getStatus() != SurveyStatus.DRAFT) {
            throw new ValidationException("Questions can only be added to draft surveys");
        }

        Question question = createQuestionEntity(request);
        survey.addQuestion(question);

        surveyRepository.save(survey);
        log.info("Question added to survey: {}", surveyId);

        return surveyMapper.toResponse(question);
    }

    @Override
    public void removeQuestion(String surveyId, String questionId) {
        log.info("Removing question {} from survey {}", questionId, surveyId);

        Survey survey = surveyRepository.findByIdWithQuestions(surveyId)
                .orElseThrow(() -> new SurveyNotFoundException(surveyId));
        verifyOwnershipOrAdmin(survey);

        if (survey.getStatus() != SurveyStatus.DRAFT) {
            throw new ValidationException("Questions can only be removed from draft surveys");
        }

        Question question = survey.getQuestions().stream()
                .filter(q -> q.getId().equals(questionId))
                .findFirst()
                .orElseThrow(() -> new ValidationException("Question not found in survey"));

        survey.removeQuestion(question);
        surveyRepository.save(survey);
        log.info("Question removed from survey: {}", surveyId);
    }

    private Survey findSurveyOrThrow(String id) {
        return surveyRepository.findById(id)
                .orElseThrow(() -> new SurveyNotFoundException(id));
    }

    private JwtUserPrincipal getCurrentUser() {
        return (JwtUserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
    }

    private void verifyOwnershipOrAdmin(Survey survey) {
        JwtUserPrincipal currentUser = getCurrentUser();
        boolean isOwner = survey.getCreatedBy().equals(currentUser.getUserId());
        boolean isAdmin = currentUser.getRoles().contains("ADMIN");

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("You don't have permission to modify this survey");
        }
    }

    private Question createQuestionEntity(CreateQuestionRequest request) {
        Question question = surveyMapper.toEntity(request);

        if (request.getOptions() != null && !request.getOptions().isEmpty()) {
            for (CreateQuestionRequest.CreateOptionRequest optionRequest : request.getOptions()) {
                QuestionOption option = surveyMapper.toEntity(optionRequest);
                question.addOption(option);
            }
        }

        return question;
    }
}
