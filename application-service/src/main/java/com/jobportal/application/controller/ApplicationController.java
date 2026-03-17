package com.jobportal.application.controller;

import com.jobportal.application.dto.ApplicationDto;
import com.jobportal.application.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@Tag(name = "Applications", description = "Apply to jobs and track application status")
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping
    @Operation(summary = "Apply to a job (CANDIDATE only)")
    public ResponseEntity<ApplicationDto.ApplicationResponse> apply(
            @Valid @RequestBody ApplicationDto.ApplicationRequest request,
            @RequestHeader("X-User-Name") String candidateEmail,
            @RequestHeader("X-User-Role") String role) {

        if (!"CANDIDATE".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(applicationService.apply(request, candidateEmail));
    }

    @GetMapping("/my")
    @Operation(summary = "Get all applications by the logged-in candidate")
    public ResponseEntity<List<ApplicationDto.ApplicationResponse>> getMyApplications(
            @RequestHeader("X-User-Name") String candidateEmail,
            @RequestHeader("X-User-Role") String role) {

        if (!"CANDIDATE".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(applicationService.getMyApplications(candidateEmail));
    }

    @GetMapping("/job/{jobId}")
    @Operation(summary = "Get all applications for a job (RECRUITER only)")
    public ResponseEntity<List<ApplicationDto.ApplicationResponse>> getApplicationsForJob(
            @PathVariable Long jobId,
            @RequestHeader("X-User-Role") String role) {

        if (!"RECRUITER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(applicationService.getApplicationsForJob(jobId));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update application status (RECRUITER only)")
    public ResponseEntity<ApplicationDto.ApplicationResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationDto.StatusUpdateRequest request,
            @RequestHeader("X-User-Role") String role) {

        if (!"RECRUITER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(applicationService.updateStatus(id, request));
    }
}
