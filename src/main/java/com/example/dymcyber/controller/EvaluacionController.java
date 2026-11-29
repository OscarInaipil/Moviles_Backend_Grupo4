package com.example.dymcyber.controller;

import com.example.dymcyber.model.CandidataEntity;
import com.example.dymcyber.model.EvaluacionDetalleDto;
import com.example.dymcyber.model.EvaluacionEntity;
import com.example.dymcyber.model.ResultadoConsolidadoDto;
import com.example.dymcyber.model.UsuarioEntity;
import com.example.dymcyber.repository.CandidataRepository;
import com.example.dymcyber.repository.EvaluacionRepository;
import com.example.dymcyber.repository.UsuarioRepository;
import com.example.dymcyber.util.SesionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/evaluaciones")
@CrossOrigin(origins = "*")
public class EvaluacionController {

	private final EvaluacionRepository evaluacionRepository;
	private final CandidataRepository candidataRepository;
	private final UsuarioRepository usuarioRepository;
	private final SesionService sesionService;

	public EvaluacionController(
			EvaluacionRepository evaluacionRepository,
			CandidataRepository candidataRepository,
			UsuarioRepository usuarioRepository,
			SesionService sesionService
	) {
		this.evaluacionRepository = evaluacionRepository;
		this.candidataRepository = candidataRepository;
		this.usuarioRepository = usuarioRepository;
		this.sesionService = sesionService;
	}

	@GetMapping("/consolidadas")
	public ResponseEntity<?> listarConsolidadas(
			@RequestHeader(value = "Authorization", required = false) String authHeader
	) {
		Optional<UsuarioEntity> usuarioOpt = sesionService.obtenerUsuarioPorHeader(authHeader);
		if (usuarioOpt.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		if (!esAdmin(usuarioOpt.get())) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Solo el administrador puede ver los resultados consolidados");
		}

		long totalEvaluadoras = usuarioRepository.countByRol("EVALUADORA");
		List<CandidataEntity> candidatas = candidataRepository.findAllByOrderByIdDesc();
		List<ResultadoConsolidadoDto> resultados = new ArrayList<>();

		for (CandidataEntity candidata : candidatas) {
			List<EvaluacionEntity> evaluaciones = evaluacionRepository.findByCandidataIdOrderByFechaEvaluacionAsc(candidata.getId());
			List<EvaluacionDetalleDto> detalles = new ArrayList<>();
			double sumaPromedios = 0.0;

			for (EvaluacionEntity eval : evaluaciones) {
				sumaPromedios += eval.getPuntajePromedio();
				detalles.add(mapearDetalle(eval));
			}

			long realizadas = evaluaciones.size();
			double promedioFinal = realizadas == 0
					? 0.0
					: Math.round((sumaPromedios / realizadas) * 10.0) / 10.0;
			long faltantes = Math.max(0L, totalEvaluadoras - realizadas);

			ResultadoConsolidadoDto dto = new ResultadoConsolidadoDto();
			dto.setCandidataId(candidata.getId());
			dto.setNombre(candidata.getNombre());
			dto.setPromedioFinal(promedioFinal);
			dto.setEvaluacionesRealizadas(realizadas);
			dto.setTotalEvaluadoras(totalEvaluadoras);
			dto.setFaltanEvaluadoras(faltantes);
			dto.setEvaluaciones(detalles);
			resultados.add(dto);
		}

		resultados.sort((a, b) -> Double.compare(b.getPromedioFinal(), a.getPromedioFinal()));
		return ResponseEntity.ok(resultados);
	}

	@GetMapping("/candidata/{candidataId}")
	public ResponseEntity<?> obtenerPorCandidataId(
			@PathVariable Long candidataId,
			@RequestHeader(value = "Authorization", required = false) String authHeader
	) {
		Optional<UsuarioEntity> usuarioOpt = sesionService.obtenerUsuarioPorHeader(authHeader);
		if (usuarioOpt.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		UsuarioEntity usuario = usuarioOpt.get();
		if (esAdmin(usuario)) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("El administrador consulta las evaluaciones desde la vista consolidada");
		}
		Optional<EvaluacionEntity> evaluacion = evaluacionRepository.findByCandidataIdAndEvaluadoraId(
				candidataId,
				usuario.getCodigoEvaluadora()
		);
		return evaluacion.map(ResponseEntity::ok)
				.orElseGet(() -> ResponseEntity.notFound().build());
	}

