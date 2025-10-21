package com.fitjourney.app.dto;

import jakarta.validation.Valid;
import java.util.List;

public class RoutineUpdateRequest {

    private String name;
    private String goal;
    private String level;
    private String description;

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

    public List<RoutineDayRequest> getDays() {
        return days;
    }

    public void setDays(List<RoutineDayRequest> days) {
        this.days = days;
    }
}
