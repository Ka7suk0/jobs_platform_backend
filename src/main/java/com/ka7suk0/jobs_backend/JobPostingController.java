package com.ka7suk0.jobs_backend;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/jobs")
public class JobPostingController {
    private final JobPostingService jobPostingService;
    public JobPostingController(JobPostingService jobPostingService) {
        this.jobPostingService = jobPostingService;
    }
    @PostMapping
    public ResponseEntity<JobPostingResponse> createJobPosting(JobPostingCreateRequest jobPostingCreateRequest){
        JobPostingResponse createdJob = jobPostingService.createJobPosting(jobPostingCreateRequest);
        return ResponseEntity.created(
                ServletUriComponentsBuilder
                        .fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(createdJob.id())
                        .toUri()
        ).body(createdJob);
    }
}
