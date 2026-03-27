package com.university.event.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "registrations")
public class Registration {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @Column(length = 50)
    private String name;

    @Column(length = 50)
    private String studentId;

    @Column(length = 50)
    private String college;

    @Column(length = 20)
    private String phone;

    @Column(length = 50)
    private String className;

    @Column(length = 20)
    private String grade;

    @Column(length = 20)
    private String qq;

    @Column(columnDefinition = "TEXT")
    private String remark;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private RegistrationStatus status = RegistrationStatus.PENDING;

    private String rejectReason;

    private LocalDateTime checkInTime;

    private String checkInCode;

    @Column(updatable = false)
    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }

    public enum RegistrationStatus {
        PENDING, APPROVED, REJECTED, CHECKED_IN
    }
}
