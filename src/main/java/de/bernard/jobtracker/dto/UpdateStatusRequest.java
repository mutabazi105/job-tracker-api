package de.bernard.jobtracker.dto;

import de.bernard.jobtracker.model.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(@NotNull ApplicationStatus status) {
}
