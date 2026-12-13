package com.ka7suk0.jobs_backend;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobPostingServiceTest {

    @Mock
    private JobPostingRepository jobPostingRepository;

    @InjectMocks
    private JobPostingService jobPostingService;

    @Test
    void createJobPosting_shouldSaveAndReturnJobPosting() {
        JobPostingCreateRequest request = new JobPostingCreateRequest(
                "Junior Kotlin Developer",
                "We are looking for a junior Kotlin developer."
        );

        JobPosting savedJobPosting = JobPosting.builder()
                .id(1L)
                .title(request.title())
                .description(request.description())
                .isActive(true)
                .build();

        when(jobPostingRepository.save(any(JobPosting.class)))
                .thenReturn(savedJobPosting);

        JobPostingResponse response =
                jobPostingService.createJobPosting(request);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Junior Kotlin Developer", response.title());
        assertEquals(
                "We are looking for a junior Kotlin developer.",
                response.description()
        );
        assertTrue(response.isActive());

        verify(jobPostingRepository, times(1))
                .save(any(JobPosting.class));
    }

    @Test
    void getAllJobPostings_shouldReturnAllJobPostings() {
        JobPosting firstJob = JobPosting.builder()
                .id(1L)
                .title("Junior Kotlin Developer")
                .description("Develop applications using Kotlin.")
                .isActive(true)
                .build();

        JobPosting secondJob = JobPosting.builder()
                .id(2L)
                .title("Backend Developer")
                .description("Develop REST APIs using Spring Boot.")
                .isActive(true)
                .build();

        when(jobPostingRepository.findAll())
                .thenReturn(List.of(firstJob, secondJob));

        List<JobPostingResponse> responses =
                jobPostingService.getAllJobPostings();

        assertNotNull(responses);
        assertEquals(2, responses.size());

        assertEquals(1L, responses.get(0).id());
        assertEquals("Junior Kotlin Developer", responses.get(0).title());

        assertEquals(2L, responses.get(1).id());
        assertEquals("Backend Developer", responses.get(1).title());

        verify(jobPostingRepository, times(1)).findAll();
    }

    @Test
    void getJobPostingById_shouldReturnJobPosting() {
        Long jobId = 1L;

        JobPosting jobPosting = JobPosting.builder()
                .id(jobId)
                .title("Junior Kotlin Developer")
                .description("Develop applications using Kotlin.")
                .isActive(true)
                .build();

        when(jobPostingRepository.findById(jobId))
                .thenReturn(Optional.of(jobPosting));

        JobPostingResponse response =
                jobPostingService.getJobPostingById(jobId);

        assertNotNull(response);
        assertEquals(jobId, response.id());
        assertEquals("Junior Kotlin Developer", response.title());
        assertEquals(
                "Develop applications using Kotlin.",
                response.description()
        );
        assertTrue(response.isActive());

        verify(jobPostingRepository, times(1)).findById(jobId);
    }

    @Test
    void getJobPostingById_shouldThrowExceptionWhenJobDoesNotExist() {

        Long jobId = 999L;

        when(jobPostingRepository.findById(jobId))
                .thenReturn(Optional.empty());

        JobPostingDoesntExistsException exception =
                assertThrows(
                        JobPostingDoesntExistsException.class,
                        () -> jobPostingService.getJobPostingById(jobId)
                );

        assertEquals(
                "Job with id " + jobId + " doesn't exist",
                exception.getMessage()
        );

        verify(jobPostingRepository, times(1)).findById(jobId);
    }

    @Test
    void updateJobPosting_shouldUpdateAndReturnJobPosting() {
        Long jobId = 1L;

        JobPosting existingJob = JobPosting.builder()
                .id(jobId)
                .title("Junior Developer")
                .description("Original description")
                .isActive(true)
                .build();

        JobPostingUpdateRequest request = new JobPostingUpdateRequest(
                "Junior Kotlin Developer",
                "Updated description",
                true
        );

        when(jobPostingRepository.findById(jobId))
                .thenReturn(Optional.of(existingJob));

        when(jobPostingRepository.save(any(JobPosting.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        JobPostingResponse response =
                jobPostingService.updateJobPosting(jobId, request);

        assertNotNull(response);
        assertEquals(jobId, response.id());
        assertEquals("Junior Kotlin Developer", response.title());
        assertEquals("Updated description", response.description());
        assertTrue(response.isActive());

        verify(jobPostingRepository, times(1)).findById(jobId);
        verify(jobPostingRepository, times(1)).save(any(JobPosting.class));
    }
}
