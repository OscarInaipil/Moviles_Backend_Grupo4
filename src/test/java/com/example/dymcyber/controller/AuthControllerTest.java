package com.example.dymcyber.controller;

import com.example.dymcyber.model.UsuarioEntity;
import com.example.dymcyber.repository.UsuarioRepository;
import com.example.dymcyber.util.Encriptador;
import com.example.dymcyber.util.SesionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

	@Mock
	private UsuarioRepository usuarioRepository;

	@Mock
	private SesionService sesionService;

	@InjectMocks
	private AuthController controller;

	private UsuarioEntity usuario;

	@BeforeEach
	void configurar() {
		usuario = new UsuarioEntity();
		usuario.setId(1L);
		usuario.setNombre("Camila Rojas");
		usuario.setCorreo("evaluadora1@wim100.cl");
		usuario.setContrasena(Encriptador.sha256("wim2026"));
		usuario.setCodigoEvaluadora("EVA-01");
		usuario.setRol("EVALUADORA");
	}

	@Test
	void iniciarSesionValidoRetornaRolYTokenSinContrasena() {
		when(usuarioRepository.findByCorreo("evaluadora1@wim100.cl")).thenReturn(Optional.of(usuario));
		when(sesionService.iniciarSesion(usuario)).thenReturn("token-123");

		ResponseEntity<?> respuesta = controller.iniciarSesion(Map.of(
				"correo", " Evaluadora1@wim100.cl ",
				"contrasena", "wim2026"
		));

		assertEquals(HttpStatus.OK, respuesta.getStatusCode());
		Map<?, ?> cuerpo = assertInstanceOf(Map.class, respuesta.getBody());
		assertEquals("Camila Rojas", cuerpo.get("nombre"));
		assertEquals("EVA-01", cuerpo.get("codigoEvaluadora"));
		assertEquals("EVALUADORA", cuerpo.get("rol"));
		assertEquals("token-123", cuerpo.get("token"));
		assertFalse(cuerpo.containsKey("contrasena"));
	}

	@Test
	void iniciarSesionConCamposVaciosRetornaBadRequest() {
		ResponseEntity<?> respuesta = controller.iniciarSesion(Map.of(
				"correo", "",
				"contrasena", ""
		));

		assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
	}

	@Test
	void iniciarSesionConClaveIncorrectaRetornaUnauthorized() {
		when(usuarioRepository.findByCorreo("evaluadora1@wim100.cl")).thenReturn(Optional.of(usuario));

		ResponseEntity<?> respuesta = controller.iniciarSesion(Map.of(
				"correo", "evaluadora1@wim100.cl",
				"contrasena", "clave-mala"
		));

		assertEquals(HttpStatus.UNAUTHORIZED, respuesta.getStatusCode());
	}

	@Test
	void cerrarSesionInvalidaElTokenYRetornaNoContent() {
		ResponseEntity<Void> respuesta = controller.cerrarSesion("Bearer token-123");

		assertEquals(HttpStatus.NO_CONTENT, respuesta.getStatusCode());
		verify(sesionService).cerrarSesion("Bearer token-123");
	}
}
