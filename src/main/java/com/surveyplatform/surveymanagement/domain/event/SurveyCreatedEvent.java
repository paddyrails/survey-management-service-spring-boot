package com.surveyplatform.surveymanagement.domain.event;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SurveyCreatedEvent {
    private String eventId;
    private final String eventType = "SURVEY_CREATED";
    private LocalDateTime timestamp;
    private String correlationId;
    
    private String surveyId;
    private String title;
    private String description;
    private String createdBy;
    private int questionCount;

    public static SurveyCreatedEvent from(String surveyId, String title, String description, 
                                          String createdBy, int questionCount, String correlationId) {
        return SurveyCreatedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .timestamp(LocalDateTime.now())
                .correlationId(correlationId)
                .surveyId(surveyId)
                .title(title)
                .description(description)
                .createdBy(createdBy)
                .questionCount(questionCount)
                .build();
    }
}
