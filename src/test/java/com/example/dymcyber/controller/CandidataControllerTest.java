package com.example.dymcyber.controller;

import com.example.dymcyber.model.CandidataEntity;
import com.example.dymcyber.model.EvaluacionEntity;
import com.example.dymcyber.model.UsuarioEntity;
import com.example.dymcyber.repository.CandidataRepository;
import com.example.dymcyber.repository.EvaluacionRepository;
import com.example.dymcyber.util.SesionService;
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
class CandidataControllerTest {

	@Mock
	private CandidataRepository candidataRepository;

	@Mock
	private EvaluacionRepository evaluacionRepository;

	@Mock
	private SesionService sesionService;

	@InjectMocks
	private CandidataController controller;

	private CandidataEntity candidata;
	private UsuarioEntity admin;
	private UsuarioEntity evaluadora;

	@BeforeEach
	void configurar() {
		candidata = new CandidataEntity();
		candidata.setId(1L);
		candidata.setNombre("Elena Torres");
		candidata.setAniosExperiencia(8);
		candidata.setPerfilUrl("https://linkedin.com/in/elena-torres");
		candidata.setEstado("Pendiente");

		admin = new UsuarioEntity();
		admin.setId(1L);
		admin.setNombre("Administrador WIM");
		admin.setCodigoEvaluadora("ADMIN");
		admin.setRol("ADMIN");

		evaluadora = new UsuarioEntity();
		evaluadora.setId(2L);
		evaluadora.setNombre("Daniela Soto");
		evaluadora.setCodigoEvaluadora("EVA-02");
		evaluadora.setRol("EVALUADORA");
	}

	@Test
	void listarTodasSinSesionRetornaUnauthorized() {
		when(sesionService.obtenerUsuarioPorHeader(null)).thenReturn(Optional.empty());

		ResponseEntity<?> respuesta = controller.listarTodas(null);

		assertEquals(HttpStatus.UNAUTHORIZED, respuesta.getStatusCode());
	}

	@Test
	void listarTodasParaEvaluadoraMuestraSuPropioEstado() {
		when(sesionService.obtenerUsuarioPorHeader("Bearer eva2")).thenReturn(Optional.of(evaluadora));
		when(candidataRepository.findAllByOrderByIdDesc()).thenReturn(List.of(candidata));
		when(evaluacionRepository.existsByCandidataIdAndEvaluadoraId(1L, "EVA-02")).thenReturn(false);

		ResponseEntity<?> respuesta = controller.listarTodas("Bearer eva2");

		assertEquals(HttpStatus.OK, respuesta.getStatusCode());
		List<?> lista = assertInstanceOf(List.class, respuesta.getBody());
		CandidataEntity item = assertInstanceOf(CandidataEntity.class, lista.get(0));
		assertEquals("Pendiente", item.getEstado());
	}

	@Test
	void crearPorEvaluadoraRetornaForbidden() {
		when(sesionService.obtenerUsuarioPorHeader("Bearer eva2")).thenReturn(Optional.of(evaluadora));

		ResponseEntity<?> respuesta = controller.crear(candidata, "Bearer eva2");

		assertEquals(HttpStatus.FORBIDDEN, respuesta.getStatusCode());
		verify(candidataRepository, never()).save(any());
	}

	@Test
	void crearPorAdminGuardaYRetornaCreated() {
		when(sesionService.obtenerUsuarioPorHeader("Bearer admin")).thenReturn(Optional.of(admin));
		when(candidataRepository.save(any(CandidataEntity.class))).thenAnswer(inv -> {
			CandidataEntity c = inv.getArgument(0);
			c.setId(4L);
			return c;
		});

		ResponseEntity<?> respuesta = controller.crear(candidata, "Bearer admin");

		assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
		CandidataEntity guardada = assertInstanceOf(CandidataEntity.class, respuesta.getBody());
		assertEquals(4L, guardada.getId());
	}

	@Test
	void crearPorAdminConUrlSinProtocoloRetornaBadRequest() {
		candidata.setPerfilUrl("linkedin.com/in/elena");
		when(sesionService.obtenerUsuarioPorHeader("Bearer admin")).thenReturn(Optional.of(admin));

		ResponseEntity<?> respuesta = controller.crear(candidata, "Bearer admin");

		assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
		verify(candidataRepository, never()).save(any());
	}

	@Test
	void actualizarPorEvaluadoraRetornaForbidden() {
		CandidataEntity cambios = new CandidataEntity();
		cambios.setCvNombre("cv.pdf");
		when(sesionService.obtenerUsuarioPorHeader("Bearer eva2")).thenReturn(Optional.of(evaluadora));

		ResponseEntity<?> respuesta = controller.actualizar(1L, cambios, "Bearer eva2");

		assertEquals(HttpStatus.FORBIDDEN, respuesta.getStatusCode());
		verify(candidataRepository, never()).save(any());
	}

	@Test
	void actualizarPorAdminConCvValidoRetornaOk() {
		CandidataEntity cambios = new CandidataEntity();
		cambios.setCvNombre("cv_elena.pdf");
		cambios.setCvUri("content://cv/1");
		when(sesionService.obtenerUsuarioPorHeader("Bearer admin")).thenReturn(Optional.of(admin));
		when(candidataRepository.findById(1L)).thenReturn(Optional.of(candidata));
		when(candidataRepository.save(any(CandidataEntity.class))).thenAnswer(inv -> inv.getArgument(0));
		when(evaluacionRepository.existsByCandidataId(1L)).thenReturn(false);

		ResponseEntity<?> respuesta = controller.actualizar(1L, cambios, "Bearer admin");

		assertEquals(HttpStatus.OK, respuesta.getStatusCode());
		CandidataEntity actualizada = assertInstanceOf(CandidataEntity.class, respuesta.getBody());
		assertEquals("cv_elena.pdf", actualizada.getCvNombre());
	}

	@Test
	void eliminarPorEvaluadoraRetornaForbidden() {
		when(sesionService.obtenerUsuarioPorHeader("Bearer eva2")).thenReturn(Optional.of(evaluadora));

		ResponseEntity<?> respuesta = controller.eliminar(1L, "Bearer eva2");

		assertEquals(HttpStatus.FORBIDDEN, respuesta.getStatusCode());
		verify(candidataRepository, never()).deleteById(any());
	}

	@Test
	void eliminarPorAdminBorraEvaluacionesYCandidata() {
		EvaluacionEntity eval = new EvaluacionEntity();
		when(sesionService.obtenerUsuarioPorHeader("Bearer admin")).thenReturn(Optional.of(admin));
		when(candidataRepository.existsById(1L)).thenReturn(true);
		when(evaluacionRepository.findByCandidataId(1L)).thenReturn(List.of(eval));

		ResponseEntity<?> respuesta = controller.eliminar(1L, "Bearer admin");

		assertEquals(HttpStatus.NO_CONTENT, respuesta.getStatusCode());
		verify(evaluacionRepository).deleteAll(List.of(eval));
		verify(candidataRepository).deleteById(1L);
	}
}
