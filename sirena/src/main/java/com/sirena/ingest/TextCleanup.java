package com.sirena.ingest;

import java.util.regex.Pattern;
import tools.jackson.databind.JsonNode;

/**
 * Shared text and JSON extraction helpers for corpus parsers.
 */
final class TextCleanup {

	private static final Pattern CONTROL_CHARS = Pattern.compile("[\\p{Cntrl}&&[^\\r\\n\\t]]");
	private static final Pattern MULTI_WHITESPACE = Pattern.compile("\\s+");

	private TextCleanup() {
	}

	static String textOrNull(JsonNode node, String field) {
		if (node == null || !node.has(field)) {
			return null;
		}
		JsonNode value = node.get(field);
		if (value == null || value.isNull()) {
			return null;
		}
		String str = value.asString(null);
		return (str == null || str.isBlank()) ? null : str.trim();
	}

	static String stripControlChars(String text) {
		if (text == null) {
			return "";
		}
		return CONTROL_CHARS.matcher(text.replace("\u0000", "").replace("\f", " ")).replaceAll(" ");
	}

	static String collapseWhitespace(String text) {
		if (text == null) {
			return "";
		}
		return MULTI_WHITESPACE.matcher(text).replaceAll(" ").trim();
	}

	static boolean isBlank(String value) {
		return value == null || value.isBlank();
	}
}
