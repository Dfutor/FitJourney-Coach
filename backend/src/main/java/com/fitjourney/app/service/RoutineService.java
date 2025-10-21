package com.fitjourney.app.service;

import com.fitjourney.app.dto.RoutineDayRequest;
import com.fitjourney.app.dto.RoutineExerciseRequest;
import com.fitjourney.app.dto.RoutineRequest;
import com.fitjourney.app.dto.RoutineUpdateRequest;
import com.fitjourney.app.entity.AppUser;
import com.fitjourney.app.entity.Routine;
import com.fitjourney.app.entity.RoutineDay;
import com.fitjourney.app.entity.RoutineExercise;
import com.fitjourney.app.repository.AppUserRepository;
import com.fitjourney.app.repository.RoutineRepository;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RoutineService {

    private static final Map<String, DayOfWeek> DAY_ALIASES = createDayAliases();

    private final RoutineRepository routineRepository;
    private final AppUserRepository appUserRepository;

    public RoutineService(RoutineRepository routineRepository, AppUserRepository appUserRepository) {
        this.routineRepository = routineRepository;
        this.appUserRepository = appUserRepository;
    }

    @Transactional
    public Routine createRoutine(RoutineRequest request) {
        AppUser user = appUserRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        Routine routine = new Routine();
        routine.setName(request.getName());
        routine.setGoal(request.getGoal());
        routine.setLevel(request.getLevel() != null ? request.getLevel() : "Intermedio");
        routine.setDescription(request.getDescription());
        routine.setUser(user);

        routine.setRoutineDays(buildRoutineDays(routine, request.getDays()));

        return routineRepository.save(routine);
    }

    @Transactional
    public Routine updateRoutine(Long id, RoutineUpdateRequest request) {
        Routine routine = routineRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rutina no encontrada"));

        if (request.getName() != null) {
            routine.setName(request.getName());
        }
        if (request.getGoal() != null) {
            routine.setGoal(request.getGoal());
        }
        if (request.getLevel() != null) {
            routine.setLevel(request.getLevel());
        }
        if (request.getDescription() != null) {
            routine.setDescription(request.getDescription());
        }

        if (request.getDays() != null) {
            routine.getRoutineDays().clear();
            routine.getRoutineDays().addAll(buildRoutineDays(routine, request.getDays()));
        }

        return routineRepository.save(routine);
    }

    private List<RoutineDay> buildRoutineDays(Routine routine, List<RoutineDayRequest> dayRequests) {
        List<RoutineDay> days = new ArrayList<>();
        if (dayRequests == null || dayRequests.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La rutina debe incluir al menos un día de entrenamiento");
        }

        for (RoutineDayRequest dayRequest : dayRequests) {
            DayOfWeek dayOfWeek = resolveDay(dayRequest.getDayOfWeek());
            RoutineDay routineDay = new RoutineDay(dayOfWeek, routine);
            routineDay.getExercises().addAll(buildExercises(routineDay, dayRequest.getExercises()));
            days.add(routineDay);
        }
        return days;
    }

    private List<RoutineExercise> buildExercises(RoutineDay routineDay, List<RoutineExerciseRequest> exerciseRequests) {
        List<RoutineExercise> exercises = new ArrayList<>();
        if (exerciseRequests == null || exerciseRequests.isEmpty()) {
            return exercises;
        }

        for (RoutineExerciseRequest exerciseRequest : exerciseRequests) {
            RoutineExercise exercise = new RoutineExercise(routineDay, exerciseRequest.getName());
            exercise.setSetsCount(exerciseRequest.getSetsCount());
            exercise.setRepsCount(exerciseRequest.getRepsCount());
            exercise.setRestSeconds(exerciseRequest.getRestSeconds());
            exercise.setNotes(exerciseRequest.getNotes());
            exercises.add(exercise);
        }
        return exercises;
    }

    private DayOfWeek resolveDay(String input) {
        if (input == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El día de la semana es obligatorio");
        }
        DayOfWeek day = DAY_ALIASES.get(input.trim().toUpperCase(Locale.ROOT));
        if (day == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Día de la semana inválido: " + input);
        }
        return day;
    }

    private static Map<String, DayOfWeek> createDayAliases() {
        Map<String, DayOfWeek> aliases = new HashMap<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            aliases.put(day.name(), day);
        }
        aliases.put("LUNES", DayOfWeek.MONDAY);
        aliases.put("MARTES", DayOfWeek.TUESDAY);
        aliases.put("MIERCOLES", DayOfWeek.WEDNESDAY);
        aliases.put("MIÉRCOLES", DayOfWeek.WEDNESDAY);
        aliases.put("JUEVES", DayOfWeek.THURSDAY);
        aliases.put("VIERNES", DayOfWeek.FRIDAY);
        aliases.put("SABADO", DayOfWeek.SATURDAY);
        aliases.put("SÁBADO", DayOfWeek.SATURDAY);
        aliases.put("DOMINGO", DayOfWeek.SUNDAY);
        return aliases;
    }
}
