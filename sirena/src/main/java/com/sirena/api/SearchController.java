package com.sirena.api;

import com.sirena.service.SearchService;
import com.sirena.service.StatsService;
import com.sirena.service.SuggestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST API routes for Sirena search, autocomplete, and system stats.
 * Scaffold only: endpoints return 501 Not Implemented until business logic is added.
 */
@RestController
@RequestMapping("/api")
public class SearchController {

	private final SearchService searchService;
	private final SuggestService suggestService;
	private final StatsService statsService;

	public SearchController(
			SearchService searchService,
			SuggestService suggestService,
			StatsService statsService) {
		this.searchService = searchService;
		this.suggestService = suggestService;
		this.statsService = statsService;
	}

	@GetMapping("/search")
	public ResponseEntity<Void> search(
			@RequestParam(name = "q", required = false) String query,
			@RequestParam(name = "page", defaultValue = "0") int page,
			@RequestParam(name = "size", defaultValue = "10") int size) {
		return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
	}

	@GetMapping("/suggest")
	public ResponseEntity<Void> suggest(
			@RequestParam(name = "q", required = false) String prefix) {
		return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
	}

	@GetMapping("/stats")
	public ResponseEntity<Void> stats() {
		return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
	}
}
