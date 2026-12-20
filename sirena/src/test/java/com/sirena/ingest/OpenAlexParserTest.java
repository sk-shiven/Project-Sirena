package com.sirena.ingest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sirena.model.Document;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class OpenAlexParserTest {

	private static final Path FIXTURES = Path.of("src/test/resources/fixtures/papers");
	private final OpenAlexParser parser = new OpenAlexParser();

	@Test
	void parsesValidOpenAlexJsonWithDoi() {
		Optional<Document> result = parser.parse(FIXTURES.resolve("valid_W1001.json"));
		assertTrue(result.isPresent());

		Document doc = result.get();
		assertEquals("oa:W1001", doc.docId());
		assertEquals("openalex", doc.source());
		assertEquals("Theory of Mind in Distributed Agents", doc.title());
		assertEquals("https://doi.org/10.1000/test-doi", doc.url());
		assertFalse(doc.body().isBlank());
	}

	@Test
	void fallsBackToOpenAlexUrlWhenDoiAndPdfAreNull() {
		Optional<Document> result = parser.parse(FIXTURES.resolve("valid_no_doi_W1002.json"));
		assertTrue(result.isPresent());

		Document doc = result.get();
		assertEquals("oa:W1002", doc.docId());
		assertEquals("https://openalex.org/W1002", doc.url());
	}

	@Test
	void skipsBlankAbstractGracefully() {
		Optional<Document> result = parser.parse(FIXTURES.resolve("malformed_W1003.json"));
		assertTrue(result.isEmpty());
	}
}
