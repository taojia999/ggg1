package com.university.event.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "events")
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 50)
    private String type;

    @Column(length = 50)
    private String college;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String coverImage;

    @Column(nullable = false)
    private LocalDateTime registrationStartTime;

    @Column(nullable = false)
    private LocalDateTime registrationEndTime;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @Column(nullable = false, length = 200)
    private String location;

    @Column(length = 200)
    private String address;

    @Column(nullable = false)
    private Integer maxRegistrations = 100;

    private Integer currentRegistrations = 0;

    @Column(length = 20)
    private String registrationMethod = "online";

    private Boolean needAudit = false;

    private Boolean needCheckIn = false;

    private Boolean allowCancel = true;

    private Boolean sendNotification = true;

    private Integer credit = 0;

    @Column(length = 50)
    private String managerName;

    @Column(length = 20)
    private String managerPhone;

    @Column(length = 100)
    private String managerEmail;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private EventStatus status = EventStatus.PENDING;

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

    public enum EventStatus {
        PENDING, ACTIVE, COMPLETED, CANCELLED
    }
}
