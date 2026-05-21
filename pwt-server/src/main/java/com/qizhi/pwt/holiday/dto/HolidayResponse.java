package com.qizhi.pwt.holiday.dto;

import java.time.Instant;
import java.time.LocalDate;

public class HolidayResponse {

    private Long id;
    private LocalDate date;
    private String name;
    private String type;
    private Instant createdAt;
    private Instant updatedAt;

    public HolidayResponse() {}

    public HolidayResponse(Long id, LocalDate date, String name, String type,
                           Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.date = date;
        this.name = name;
        this.type = type;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
