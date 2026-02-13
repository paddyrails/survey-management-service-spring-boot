package com.surveyplatform.surveymanagement.dto.response;

import com.surveyplatform.surveymanagement.domain.enums.SurveyStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SurveyResponse {
    private String id;
    private String title;
    private String description;
    private SurveyStatus status;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer maxResponses;
    private Integer responseCount;
    private Boolean isAnonymous;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime publishedAt;
    private List<QuestionResponse> questions;
}
