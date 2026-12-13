package com.ka7suk0.jobs_backend;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
}
