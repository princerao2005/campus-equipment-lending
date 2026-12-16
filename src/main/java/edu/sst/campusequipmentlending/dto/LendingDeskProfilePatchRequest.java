package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Request payload for partial updates (PATCH) of a lending desk profile.
 * Omitted or explicit null fields are preserved unchanged.
 */
public record LendingDeskProfilePatchRequest(
		@Pattern(regexp = ".*\\S.*", message = "Desk name must not be blank") @Size(max = 255) String deskName,
		@Pattern(regexp = ".*\\S.*", message = "Contact email must not be blank") @Email(message = "Contact email must be valid") @Size(max = 255) String email,
		@Pattern(regexp = ".*\\S.*", message = "Summary must not be blank") @Size(max = 1000) String summary,
		@Size(min = 1, message = "Tags must not be empty when provided") List<@NotBlank(message = "Tag must not be blank") String> tags
) {
}
