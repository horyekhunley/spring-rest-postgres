package tech.mahbub.restapi.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest
@AutoConfigureMockMvc
class PersonPostgresTest {
    @Container static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");
    @DynamicPropertySource static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }
    @Autowired MockMvc mvc;

    @Test void crudAndActivity() throws Exception {
        mvc.perform(post("/api/v1/person").contentType("application/json").content("{\"name\":\" \"}"))
            .andExpect(status().isBadRequest());
        String body = mvc.perform(post("/api/v1/person").contentType("application/json").content("{\"name\":\"Ada\"}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("Ada"))
            .andReturn().getResponse().getContentAsString();
        String id = com.fasterxml.jackson.databind.json.JsonMapper.builder().build()
            .readTree(body).get("id").asText();
        mvc.perform(put("/api/v1/person/" + id).contentType("application/json").content("{\"name\":\"Grace\"}"))
            .andExpect(status().isOk());
        mvc.perform(delete("/api/v1/person/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/person/" + id)).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/analytics/person-activity?days=1"))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].created").value(1))
            .andExpect(jsonPath("$[0].updated").value(1)).andExpect(jsonPath("$[0].deleted").value(1));
        mvc.perform(get("/api/v1/analytics/person-activity?days=366")).andExpect(status().isBadRequest());
    }
}
