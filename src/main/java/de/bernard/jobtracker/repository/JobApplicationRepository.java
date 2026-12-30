package de.bernard.jobtracker.repository;

import de.bernard.jobtracker.model.ApplicationStatus;
import de.bernard.jobtracker.model.JobApplication;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    Page<JobApplication> findByStatusOrderByCreatedAtDesc(ApplicationStatus status, Pageable pageable);
    Page<JobApplication> findByCompanyContainingIgnoreCaseOrderByCreatedAtDesc(String company, Pageable pageable);
    Page<JobApplication> findByStatusAndCompanyContainingIgnoreCaseOrderByCreatedAtDesc(
            ApplicationStatus status, String company, Pageable pageable);
    Page<JobApplication> findAllByOrderByCreatedAtDesc(Pageable pageable);
    long countByStatus(ApplicationStatus status);
    List<JobApplication> findByDeadlineBetweenAndStatusNotInOrderByDeadlineAsc(
            LocalDate from, LocalDate to, Collection<ApplicationStatus> excludedStatuses);
}
