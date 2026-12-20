package com.sirena.ingest;

import java.util.Map;

/**
 * Summary statistics produced by normalizing raw corpus files into JSONL.
 */
public record NormalizationStats(
		Map<String, Integer> writtenBySource,
		Map<String, Integer> skippedBySource,
		int totalWritten,
		int totalSkipped,
		int minBodyLength,
		double avgBodyLength,
		int maxBodyLength
) {
}
