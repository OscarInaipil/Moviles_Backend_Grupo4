package com.example.dymcyber.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class EncriptadorTest {

	@Test
	void sha256GeneraHashConsistenteDe64Caracteres() {
		String hash1 = Encriptador.sha256("wim2026");
		String hash2 = Encriptador.sha256("wim2026");

		assertEquals(64, hash1.length());
		assertEquals(hash1, hash2);
		assertNotEquals("wim2026", hash1);
	}
}
