package com.fitjourney.app.controller;

import com.fitjourney.app.dto.MeasurementRequest;
import com.fitjourney.app.entity.Measurement;
import com.fitjourney.app.entity.Routine;
import com.fitjourney.app.repository.MeasurementRepository;
import com.fitjourney.app.repository.RoutineRepository;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/measurements")
public class MeasurementController {

    private final MeasurementRepository measurementRepository;
    private final RoutineRepository routineRepository;

    public MeasurementController(MeasurementRepository measurementRepository, RoutineRepository routineRepository) {
        this.measurementRepository = measurementRepository;
        this.routineRepository = routineRepository;
    }

    @PostMapping
    public ResponseEntity<Measurement> createMeasurement(@Valid @RequestBody MeasurementRequest request) {
        Routine routine = routineRepository.findById(request.getRoutineId())
                .orElse(null);
        if (routine == null) {
            return ResponseEntity.notFound().build();
        }

        Measurement measurement = new Measurement();
        measurement.setRoutine(routine);
        measurement.setDate(request.getDate() != null ? request.getDate() : LocalDate.now());
        measurement.setWeightKg(request.getWeightKg());
        measurement.setBodyFat(request.getBodyFat());
        measurement.setNotes(request.getNotes());

        Measurement saved = measurementRepository.save(measurement);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/by-routine/{routineId}")
    public ResponseEntity<List<Measurement>> getMeasurementsByRoutine(@PathVariable Long routineId) {
        if (!routineRepository.existsById(routineId)) {
            return ResponseEntity.notFound().build();
        }
        List<Measurement> measurements = measurementRepository.findByRoutineIdOrderByDateDesc(routineId);
        return ResponseEntity.ok(measurements);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMeasurement(@PathVariable Long id) {
        if (!measurementRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        measurementRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/by-routine/{routineId}")
    public ResponseEntity<Void> deleteMeasurementsByRoutine(@PathVariable Long routineId) {
        if (!routineRepository.existsById(routineId)) {
            return ResponseEntity.notFound().build();
        }
        measurementRepository.deleteByRoutineId(routineId);
        return ResponseEntity.noContent().build();
    }
}
