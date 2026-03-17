package com.jobportal.job.controller;

import com.jobportal.job.dto.JobDto;
import com.jobportal.job.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
@Tag(name = "Job Listings", description = "Create, search, and manage job posts")
public class JobController {

    private final JobService jobService;

    @PostMapping
    @Operation(summary = "Create a new job post (RECRUITER only)")
    public ResponseEntity<JobDto.JobResponse> createJob(
            @Valid @RequestBody JobDto.JobRequest request,
            @RequestHeader("X-User-Name") String recruiterEmail,
            @RequestHeader("X-User-Role") String role) {

        if (!"RECRUITER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.createJob(request, recruiterEmail));
    }

    @GetMapping
    @Operation(summary = "Get all job listings")
    public ResponseEntity<List<JobDto.JobResponse>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }

    @GetMapping("/top")
    @Operation(summary = "Get top 20 most viewed jobs (Redis cached)")
    public ResponseEntity<List<JobDto.JobResponse>> getTopJobs() {
        return ResponseEntity.ok(jobService.getTopJobs());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get job by ID (increments view count)")
    public ResponseEntity<JobDto.JobResponse> getJobById(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.getJobById(id));
    }

    @GetMapping("/search")
    @Operation(summary = "Search jobs by title, location, or skills")
    public ResponseEntity<List<JobDto.JobResponse>> searchJobs(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String skills) {
        return ResponseEntity.ok(jobService.searchJobs(title, location, skills));
    }

    @GetMapping("/my")
    @Operation(summary = "Get jobs posted by the logged-in recruiter")
    public ResponseEntity<List<JobDto.JobResponse>> getMyJobs(
            @RequestHeader("X-User-Name") String recruiterEmail,
            @RequestHeader("X-User-Role") String role) {

        if (!"RECRUITER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(jobService.getMyJobs(recruiterEmail));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a job post (RECRUITER only, own posts)")
    public ResponseEntity<JobDto.JobResponse> updateJob(
            @PathVariable Long id,
            @Valid @RequestBody JobDto.JobRequest request,
            @RequestHeader("X-User-Name") String recruiterEmail,
            @RequestHeader("X-User-Role") String role) {

        if (!"RECRUITER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(jobService.updateJob(id, request, recruiterEmail));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a job post (RECRUITER only, own posts)")
    public ResponseEntity<Void> deleteJob(
            @PathVariable Long id,
            @RequestHeader("X-User-Name") String recruiterEmail,
            @RequestHeader("X-User-Role") String role) {

        if (!"RECRUITER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        jobService.deleteJob(id, recruiterEmail);
        return ResponseEntity.noContent().build();
    }
}
