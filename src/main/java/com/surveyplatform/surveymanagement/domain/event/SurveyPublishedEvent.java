package com.surveyplatform.surveymanagement.domain.event;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SurveyPublishedEvent {
    private String eventId;
    private final String eventType = "SURVEY_PUBLISHED";
    private LocalDateTime timestamp;
    private String correlationId;
    
    private String surveyId;
    private String title;
    private LocalDateTime publishedAt;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer maxResponses;

    public static SurveyPublishedEvent from(String surveyId, String title, LocalDateTime publishedAt,
                                            LocalDateTime startDate, LocalDateTime endDate, 
                                            Integer maxResponses, String correlationId) {
        return SurveyPublishedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .timestamp(LocalDateTime.now())
                .correlationId(correlationId)
                .surveyId(surveyId)
                .title(title)
                .publishedAt(publishedAt)
                .startDate(startDate)
                .endDate(endDate)
                .maxResponses(maxResponses)
                .build();
    }
}
