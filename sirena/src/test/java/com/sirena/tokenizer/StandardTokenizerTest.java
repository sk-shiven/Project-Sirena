package com.sirena.tokenizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sirena.model.Token;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class StandardTokenizerTest {

	private final StandardTokenizer tokenizer = new StandardTokenizer();

	@Test
	void stripsHtmlScriptsStylesCommentsAndDecodesEntities() {
		String html = """
				<html><head><style>body { color: red; }</style>
				<script>alert("xss");</script><!-- hidden comment --></head>
				<body><p>Consciousness &amp; Cognition&nbsp;101&#39;s</p></body></html>
				""";

		List<Token> tokens = tokenizer.tokenize(html);
		assertEquals(
				List.of(
						new Token("conscious", 0),
						new Token("cognit", 1),
						new Token("101", 2)
				),
				tokens
		);
	}

	@Test
	void preservesIdentifiersInTruePositionsWithoutSplittingOrStemming() {
		String text = "Check ERR-404 in the MAX_RETRIES config";
		List<Token> tokens = tokenizer.tokenize(text);

		assertEquals(
				List.of(
						new Token("check", 0),
						new Token("err-404", 1),
						new Token("max_retries", 4),
						new Token("config", 5)
				),
				tokens
		);
	}

	@Test
	void preservesPositionGapsAcrossRemovedStopWords() {
		String phrase = "State of the art distributed systems";
		List<Token> tokens = tokenizer.tokenize(phrase);

		assertEquals(
				List.of(
						new Token("state", 0),
						new Token("art", 3),
						new Token("distribut", 4),
						new Token("system", 5)
				),
				tokens
		);
	}

	@Test
	void stemsCommonEnglishFormsDeterministically() {
		StandardTokenizer noStopWords = new StandardTokenizer(Set.of(), true);
		List<Token> tokens = noStopWords.tokenize("running connections caresses ponies");
		assertEquals(
				List.of(
						new Token("run", 0),
						new Token("connect", 1),
						new Token("caress", 2),
						new Token("poni", 3)
				),
				tokens
		);
	}

	@Test
	void supportsDisablingStemming() {
		StandardTokenizer unstemmed = new StandardTokenizer(StopWords.ENGLISH, false);
		List<Token> tokens = unstemmed.tokenize("Distributed systems running");
		assertEquals(
				List.of(
						new Token("distributed", 0),
						new Token("systems", 1),
						new Token("running", 2)
				),
				tokens
		);
	}

	@Test
	void handlesBatchTokenization() {
		List<List<Token>> batch = tokenizer.tokenizeBatch(List.of("Hello world", "ERR-500 failed"));
		assertEquals(2, batch.size());
		assertEquals(List.of(new Token("hello", 0), new Token("world", 1)), batch.get(0));
		assertEquals(List.of(new Token("err-500", 0), new Token("fail", 1)), batch.get(1));
		assertThrows(IllegalArgumentException.class, () -> tokenizer.tokenizeBatch(null));
	}

	@Test
	void handlesEdgeCasesGracefully() {
		assertTrue(tokenizer.tokenize(null).isEmpty());
		assertTrue(tokenizer.tokenize("").isEmpty());
		assertTrue(tokenizer.tokenize("   \t\n  ").isEmpty());
		assertTrue(tokenizer.tokenize("<div><span>...</span></div> !!!").isEmpty());
		assertTrue(tokenizer.tokenize("the and of in").isEmpty());
	}
}
