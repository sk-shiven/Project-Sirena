package com.sirena.ingest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sirena.model.Document;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.ObjectMapper;

class CorpusNormalizationTest {

	private static final Path FIXTURES_ROOT = Path.of("src/test/resources/fixtures");

	@TempDir
	Path tempDir;

	@Test
	void normalizesFixturesToValidJsonlWithUniqueDocIdsAndExpectedCounts() throws IOException {
		Path outputJsonl = tempDir.resolve("corpus.jsonl");
		CorpusNormalizer normalizer = new CorpusNormalizer();

		NormalizationStats stats = normalizer.normalize(FIXTURES_ROOT, outputJsonl);

		assertEquals(4, stats.totalWritten());
		assertEquals(3, stats.totalSkipped());
		assertEquals(1, stats.writtenBySource().get("wikipedia"));
		assertEquals(2, stats.writtenBySource().get("openalex"));
		assertEquals(1, stats.writtenBySource().get("internet_archive"));

		List<String> lines = Files.readAllLines(outputJsonl, StandardCharsets.UTF_8);
		assertEquals(4, lines.size());

		ObjectMapper mapper = new ObjectMapper();
		Set<String> docIds = new HashSet<>();
		for (String line : lines) {
			Document doc = mapper.readValue(line, Document.class);
			assertNotNull(doc.docId());
			assertFalse(doc.docId().isBlank());
			assertNotNull(doc.source());
			assertFalse(doc.source().isBlank());
			assertNotNull(doc.title());
			assertFalse(doc.title().isBlank());
			assertNotNull(doc.body());
			assertFalse(doc.body().isBlank());
			assertNotNull(doc.url());
			assertFalse(doc.url().isBlank());
			assertTrue(docIds.add(doc.docId()), "Duplicate docId: " + doc.docId());
		}
	}
}
