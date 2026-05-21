package com.qizhi.pwt.approval.model;

import com.qizhi.pwt.timeentry.model.TimeEntry;
import com.qizhi.pwt.user.model.User;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "approvals")
public class Approval {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "time_entry_id", nullable = false)
    private TimeEntry timeEntry;

    @Column(nullable = false, length = 20)
    private String action;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id", nullable = false)
    private User actor;

    @Column(columnDefinition = "TEXT")
    private String comment;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    public Approval() {}

    public Approval(TimeEntry timeEntry, String action, User actor, String comment) {
        this.timeEntry = timeEntry;
        this.action = action;
        this.actor = actor;
        this.comment = comment;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public TimeEntry getTimeEntry() { return timeEntry; }
    public void setTimeEntry(TimeEntry timeEntry) { this.timeEntry = timeEntry; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public User getActor() { return actor; }
    public void setActor(User actor) { this.actor = actor; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public Instant getCreatedAt() { return createdAt; }
}
