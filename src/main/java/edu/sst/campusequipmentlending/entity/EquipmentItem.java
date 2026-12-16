package edu.sst.campusequipmentlending.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Persisted physical equipment unit managed by a campus lending desk.
 */
@Entity
@Table(name = "equipment_items")
public class EquipmentItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "asset_name", nullable = false)
	private String assetName;

	@Column(nullable = false, length = 1000)
	private String description;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "equipment_item_tags", joinColumns = @JoinColumn(name = "item_id"))
	@Column(name = "tag", nullable = false)
	private Set<String> tags = new LinkedHashSet<>();

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "owner_id", nullable = false)
	private LendingDeskProfile owner;

	public EquipmentItem() {
	}

	public EquipmentItem(String assetName, String description, Set<String> tags, LendingDeskProfile owner) {
		this.assetName = assetName;
		this.description = description;
		if (tags != null) {
			this.tags = new LinkedHashSet<>(tags);
		}
		this.owner = owner;
	}

	public Long getId() {
		return id;
	}

	public String getAssetName() {
		return assetName;
	}

	public void setAssetName(String assetName) {
		this.assetName = assetName;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Set<String> getTags() {
		return tags;
	}

	public void setTags(Set<String> tags) {
		this.tags.clear();
		if (tags != null) {
			this.tags.addAll(tags);
		}
	}

	public LendingDeskProfile getOwner() {
		return owner;
	}

	public void setOwner(LendingDeskProfile owner) {
		this.owner = owner;
	}
}
