package com.example.roadmap;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "app.ai.enabled=false"
})
@AutoConfigureMockMvc
class AnalysisControllerTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private String body(Object o) throws Exception {
        return json.writeValueAsString(o);
    }

    @Test
    void createsAndFetchesAnAnalysis() throws Exception {
        String request = body(Map.of(
                "candidateName", "Asha",
                "targetRole", "Java Backend Developer",
                "skills", List.of("java", "springboot", "mysql"),
                "weeklyHours", 10,
                "durationWeeks", 12));

        String created = mvc.perform(post("/api/analyses").contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/analyses/")))
                .andExpect(jsonPath("$.readinessScore", greaterThan(0)))
                .andExpect(jsonPath("$.matchedSkills", hasItem("Spring Boot")))
                .andExpect(jsonPath("$.generatedBy").value("RULES"))
                .andExpect(jsonPath("$.roadmap.weeks[0].weekNumber").value(1))
                .andReturn().getResponse().getContentAsString();

        long id = json.readTree(created).get("id").asLong();

        mvc.perform(get("/api/analyses/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.candidateName").value("Asha"))
                .andExpect(jsonPath("$.roadmap.weeks[0].topics").isNotEmpty());

        mvc.perform(get("/api/analyses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].targetRole").value("Java Backend Developer"));
    }

    @Test
    void rejectsInvalidInput() throws Exception {
        String bad = body(Map.of(
                "candidateName", "",
                "targetRole", "Java Backend Developer",
                "skills", List.of(),
                "weeklyHours", 0,
                "durationWeeks", 12));
        mvc.perform(post("/api/analyses").contentType(MediaType.APPLICATION_JSON).content(bad))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsUnknownRole() throws Exception {
        String bad = body(Map.of(
                "candidateName", "Asha",
                "targetRole", "Astronaut",
                "skills", List.of("java"),
                "weeklyHours", 10,
                "durationWeeks", 8));
        mvc.perform(post("/api/analyses").contentType(MediaType.APPLICATION_JSON).content(bad))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("Unknown target role")));
    }

    @Test
    void returns404ForMissingAnalysis() throws Exception {
        mvc.perform(get("/api/analyses/999999")).andExpect(status().isNotFound());
    }

    @Test
    void listsRoles() throws Exception {
        mvc.perform(get("/api/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", hasItem("Java Backend Developer")));
    }
}
