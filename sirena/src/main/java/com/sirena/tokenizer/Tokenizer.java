package com.sirena.tokenizer;

import com.sirena.model.Token;
import java.util.List;

/**
 * Contract for pure Java text normalization, tokenization, stop-word removal, and position tracking.
 */
public interface Tokenizer {

	/**
	 * Tokenizes input text into normalized {@link Token}s with 0-based document positions.
	 * Implementations should return an empty list for {@code null} or blank input.
	 */
	List<Token> tokenize(String text);

	/**
	 * Tokenizes a batch of texts in order.
	 */
	default List<List<Token>> tokenizeBatch(List<String> texts) {
		if (texts == null) {
			throw new IllegalArgumentException("Input texts list must not be null");
		}
		return texts.stream().map(this::tokenize).toList();
	}
}
