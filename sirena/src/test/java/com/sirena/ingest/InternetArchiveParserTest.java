package com.sirena.ingest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sirena.model.Document;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class InternetArchiveParserTest {

	private static final Path FIXTURES = Path.of("src/test/resources/fixtures/archive");
	private final InternetArchiveParser parser = new InternetArchiveParser();

	@Test
	void parsesArchivePairAndCleansOcrArtifacts() {
		Optional<Document> result = parser.parse(FIXTURES.resolve("valid-item.meta.json"));
		assertTrue(result.isPresent());

		Document doc = result.get();
		assertEquals("ia:ia-sample-01", doc.docId());
		assertEquals("internet_archive", doc.source());
		assertEquals("Principles of Psychology", doc.title());
		assertEquals("https://archive.org/details/ia-sample-01", doc.url());

		assertFalse(doc.body().contains("\u0000"));
		assertFalse(doc.body().contains("\f"));
		assertFalse(doc.body().contains("\u0007"));
		assertEquals("Chapter One: Introduction to mind. Second paragraph here.", doc.body());
	}

	@Test
	void skipsMissingTextPairGracefully() {
		Optional<Document> result = parser.parse(FIXTURES.resolve("missing-txt.meta.json"));
		assertTrue(result.isEmpty());
	}
}
