package com.sirena.tokenizer;

import com.sirena.model.Token;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Pure Java tokenizer implementing HTML/markup stripping, Unicode/case normalization,
 * uppercase/numeric identifier preservation (e.g., {@code ERR-404}, {@code MAX_RETRIES}),
 * stop-word filtering, Porter stemming, and 0-based positional tracking.
 *
 * <p>Removed stop words still advance the 0-based position counter so exact phrase
 * matching in the positional inverted index preserves true word gaps
 * (e.g., {@code "state of the art"} -> {@code state@0}, {@code art@3}).
 */
@Component
public class StandardTokenizer implements Tokenizer {

	private static final Pattern IDENTIFIER_PATTERN =
			Pattern.compile("\\b[A-Z0-9]+(?:[_\\-][A-Z0-9]+)+\\b");

	private static final Pattern TOKEN_SCAN_PATTERN =
			Pattern.compile("\\b[A-Z0-9]+(?:[_\\-][A-Z0-9]+)+\\b|[A-Za-z0-9]+");

	private final Set<String> stopWords;
	private final boolean enableStemming;
	private final PorterStemmer stemmer;

	public StandardTokenizer() {
		this(StopWords.ENGLISH, true);
	}

	public StandardTokenizer(Set<String> stopWords, boolean enableStemming) {
		this.stopWords = Set.copyOf(stopWords);
		this.enableStemming = enableStemming;
		this.stemmer = new PorterStemmer();
	}

	@Override
	public List<Token> tokenize(String text) {
		if (text == null || text.isBlank()) {
			return List.of();
		}

		String stripped = HtmlStripper.strip(text);
		String normalized = Normalizer.normalize(stripped, Normalizer.Form.NFKC);

		List<Token> tokens = new ArrayList<>();
		Matcher matcher = TOKEN_SCAN_PATTERN.matcher(normalized);
		int position = 0;

		while (matcher.find()) {
			String rawToken = matcher.group();
			if (IDENTIFIER_PATTERN.matcher(rawToken).matches()) {
				String ident = rawToken.toLowerCase(Locale.ROOT);
				tokens.add(new Token(ident, position));
				position++;
				continue;
			}

			String lower = rawToken.toLowerCase(Locale.ROOT);
			if (stopWords.contains(lower)) {
				// Advance position to preserve word-gap distances for exact phrase queries
				position++;
				continue;
			}

			String term = enableStemming ? stemmer.stem(lower) : lower;
			if (!term.isBlank()) {
				tokens.add(new Token(term, position));
			}
			position++;
		}

		return List.copyOf(tokens);
	}
}
