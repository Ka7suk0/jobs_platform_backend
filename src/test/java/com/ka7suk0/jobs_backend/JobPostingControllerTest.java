package com.ka7suk0.jobs_backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.security.test.context.support.WithMockUser;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(JobPostingController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class JobPostingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JobPostingService jobPostingService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private AppUserRepository appUserRepository;


    @Test
    @WithMockUser(roles = "ADMIN")
    void createJobPosting_shouldReturn201() throws Exception {

        // Arrange
        JobPostingResponse response = new JobPostingResponse(
                1L,
                "Junior Kotlin Developer",
                "Develop applications using Kotlin.",
                true,
                LocalDateTime.of(2026, 12, 14, 10, 0)
        );

        when(jobPostingService.createJobPosting(any(JobPostingCreateRequest.class)))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Junior Kotlin Developer",
                                    "description": "Develop applications using Kotlin."
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Junior Kotlin Developer"))
                .andExpect(jsonPath("$.description")
                        .value("Develop applications using Kotlin."))
                .andExpect(jsonPath("$.isActive").value(true));

        verify(jobPostingService, times(1))
                .createJobPosting(any(JobPostingCreateRequest.class));
    }
    @Test
    @WithMockUser(roles = "ADMIN")
    void getJobPostingById_shouldReturn200() throws Exception {

        Long jobId = 1L;

        JobPostingResponse response = new JobPostingResponse(
                jobId,
                "Junior Kotlin Developer",
                "Develop applications using Kotlin.",
                true,
                LocalDateTime.of(2026, 12, 14, 10, 0)
        );

        when(jobPostingService.getJobPostingById(jobId))
                .thenReturn(response);

        mockMvc.perform(get("/api/jobs/{id}", jobId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Junior Kotlin Developer"))
                .andExpect(jsonPath("$.description")
                        .value("Develop applications using Kotlin."))
                .andExpect(jsonPath("$.isActive").value(true));

        verify(jobPostingService, times(1))
                .getJobPostingById(jobId);
    }
    @Test
    @WithMockUser(roles = "ADMIN")
    void updateJobPosting_shouldReturn200() throws Exception {
        Long jobId = 1L;

        JobPostingResponse response = new JobPostingResponse(
                jobId,
                "Senior Kotlin Developer",
                "Develop backend applications using Kotlin and Spring Boot.",
                true,
                LocalDateTime.of(2026, 12, 14, 10, 0)
        );

        when(jobPostingService.updateJobPosting(
                eq(jobId),
                any(JobPostingUpdateRequest.class)
        )).thenReturn(response);

        mockMvc.perform(put("/api/jobs/{id}", jobId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Senior Kotlin Developer",
                                    "description": "Develop backend applications using Kotlin and Spring Boot.",
                                    "isActive": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Senior Kotlin Developer"))
                .andExpect(jsonPath("$.description")
                        .value("Develop backend applications using Kotlin and Spring Boot."))
                .andExpect(jsonPath("$.isActive").value(true));

        verify(jobPostingService, times(1))
                .updateJobPosting(eq(jobId), any(JobPostingUpdateRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllJobPostings_shouldReturn200() throws Exception {

        // Arrange
        List<JobPostingResponse> responses = List.of(
                new JobPostingResponse(
                        1L,
                        "Junior Kotlin Developer",
                        "Develop applications using Kotlin.",
                        true,
                        LocalDateTime.of(2026, 12, 14, 10, 0)
                ),
                new JobPostingResponse(
                        2L,
                        "Backend Developer",
                        "Develop REST APIs using Spring Boot.",
                        true,
                        LocalDateTime.of(2026, 12, 14, 11, 0)
                )
        );

        when(jobPostingService.getAllJobPostings())
                .thenReturn(responses);

        // Act & Assert
        mockMvc.perform(get("/api/jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Junior Kotlin Developer"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].title").value("Backend Developer"));

        verify(jobPostingService, times(1)).getAllJobPostings();
    }
    @Test
    @WithMockUser(roles = "ADMIN")
    void createJobPosting_shouldReturn400WhenRequestIsInvalid() throws Exception {
        mockMvc.perform(post("/api/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "title": "",
                                "description": ""
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(jobPostingService);
    }

}
