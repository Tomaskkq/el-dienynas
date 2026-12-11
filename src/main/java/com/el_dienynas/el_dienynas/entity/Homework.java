package com.el_dienynas.el_dienynas.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "homework")
public class Homework {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private LocalDate dueDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    protected Homework() {
    }

    public Homework(
            User student,
            Subject subject,
            String description,
            LocalDate dueDate,
            Organization organization
    ) {
        this.student = student;
        this.subject = subject;
        this.description = description;
        this.dueDate = dueDate;
        this.organization = organization;
    }

    public Long getId() {
        return id;
    }

    public User getStudent() {
        return student;
    }

    public Subject getSubject() {
        return subject;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public Organization getOrganization() {
        return organization;
    }
}