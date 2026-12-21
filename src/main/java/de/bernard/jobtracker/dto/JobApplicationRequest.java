package de.bernard.jobtracker.dto;

import de.bernard.jobtracker.model.ApplicationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record JobApplicationRequest(
        @NotBlank @Size(max = 150) String company,
        @NotBlank @Size(max = 200) String title,
        @Size(max = 150) String location,
        @NotNull ApplicationStatus status,
        LocalDate appliedDate,
        LocalDate deadline,
        @Size(max = 2000) String notes,
        @Size(max = 200) String contact) {
}
