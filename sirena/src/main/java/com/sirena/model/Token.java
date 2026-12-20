package com.sirena.model;

/**
 * Normalized token with its 0-based positional index in a document.
 */
public record Token(
		String term,
		int position
) {
}
