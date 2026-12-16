package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Request payload for full replacement (PUT) of a lending desk profile.
 */
public record LendingDeskProfileReplaceRequest(
		@NotBlank(message = "Desk name is required") @Size(max = 255) String deskName,
		@NotBlank(message = "Contact email is required") @Email(message = "Contact email must be valid") @Size(max = 255) String email,
		@NotBlank(message = "Summary is required") @Size(max = 1000) String summary,
		@NotEmpty(message = "At least one tag is required") List<@NotBlank(message = "Tag must not be blank") String> tags
) {
}
