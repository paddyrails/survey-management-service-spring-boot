package com.surveyplatform.surveymanagement.mapper;

import com.surveyplatform.surveymanagement.domain.entity.Question;
import com.surveyplatform.surveymanagement.domain.entity.QuestionOption;
import com.surveyplatform.surveymanagement.domain.entity.Survey;
import com.surveyplatform.surveymanagement.dto.request.CreateQuestionRequest;
import com.surveyplatform.surveymanagement.dto.request.CreateSurveyRequest;
import com.surveyplatform.surveymanagement.dto.response.QuestionResponse;
import com.surveyplatform.surveymanagement.dto.response.SurveyResponse;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SurveyMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "responseCount", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "publishedAt", ignore = true)
    @Mapping(target = "questions", ignore = true)
    @Mapping(target = "version", ignore = true)
    Survey toEntity(CreateSurveyRequest request);

    SurveyResponse toResponse(Survey survey);

    List<SurveyResponse> toResponseList(List<Survey> surveys);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "orderIndex", ignore = true)
    @Mapping(target = "survey", ignore = true)
    @Mapping(target = "options", ignore = true)
    Question toEntity(CreateQuestionRequest request);

    QuestionResponse toResponse(Question question);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "orderIndex", ignore = true)
    @Mapping(target = "question", ignore = true)
    QuestionOption toEntity(CreateQuestionRequest.CreateOptionRequest request);

    QuestionResponse.OptionResponse toResponse(QuestionOption option);
}
