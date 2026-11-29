package com.example.dymcyber.repository;

import com.example.dymcyber.model.EvaluacionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EvaluacionRepository extends JpaRepository<EvaluacionEntity, Long> {

	Optional<EvaluacionEntity> findByCandidataIdAndEvaluadoraId(Long candidataId, String evaluadoraId);

	boolean existsByCandidataIdAndEvaluadoraId(Long candidataId, String evaluadoraId);

	boolean existsByCandidataId(Long candidataId);

	List<EvaluacionEntity> findByCandidataIdOrderByFechaEvaluacionAsc(Long candidataId);

	List<EvaluacionEntity> findByCandidataId(Long candidataId);
}
