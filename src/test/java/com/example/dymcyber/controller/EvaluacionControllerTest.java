package com.example.dymcyber.controller;

import com.example.dymcyber.model.CandidataEntity;
import com.example.dymcyber.model.EvaluacionEntity;
import com.example.dymcyber.model.ResultadoConsolidadoDto;
import com.example.dymcyber.model.UsuarioEntity;
import com.example.dymcyber.repository.CandidataRepository;
import com.example.dymcyber.repository.EvaluacionRepository;
import com.example.dymcyber.repository.UsuarioRepository;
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
class EvaluacionControllerTest {

	@Mock
	private EvaluacionRepository evaluacionRepository;

	@Mock
	private CandidataRepository candidataRepository;

	@Mock
	private UsuarioRepository usuarioRepository;

	@Mock
	private SesionService sesionService;

	@InjectMocks
	private EvaluacionController controller;

	private CandidataEntity candidata;
	private EvaluacionEntity evaluacion;
	private UsuarioEntity evaluadora;
	private UsuarioEntity admin;

	@BeforeEach
	void configurar() {
		candidata = new CandidataEntity();
		candidata.setId(1L);
		candidata.setNombre("Elena Torres");
		candidata.setEstado("Pendiente");

		evaluacion = new EvaluacionEntity();
		evaluacion.setCandidataId(1L);
		evaluacion.setEvaluadoraId("OTRA-EVA");
		evaluacion.setNotaLiderazgo(5);
		evaluacion.setNotaTrayectoria(4);
		evaluacion.setNotaImpacto(4);
		evaluacion.setNotaInnovacion(5);
		evaluacion.setObservaciones("Excelente liderazgo en operaciones mineras");

		evaluadora = new UsuarioEntity();
		evaluadora.setId(2L);
		evaluadora.setNombre("Camila Rojas");
		evaluadora.setCodigoEvaluadora("EVA-01");
		evaluadora.setRol("EVALUADORA");

		admin = new UsuarioEntity();
		admin.setId(3L);
		admin.setNombre("Administrador WIM");
		admin.setCodigoEvaluadora("ADMIN");
		admin.setRol("ADMIN");
	}

	@Test
	void listarConsolidadasPorEvaluadoraRetornaForbidden() {
		when(sesionService.obtenerUsuarioPorHeader("Bearer eva1")).thenReturn(Optional.of(evaluadora));

		ResponseEntity<?> respuesta = controller.listarConsolidadas("Bearer eva1");

		assertEquals(HttpStatus.FORBIDDEN, respuesta.getStatusCode());
	}

	@Test
	void listarConsolidadasCalculaPromedioDePromediosIndividualesYFaltantes() {
		EvaluacionEntity eval1 = new EvaluacionEntity();
		eval1.setId(1L);
		eval1.setCandidataId(1L);
		eval1.setEvaluadoraId("EVA-01");
		eval1.setNombreEvaluadora("Camila Rojas");
		eval1.setNotaLiderazgo(2);
		eval1.setNotaTrayectoria(2);
		eval1.setNotaImpacto(2);
		eval1.setNotaInnovacion(3);
		eval1.setPuntajePromedio(2.3);
		eval1.setObservaciones("Observacion uno");
		eval1.setFechaEvaluacion(1000L);

		EvaluacionEntity eval2 = new EvaluacionEntity();
		eval2.setId(2L);
		eval2.setCandidataId(1L);
		eval2.setEvaluadoraId("EVA-02");
		eval2.setNombreEvaluadora("Daniela Soto");
		eval2.setNotaLiderazgo(4);
		eval2.setNotaTrayectoria(4);
		eval2.setNotaImpacto(4);
		eval2.setNotaInnovacion(5);
		eval2.setPuntajePromedio(4.3);
		eval2.setObservaciones("Observacion dos");
		eval2.setFechaEvaluacion(2000L);

		CandidataEntity sinEval = new CandidataEntity();
		sinEval.setId(2L);
		sinEval.setNombre("Valentina Vega");

		when(sesionService.obtenerUsuarioPorHeader("Bearer admin")).thenReturn(Optional.of(admin));
		when(usuarioRepository.countByRol("EVALUADORA")).thenReturn(3L);
		when(candidataRepository.findAllByOrderByIdDesc()).thenReturn(List.of(candidata, sinEval));
		when(evaluacionRepository.findByCandidataIdOrderByFechaEvaluacionAsc(1L)).thenReturn(List.of(eval1, eval2));
		when(evaluacionRepository.findByCandidataIdOrderByFechaEvaluacionAsc(2L)).thenReturn(List.of());

		ResponseEntity<?> respuesta = controller.listarConsolidadas("Bearer admin");

		assertEquals(HttpStatus.OK, respuesta.getStatusCode());
		List<?> lista = assertInstanceOf(List.class, respuesta.getBody());
		assertEquals(2, lista.size());

		ResultadoConsolidadoDto primero = assertInstanceOf(ResultadoConsolidadoDto.class, lista.get(0));
		assertEquals(3.3, primero.getPromedioFinal());
		assertEquals(2L, primero.getEvaluacionesRealizadas());
		assertEquals(3L, primero.getTotalEvaluadoras());
		assertEquals(1L, primero.getFaltanEvaluadoras());
		assertEquals(2, primero.getEvaluaciones().size());

		ResultadoConsolidadoDto segundo = assertInstanceOf(ResultadoConsolidadoDto.class, lista.get(1));
		assertEquals(0.0, segundo.getPromedioFinal());
		assertEquals(3L, segundo.getFaltanEvaluadoras());
	}

