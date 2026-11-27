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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CandidataControllerTest {

	@Mock
	private CandidataRepository candidataRepository;

	@Mock
	private EvaluacionRepository evaluacionRepository;

	@InjectMocks
	private CandidataController controller;

	private CandidataEntity candidata;

	@BeforeEach
	void configurar() {
		candidata = new CandidataEntity();
		candidata.setId(1L);
		candidata.setNombre("Elena Torres");
		candidata.setAniosExperiencia(8);
		candidata.setPerfilUrl("https://linkedin.com/in/elena-torres");
		candidata.setEstado("Pendiente");
	}

	@Test
	void listarTodasRetornaListaOrdenada() {
		when(candidataRepository.findAllByOrderByIdDesc()).thenReturn(List.of(candidata));

		List<CandidataEntity> resultado = controller.listarTodas();

		assertEquals(1, resultado.size());
		assertEquals("Elena Torres", resultado.get(0).getNombre());
	}

	@Test
	void obtenerPorIdRetornaOkCuandoExiste() {
		when(candidataRepository.findById(1L)).thenReturn(Optional.of(candidata));

		ResponseEntity<CandidataEntity> respuesta = controller.obtenerPorId(1L);

		assertEquals(HttpStatus.OK, respuesta.getStatusCode());
		assertEquals("Elena Torres", respuesta.getBody().getNombre());
	}

	@Test
	void obtenerPorIdRetornaNotFoundCuandoNoExiste() {
		when(candidataRepository.findById(99L)).thenReturn(Optional.empty());

		ResponseEntity<CandidataEntity> respuesta = controller.obtenerPorId(99L);

		assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
	}

	@Test
	void crearGuardaCandidataValidaYRetornaCreated() {
		when(candidataRepository.save(any(CandidataEntity.class))).thenAnswer(inv -> {
			CandidataEntity c = inv.getArgument(0);
			c.setId(4L);
			return c;
		});

		ResponseEntity<CandidataEntity> respuesta = controller.crear(candidata);

		assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
		assertNotNull(respuesta.getBody());
		assertEquals(4L, respuesta.getBody().getId());
	}

	@Test
	void crearConNombreCortoRetornaBadRequest() {
		candidata.setNombre("Ab");

		ResponseEntity<CandidataEntity> respuesta = controller.crear(candidata);

		assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
		verify(candidataRepository, never()).save(any());
	}

	@Test
	void crearConUrlSinProtocoloRetornaBadRequest() {
		candidata.setPerfilUrl("linkedin.com/in/elena");

		ResponseEntity<CandidataEntity> respuesta = controller.crear(candidata);

		assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
		verify(candidataRepository, never()).save(any());
	}

	@Test
	void actualizarConCvValidoRetornaOk() {
		CandidataEntity cambios = new CandidataEntity();
		cambios.setCvNombre("cv_elena.pdf");
		cambios.setCvUri("content://cv/1");
		when(candidataRepository.findById(1L)).thenReturn(Optional.of(candidata));
		when(candidataRepository.save(any(CandidataEntity.class))).thenAnswer(inv -> inv.getArgument(0));

		ResponseEntity<CandidataEntity> respuesta = controller.actualizar(1L, cambios);

		assertEquals(HttpStatus.OK, respuesta.getStatusCode());
		assertEquals("cv_elena.pdf", respuesta.getBody().getCvNombre());
	}

	@Test
	void actualizarConUrlInvalidaRetornaBadRequest() {
		CandidataEntity cambios = new CandidataEntity();
		cambios.setPerfilUrl("perfil-invalido");
		when(candidataRepository.findById(1L)).thenReturn(Optional.of(candidata));

		ResponseEntity<CandidataEntity> respuesta = controller.actualizar(1L, cambios);

		assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
		verify(candidataRepository, never()).save(any());
	}

	@Test
	void eliminarExistenteBorraEvaluacionYCandidata() {
		EvaluacionEntity eval = new EvaluacionEntity();
		when(candidataRepository.existsById(1L)).thenReturn(true);
		when(evaluacionRepository.findByCandidataId(1L)).thenReturn(Optional.of(eval));

		ResponseEntity<Void> respuesta = controller.eliminar(1L);

		assertEquals(HttpStatus.NO_CONTENT, respuesta.getStatusCode());
		verify(evaluacionRepository).delete(eval);
		verify(candidataRepository).deleteById(1L);
	}

	@Test
	void eliminarNoExistenteRetornaNotFound() {
		when(candidataRepository.existsById(50L)).thenReturn(false);

		ResponseEntity<Void> respuesta = controller.eliminar(50L);

		assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
		verify(candidataRepository, never()).deleteById(any());
	}
}
