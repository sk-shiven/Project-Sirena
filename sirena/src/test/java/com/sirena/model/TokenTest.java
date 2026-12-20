package com.sirena.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class TokenTest {

	@Test
	void createsValidToken() {
		Token token = new Token("search", 3);
		assertEquals("search", token.term());
		assertEquals(3, token.position());
	}

	@Test
	void rejectsNullOrBlankTermAndNegativePosition() {
		assertThrows(IllegalArgumentException.class, () -> new Token(null, 0));
		assertThrows(IllegalArgumentException.class, () -> new Token("   ", 0));
		assertThrows(IllegalArgumentException.class, () -> new Token("search", -1));
	}
}
