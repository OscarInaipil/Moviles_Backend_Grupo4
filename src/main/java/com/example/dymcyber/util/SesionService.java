package com.example.dymcyber.util;

import com.example.dymcyber.model.UsuarioEntity;
import com.example.dymcyber.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class SesionService {

	private final UsuarioRepository usuarioRepository;

	public SesionService(UsuarioRepository usuarioRepository) {
		this.usuarioRepository = usuarioRepository;
	}

	public String iniciarSesion(UsuarioEntity usuario) {
		String token = UUID.randomUUID().toString();
		usuario.setToken(token);
		usuarioRepository.save(usuario);
		return token;
	}

	public Optional<UsuarioEntity> obtenerUsuarioPorHeader(String authHeader) {
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			return Optional.empty();
		}
		String token = authHeader.substring(7).trim();
		if (token.isEmpty()) {
			return Optional.empty();
		}
		return usuarioRepository.findByToken(token);
	}

	public void cerrarSesion(String authHeader) {
		obtenerUsuarioPorHeader(authHeader).ifPresent(usuario -> {
			usuario.setToken(null);
			usuarioRepository.save(usuario);
		});
	}
}
