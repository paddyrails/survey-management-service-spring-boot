package com.surveyplatform.surveymanagement.controller;

import com.surveyplatform.surveymanagement.dto.request.CreateQuestionRequest;
import com.surveyplatform.surveymanagement.dto.request.CreateSurveyRequest;
import com.surveyplatform.surveymanagement.dto.request.UpdateSurveyRequest;
import com.surveyplatform.surveymanagement.dto.response.ApiResponse;
import com.surveyplatform.surveymanagement.dto.response.QuestionResponse;
import com.surveyplatform.surveymanagement.dto.response.SurveyResponse;
import com.surveyplatform.surveymanagement.service.SurveyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/surveys")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Survey Management", description = "APIs for managing surveys")
public class SurveyController {

    private final SurveyService surveyService;

    @PostMapping
    @Operation(summary = "Create a new survey")
    @PreAuthorize("hasAnyRole('ADMIN', 'SURVEY_CREATOR')")
    public ResponseEntity<ApiResponse<SurveyResponse>> createSurvey(
            @Valid @RequestBody CreateSurveyRequest request,
            @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId) {
        
        String corrId = correlationId != null ? correlationId : UUID.randomUUID().toString();
        log.info("Creating survey - correlationId: {}", corrId);
        
        SurveyResponse response = surveyService.createSurvey(request, corrId);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Survey created successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get survey by ID")
    public ResponseEntity<ApiResponse<SurveyResponse>> getSurvey(
            @PathVariable String id,
            @RequestParam(defaultValue = "false") boolean includeQuestions) {
        
        SurveyResponse response = includeQuestions 
                ? surveyService.getSurveyWithQuestions(id)
                : surveyService.getSurveyById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    @Operation(summary = "Get all surveys with pagination")
    public ResponseEntity<ApiResponse<Page<SurveyResponse>>> getAllSurveys(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        
        Page<SurveyResponse> surveys = surveyService.getAllSurveys(pageable);
        return ResponseEntity.ok(ApiResponse.success(surveys));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get surveys by status")
    public ResponseEntity<ApiResponse<Page<SurveyResponse>>> getSurveysByStatus(
            @PathVariable String status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        
        Page<SurveyResponse> surveys = surveyService.getSurveysByStatus(status, pageable);
        return ResponseEntity.ok(ApiResponse.success(surveys));
    }

    @GetMapping("/my-surveys")
    @Operation(summary = "Get surveys created by current user")
    public ResponseEntity<ApiResponse<Page<SurveyResponse>>> getMySurveys(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        
        Page<SurveyResponse> surveys = surveyService.getMySurveys(pageable);
        return ResponseEntity.ok(ApiResponse.success(surveys));
    }

    @GetMapping("/search")
    @Operation(summary = "Search surveys")
    public ResponseEntity<ApiResponse<Page<SurveyResponse>>> searchSurveys(
            @RequestParam String status,
            @RequestParam String q,
            @PageableDefault(size = 20) Pageable pageable) {
        
        Page<SurveyResponse> surveys = surveyService.searchSurveys(status, q, pageable);
        return ResponseEntity.ok(ApiResponse.success(surveys));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a survey")
    @PreAuthorize("hasAnyRole('ADMIN', 'SURVEY_CREATOR')")
    public ResponseEntity<ApiResponse<SurveyResponse>> updateSurvey(
            @PathVariable String id,
            @Valid @RequestBody UpdateSurveyRequest request,
            @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId) {
        
        String corrId = correlationId != null ? correlationId : UUID.randomUUID().toString();
        SurveyResponse response = surveyService.updateSurvey(id, request, corrId);
        return ResponseEntity.ok(ApiResponse.success(response, "Survey updated successfully"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a survey")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteSurvey(
            @PathVariable String id,
            @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId) {
        
        String corrId = correlationId != null ? correlationId : UUID.randomUUID().toString();
        surveyService.deleteSurvey(id, corrId);
        return ResponseEntity.ok(ApiResponse.success(null, "Survey deleted successfully"));
    }

    @PostMapping("/{id}/publish")
    @Operation(summary = "Publish a survey")
    @PreAuthorize("hasAnyRole('ADMIN', 'SURVEY_CREATOR')")
    public ResponseEntity<ApiResponse<SurveyResponse>> publishSurvey(
            @PathVariable String id,
            @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId) {
        
        String corrId = correlationId != null ? correlationId : UUID.randomUUID().toString();
        SurveyResponse response = surveyService.publishSurvey(id, corrId);
        return ResponseEntity.ok(ApiResponse.success(response, "Survey published successfully"));
    }

    @PostMapping("/{id}/close")
    @Operation(summary = "Close a survey")
    @PreAuthorize("hasAnyRole('ADMIN', 'SURVEY_CREATOR')")
    public ResponseEntity<ApiResponse<SurveyResponse>> closeSurvey(
            @PathVariable String id,
            @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId) {
        
        String corrId = correlationId != null ? correlationId : UUID.randomUUID().toString();
        SurveyResponse response = surveyService.closeSurvey(id, corrId);
        return ResponseEntity.ok(ApiResponse.success(response, "Survey closed successfully"));
    }

    @PostMapping("/{surveyId}/questions")
    @Operation(summary = "Add a question to a survey")
    @PreAuthorize("hasAnyRole('ADMIN', 'SURVEY_CREATOR')")
    public ResponseEntity<ApiResponse<QuestionResponse>> addQuestion(
            @PathVariable String surveyId,
            @Valid @RequestBody CreateQuestionRequest request) {
        
        QuestionResponse response = surveyService.addQuestion(surveyId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Question added successfully"));
    }

    @DeleteMapping("/{surveyId}/questions/{questionId}")
    @Operation(summary = "Remove a question from a survey")
    @PreAuthorize("hasAnyRole('ADMIN', 'SURVEY_CREATOR')")
    public ResponseEntity<ApiResponse<Void>> removeQuestion(
            @PathVariable String surveyId,
            @PathVariable String questionId) {
        
        surveyService.removeQuestion(surveyId, questionId);
        return ResponseEntity.ok(ApiResponse.success(null, "Question removed successfully"));
    }
}
