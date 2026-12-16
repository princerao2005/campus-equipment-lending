package edu.sst.campusequipmentlending.dto;

import java.util.List;

/**
 * Response representation of an equipment item listing.
 */
public record EquipmentItemResponse(
		Long id,
		String assetName,
		String description,
		List<String> tags,
		Long ownerId
) {
}
