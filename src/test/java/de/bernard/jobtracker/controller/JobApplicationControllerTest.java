package de.bernard.jobtracker.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import de.bernard.jobtracker.dto.ApplicationStatsResponse;
import de.bernard.jobtracker.dto.JobApplicationResponse;
import de.bernard.jobtracker.exception.GlobalExceptionHandler;
import de.bernard.jobtracker.model.ApplicationStatus;
import de.bernard.jobtracker.service.JobApplicationService;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(JobApplicationController.class)
@Import(GlobalExceptionHandler.class)
class JobApplicationControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    JobApplicationService service;

    private JobApplicationResponse sample() {
        return new JobApplicationResponse(1L, "Example GmbH", "Java Developer", "Hannover",
                ApplicationStatus.APPLIED, LocalDate.of(2026, 12, 21), null,
                null, null, Instant.now(), Instant.now());
    }

    @Test
    void createReturns201() throws Exception {
        when(service.create(any())).thenReturn(sample());
        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"company":"Example GmbH","title":"Java Developer",
                                 "location":"Hannover","status":"APPLIED",
                                 "appliedDate":"2026-12-21"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.company").value("Example GmbH"));
    }

    @Test
    void createWithBlankCompanyReturns400() throws Exception {
        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"company":"","title":"Java Developer","status":"APPLIED"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.company").exists());
    }

    @Test
    void findAllReturnsList() throws Exception {
        when(service.findAll(null, null, 0, 20)).thenReturn(List.of(sample()));
        mockMvc.perform(get("/api/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("APPLIED"));
    }

    @Test
    void findAllPassesCompanySearchToService() throws Exception {
        when(service.findAll(ApplicationStatus.APPLIED, "example", 0, 20)).thenReturn(List.of(sample()));
        mockMvc.perform(get("/api/applications")
                        .param("status", "APPLIED")
                        .param("company", "example"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].company").value("Example GmbH"));
    }

    @Test
    void findAllPassesPaginationToService() throws Exception {
        when(service.findAll(null, null, 1, 5)).thenReturn(List.of(sample()));
        mockMvc.perform(get("/api/applications")
                        .param("page", "1")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].company").value("Example GmbH"));
    }

    @Test
    void upcomingDeadlinesReturnsList() throws Exception {
        when(service.upcomingDeadlines(7)).thenReturn(List.of(sample()));
        mockMvc.perform(get("/api/applications/upcoming-deadlines").param("days", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].company").value("Example GmbH"));
    }

    @Test
    void updateStatusReturnsUpdatedApplication() throws Exception {
        var updated = new JobApplicationResponse(1L, "Example GmbH", "Java Developer", "Hannover",
                ApplicationStatus.INTERVIEW, LocalDate.of(2026, 12, 21), null,
                null, null, Instant.now(), Instant.now());
        when(service.updateStatus(any(), any())).thenReturn(updated);
        mockMvc.perform(patch("/api/applications/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"INTERVIEW\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INTERVIEW"));
    }

    @Test
    void updateStatusWithMissingStatusReturns400() throws Exception {
        mockMvc.perform(patch("/api/applications/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.status").exists());
    }

    @Test
    void statsReturnsTotalAndCountsByStatus() throws Exception {
        when(service.stats()).thenReturn(new ApplicationStatsResponse(4L,
                Map.of(ApplicationStatus.APPLIED, 3L, ApplicationStatus.INTERVIEW, 1L)));
        mockMvc.perform(get("/api/applications/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(4))
                .andExpect(jsonPath("$.byStatus.APPLIED").value(3));
    }
}
