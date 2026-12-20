package com.sirena.ingest;

import com.sirena.model.Document;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import tools.jackson.databind.ObjectMapper;

/**
 * Normalizes raw multi-source corpus directories into a unified UTF-8 JSONL file.
 */
public class CorpusNormalizer {

	private final List<DocumentParser> parsers;
	private final ObjectMapper objectMapper;

	public CorpusNormalizer() {
		this(
				List.of(
						new WikipediaParser(),
						new OpenAlexParser(),
						new InternetArchiveParser()
				),
				new ObjectMapper()
		);
	}

	public CorpusNormalizer(List<DocumentParser> parsers, ObjectMapper objectMapper) {
		this.parsers = List.copyOf(parsers);
		this.objectMapper = objectMapper;
	}

	/**
	 * Reads raw source files under {@code rawRoot} and streams normalized {@link Document}
	 * records into {@code outputJsonl}.
	 */
	public NormalizationStats normalize(Path rawRoot, Path outputJsonl) throws IOException {
		if (outputJsonl.getParent() != null) {
			Files.createDirectories(outputJsonl.getParent());
		}

		Map<String, Integer> writtenBySource = new LinkedHashMap<>();
		Map<String, Integer> skippedBySource = new LinkedHashMap<>();
		Set<String> seenDocIds = new HashSet<>();

		int totalWritten = 0;
		int totalSkipped = 0;
		int minBodyLen = Integer.MAX_VALUE;
		int maxBodyLen = 0;
		long sumBodyLen = 0L;

		try (BufferedWriter writer = Files.newBufferedWriter(outputJsonl, StandardCharsets.UTF_8)) {
			for (DocumentParser parser : parsers) {
				String source = parser.source();
				int written = 0;
				int skipped = 0;

				Path sourceDir = rawRoot.resolve(parser.rawSubdirectory());
				List<Path> files = parser.discoverFiles(sourceDir);

				for (Path file : files) {
					Optional<Document> parsed = parser.parse(file);
					if (parsed.isEmpty()) {
						skipped++;
						continue;
					}
					Document doc = parsed.get();
					if (!seenDocIds.add(doc.docId())) {
						skipped++;
						continue;
					}

					writer.write(objectMapper.writeValueAsString(doc));
					writer.newLine();
					written++;

					int len = doc.body().length();
					minBodyLen = Math.min(minBodyLen, len);
					maxBodyLen = Math.max(maxBodyLen, len);
					sumBodyLen += len;
				}

				writtenBySource.put(source, written);
				skippedBySource.put(source, skipped);
				totalWritten += written;
				totalSkipped += skipped;
			}
		}

		int finalMin = totalWritten == 0 ? 0 : minBodyLen;
		double avg = totalWritten == 0 ? 0.0 : (double) sumBodyLen / totalWritten;
		return new NormalizationStats(
				Map.copyOf(writtenBySource),
				Map.copyOf(skippedBySource),
				totalWritten,
				totalSkipped,
				finalMin,
				avg,
				maxBodyLen
		);
	}

	public static void main(String[] args) throws IOException {
		Path rawRoot = args.length > 0 ? Path.of(args[0]) : Path.of("data/raw");
		Path output = args.length > 1 ? Path.of(args[1]) : Path.of("data/normalized/corpus.jsonl");

		CorpusNormalizer normalizer = new CorpusNormalizer();
		NormalizationStats stats = normalizer.normalize(rawRoot, output);

		System.out.println("=== Corpus Normalization Complete ===");
		System.out.println("Output: " + output.toAbsolutePath());
		System.out.println("Total written: " + stats.totalWritten() + " | Total skipped: " + stats.totalSkipped());
		System.out.println("Written by source: " + stats.writtenBySource());
		System.out.println("Skipped by source: " + stats.skippedBySource());
		System.out.printf("Body length (chars) -> min: %d, avg: %.1f, max: %d%n",
				stats.minBodyLength(), stats.avgBodyLength(), stats.maxBodyLength());
	}
}
