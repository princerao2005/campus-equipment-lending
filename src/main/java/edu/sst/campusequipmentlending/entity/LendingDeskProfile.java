package edu.sst.campusequipmentlending.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Persisted profile for a campus lending desk.
 */
@Entity
@Table(name = "lending_desk_profiles")
public class LendingDeskProfile {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "desk_name", nullable = false)
	private String deskName;

	@Column(nullable = false, unique = true)
	private String email;

	@Column(nullable = false, length = 1000)
	private String summary;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "lending_desk_profile_tags", joinColumns = @JoinColumn(name = "profile_id"))
	@Column(name = "tag", nullable = false)
	private Set<String> tags = new LinkedHashSet<>();

	@OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<EquipmentItem> items = new ArrayList<>();

	public LendingDeskProfile() {
	}

	public LendingDeskProfile(String deskName, String email, String summary, Set<String> tags) {
		this.deskName = deskName;
		this.email = email;
		this.summary = summary;
		if (tags != null) {
			this.tags = new LinkedHashSet<>(tags);
		}
	}

	public Long getId() {
		return id;
	}

	public String getDeskName() {
		return deskName;
	}

	public void setDeskName(String deskName) {
		this.deskName = deskName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getSummary() {
		return summary;
	}

	public void setSummary(String summary) {
		this.summary = summary;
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

	public List<EquipmentItem> getItems() {
		return items;
	}
}
