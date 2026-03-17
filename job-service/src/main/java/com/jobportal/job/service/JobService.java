package com.jobportal.job.service;

import com.jobportal.job.dto.JobDto;
import com.jobportal.job.model.Job;
import com.jobportal.job.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;

    public JobDto.JobResponse createJob(JobDto.JobRequest request, String recruiterEmail) {
        Job job = Job.builder()
                .title(request.getTitle())
                .company(request.getCompany())
                .location(request.getLocation())
                .description(request.getDescription())
                .requiredSkills(request.getRequiredSkills())
                .salaryRange(request.getSalaryRange())
                .jobType(request.getJobType())
                .recruiterEmail(recruiterEmail)
                .viewCount(0)
                .build();

        return toResponse(jobRepository.save(job));
    }

    @Cacheable(value = "top-jobs", key = "'top20'")
    public List<JobDto.JobResponse> getTopJobs() {
        return jobRepository.findTop20ByOrderByViewCountDesc()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<JobDto.JobResponse> getAllJobs() {
        return jobRepository.findAll()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public JobDto.JobResponse getJobById(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found with id: " + id));

        // Increment view count and evict cache
        job.setViewCount(job.getViewCount() + 1);
        jobRepository.save(job);
        evictTopJobsCache();

        return toResponse(job);
    }

    public List<JobDto.JobResponse> searchJobs(String title, String location, String skills) {
        return jobRepository.searchJobs(title, location, skills)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @CacheEvict(value = "top-jobs", key = "'top20'")
    public JobDto.JobResponse updateJob(Long id, JobDto.JobRequest request, String recruiterEmail) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found with id: " + id));

        if (!job.getRecruiterEmail().equals(recruiterEmail)) {
            throw new RuntimeException("Unauthorized: You can only update your own job posts");
        }

        job.setTitle(request.getTitle());
        job.setCompany(request.getCompany());
        job.setLocation(request.getLocation());
        job.setDescription(request.getDescription());
        job.setRequiredSkills(request.getRequiredSkills());
        job.setSalaryRange(request.getSalaryRange());
        job.setJobType(request.getJobType());

        return toResponse(jobRepository.save(job));
    }

    @CacheEvict(value = "top-jobs", key = "'top20'")
    public void deleteJob(Long id, String recruiterEmail) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found with id: " + id));

        if (!job.getRecruiterEmail().equals(recruiterEmail)) {
            throw new RuntimeException("Unauthorized: You can only delete your own job posts");
        }

        jobRepository.delete(job);
    }

    public List<JobDto.JobResponse> getMyJobs(String recruiterEmail) {
        return jobRepository.findByRecruiterEmail(recruiterEmail)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @CacheEvict(value = "top-jobs", key = "'top20'")
    public void evictTopJobsCache() {}

    private JobDto.JobResponse toResponse(Job job) {
        return JobDto.JobResponse.builder()
                .id(job.getId())
                .title(job.getTitle())
                .company(job.getCompany())
                .location(job.getLocation())
                .description(job.getDescription())
                .requiredSkills(job.getRequiredSkills())
                .salaryRange(job.getSalaryRange())
                .jobType(job.getJobType())
                .recruiterEmail(job.getRecruiterEmail())
                .createdAt(job.getCreatedAt())
                .updatedAt(job.getUpdatedAt())
                .viewCount(job.getViewCount())
                .build();
    }
}
