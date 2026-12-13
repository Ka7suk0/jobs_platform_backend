package com.ka7suk0.jobs_backend;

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
}
