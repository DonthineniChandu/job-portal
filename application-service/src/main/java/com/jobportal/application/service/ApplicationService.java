package com.jobportal.application.service;

import com.jobportal.application.dto.ApplicationDto;
import com.jobportal.application.kafka.ApplicationEvent;
import com.jobportal.application.kafka.ApplicationEventProducer;
import com.jobportal.application.model.Application;
import com.jobportal.application.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final ApplicationEventProducer eventProducer;

    public ApplicationDto.ApplicationResponse apply(ApplicationDto.ApplicationRequest request, String candidateEmail) {
        // Prevent duplicate applications
        applicationRepository.findByCandidateEmailAndJobId(candidateEmail, request.getJobId())
                .ifPresent(a -> { throw new RuntimeException("You have already applied to this job"); });

        Application application = Application.builder()
                .jobId(request.getJobId())
                .jobTitle(request.getJobTitle())
                .candidateEmail(candidateEmail)
                .coverLetter(request.getCoverLetter())
                .resumeUrl(request.getResumeUrl())
                .status(Application.ApplicationStatus.APPLIED)
                .build();

        Application saved = applicationRepository.save(application);

        // Publish Kafka event
        eventProducer.publishApplicationEvent(ApplicationEvent.builder()
                .applicationId(saved.getId())
                .jobId(saved.getJobId())
                .jobTitle(saved.getJobTitle())
                .candidateEmail(saved.getCandidateEmail())
                .eventType("APPLICATION_SUBMITTED")
                .status(saved.getStatus().name())
                .build());

        return toResponse(saved);
    }

    public List<ApplicationDto.ApplicationResponse> getMyApplications(String candidateEmail) {
        return applicationRepository.findByCandidateEmail(candidateEmail)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<ApplicationDto.ApplicationResponse> getApplicationsForJob(Long jobId) {
        return applicationRepository.findByJobId(jobId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ApplicationDto.ApplicationResponse updateStatus(Long id, ApplicationDto.StatusUpdateRequest request) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found with id: " + id));

        application.setStatus(request.getStatus());
        Application updated = applicationRepository.save(application);

        // Notify candidate of status change
        eventProducer.publishApplicationEvent(ApplicationEvent.builder()
                .applicationId(updated.getId())
                .jobId(updated.getJobId())
                .jobTitle(updated.getJobTitle())
                .candidateEmail(updated.getCandidateEmail())
                .eventType("STATUS_UPDATED")
                .status(updated.getStatus().name())
                .build());

        return toResponse(updated);
    }

    private ApplicationDto.ApplicationResponse toResponse(Application app) {
        return ApplicationDto.ApplicationResponse.builder()
                .id(app.getId())
                .jobId(app.getJobId())
                .jobTitle(app.getJobTitle())
                .candidateEmail(app.getCandidateEmail())
                .coverLetter(app.getCoverLetter())
                .resumeUrl(app.getResumeUrl())
                .status(app.getStatus())
                .appliedAt(app.getAppliedAt())
                .updatedAt(app.getUpdatedAt())
                .build();
    }
}
