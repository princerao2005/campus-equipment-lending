package edu.sst.campusequipmentlending.service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Shared tag normalization and validation helpers for service classes.
 */
final class TagNormalizer {

	private TagNormalizer() {
	}

	static Set<String> normalizeTags(List<String> tags) {
		Set<String> normalized = new LinkedHashSet<>();
		for (String tag : tags) {
			normalized.add(tag.trim());
		}
		return normalized;
	}

	static String normalizeSearchTag(String tag) {
		if (tag == null || tag.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Query parameter 'tag' must not be blank");
		}
		return tag.trim();
	}
}
