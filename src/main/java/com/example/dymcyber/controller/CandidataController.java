package com.example.dymcyber.controller;

import com.example.dymcyber.model.CandidataEntity;
import com.example.dymcyber.model.EvaluacionEntity;
import com.example.dymcyber.model.UsuarioEntity;
import com.example.dymcyber.repository.CandidataRepository;
import com.example.dymcyber.repository.EvaluacionRepository;
import com.example.dymcyber.util.SesionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/candidatas")
@CrossOrigin(origins = "*")
public class CandidataController {

	private final CandidataRepository candidataRepository;
	private final EvaluacionRepository evaluacionRepository;
	private final SesionService sesionService;

	public CandidataController(
			CandidataRepository candidataRepository,
			EvaluacionRepository evaluacionRepository,
			SesionService sesionService
	) {
		this.candidataRepository = candidataRepository;
		this.evaluacionRepository = evaluacionRepository;
		this.sesionService = sesionService;
	}

	@GetMapping
	public ResponseEntity<?> listarTodas(
			@RequestHeader(value = "Authorization", required = false) String authHeader
	) {
		Optional<UsuarioEntity> usuarioOpt = sesionService.obtenerUsuarioPorHeader(authHeader);
		if (usuarioOpt.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		UsuarioEntity usuario = usuarioOpt.get();
		List<CandidataEntity> lista = candidataRepository.findAllByOrderByIdDesc();
		for (CandidataEntity candidata : lista) {
			candidata.setEstado(resolverEstadoParaUsuario(candidata.getId(), usuario));
		}
		return ResponseEntity.ok(lista);
	}

	@GetMapping("/{id}")
	public ResponseEntity<?> obtenerPorId(
			@PathVariable Long id,
			@RequestHeader(value = "Authorization", required = false) String authHeader
	) {
		Optional<UsuarioEntity> usuarioOpt = sesionService.obtenerUsuarioPorHeader(authHeader);
		if (usuarioOpt.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		Optional<CandidataEntity> candidataOpt = candidataRepository.findById(id);
		if (candidataOpt.isEmpty()) {
			return ResponseEntity.notFound().build();
		}
		CandidataEntity candidata = candidataOpt.get();
		candidata.setEstado(resolverEstadoParaUsuario(candidata.getId(), usuarioOpt.get()));
		return ResponseEntity.ok(candidata);
	}

	@PostMapping
	public ResponseEntity<?> crear(
			@RequestBody CandidataEntity candidata,
			@RequestHeader(value = "Authorization", required = false) String authHeader
	) {
		Optional<UsuarioEntity> usuarioOpt = sesionService.obtenerUsuarioPorHeader(authHeader);
		if (usuarioOpt.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		if (!esAdmin(usuarioOpt.get())) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Solo el administrador puede registrar candidatas");
		}
		if (candidata.getNombre() == null || candidata.getNombre().trim().length() < 3) {
			return ResponseEntity.badRequest().build();
		}
		if (candidata.getAniosExperiencia() == null || candidata.getAniosExperiencia() < 0) {
			return ResponseEntity.badRequest().build();
		}
		if (!esUrlValida(candidata.getPerfilUrl())) {
			return ResponseEntity.badRequest().build();
		}
		candidata.setNombre(candidata.getNombre().trim());
		candidata.setPerfilUrl(candidata.getPerfilUrl().trim());
		candidata.setEstado("Pendiente");
		if (candidata.getFechaRegistro() == null) {
			candidata.setFechaRegistro(System.currentTimeMillis());
		}
		candidata.setId(null);
		CandidataEntity guardada = candidataRepository.save(candidata);
		return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
	}

	@PutMapping("/{id}")
	public ResponseEntity<?> actualizar(
			@PathVariable Long id,
			@RequestBody CandidataEntity datos,
			@RequestHeader(value = "Authorization", required = false) String authHeader
	) {
		Optional<UsuarioEntity> usuarioOpt = sesionService.obtenerUsuarioPorHeader(authHeader);
		if (usuarioOpt.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		if (!esAdmin(usuarioOpt.get())) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Solo el administrador puede editar candidatas o adjuntar CV");
		}
		Optional<CandidataEntity> existente = candidataRepository.findById(id);
		if (existente.isEmpty()) {
			return ResponseEntity.notFound().build();
		}
		CandidataEntity candidata = existente.get();
		if (datos.getNombre() != null && !datos.getNombre().trim().isEmpty()) {
			if (datos.getNombre().trim().length() < 3) {
				return ResponseEntity.badRequest().build();
			}
			candidata.setNombre(datos.getNombre().trim());
		}
		if (datos.getAniosExperiencia() != null) {
			if (datos.getAniosExperiencia() < 0) {
				return ResponseEntity.badRequest().build();
			}
			candidata.setAniosExperiencia(datos.getAniosExperiencia());
		}
		if (datos.getPerfilUrl() != null && !datos.getPerfilUrl().trim().isEmpty()) {
			if (!esUrlValida(datos.getPerfilUrl())) {
				return ResponseEntity.badRequest().build();
			}
			candidata.setPerfilUrl(datos.getPerfilUrl().trim());
		}
		if (datos.getCvNombre() != null) {
			candidata.setCvNombre(datos.getCvNombre());
		}
		if (datos.getCvUri() != null) {
			candidata.setCvUri(datos.getCvUri());
		}
		CandidataEntity actualizada = candidataRepository.save(candidata);
		actualizada.setEstado(resolverEstadoParaUsuario(actualizada.getId(), usuarioOpt.get()));
		return ResponseEntity.ok(actualizada);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> eliminar(
			@PathVariable Long id,
			@RequestHeader(value = "Authorization", required = false) String authHeader
	) {
		Optional<UsuarioEntity> usuarioOpt = sesionService.obtenerUsuarioPorHeader(authHeader);
		if (usuarioOpt.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		if (!esAdmin(usuarioOpt.get())) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Solo el administrador puede eliminar candidatas");
		}
		if (!candidataRepository.existsById(id)) {
			return ResponseEntity.notFound().build();
		}
		List<EvaluacionEntity> evaluaciones = evaluacionRepository.findByCandidataId(id);
		if (!evaluaciones.isEmpty()) {
			evaluacionRepository.deleteAll(evaluaciones);
		}
		candidataRepository.deleteById(id);
		return ResponseEntity.noContent().build();
	}

	private String resolverEstadoParaUsuario(Long candidataId, UsuarioEntity usuario) {
		if (esAdmin(usuario)) {
			return evaluacionRepository.existsByCandidataId(candidataId) ? "Evaluada" : "Pendiente";
		}
		return evaluacionRepository.existsByCandidataIdAndEvaluadoraId(candidataId, usuario.getCodigoEvaluadora())
				? "Evaluada"
				: "Pendiente";
	}

	private boolean esAdmin(UsuarioEntity usuario) {
		return "ADMIN".equalsIgnoreCase(usuario.getRol());
	}

	private boolean esUrlValida(String url) {
		if (url == null) {
			return false;
		}
		String limpia = url.trim();
		return limpia.startsWith("http://") || limpia.startsWith("https://");
	}
}
