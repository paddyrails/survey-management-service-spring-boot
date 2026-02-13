package com.surveyplatform.surveymanagement.service;

import com.surveyplatform.surveymanagement.dto.request.CreateQuestionRequest;
import com.surveyplatform.surveymanagement.dto.request.CreateSurveyRequest;
import com.surveyplatform.surveymanagement.dto.request.UpdateSurveyRequest;
import com.surveyplatform.surveymanagement.dto.response.QuestionResponse;
import com.surveyplatform.surveymanagement.dto.response.SurveyResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SurveyService {
    
    SurveyResponse createSurvey(CreateSurveyRequest request, String correlationId);
    
    SurveyResponse getSurveyById(String id);
    
    SurveyResponse getSurveyWithQuestions(String id);
    
    Page<SurveyResponse> getAllSurveys(Pageable pageable);
    
    Page<SurveyResponse> getSurveysByStatus(String status, Pageable pageable);
    
    Page<SurveyResponse> getMySurveys(Pageable pageable);
    
    Page<SurveyResponse> searchSurveys(String status, String searchTerm, Pageable pageable);
    
    SurveyResponse updateSurvey(String id, UpdateSurveyRequest request, String correlationId);
    
    void deleteSurvey(String id, String correlationId);
    
    SurveyResponse publishSurvey(String id, String correlationId);
    
    SurveyResponse closeSurvey(String id, String correlationId);
    
    QuestionResponse addQuestion(String surveyId, CreateQuestionRequest request);
    
    void removeQuestion(String surveyId, String questionId);
}
