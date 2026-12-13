package com.ka7suk0.jobs_backend;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class JobPostingService {
    private final JobPostingRepository jobPostingRepository;

    public JobPostingService(JobPostingRepository jobPostingRepository) {
        this.jobPostingRepository = jobPostingRepository;
    }

    public JobPostingResponse createJobPosting(JobPostingCreateRequest jobPostingCreateRequest){
        JobPosting jobToCreate = new JobPosting(
                null,
                jobPostingCreateRequest.title(),
                jobPostingCreateRequest.description(),
                true,
                null
        );
        JobPosting savedJob =  jobPostingRepository.save(jobToCreate);
        return new JobPostingResponse(
                savedJob.getId(),
                savedJob.getTitle(),
                savedJob.getDescription(),
                savedJob.isActive(),
                savedJob.getCreatedAt()
        );
    }
    public List<JobPostingResponse> getAllJobPostings(){
        List<JobPosting> allJobs = jobPostingRepository.findAll();
        List<JobPostingResponse> allJobsResponse = allJobs
                .stream()
                .map(job -> new JobPostingResponse(
                        job.getId(),
                        job.getTitle(),
                        job.getDescription(),
                        job.isActive(),
                        job.getCreatedAt()
                    )
                ).toList();
        return allJobsResponse;
    }
    public JobPostingResponse getJobPostingById(Long jobId){
        JobPosting jobFound = jobPostingRepository.findById(jobId)
                .orElseThrow(() ->
                        new JobPostingDoesntExistsException(
                                "Job with id " + jobId + " doesn't exist"
                        )
                );
        return new JobPostingResponse(
                jobFound.getId(),
                jobFound.getTitle(),
                jobFound.getDescription(),
                jobFound.isActive(),
                jobFound.getCreatedAt()
        );
    }
    public JobPostingResponse updateJobPosting(Long id, JobPostingUpdateRequest jobPostingUpdateRequest){
        JobPosting jobFound = jobPostingRepository.findById(id)
                .orElseThrow(() ->
                        new JobPostingDoesntExistsException(
                                "Job with id " + id + " doesn't exist"
                        )
                );
        jobFound.setTitle(jobPostingUpdateRequest.title());
        jobFound.setDescription(jobPostingUpdateRequest.description());
        jobFound.setActive(jobPostingUpdateRequest.isActive());

        JobPosting updatedJob = jobPostingRepository.save(jobFound);
        return new JobPostingResponse(
                updatedJob.getId(),
                updatedJob.getTitle(),
                updatedJob.getDescription(),
                updatedJob.isActive(),
                updatedJob.getCreatedAt()
        );
    }
}
