package de.bernard.jobtracker.repository;

import de.bernard.jobtracker.model.ApplicationStatus;
import de.bernard.jobtracker.model.JobApplication;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    List<JobApplication> findByStatusOrderByCreatedAtDesc(ApplicationStatus status);
    List<JobApplication> findByCompanyContainingIgnoreCaseOrderByCreatedAtDesc(String company);
    List<JobApplication> findByStatusAndCompanyContainingIgnoreCaseOrderByCreatedAtDesc(
            ApplicationStatus status, String company);
    List<JobApplication> findAllByOrderByCreatedAtDesc();
}
