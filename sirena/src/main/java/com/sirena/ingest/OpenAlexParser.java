package com.sirena.ingest;

import com.sirena.model.Document;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Parses and normalizes OpenAlex paper metadata/abstracts from {@code data/raw/papers/*.json}.
 */
public class OpenAlexParser implements DocumentParser {

	private final ObjectMapper objectMapper;

	public OpenAlexParser() {
		this(new ObjectMapper());
	}

	public OpenAlexParser(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	@Override
	public String source() {
		return "openalex";
	}

	@Override
	public String rawSubdirectory() {
		return "papers";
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
			String rawText = TextCleanup.textOrNull(root, "text");

			if (TextCleanup.isBlank(id) || TextCleanup.isBlank(title) || TextCleanup.isBlank(rawText)) {
				return Optional.empty();
			}

			String url = TextCleanup.textOrNull(root, "doi");
			if (TextCleanup.isBlank(url)) {
				url = TextCleanup.textOrNull(root, "pdf_url");
			}
			if (TextCleanup.isBlank(url)) {
				url = "https://openalex.org/" + id;
			}

			String cleaned = TextCleanup.collapseWhitespace(TextCleanup.stripControlChars(rawText));
			if (cleaned.isBlank()) {
				return Optional.empty();
			}

			return Optional.of(new Document(
					"oa:" + id,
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
