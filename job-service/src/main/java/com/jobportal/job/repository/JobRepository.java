package com.jobportal.job.repository;

import com.jobportal.job.model.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByRecruiterEmail(String recruiterEmail);

    @Query("SELECT j FROM Job j WHERE " +
           "(:title IS NULL OR LOWER(j.title) LIKE LOWER(CONCAT('%', :title, '%'))) AND " +
           "(:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
           "(:skills IS NULL OR LOWER(j.requiredSkills) LIKE LOWER(CONCAT('%', :skills, '%')))")
    List<Job> searchJobs(@Param("title") String title,
                         @Param("location") String location,
                         @Param("skills") String skills);

    List<Job> findTop20ByOrderByViewCountDesc();
}
