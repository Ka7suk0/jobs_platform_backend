package com.ka7suk0.jobs_backend;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobPostingController {
    private final JobPostingService jobPostingService;
    public JobPostingController(JobPostingService jobPostingService) {
        this.jobPostingService = jobPostingService;
    }
    @PostMapping
    public ResponseEntity<JobPostingResponse> createJobPosting(@Valid @RequestBody JobPostingCreateRequest jobPostingCreateRequest){
        JobPostingResponse createdJob = jobPostingService.createJobPosting(jobPostingCreateRequest);
        return ResponseEntity.created(
                ServletUriComponentsBuilder
                        .fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(createdJob.id())
                        .toUri()
        ).body(createdJob);
    }
    @GetMapping("/{id}")
    public ResponseEntity<JobPostingResponse> getJobPostingById(@PathVariable Long id){
        JobPostingResponse jobPosting = jobPostingService.getJobPostingById(id);
        return ResponseEntity.ok(jobPosting);
    }
    @PutMapping("/{id}")
    public ResponseEntity<JobPostingResponse> updateJobPosting(
            @PathVariable Long id,
            JobPostingUpdateRequest jobPostingUpdateRequest
    ){
        JobPostingResponse updatedJob = jobPostingService.updateJobPosting(id, jobPostingUpdateRequest);
        return ResponseEntity.ok(updatedJob);
    }
    @GetMapping
    public ResponseEntity<List<JobPostingResponse>> getAllJobPostings(){
        List<JobPostingResponse> allJobs = jobPostingService.getAllJobPostings();
        return ResponseEntity.ok(allJobs);
    }
}
