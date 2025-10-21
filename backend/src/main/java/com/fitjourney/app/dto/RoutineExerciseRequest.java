package com.fitjourney.app.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public class RoutineExerciseRequest {

    @NotBlank
    private String name;

    @Min(1)
    private Integer setsCount;

    @Min(1)
    private Integer repsCount;

    @PositiveOrZero
    private Integer restSeconds;

    private String notes;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getSetsCount() {
        return setsCount;
    }

    public void setSetsCount(Integer setsCount) {
        this.setsCount = setsCount;
    }

    public Integer getRepsCount() {
        return repsCount;
    }

    public void setRepsCount(Integer repsCount) {
        this.repsCount = repsCount;
    }

    public Integer getRestSeconds() {
        return restSeconds;
    }

    public void setRestSeconds(Integer restSeconds) {
        this.restSeconds = restSeconds;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
