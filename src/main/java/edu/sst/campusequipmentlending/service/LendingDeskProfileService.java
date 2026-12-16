package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileReplaceRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Business logic and DTO mapping for {@link LendingDeskProfile}.
 */
@Service
public class LendingDeskProfileService {

	private final LendingDeskProfileRepository profileRepository;

	public LendingDeskProfileService(LendingDeskProfileRepository profileRepository) {
		this.profileRepository = profileRepository;
	}

	@Transactional
	public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest request) {
		String normalizedEmail = request.email().trim();
		ensureEmailAvailable(normalizedEmail, null);

		LendingDeskProfile profile = new LendingDeskProfile(
				request.deskName().trim(),
				normalizedEmail,
				request.summary().trim(),
				TagNormalizer.normalizeTags(request.tags())
		);
		return toResponse(profileRepository.save(profile));
	}

	@Transactional(readOnly = true)
	public List<LendingDeskProfileResponse> findAll() {
		return profileRepository.findAll().stream()
				.map(this::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public LendingDeskProfileResponse findById(Long id) {
		return toResponse(loadProfile(id));
	}

	@Transactional
	public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest request) {
		LendingDeskProfile profile = loadProfile(id);
		String normalizedEmail = request.email().trim();
		ensureEmailAvailable(normalizedEmail, id);

		profile.setDeskName(request.deskName().trim());
		profile.setEmail(normalizedEmail);
		profile.setSummary(request.summary().trim());
		profile.setTags(TagNormalizer.normalizeTags(request.tags()));
		return toResponse(profileRepository.save(profile));
	}

	@Transactional
	public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest request) {
		LendingDeskProfile profile = loadProfile(id);

		if (request.deskName() != null) {
			profile.setDeskName(request.deskName().trim());
		}
		if (request.email() != null) {
			String normalizedEmail = request.email().trim();
			ensureEmailAvailable(normalizedEmail, id);
			profile.setEmail(normalizedEmail);
		}
		if (request.summary() != null) {
			profile.setSummary(request.summary().trim());
		}
		if (request.tags() != null) {
			profile.setTags(TagNormalizer.normalizeTags(request.tags()));
		}
		return toResponse(profileRepository.save(profile));
	}

	@Transactional(readOnly = true)
	public List<LendingDeskProfileResponse> searchByTag(String tag) {
		String normalizedTag = TagNormalizer.normalizeSearchTag(tag);
		return profileRepository.findDistinctByTag(normalizedTag).stream()
				.map(this::toResponse)
				.toList();
	}

	private LendingDeskProfile loadProfile(Long id) {
		return profileRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "Lending desk profile not found: " + id));
	}

	private void ensureEmailAvailable(String email, Long currentProfileId) {
		profileRepository.findByEmailIgnoreCase(email)
				.filter(existing -> !existing.getId().equals(currentProfileId))
				.ifPresent(existing -> {
					throw new ResponseStatusException(
							HttpStatus.CONFLICT, "Contact email already in use: " + email);
				});
	}

	private LendingDeskProfileResponse toResponse(LendingDeskProfile profile) {
		return new LendingDeskProfileResponse(
				profile.getId(),
				profile.getDeskName(),
				profile.getEmail(),
				profile.getSummary(),
				List.copyOf(profile.getTags())
		);
	}
}
