package edu.sst.campusequipmentlending.dto;

import java.util.List;

/**
 * Response representation of a lending desk profile.
 */
public record LendingDeskProfileResponse(
		Long id,
		String deskName,
		String email,
		String summary,
		List<String> tags
) {
}
