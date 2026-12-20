package com.sirena.ingest;

import com.sirena.model.Document;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Parses and normalizes Wikipedia JSON extracts from {@code data/raw/wikipedia/*.json}.
 */
public class WikipediaParser implements DocumentParser {

	private static final Pattern WIKITEXT_HEADING = Pattern.compile("(?m)^=+\\s*(.*?)\\s*=+$");

	private final ObjectMapper objectMapper;

	public WikipediaParser() {
		this(new ObjectMapper());
	}

	public WikipediaParser(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	@Override
	public String source() {
		return "wikipedia";
	}

	@Override
	public String rawSubdirectory() {
		return "wikipedia";
	}

	@Override
	public List<Path> discoverFiles(Path sourceDir) throws IOException {
		if (!Files.isDirectory(sourceDir)) {
			return List.of();
		}
		try (Stream<Path> paths = Files.list(sourceDir)) {
			return paths.filter(Files::isRegularFile)
					.filter(p -> p.getFileName().toString().endsWith(".json"))
					.sorted()
					.toList();
		}
	}

	@Override
	public Optional<Document> parse(Path file) {
		try {
			JsonNode root = objectMapper.readTree(file.toFile());
			String id = TextCleanup.textOrNull(root, "id");
			String title = TextCleanup.textOrNull(root, "title");
			String url = TextCleanup.textOrNull(root, "url");
			String rawText = TextCleanup.textOrNull(root, "text");

			if (TextCleanup.isBlank(id) || TextCleanup.isBlank(title)
					|| TextCleanup.isBlank(url) || TextCleanup.isBlank(rawText)) {
				return Optional.empty();
			}

			String cleaned = WIKITEXT_HEADING.matcher(rawText).replaceAll("$1");
			cleaned = TextCleanup.collapseWhitespace(TextCleanup.stripControlChars(cleaned));
			if (cleaned.isBlank()) {
				return Optional.empty();
			}

			return Optional.of(new Document(
					"wiki:" + id,
					source(),
					TextCleanup.collapseWhitespace(title),
					cleaned,
					url
			));
		} catch (Exception e) {
			return Optional.empty();
		}
	}
}
