package com.devconnect.DevConnect;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class DevConnectApiIntegrationTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void developerCrudSearchAndConflictFlow() throws Exception {
        String createPayload = """
                {
                  "name": "Test Dev",
                  "phoneNumber": "9000000001",
                  "email": "testdev1@example.com",
                  "bio": "Java Spring developer",
                  "city": "Pune",
                  "skills": ["Java", "Spring Boot"],
                  "githubUrl": "https://github.com/testdev1",
                  "linkedInUrl": "https://linkedin.com/in/testdev1",
                  "yearsOfExperience": 3.0
                }
                """;

        MvcResult createResult = mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.skills", hasSize(2)))
                .andReturn();

        Long devId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        // Duplicate email -> 409 Conflict
        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Dup Dev",
                                  "phoneNumber": "9000000002",
                                  "email": "TESTDEV1@example.com",
                                  "bio": "Duplicate"
                                }
                                """))
                .andExpect(status().isConflict());

        // GET by ID and unknown ID
        mockMvc.perform(get("/api/v1/developers/{id}", devId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Dev"));

        mockMvc.perform(get("/api/v1/developers/{id}", 999999L))
                .andExpect(status().isNotFound());

        // PUT full update (omits githubUrl -> cleared)
        mockMvc.perform(put("/api/v1/developers/{id}", devId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Test Dev Replaced",
                                  "phoneNumber": "9000000001",
                                  "email": "testdev1@example.com",
                                  "bio": "Replaced bio",
                                  "city": "Hyderabad",
                                  "skills": ["Java", "Docker"],
                                  "yearsOfExperience": 4.5
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Dev Replaced"))
                .andExpect(jsonPath("$.githubUrl").value(nullValue()))
                .andExpect(jsonPath("$.city").value("Hyderabad"));

        // PATCH partial update (updates githubUrl, clears city via explicit null, keeps bio/name)
        mockMvc.perform(patch("/api/v1/developers/{id}", devId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "githubUrl": "https://github.com/patched",
                                  "city": null
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Dev Replaced"))
                .andExpect(jsonPath("$.bio").value("Replaced bio"))
                .andExpect(jsonPath("$.githubUrl").value("https://github.com/patched"))
                .andExpect(jsonPath("$.city").value(nullValue()));

        // Skill search (matching & nonmatching)
        mockMvc.perform(get("/api/v1/developers/search").param("skill", "docker"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem(devId.intValue())));

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "nonexistent-skill-xyz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void projectCrudSearchAndDeveloperRelationshipFlow() throws Exception {
        Long ownerId = createDeveloper("Owner Dev", "9000000010", "owner@example.com");
        Long memberId = createDeveloper("Member Dev", "9000000011", "member@example.com");
        Long idleId = createDeveloper("Idle Dev", "9000000012", "idle@example.com");

        MvcResult projectResult = mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectTitle": "Integration Hub",
                                  "projectDescription": "Connects developers",
                                  "projectOwnerId": %d,
                                  "techStack": ["Java", "PostgreSQL"],
                                  "gitHubUrl": "https://github.com/org/hub",
                                  "members": [
                                    {"developerId": %d, "role": "MEMBER"}
                                  ]
                                }
                                """.formatted(ownerId, memberId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectId").isNumber())
                .andExpect(jsonPath("$.projectOwner.id").value(ownerId))
                .andExpect(jsonPath("$.members", hasSize(1)))
                .andReturn();

        JsonNode createdProject = objectMapper.readTree(projectResult.getResponse().getContentAsString());
        Long projectId = createdProject.get("projectId").asLong();

        // Duplicate project title for same owner -> 409
        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectTitle": "integration hub",
                                  "projectDescription": "Duplicate",
                                  "projectOwnerId": %d
                                }
                                """.formatted(ownerId)))
                .andExpect(status().isConflict());

        // Unknown owner -> 404
        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectTitle": "Missing Owner Project",
                                  "projectDescription": "Invalid owner",
                                  "projectOwnerId": 999999
                                }
                                """))
                .andExpect(status().isNotFound());

        // PUT full update
        mockMvc.perform(put("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectTitle": "Integration Hub v2",
                                  "projectDescription": "Updated description",
                                  "projectOwnerId": %d,
                                  "techStack": ["Java", "Kubernetes"],
                                  "members": [
                                    {"developerId": %d, "role": "ADMIN"}
                                  ]
                                }
                                """.formatted(ownerId, memberId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectTitle").value("Integration Hub v2"))
                .andExpect(jsonPath("$.gitHubUrl").value(nullValue()))
                .andExpect(jsonPath("$.members[0].role").value("ADMIN"));

        // PATCH partial update
        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "gitHubUrl": "https://github.com/org/hub-v2"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectTitle").value("Integration Hub v2"))
                .andExpect(jsonPath("$.gitHubUrl").value("https://github.com/org/hub-v2"))
                .andExpect(jsonPath("$.techStack", hasSize(2)));

        // Search by skill
        mockMvc.perform(get("/api/v1/projects/search").param("skill", "kubernetes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].projectId", hasItem(projectId.intValue())));

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "nonexistent-skill-xyz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Projects by developer ID (both owner and member return the project; idle returns []; unknown -> 404)
        mockMvc.perform(get("/api/v1/projects/developer/{developerId}", ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].projectId", hasItem(projectId.intValue())));

        mockMvc.perform(get("/api/v1/projects/developer/{developerId}", memberId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].projectId", hasItem(projectId.intValue())));

        mockMvc.perform(get("/api/v1/projects/developer/{developerId}", idleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/v1/projects/developer/{developerId}", 999999L))
                .andExpect(status().isNotFound());
    }

    private Long createDeveloper(String name, String phone, String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "%s",
                                  "phoneNumber": "%s",
                                  "email": "%s",
                                  "bio": "Test developer bio"
                                }
                                """.formatted(name, phone, email)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }
}
