package com.fitjourney.app.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class MeasurementRequest {
    @NotNull
    private Long routineId;

    @NotNull
    private LocalDate date;
    private Double weightKg;
    private Double bodyFat;
    private String notes;

    public Long getRoutineId() {
        return routineId;
    }

    public void setRoutineId(Long routineId) {
        this.routineId = routineId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(Double weightKg) {
        this.weightKg = weightKg;
    }

    public Double getBodyFat() {
        return bodyFat;
    }

    public void setBodyFat(Double bodyFat) {
        this.bodyFat = bodyFat;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
