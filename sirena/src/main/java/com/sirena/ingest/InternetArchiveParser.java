package com.sirena.ingest;

import com.sirena.model.Document;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Parses and normalizes Internet Archive items by pairing {@code <ident>.meta.json}
 * with {@code <ident>.txt} and cleaning OCR artifacts.
 */
public class InternetArchiveParser implements DocumentParser {

	public static final int DEFAULT_MAX_BODY_CHARS = 500_000;
	private static final Pattern HYPHENATED_LINE_BREAK = Pattern.compile("-\\r?\\n");

	private final ObjectMapper objectMapper;
	private final int maxBodyChars;

	public InternetArchiveParser() {
		this(new ObjectMapper(), DEFAULT_MAX_BODY_CHARS);
	}

	public InternetArchiveParser(ObjectMapper objectMapper, int maxBodyChars) {
		this.objectMapper = objectMapper;
		this.maxBodyChars = maxBodyChars;
	}

	@Override
	public String source() {
		return "internet_archive";
	}

	@Override
	public String rawSubdirectory() {
		return "archive";
	}

	@Override
	public List<Path> discoverFiles(Path sourceDir) throws IOException {
		if (!Files.isDirectory(sourceDir)) {
			return List.of();
		}
		try (Stream<Path> paths = Files.list(sourceDir)) {
			return paths.filter(Files::isRegularFile)
					.filter(p -> p.getFileName().toString().endsWith(".meta.json"))
					.sorted()
					.toList();
		}
	}

	@Override
	public Optional<Document> parse(Path metaFile) {
		try {
			String fileName = metaFile.getFileName().toString();
			if (!fileName.endsWith(".meta.json")) {
				return Optional.empty();
			}
			String baseName = fileName.substring(0, fileName.length() - ".meta.json".length());
			Path txtFile = metaFile.resolveSibling(baseName + ".txt");
			if (!Files.isRegularFile(txtFile)) {
				return Optional.empty();
			}

			JsonNode root = objectMapper.readTree(metaFile.toFile());
			String id = TextCleanup.textOrNull(root, "id");
			String title = TextCleanup.textOrNull(root, "title");
			String url = TextCleanup.textOrNull(root, "url");
			if (TextCleanup.isBlank(id) || TextCleanup.isBlank(title)) {
				return Optional.empty();
			}
			if (TextCleanup.isBlank(url)) {
				url = "https://archive.org/details/" + id;
			}

			String rawText = readUtf8Safe(txtFile);
			String cleaned = cleanOcrText(rawText);
			if (cleaned.isBlank()) {
				return Optional.empty();
			}
			if (cleaned.length() > maxBodyChars) {
				cleaned = cleaned.substring(0, maxBodyChars);
			}

			return Optional.of(new Document(
					"ia:" + id,
					source(),
					TextCleanup.collapseWhitespace(title),
					cleaned,
					url
			));
		} catch (Exception e) {
			return Optional.empty();
		}
	}

	private static String readUtf8Safe(Path txtFile) throws IOException {
		byte[] bytes = Files.readAllBytes(txtFile);
		try {
			return StandardCharsets.UTF_8.newDecoder()
					.onMalformedInput(CodingErrorAction.REPLACE)
					.onUnmappableCharacter(CodingErrorAction.REPLACE)
					.decode(ByteBuffer.wrap(bytes))
					.toString();
		} catch (CharacterCodingException e) {
			return new String(bytes, StandardCharsets.UTF_8);
		}
	}

	static String cleanOcrText(String rawText) {
		if (rawText == null) {
			return "";
		}
		String noHyphenBreaks = HYPHENATED_LINE_BREAK.matcher(rawText).replaceAll("");
		return TextCleanup.collapseWhitespace(TextCleanup.stripControlChars(noHyphenBreaks));
	}
}
