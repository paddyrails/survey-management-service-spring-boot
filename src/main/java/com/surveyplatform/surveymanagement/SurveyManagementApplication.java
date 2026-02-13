package com.surveyplatform.surveymanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class SurveyManagementApplication {
    public static void main(String[] args) {
        SpringApplication.run(SurveyManagementApplication.class, args);
    }
}
