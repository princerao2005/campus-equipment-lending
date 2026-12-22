package edu.sst.campusequipmentlending;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CampusEquipmentLendingApiTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private EquipmentItemRepository itemRepository;

	@Autowired
	private LendingDeskProfileRepository profileRepository;

	@BeforeEach
	void cleanDatabase() {
		itemRepository.deleteAll();
		profileRepository.deleteAll();
	}

	@Test
	void fullWalkthroughCrudSearchAndOwnerLookup() throws Exception {
		// Create Media Lab Lending Desk
		String profilePayload = """
				{
				  "deskName": "Media Lab Lending Desk",
				  "email": "media-desk@example.test",
				  "summary": "Camera and audio equipment",
				  "tags": ["media", "audio"]
				}
				""";

		MvcResult profileResult = mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content(profilePayload))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.deskName", is("Media Lab Lending Desk")))
				.andExpect(jsonPath("$.email", is("media-desk@example.test")))
				.andExpect(jsonPath("$.summary", is("Camera and audio equipment")))
				.andExpect(jsonPath("$.tags", containsInAnyOrder("media", "audio")))
				.andReturn();

		JsonNode createdProfile = objectMapper.readTree(profileResult.getResponse().getContentAsString());
		long ownerId = createdProfile.get("id").asLong();

		// Create Camera CAM-014 under that profile
		String itemPayload = """
				{
				  "assetName": "Camera CAM-014",
				  "description": "Mirrorless camera kit with battery and bag",
				  "tags": ["camera", "media"],
				  "ownerId": %d
				}
				""".formatted(ownerId);

		MvcResult itemResult = mockMvc.perform(post("/api/listings")
						.contentType(MediaType.APPLICATION_JSON)
						.content(itemPayload))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.assetName", is("Camera CAM-014")))
				.andExpect(jsonPath("$.description", is("Mirrorless camera kit with battery and bag")))
				.andExpect(jsonPath("$.tags", containsInAnyOrder("camera", "media")))
				.andExpect(jsonPath("$.ownerId", is((int) ownerId)))
				.andReturn();

		long itemId = objectMapper.readTree(itemResult.getResponse().getContentAsString()).get("id").asLong();

		// List and get by ID
		mockMvc.perform(get("/api/profiles"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)));

		mockMvc.perform(get("/api/profiles/{id}", ownerId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.deskName", is("Media Lab Lending Desk")));

		mockMvc.perform(get("/api/listings"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)));

		mockMvc.perform(get("/api/listings/{id}", itemId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.assetName", is("Camera CAM-014")));

		// Mixed-case tag searches
		mockMvc.perform(get("/api/profiles/search").param("tag", "MeDiA"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id", is((int) ownerId)));

		mockMvc.perform(get("/api/listings/search").param("tag", "CAMERA"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id", is((int) itemId)));

		// Search with no matches returns empty array
		mockMvc.perform(get("/api/listings/search").param("tag", "drone"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));

		// Owner lookup returns the listing
		mockMvc.perform(get("/api/listings/by-owner/{ownerId}", ownerId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id", is((int) itemId)));

		// PUT replaces full editable state while preserving ID
		String replaceProfilePayload = """
				{
				  "deskName": "Media Lab Main Desk",
				  "email": "media-desk@example.test",
				  "summary": "Updated summary for media gear",
				  "tags": ["media", "video"]
				}
				""";

		mockMvc.perform(put("/api/profiles/{id}", ownerId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(replaceProfilePayload))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id", is((int) ownerId)))
				.andExpect(jsonPath("$.deskName", is("Media Lab Main Desk")))
				.andExpect(jsonPath("$.summary", is("Updated summary for media gear")))
				.andExpect(jsonPath("$.tags", containsInAnyOrder("media", "video")));

		// PATCH changes only supplied fields and treats explicit null as unchanged
		String patchProfilePayload = """
				{
				  "summary": "Patched media lab summary",
				  "deskName": null
				}
				""";

		mockMvc.perform(patch("/api/profiles/{id}", ownerId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(patchProfilePayload))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id", is((int) ownerId)))
				.andExpect(jsonPath("$.deskName", is("Media Lab Main Desk")))
				.andExpect(jsonPath("$.email", is("media-desk@example.test")))
				.andExpect(jsonPath("$.summary", is("Patched media lab summary")))
				.andExpect(jsonPath("$.tags", containsInAnyOrder("media", "video")));

		// PUT replaces full editable state of listing while preserving ID
		String replaceItemPayload = """
				{
				  "assetName": "Camera CAM-014 Pro",
				  "description": "Mirrorless camera kit with battery, strap, and bag",
				  "tags": ["camera", "4k"],
				  "ownerId": %d
				}
				""".formatted(ownerId);

		mockMvc.perform(put("/api/listings/{id}", itemId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(replaceItemPayload))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id", is((int) itemId)))
				.andExpect(jsonPath("$.assetName", is("Camera CAM-014 Pro")))
				.andExpect(jsonPath("$.tags", containsInAnyOrder("camera", "4k")))
				.andExpect(jsonPath("$.ownerId", is((int) ownerId)));

		// PATCH changes only supplied fields and treats explicit null as unchanged
		String patchItemPayload = """
				{
				  "description": "Mirrorless camera kit with 2 batteries and bag",
				  "assetName": null
				}
				""";

		mockMvc.perform(patch("/api/listings/{id}", itemId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(patchItemPayload))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id", is((int) itemId)))
				.andExpect(jsonPath("$.assetName", is("Camera CAM-014 Pro")))
				.andExpect(jsonPath("$.description", is("Mirrorless camera kit with 2 batteries and bag")))
				.andExpect(jsonPath("$.tags", containsInAnyOrder("camera", "4k")))
				.andExpect(jsonPath("$.ownerId", is((int) ownerId)));
	}

	@Test
	void errorCasesValidationMissingRecordsConflictsAndUnknownOwner() throws Exception {
		// Create initial profile
		String firstProfile = """
				{
				  "deskName": "Engineering Desk",
				  "email": "eng-desk@example.test",
				  "summary": "Oscilloscopes and multimeters",
				  "tags": ["electronics"]
				}
				""";
		MvcResult createdResult = mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content(firstProfile))
				.andExpect(status().isCreated())
				.andReturn();
		long engId = objectMapper.readTree(createdResult.getResponse().getContentAsString()).get("id").asLong();

		// Existing owner with no listings returns empty array
		mockMvc.perform(get("/api/listings/by-owner/{ownerId}", engId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));

		// Duplicate contact email (different case) -> 409 Conflict
		String duplicateEmail = """
				{
				  "deskName": "Another Desk",
				  "email": "ENG-DESK@example.test",
				  "summary": "Duplicate email check",
				  "tags": ["electronics"]
				}
				""";
		mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content(duplicateEmail))
				.andExpect(status().isConflict());

		// Invalid input -> 400 Bad Request
		String invalidProfile = """
				{
				  "deskName": "",
				  "email": "not-an-email",
				  "summary": "Missing name and bad email",
				  "tags": []
				}
				""";
		mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content(invalidProfile))
				.andExpect(status().isBadRequest());

		// Blank search tag -> 400 Bad Request
		mockMvc.perform(get("/api/profiles/search").param("tag", "  "))
				.andExpect(status().isBadRequest());

		// Missing profile -> 404 Not Found
		mockMvc.perform(get("/api/profiles/{id}", 99999))
				.andExpect(status().isNotFound());

		// Missing listing -> 404 Not Found
		mockMvc.perform(get("/api/listings/{id}", 99999))
				.andExpect(status().isNotFound());

		// Unknown owner on create listing -> 404 Not Found
		String itemWithMissingOwner = """
				{
				  "assetName": "Scope-01",
				  "description": "Digital oscilloscope",
				  "tags": ["electronics"],
				  "ownerId": 99999
				}
				""";
		mockMvc.perform(post("/api/listings")
						.contentType(MediaType.APPLICATION_JSON)
						.content(itemWithMissingOwner))
				.andExpect(status().isNotFound());

		// Unknown owner on owner lookup -> 404 Not Found
		mockMvc.perform(get("/api/listings/by-owner/{ownerId}", 99999))
				.andExpect(status().isNotFound());

		// Profile search with no matches returns empty array
		mockMvc.perform(get("/api/profiles/search").param("tag", "nonexistent"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));

		// Invalid listing input -> 400 Bad Request
		String invalidItem = """
				{
				  "assetName": "",
				  "description": "Missing asset name",
				  "tags": ["  "],
				  "ownerId": %d
				}
				""".formatted(engId);
		mockMvc.perform(post("/api/listings")
						.contentType(MediaType.APPLICATION_JSON)
						.content(invalidItem))
				.andExpect(status().isBadRequest());

		// Create second profile to test PUT/PATCH email conflict -> 409 Conflict
		String secondProfile = """
				{
				  "deskName": "Robotics Desk",
				  "email": "robotics@example.test",
				  "summary": "Robotics kits",
				  "tags": ["robotics"]
				}
				""";
		MvcResult secondResult = mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content(secondProfile))
				.andExpect(status().isCreated())
				.andReturn();
		long roboticsId = objectMapper.readTree(secondResult.getResponse().getContentAsString()).get("id").asLong();

		String conflictingPatch = """
				{
				  "email": "ENG-DESK@example.test"
				}
				""";
		mockMvc.perform(patch("/api/profiles/{id}", roboticsId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(conflictingPatch))
				.andExpect(status().isConflict());

		// Blank non-null PATCH field and empty tags -> 400 Bad Request
		mockMvc.perform(patch("/api/profiles/{id}", roboticsId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "deskName": "   ",
								  "tags": []
								}
								"""))
				.andExpect(status().isBadRequest());

		// PUT/PATCH on missing profile or listing -> 404 Not Found
		mockMvc.perform(put("/api/profiles/{id}", 99999)
						.contentType(MediaType.APPLICATION_JSON)
						.content(firstProfile))
				.andExpect(status().isNotFound());
		mockMvc.perform(patch("/api/listings/{id}", 99999)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "description": "Updated"
								}
								"""))
				.andExpect(status().isNotFound());
	}
}
