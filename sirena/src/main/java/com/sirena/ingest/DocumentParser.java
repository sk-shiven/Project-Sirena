package com.sirena.ingest;

import com.sirena.model.Document;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * Contract for parsing and normalizing a static corpus source into unified documents.
 */
public interface DocumentParser {

	/**
	 * Canonical source identifier (e.g., {@code wikipedia}, {@code openalex}, {@code internet_archive}).
	 */
	String source();

	/**
	 * Subdirectory name under the raw data root where this source's files reside.
	 */
	String rawSubdirectory();

	/**
	 * Discovers candidate input files for this source inside {@code sourceDir}.
	 */
	List<Path> discoverFiles(Path sourceDir) throws IOException;

	/**
	 * Parses a single raw file into a normalized {@link Document}, or {@link Optional#empty()}
	 * if the file is malformed, incomplete, or missing required fields.
	 */
	Optional<Document> parse(Path file);
}
