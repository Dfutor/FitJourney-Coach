package com.fitjourney.app.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public class RoutineDayRequest {

    @NotBlank
    private String dayOfWeek;

    @NotNull
    @Valid
    private List<RoutineExerciseRequest> exercises;

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public List<RoutineExerciseRequest> getExercises() {
        return exercises;
    }

    public void setExercises(List<RoutineExerciseRequest> exercises) {
        this.exercises = exercises;
    }
}
