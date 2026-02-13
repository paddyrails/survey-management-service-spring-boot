package com.surveyplatform.surveymanagement.domain.entity;

import com.surveyplatform.surveymanagement.domain.enums.SurveyStatus;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "SURVEYS")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Survey {

    @Id
    @Column(name = "ID", length = 36)
    private String id;

    @Column(name = "TITLE", nullable = false, length = 200)
    private String title;

    @Column(name = "DESCRIPTION", length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 20)
    private SurveyStatus status;

    @Column(name = "START_DATE")
    private LocalDateTime startDate;

    @Column(name = "END_DATE")
    private LocalDateTime endDate;

    @Column(name = "MAX_RESPONSES")
    private Integer maxResponses;

    @Column(name = "RESPONSE_COUNT")
    @Builder.Default
    private Integer responseCount = 0;

    @Column(name = "IS_ANONYMOUS")
    @Builder.Default
    private Boolean isAnonymous = false;

    @CreatedBy
    @Column(name = "CREATED_BY", nullable = false, length = 100)
    private String createdBy;

    @CreatedDate
    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;

    @Column(name = "PUBLISHED_AT")
    private LocalDateTime publishedAt;

    @OneToMany(mappedBy = "survey", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderIndex ASC")
    @Builder.Default
    private List<Question> questions = new ArrayList<>();

    @Version
    @Column(name = "VERSION")
    private Long version;

    @PrePersist
    public void prePersist() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
        if (status == null) {
            status = SurveyStatus.DRAFT;
        }
    }

    public void publish() {
        if (this.status != SurveyStatus.DRAFT) {
            throw new IllegalStateException("Only draft surveys can be published");
        }
        if (this.questions.isEmpty()) {
            throw new IllegalStateException("Survey must have at least one question to be published");
        }
        this.status = SurveyStatus.PUBLISHED;
        this.publishedAt = LocalDateTime.now();
    }

    public void close() {
        if (this.status != SurveyStatus.PUBLISHED) {
            throw new IllegalStateException("Only published surveys can be closed");
        }
        this.status = SurveyStatus.CLOSED;
    }

    public void archive() {
        this.status = SurveyStatus.ARCHIVED;
    }

    public void addQuestion(Question question) {
        question.setSurvey(this);
        question.setOrderIndex(this.questions.size() + 1);
        this.questions.add(question);
    }

    public void removeQuestion(Question question) {
        this.questions.remove(question);
        reorderQuestions();
    }

    private void reorderQuestions() {
        for (int i = 0; i < questions.size(); i++) {
            questions.get(i).setOrderIndex(i + 1);
        }
    }

    public void incrementResponseCount() {
        this.responseCount++;
        if (maxResponses != null && responseCount >= maxResponses) {
            close();
        }
    }
}
