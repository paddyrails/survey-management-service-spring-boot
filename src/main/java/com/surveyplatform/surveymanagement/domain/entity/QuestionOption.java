package com.surveyplatform.surveymanagement.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "QUESTION_OPTIONS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionOption {

    @Id
    @Column(name = "ID", length = 36)
    private String id;

    @Column(name = "TEXT", nullable = false, length = 500)
    private String text;

    @Column(name = "VALUE", length = 100)
    private String value;

    @Column(name = "ORDER_INDEX", nullable = false)
    private Integer orderIndex;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "QUESTION_ID", nullable = false)
    private Question question;

    @PrePersist
    public void prePersist() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
        if (value == null) {
            value = text;
        }
    }
}
