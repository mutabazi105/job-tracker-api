package de.bernard.jobtracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import de.bernard.jobtracker.dto.JobApplicationRequest;
import de.bernard.jobtracker.dto.UpdateStatusRequest;
import de.bernard.jobtracker.exception.ResourceNotFoundException;
import de.bernard.jobtracker.model.ApplicationStatus;
import de.bernard.jobtracker.model.JobApplication;
import de.bernard.jobtracker.repository.JobApplicationRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class JobApplicationServiceTest {

    @Mock
    JobApplicationRepository repository;

    @InjectMocks
    JobApplicationService service;

    private JobApplicationRequest request() {
        return new JobApplicationRequest("Example GmbH", "Java Developer", "Hannover",
                ApplicationStatus.APPLIED, LocalDate.of(2026, 12, 21),
                LocalDate.of(2027, 1, 15), "Example data only", "recruiting@example.com");
    }

    @Test
    void createSavesApplication() {
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        var result = service.create(request());
        assertThat(result.company()).isEqualTo("Example GmbH");
        assertThat(result.status()).isEqualTo(ApplicationStatus.APPLIED);
        verify(repository).save(any(JobApplication.class));
    }

    @Test
    void createRejectsDeadlineBeforeAppliedDate() {
        var bad = new JobApplicationRequest("Example GmbH", "Java Developer", null,
                ApplicationStatus.SAVED, LocalDate.of(2026, 12, 21), LocalDate.of(2026, 12, 20), null, null);
        assertThatThrownBy(() -> service.create(bad))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("deadline");
        verifyNoInteractions(repository);
    }

    @Test
    void findAllSearchesByCompanyIgnoringCaseAndSpaces() {
        var saved = new JobApplication("Example GmbH", "Java Developer", "Hannover",
                ApplicationStatus.APPLIED, LocalDate.of(2026, 12, 21), null, null, null);
        when(repository.findByCompanyContainingIgnoreCaseOrderByCreatedAtDesc("example", PageRequest.of(0, 20)))
                .thenReturn(new PageImpl<>(List.of(saved)));
        var result = service.findAll(null, "  example  ", 0, 20);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).company()).isEqualTo("Example GmbH");
    }

    @Test
    void findAllRejectsInvalidPageSize() {
        assertThatThrownBy(() -> service.findAll(null, null, 0, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("size");
        assertThatThrownBy(() -> service.findAll(null, null, -1, 20))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("page");
        verifyNoInteractions(repository);
    }

    @Test
    void statsCountsEveryStatusIncludingZero() {
        lenient().when(repository.countByStatus(any())).thenReturn(0L);
        when(repository.countByStatus(ApplicationStatus.APPLIED)).thenReturn(3L);
        when(repository.countByStatus(ApplicationStatus.INTERVIEW)).thenReturn(1L);
        var result = service.stats();
        assertThat(result.total()).isEqualTo(4L);
        assertThat(result.byStatus()).containsEntry(ApplicationStatus.APPLIED, 3L);
        assertThat(result.byStatus()).containsEntry(ApplicationStatus.OFFER, 0L);
        assertThat(result.byStatus()).hasSize(ApplicationStatus.values().length);
    }

    @Test
    void upcomingDeadlinesReturnsSoonestFirstAndExcludesClosed() {
        var saved = new JobApplication("Example GmbH", "Java Developer", "Hannover",
                ApplicationStatus.APPLIED, LocalDate.of(2026, 12, 21),
                LocalDate.now().plusDays(3), null, null);
        when(repository.findByDeadlineBetweenAndStatusNotInOrderByDeadlineAsc(
                any(), any(), eq(List.of(ApplicationStatus.REJECTED, ApplicationStatus.WITHDRAWN))))
                .thenReturn(List.of(saved));
        var result = service.upcomingDeadlines(14);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).company()).isEqualTo("Example GmbH");
        var from = org.mockito.ArgumentCaptor.forClass(LocalDate.class);
        var to = org.mockito.ArgumentCaptor.forClass(LocalDate.class);
        verify(repository).findByDeadlineBetweenAndStatusNotInOrderByDeadlineAsc(
                from.capture(), to.capture(), any());
        assertThat(to.getValue()).isEqualTo(from.getValue().plusDays(14));
    }

    @Test
    void upcomingDeadlinesRejectsInvalidDays() {
        assertThatThrownBy(() -> service.upcomingDeadlines(-1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("days");
        assertThatThrownBy(() -> service.upcomingDeadlines(91))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("days");
        verifyNoInteractions(repository);
    }

    @Test
    void updateStatusChangesOnlyTheStatus() {
        var saved = new JobApplication("Example GmbH", "Java Developer", "Hannover",
                ApplicationStatus.APPLIED, LocalDate.of(2026, 12, 21), null, null, null);
        when(repository.findById(1L)).thenReturn(Optional.of(saved));
        var result = service.updateStatus(1L, new UpdateStatusRequest(ApplicationStatus.INTERVIEW));
        assertThat(result.status()).isEqualTo(ApplicationStatus.INTERVIEW);
        assertThat(result.company()).isEqualTo("Example GmbH");
        assertThat(result.title()).isEqualTo("Java Developer");
    }

    @Test
    void updateStatusThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.updateStatus(99L,
                new UpdateStatusRequest(ApplicationStatus.INTERVIEW)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
