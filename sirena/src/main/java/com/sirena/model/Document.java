package com.sirena.model;

/**
 * Unified normalized document model across static corpus sources.
 */
public record Document(
		String docId,
		String source,
		String title,
		String body,
		String url
) {
}
