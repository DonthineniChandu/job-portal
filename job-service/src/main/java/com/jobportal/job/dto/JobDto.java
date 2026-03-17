package com.jobportal.job.dto;

import com.jobportal.job.model.Job;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class JobDto {

    @Data
    public static class JobRequest {
        @NotBlank(message = "Title is required")
        private String title;

        @NotBlank(message = "Company is required")
        private String company;

        @NotBlank(message = "Location is required")
        private String location;

        @NotBlank(message = "Description is required")
        private String description;

        private String requiredSkills;
        private String salaryRange;
        private Job.JobType jobType;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class JobResponse {
        private Long id;
        private String title;
        private String company;
        private String location;
        private String description;
        private String requiredSkills;
        private String salaryRange;
        private Job.JobType jobType;
        private String recruiterEmail;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private int viewCount;
    }
}