	@Test
	void listarConsolidadasEvitaFaltantesNegativos() {
		EvaluacionEntity eval1 = new EvaluacionEntity();
		eval1.setEvaluadoraId("EVA-01");
		eval1.setNotaLiderazgo(4);
		eval1.setNotaTrayectoria(4);
		eval1.setNotaImpacto(4);
		eval1.setNotaInnovacion(4);
		eval1.setPuntajePromedio(4.0);
		eval1.setObservaciones("Obs");
		eval1.setFechaEvaluacion(1000L);

		when(sesionService.obtenerUsuarioPorHeader("Bearer admin")).thenReturn(Optional.of(admin));
		when(usuarioRepository.countByRol("EVALUADORA")).thenReturn(0L);
		when(candidataRepository.findAllByOrderByIdDesc()).thenReturn(List.of(candidata));
		when(evaluacionRepository.findByCandidataIdOrderByFechaEvaluacionAsc(1L)).thenReturn(List.of(eval1));

		ResponseEntity<?> respuesta = controller.listarConsolidadas("Bearer admin");

		List<?> lista = assertInstanceOf(List.class, respuesta.getBody());
		ResultadoConsolidadoDto dto = assertInstanceOf(ResultadoConsolidadoDto.class, lista.get(0));
		assertEquals(0L, dto.getFaltanEvaluadoras());
	}

	@Test
	void obtenerPorCandidataSoloConsultaEvaluacionDeEvaluadoraEnSesion() {
		when(sesionService.obtenerUsuarioPorHeader("Bearer eva1")).thenReturn(Optional.of(evaluadora));
		when(evaluacionRepository.findByCandidataIdAndEvaluadoraId(1L, "EVA-01")).thenReturn(Optional.empty());

		ResponseEntity<?> respuesta = controller.obtenerPorCandidataId(1L, "Bearer eva1");

		assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
		verify(evaluacionRepository).findByCandidataIdAndEvaluadoraId(1L, "EVA-01");
	}

	@Test
	void guardarEvaluacionPorAdminRetornaForbidden() {
		when(sesionService.obtenerUsuarioPorHeader("Bearer admin")).thenReturn(Optional.of(admin));

		ResponseEntity<?> respuesta = controller.guardarEvaluacion(evaluacion, "Bearer admin");

		assertEquals(HttpStatus.FORBIDDEN, respuesta.getStatusCode());
		verify(evaluacionRepository, never()).save(any());
	}

	@Test
	void guardarEvaluacionTomaIdentidadDesdeLaSesionYCalculaPromedio() {
		when(sesionService.obtenerUsuarioPorHeader("Bearer eva1")).thenReturn(Optional.of(evaluadora));
		when(candidataRepository.findById(1L)).thenReturn(Optional.of(candidata));
		when(evaluacionRepository.existsByCandidataIdAndEvaluadoraId(1L, "EVA-01")).thenReturn(false);
		when(evaluacionRepository.save(any(EvaluacionEntity.class))).thenAnswer(inv -> {
			EvaluacionEntity e = inv.getArgument(0);
			e.setId(10L);
			return e;
		});

		ResponseEntity<?> respuesta = controller.guardarEvaluacion(evaluacion, "Bearer eva1");

		assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
		EvaluacionEntity guardada = assertInstanceOf(EvaluacionEntity.class, respuesta.getBody());
		assertEquals("EVA-01", guardada.getEvaluadoraId());
		assertEquals("Camila Rojas", guardada.getNombreEvaluadora());
		assertEquals(4.5, guardada.getPuntajePromedio());
	}

	@Test
	void guardarEvaluacionConNotaFueraDeRangoRetornaBadRequest() {
		evaluacion.setNotaImpacto(6);
		when(sesionService.obtenerUsuarioPorHeader("Bearer eva1")).thenReturn(Optional.of(evaluadora));
		when(candidataRepository.findById(1L)).thenReturn(Optional.of(candidata));
		when(evaluacionRepository.existsByCandidataIdAndEvaluadoraId(1L, "EVA-01")).thenReturn(false);

		ResponseEntity<?> respuesta = controller.guardarEvaluacion(evaluacion, "Bearer eva1");

		assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
		verify(evaluacionRepository, never()).save(any());
	}
}
