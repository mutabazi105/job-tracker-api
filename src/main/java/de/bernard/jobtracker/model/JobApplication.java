package de.bernard.jobtracker.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "job_applications")
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String company;

    @Column(nullable = false)
    private String title;

    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status;

    private LocalDate appliedDate;
    private LocalDate deadline;

    @Column(length = 2000)
    private String notes;

    private String contact;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected JobApplication() {
    }

    public JobApplication(String company, String title, String location, ApplicationStatus status,
                          LocalDate appliedDate, LocalDate deadline, String notes, String contact) {
        this.company = company;
        this.title = title;
        this.location = location;
        this.status = status;
        this.appliedDate = appliedDate;
        this.deadline = deadline;
        this.notes = notes;
        this.contact = contact;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public void update(String company, String title, String location, ApplicationStatus status,
                       LocalDate appliedDate, LocalDate deadline, String notes, String contact) {
        this.company = company;
        this.title = title;
        this.location = location;
        this.status = status;
        this.appliedDate = appliedDate;
        this.deadline = deadline;
        this.notes = notes;
        this.contact = contact;
    }

    public void changeStatus(ApplicationStatus status) {
        this.status = status;
    }

    public Long getId() { return id; }
    public String getCompany() { return company; }
    public String getTitle() { return title; }
    public String getLocation() { return location; }
    public ApplicationStatus getStatus() { return status; }
    public LocalDate getAppliedDate() { return appliedDate; }
    public LocalDate getDeadline() { return deadline; }
    public String getNotes() { return notes; }
    public String getContact() { return contact; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
