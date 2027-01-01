package de.bernard.jobtracker.service;

import de.bernard.jobtracker.dto.ApplicationStatsResponse;
import de.bernard.jobtracker.dto.JobApplicationRequest;
import de.bernard.jobtracker.dto.JobApplicationResponse;
import de.bernard.jobtracker.dto.UpdateStatusRequest;
import de.bernard.jobtracker.exception.ResourceNotFoundException;
import de.bernard.jobtracker.model.ApplicationStatus;
import de.bernard.jobtracker.model.JobApplication;
import de.bernard.jobtracker.repository.JobApplicationRepository;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class JobApplicationService {

    private final JobApplicationRepository repository;

    public JobApplicationService(JobApplicationRepository repository) {
        this.repository = repository;
    }

    public JobApplicationResponse create(JobApplicationRequest r) {
        validateDates(r);
        JobApplication saved = repository.save(new JobApplication(
                r.company().trim(), r.title().trim(), r.location(), r.status(),
                r.appliedDate(), r.deadline(), r.notes(), r.contact()));
        return JobApplicationResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<JobApplicationResponse> findAll(ApplicationStatus status, String company, int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("page must not be negative");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("size must be between 1 and 100");
        }
        String search = company == null ? "" : company.trim();
        PageRequest pageable = PageRequest.of(page, size);
        Page<JobApplication> result;
        if (status != null && !search.isEmpty()) {
            result = repository.findByStatusAndCompanyContainingIgnoreCaseOrderByCreatedAtDesc(status, search, pageable);
        } else if (status != null) {
            result = repository.findByStatusOrderByCreatedAtDesc(status, pageable);
        } else if (!search.isEmpty()) {
            result = repository.findByCompanyContainingIgnoreCaseOrderByCreatedAtDesc(search, pageable);
        } else {
            result = repository.findAllByOrderByCreatedAtDesc(pageable);
        }
        return result.getContent().stream().map(JobApplicationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ApplicationStatsResponse stats() {
        Map<ApplicationStatus, Long> byStatus = new EnumMap<>(ApplicationStatus.class);
        long total = 0;
        for (ApplicationStatus status : ApplicationStatus.values()) {
            long count = repository.countByStatus(status);
            byStatus.put(status, count);
            total += count;
        }
        return new ApplicationStatsResponse(total, byStatus);
    }

    @Transactional(readOnly = true)
    public List<JobApplicationResponse> upcomingDeadlines(int days) {
        if (days < 0 || days > 90) {
            throw new IllegalArgumentException("days must be between 0 and 90");
        }
        LocalDate today = LocalDate.now();
        return repository.findByDeadlineBetweenAndStatusNotInOrderByDeadlineAsc(
                        today, today.plusDays(days),
                        List.of(ApplicationStatus.REJECTED, ApplicationStatus.WITHDRAWN))
                .stream().map(JobApplicationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public JobApplicationResponse findById(Long id) {
        return JobApplicationResponse.from(getOrThrow(id));
    }

    public JobApplicationResponse update(Long id, JobApplicationRequest r) {
        validateDates(r);
        JobApplication existing = getOrThrow(id);
        existing.update(r.company().trim(), r.title().trim(), r.location(), r.status(),
                r.appliedDate(), r.deadline(), r.notes(), r.contact());
        return JobApplicationResponse.from(existing);
    }

    public JobApplicationResponse updateStatus(Long id, UpdateStatusRequest r) {
        JobApplication existing = getOrThrow(id);
        existing.changeStatus(r.status());
        return JobApplicationResponse.from(existing);
    }

    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    private JobApplication getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job application " + id + " not found"));
    }

    private void validateDates(JobApplicationRequest r) {
        if (r.appliedDate() != null && r.deadline() != null && r.deadline().isBefore(r.appliedDate())) {
            throw new IllegalArgumentException("deadline must not be before appliedDate");
        }
    }
}
