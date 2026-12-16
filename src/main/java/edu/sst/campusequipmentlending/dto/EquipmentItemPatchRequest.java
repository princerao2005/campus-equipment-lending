package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Request payload for partial updates (PATCH) of an equipment item listing.
 * Omitted or explicit null fields are preserved unchanged.
 */
public record EquipmentItemPatchRequest(
		@Pattern(regexp = ".*\\S.*", message = "Asset name must not be blank") @Size(max = 255) String assetName,
		@Pattern(regexp = ".*\\S.*", message = "Description must not be blank") @Size(max = 1000) String description,
		@Size(min = 1, message = "Tags must not be empty when provided") List<@NotBlank(message = "Tag must not be blank") String> tags,
		@Positive(message = "Owner ID must be positive") Long ownerId
) {
}
