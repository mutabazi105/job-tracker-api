package de.bernard.jobtracker.dto;

import de.bernard.jobtracker.model.ApplicationStatus;
import de.bernard.jobtracker.model.JobApplication;
import java.time.Instant;
import java.time.LocalDate;

public record JobApplicationResponse(
        Long id, String company, String title, String location,
        ApplicationStatus status, LocalDate appliedDate, LocalDate deadline,
        String notes, String contact, Instant createdAt, Instant updatedAt) {

    public static JobApplicationResponse from(JobApplication a) {
        return new JobApplicationResponse(a.getId(), a.getCompany(), a.getTitle(), a.getLocation(),
                a.getStatus(), a.getAppliedDate(), a.getDeadline(), a.getNotes(), a.getContact(),
                a.getCreatedAt(), a.getUpdatedAt());
    }
}
