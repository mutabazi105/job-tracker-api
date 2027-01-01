package de.bernard.jobtracker.controller;

import de.bernard.jobtracker.dto.ApplicationStatsResponse;
import de.bernard.jobtracker.dto.JobApplicationRequest;
import de.bernard.jobtracker.dto.JobApplicationResponse;
import de.bernard.jobtracker.dto.UpdateStatusRequest;
import de.bernard.jobtracker.model.ApplicationStatus;
import de.bernard.jobtracker.service.JobApplicationService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/applications")
public class JobApplicationController {

    private final JobApplicationService service;

    public JobApplicationController(JobApplicationService service) {
        this.service = service;
    }

    @PostMapping
    ResponseEntity<JobApplicationResponse> create(@Valid @RequestBody JobApplicationRequest request) {
        JobApplicationResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/applications/" + created.id())).body(created);
    }

    @GetMapping
    List<JobApplicationResponse> findAll(@RequestParam(required = false) ApplicationStatus status,
                                         @RequestParam(required = false) String company,
                                         @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "20") int size) {
        return service.findAll(status, company, page, size);
    }

    @GetMapping("/stats")
    ApplicationStatsResponse stats() {
        return service.stats();
    }

    @GetMapping("/upcoming-deadlines")
    List<JobApplicationResponse> upcomingDeadlines(@RequestParam(defaultValue = "14") int days) {
        return service.upcomingDeadlines(days);
    }

    @GetMapping("/{id}")
    JobApplicationResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    JobApplicationResponse update(@PathVariable Long id, @Valid @RequestBody JobApplicationRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/status")
    JobApplicationResponse updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest request) {
        return service.updateStatus(id, request);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
