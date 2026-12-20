package com.sirena.tokenizer;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure Java HTML/markup stripper and common entity decoder.
 */
final class HtmlStripper {

	private static final Pattern SCRIPT_OR_STYLE = Pattern.compile(
			"<(script|style)\\b[^>]*>.*?</\\1>",
			Pattern.CASE_INSENSITIVE | Pattern.DOTALL
	);
	private static final Pattern HTML_COMMENT = Pattern.compile("<!--.*?-->", Pattern.DOTALL);
	private static final Pattern HTML_TAG = Pattern.compile("<[^>]+>");
	private static final Pattern NUMERIC_ENTITY = Pattern.compile("&#(x?[0-9a-fA-F]+);");

	private static final Map<String, String> NAMED_ENTITIES = Map.ofEntries(
			Map.entry("&amp;", "&"),
			Map.entry("&lt;", "<"),
			Map.entry("&gt;", ">"),
			Map.entry("&quot;", "\""),
			Map.entry("&#39;", "'"),
			Map.entry("&apos;", "'"),
			Map.entry("&nbsp;", " "),
			Map.entry("&mdash;", " "),
			Map.entry("&ndash;", " ")
	);

	private HtmlStripper() {
	}

	static String strip(String input) {
		if (input == null || input.isEmpty()) {
			return "";
		}
		String noScripts = SCRIPT_OR_STYLE.matcher(input).replaceAll(" ");
		String noComments = HTML_COMMENT.matcher(noScripts).replaceAll(" ");
		String noTags = HTML_TAG.matcher(noComments).replaceAll(" ");

		String decoded = noTags;
		for (Map.Entry<String, String> entry : NAMED_ENTITIES.entrySet()) {
			decoded = decoded.replace(entry.getKey(), entry.getValue());
		}

		Matcher numMatcher = NUMERIC_ENTITY.matcher(decoded);
		StringBuilder sb = new StringBuilder();
		while (numMatcher.find()) {
			String raw = numMatcher.group(1);
			String replacement = " ";
			try {
				int codePoint = raw.startsWith("x") || raw.startsWith("X")
						? Integer.parseInt(raw.substring(1), 16)
						: Integer.parseInt(raw, 10);
				if (Character.isValidCodePoint(codePoint) && !Character.isISOControl(codePoint)) {
					replacement = new String(Character.toChars(codePoint));
				}
			} catch (NumberFormatException ignored) {
				// Leave as space if invalid numeric entity
			}
			numMatcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
		}
		numMatcher.appendTail(sb);
		return sb.toString();
	}
}
