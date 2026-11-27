package com.example.dymcyber.controller;

import com.example.dymcyber.model.CandidataEntity;
import com.example.dymcyber.model.EvaluacionEntity;
import com.example.dymcyber.repository.CandidataRepository;
import com.example.dymcyber.repository.EvaluacionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EvaluacionControllerTest {

	@Mock
	private EvaluacionRepository evaluacionRepository;

	@Mock
	private CandidataRepository candidataRepository;

	@InjectMocks
	private EvaluacionController controller;

	private CandidataEntity candidata;
	private EvaluacionEntity evaluacion;

	@BeforeEach
	void configurar() {
		candidata = new CandidataEntity();
		candidata.setId(1L);
		candidata.setNombre("Elena Torres");
		candidata.setEstado("Pendiente");

		evaluacion = new EvaluacionEntity();
		evaluacion.setCandidataId(1L);
		evaluacion.setEvaluadoraId("EVA-01");
		evaluacion.setNotaLiderazgo(5);
		evaluacion.setNotaTrayectoria(4);
		evaluacion.setNotaImpacto(4);
		evaluacion.setNotaInnovacion(5);
		evaluacion.setObservaciones("Excelente liderazgo en operaciones mineras");
	}

	@Test
	void listarTodasRetornaEvaluaciones() {
		when(evaluacionRepository.findAllByOrderByPuntajePromedioDesc()).thenReturn(List.of(evaluacion));

		List<EvaluacionEntity> resultado = controller.listarTodas();

		assertEquals(1, resultado.size());
	}

	@Test
	void obtenerPorCandidataRetornaNotFoundSiNoExiste() {
		when(evaluacionRepository.findByCandidataId(1L)).thenReturn(Optional.empty());

		ResponseEntity<EvaluacionEntity> respuesta = controller.obtenerPorCandidataId(1L);

		assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
	}

	@Test
	void guardarEvaluacionCalculaPromedioYMarcaCandidataEvaluada() {
		when(candidataRepository.findById(1L)).thenReturn(Optional.of(candidata));
		when(evaluacionRepository.existsByCandidataId(1L)).thenReturn(false);
		when(evaluacionRepository.save(any(EvaluacionEntity.class))).thenAnswer(inv -> {
			EvaluacionEntity e = inv.getArgument(0);
			e.setId(10L);
			return e;
		});

		ResponseEntity<?> respuesta = controller.guardarEvaluacion(evaluacion);

		assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
		EvaluacionEntity guardada = assertInstanceOf(EvaluacionEntity.class, respuesta.getBody());
		assertEquals(4.5, guardada.getPuntajePromedio());
		assertEquals("Evaluada", candidata.getEstado());
		verify(candidataRepository).save(candidata);
	}

	@Test
	void guardarEvaluacionRetornaConflictSiYaFueEvaluada() {
		when(candidataRepository.findById(1L)).thenReturn(Optional.of(candidata));
		when(evaluacionRepository.existsByCandidataId(1L)).thenReturn(true);

		ResponseEntity<?> respuesta = controller.guardarEvaluacion(evaluacion);

		assertEquals(HttpStatus.CONFLICT, respuesta.getStatusCode());
		verify(evaluacionRepository, never()).save(any());
	}

	@Test
	void guardarEvaluacionConCandidataInexistenteRetornaBadRequest() {
		when(candidataRepository.findById(1L)).thenReturn(Optional.empty());

		ResponseEntity<?> respuesta = controller.guardarEvaluacion(evaluacion);

		assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
	}

	@Test
	void guardarEvaluacionConNotaNulaOFueraDeRangoRetornaBadRequest() {
		when(candidataRepository.findById(1L)).thenReturn(Optional.of(candidata));
		when(evaluacionRepository.existsByCandidataId(1L)).thenReturn(false);
		evaluacion.setNotaImpacto(6);

		ResponseEntity<?> respuesta = controller.guardarEvaluacion(evaluacion);

		assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
		verify(evaluacionRepository, never()).save(any());
	}

	@Test
	void guardarEvaluacionConNotaNullRetornaBadRequest() {
		when(candidataRepository.findById(1L)).thenReturn(Optional.of(candidata));
		when(evaluacionRepository.existsByCandidataId(1L)).thenReturn(false);
		evaluacion.setNotaLiderazgo(null);

		ResponseEntity<?> respuesta = controller.guardarEvaluacion(evaluacion);

		assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
		verify(evaluacionRepository, never()).save(any());
	}
}
