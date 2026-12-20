package com.sirena.tokenizer;

import com.sirena.model.Token;
import java.util.List;

/**
 * Contract for pure Java text normalization, tokenization, stop-word removal, and position tracking.
 */
public interface Tokenizer {

	List<Token> tokenize(String text);
}
