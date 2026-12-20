package com.sirena.model;

/**
 * Normalized token with its 0-based positional index in a document.
 */
public record Token(
		String term,
		int position
) {
	public Token {
		if (term == null || term.isBlank()) {
			throw new IllegalArgumentException("Token term must not be null or blank");
		}
		if (position < 0) {
			throw new IllegalArgumentException("Token position must be >= 0, got: " + position);
		}
	}
}