	@PostMapping
	public ResponseEntity<?> guardarEvaluacion(
			@RequestBody EvaluacionEntity evaluacion,
			@RequestHeader(value = "Authorization", required = false) String authHeader
	) {
		Optional<UsuarioEntity> usuarioOpt = sesionService.obtenerUsuarioPorHeader(authHeader);
		if (usuarioOpt.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		UsuarioEntity usuario = usuarioOpt.get();
		if (esAdmin(usuario)) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("El administrador no puede calificar candidatas");
		}
		if (evaluacion.getCandidataId() == null) {
			return ResponseEntity.badRequest().body("El ID de la candidata es obligatorio");
		}
		Optional<CandidataEntity> candidataOpt = candidataRepository.findById(evaluacion.getCandidataId());
		if (candidataOpt.isEmpty()) {
			return ResponseEntity.badRequest().body("La candidata indicada no existe");
		}
		String codigoEvaluadora = usuario.getCodigoEvaluadora();
		if (evaluacionRepository.existsByCandidataIdAndEvaluadoraId(evaluacion.getCandidataId(), codigoEvaluadora)) {
			return ResponseEntity.status(HttpStatus.CONFLICT).body("Ya registraste una evaluacion para esta candidata");
		}
		if (!esNotaValida(evaluacion.getNotaLiderazgo())
				|| !esNotaValida(evaluacion.getNotaTrayectoria())
				|| !esNotaValida(evaluacion.getNotaImpacto())
				|| !esNotaValida(evaluacion.getNotaInnovacion())) {
			return ResponseEntity.badRequest().body("Las notas deben estar entre 1 y 5");
		}
		if (evaluacion.getObservaciones() == null || evaluacion.getObservaciones().trim().length() < 10) {
			return ResponseEntity.badRequest().body("La justificacion debe tener al menos 10 caracteres");
		}
		if (evaluacion.getFechaEvaluacion() == null) {
			evaluacion.setFechaEvaluacion(System.currentTimeMillis());
		}

		double suma = evaluacion.getNotaLiderazgo()
				+ evaluacion.getNotaTrayectoria()
				+ evaluacion.getNotaImpacto()
				+ evaluacion.getNotaInnovacion();
		double promedio = Math.round((suma / 4.0) * 10.0) / 10.0;

		evaluacion.setId(null);
		evaluacion.setEvaluadoraId(codigoEvaluadora);
		evaluacion.setNombreEvaluadora(usuario.getNombre());
		evaluacion.setPuntajePromedio(promedio);
		evaluacion.setObservaciones(evaluacion.getObservaciones().trim());

		EvaluacionEntity guardada = evaluacionRepository.save(evaluacion);
		return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
	}

	private EvaluacionDetalleDto mapearDetalle(EvaluacionEntity eval) {
		EvaluacionDetalleDto dto = new EvaluacionDetalleDto();
		dto.setId(eval.getId());
		dto.setEvaluadoraId(eval.getEvaluadoraId());
		dto.setNombreEvaluadora(eval.getNombreEvaluadora() != null ? eval.getNombreEvaluadora() : eval.getEvaluadoraId());
		dto.setNotaLiderazgo(eval.getNotaLiderazgo());
		dto.setNotaTrayectoria(eval.getNotaTrayectoria());
		dto.setNotaImpacto(eval.getNotaImpacto());
		dto.setNotaInnovacion(eval.getNotaInnovacion());
		dto.setPuntajePromedio(eval.getPuntajePromedio());
		dto.setObservaciones(eval.getObservaciones());
		dto.setFechaEvaluacion(eval.getFechaEvaluacion());
		return dto;
	}

	private boolean esAdmin(UsuarioEntity usuario) {
		return "ADMIN".equalsIgnoreCase(usuario.getRol());
	}

	private boolean esNotaValida(Integer nota) {
		return nota != null && nota >= 1 && nota <= 5;
	}
}
