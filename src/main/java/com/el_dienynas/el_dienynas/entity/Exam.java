package com.el_dienynas.el_dienynas.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "exams")
public class Exam {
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
    private String topic;

    @Column(nullable = false)
    private LocalDate date;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    protected Exam() {
    }

    public Exam(
            User student,
            Subject subject,
            String topic,
            LocalDate date,
            Organization organization
    ) {
        this.student = student;
        this.subject = subject;
        this.topic = topic;
        this.date = date;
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

    public String getTopic() {
        return topic;
    }

    public LocalDate getDate() {
        return date;
    }

    public Organization getOrganization() {
        return organization;
    }
}