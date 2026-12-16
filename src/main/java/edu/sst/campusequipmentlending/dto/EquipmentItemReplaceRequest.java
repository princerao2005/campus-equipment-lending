package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Request payload for full replacement (PUT) of an equipment item listing.
 */
public record EquipmentItemReplaceRequest(
		@NotBlank(message = "Asset name is required") @Size(max = 255) String assetName,
		@NotBlank(message = "Description is required") @Size(max = 1000) String description,
		@NotEmpty(message = "At least one tag is required") List<@NotBlank(message = "Tag must not be blank") String> tags,
		@NotNull(message = "Owner ID is required") @Positive(message = "Owner ID must be positive") Long ownerId
) {
}
