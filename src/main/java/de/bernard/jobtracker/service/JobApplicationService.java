package de.bernard.jobtracker.service;

import de.bernard.jobtracker.dto.JobApplicationRequest;
import de.bernard.jobtracker.dto.JobApplicationResponse;
import de.bernard.jobtracker.exception.ResourceNotFoundException;
import de.bernard.jobtracker.model.ApplicationStatus;
import de.bernard.jobtracker.model.JobApplication;
import de.bernard.jobtracker.repository.JobApplicationRepository;
import java.util.List;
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
    public List<JobApplicationResponse> findAll(ApplicationStatus status, String company) {
        String search = company == null ? "" : company.trim();
        List<JobApplication> result;
        if (status != null && !search.isEmpty()) {
            result = repository.findByStatusAndCompanyContainingIgnoreCaseOrderByCreatedAtDesc(status, search);
        } else if (status != null) {
            result = repository.findByStatusOrderByCreatedAtDesc(status);
        } else if (!search.isEmpty()) {
            result = repository.findByCompanyContainingIgnoreCaseOrderByCreatedAtDesc(search);
        } else {
            result = repository.findAllByOrderByCreatedAtDesc();
        }
        return result.stream().map(JobApplicationResponse::from).toList();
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
