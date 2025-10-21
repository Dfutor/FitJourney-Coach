package com.fitjourney.app.repository;

import com.fitjourney.app.entity.Measurement;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MeasurementRepository extends JpaRepository<Measurement, Long> {
    List<Measurement> findByRoutineIdOrderByDateDesc(Long routineId);

    void deleteByRoutineId(Long routineId);
}
