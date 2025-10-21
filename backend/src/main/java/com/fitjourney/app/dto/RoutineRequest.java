package com.fitjourney.app.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public class RoutineRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String goal;

    private String level = "Intermedio";

    private String description;

    @NotNull
    private Long userId;

    @NotNull
    @Valid
    private List<RoutineDayRequest> days;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGoal() {
        return goal;
    }

    public void setGoal(String goal) {
        this.goal = goal;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public List<RoutineDayRequest> getDays() {
        return days;
    }

    public void setDays(List<RoutineDayRequest> days) {
        this.days = days;
    }
}
