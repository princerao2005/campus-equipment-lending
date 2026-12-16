package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Business logic and DTO mapping for {@link EquipmentItem}.
 */
@Service
public class EquipmentItemService {

	private final EquipmentItemRepository itemRepository;
	private final LendingDeskProfileRepository profileRepository;

	public EquipmentItemService(
			EquipmentItemRepository itemRepository,
			LendingDeskProfileRepository profileRepository
	) {
		this.itemRepository = itemRepository;
		this.profileRepository = profileRepository;
	}

	@Transactional
	public EquipmentItemResponse create(EquipmentItemCreateRequest request) {
		LendingDeskProfile owner = loadOwner(request.ownerId());
		EquipmentItem item = new EquipmentItem(
				request.assetName().trim(),
				request.description().trim(),
				TagNormalizer.normalizeTags(request.tags()),
				owner
		);
		return toResponse(itemRepository.save(item));
	}

	@Transactional(readOnly = true)
	public List<EquipmentItemResponse> findAll() {
		return itemRepository.findAll().stream()
				.map(this::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public EquipmentItemResponse findById(Long id) {
		return toResponse(loadItem(id));
	}

	@Transactional
	public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest request) {
		EquipmentItem item = loadItem(id);
		LendingDeskProfile owner = loadOwner(request.ownerId());

		item.setAssetName(request.assetName().trim());
		item.setDescription(request.description().trim());
		item.setTags(TagNormalizer.normalizeTags(request.tags()));
		item.setOwner(owner);
		return toResponse(itemRepository.save(item));
	}

	@Transactional
	public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest request) {
		EquipmentItem item = loadItem(id);

		if (request.assetName() != null) {
			item.setAssetName(request.assetName().trim());
		}
		if (request.description() != null) {
			item.setDescription(request.description().trim());
		}
		if (request.tags() != null) {
			item.setTags(TagNormalizer.normalizeTags(request.tags()));
		}
		if (request.ownerId() != null) {
			item.setOwner(loadOwner(request.ownerId()));
		}
		return toResponse(itemRepository.save(item));
	}

	@Transactional(readOnly = true)
	public List<EquipmentItemResponse> searchByTag(String tag) {
		String normalizedTag = TagNormalizer.normalizeSearchTag(tag);
		return itemRepository.findDistinctByTag(normalizedTag).stream()
				.map(this::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public List<EquipmentItemResponse> findByOwnerId(Long ownerId) {
		if (!profileRepository.existsById(ownerId)) {
			throw new ResponseStatusException(
					HttpStatus.NOT_FOUND, "Lending desk profile not found: " + ownerId);
		}
		return itemRepository.findByOwner_Id(ownerId).stream()
				.map(this::toResponse)
				.toList();
	}

	private EquipmentItem loadItem(Long id) {
		return itemRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "Equipment item not found: " + id));
	}

	private LendingDeskProfile loadOwner(Long ownerId) {
		return profileRepository.findById(ownerId)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "Lending desk profile not found: " + ownerId));
	}

	private EquipmentItemResponse toResponse(EquipmentItem item) {
		return new EquipmentItemResponse(
				item.getId(),
				item.getAssetName(),
				item.getDescription(),
				List.copyOf(item.getTags()),
				item.getOwner().getId()
		);
	}
}
