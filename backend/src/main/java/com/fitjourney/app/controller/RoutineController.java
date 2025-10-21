package com.fitjourney.app.controller;

import com.fitjourney.app.dto.RoutineRequest;
import com.fitjourney.app.dto.RoutineUpdateRequest;
import com.fitjourney.app.entity.Routine;
import com.fitjourney.app.repository.RoutineRepository;
import com.fitjourney.app.service.RoutineService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/routines")
public class RoutineController {

    private final RoutineService routineService;
    private final RoutineRepository routineRepository;

    public RoutineController(RoutineService routineService, RoutineRepository routineRepository) {
        this.routineService = routineService;
        this.routineRepository = routineRepository;
    }

    @PostMapping
    public ResponseEntity<Routine> createRoutine(@Valid @RequestBody RoutineRequest request) {
        Routine saved = routineService.createRoutine(request);
        return ResponseEntity.ok(saved);
    }

    @GetMapping
    public List<Routine> getAllRoutines() {
        return routineRepository.findAll();
    }

    @GetMapping("/by-user/{userId}")
    public List<Routine> getRoutinesByUser(@PathVariable Long userId) {
        return routineRepository.findByUserId(userId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Routine> getRoutine(@PathVariable Long id) {
        return routineRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Routine> updateRoutine(@PathVariable Long id,
            @Valid @RequestBody RoutineUpdateRequest request) {
        Routine updated = routineService.updateRoutine(id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRoutine(@PathVariable Long id) {
        if (!routineRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        routineRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
