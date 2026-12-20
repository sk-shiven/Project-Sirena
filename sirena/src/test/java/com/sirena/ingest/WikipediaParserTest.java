package com.sirena.ingest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sirena.model.Document;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class WikipediaParserTest {

	private static final Path FIXTURES = Path.of("src/test/resources/fixtures/wikipedia");
	private final WikipediaParser parser = new WikipediaParser();

	@Test
	void parsesValidWikipediaJsonAndStripsHeadings() {
		Optional<Document> result = parser.parse(FIXTURES.resolve("valid_1001.json"));
		assertTrue(result.isPresent());

		Document doc = result.get();
		assertEquals("wiki:1001", doc.docId());
		assertEquals("wikipedia", doc.source());
		assertEquals("Cognitive science", doc.title());
		assertEquals("https://en.wikipedia.org/wiki/Cognitive_science", doc.url());
		assertNotNull(doc.body());
		assertFalse(doc.body().isBlank());
		assertFalse(doc.body().contains("=="));
		assertTrue(doc.body().contains("History"));
		assertTrue(doc.body().contains("References"));
	}

	@Test
	void skipsMalformedWikipediaJsonGracefully() {
		Optional<Document> result = parser.parse(FIXTURES.resolve("malformed_1002.json"));
		assertTrue(result.isEmpty());
	}
}
