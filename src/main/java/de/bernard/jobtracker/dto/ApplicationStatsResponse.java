package de.bernard.jobtracker.dto;

import de.bernard.jobtracker.model.ApplicationStatus;
import java.util.Map;

public record ApplicationStatsResponse(long total, Map<ApplicationStatus, Long> byStatus) {
}
