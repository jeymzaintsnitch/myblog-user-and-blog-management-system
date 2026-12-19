package com.taguig.pup;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:myblogtest;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
class ApiIntegrationTest {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void endpointsAndBusinessRules() throws Exception {
        assertThat(json(mvc.perform(get("/api/statuses")).andExpect(status().isOk()).andReturn()).size()).isEqualTo(2);
        assertThat(json(mvc.perform(get("/api/categories")).andExpect(status().isOk()).andReturn()).size()).isGreaterThan(0);
        assertThat(json(mvc.perform(get("/api/tags")).andExpect(status().isOk()).andReturn()).size()).isGreaterThan(0);

        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        long userId = json(mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                .content(""" 
                        {"name":"Ana","email":"ana@example.com","statusId":1}
                        """)).andExpect(status().isCreated()).andReturn()).get("id").asLong();
        long secondUserId = json(mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"Ben","email":"ben@example.com"}
                        """)).andExpect(status().isCreated()).andReturn()).get("id").asLong();
        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"Duplicate","email":"ana@example.com"}
                        """)).andExpect(status().isConflict());
        mvc.perform(get("/api/users/{id}", userId)).andExpect(status().isOk());
        mvc.perform(put("/api/users/{id}", userId).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"Ana Updated","email":"ana@example.com","statusId":1}
                        """)).andExpect(status().isOk());
        assertThat(json(mvc.perform(get("/api/users").param("q", "ANA").param("status_id", "1")
                .param("page", "1")).andExpect(status().isOk()).andReturn()).get("totalItems").asInt()).isEqualTo(1);
        assertThat(json(mvc.perform(get("/api/users/options")).andExpect(status().isOk()).andReturn()).size()).isEqualTo(2);

        mvc.perform(post("/api/blogs").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        JsonNode createdBlog = json(mvc.perform(post("/api/blogs").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"userId":%d,"categoryId":1,"title":"Hello World","description":"Test",
                         "body":"<p>Safe</p><script>alert(1)</script>","tagIds":[1,2]}
                        """.formatted(userId))).andExpect(status().isCreated()).andReturn());
        long blogId = createdBlog.get("id").asLong();
        assertThat(createdBlog.get("body").asText()).doesNotContain("<script>");
        assertThat(createdBlog.get("tags").size()).isEqualTo(2);
        mvc.perform(get("/api/blogs/{id}", blogId)).andExpect(status().isOk());
        assertThat(json(mvc.perform(get("/api/blogs").param("q", "world").param("author_id", Long.toString(userId))
                .param("category_id", "1").param("tag_id", "1").param("page", "1"))
                .andExpect(status().isOk()).andReturn()).get("totalItems").asInt()).isEqualTo(1);
        assertThat(json(mvc.perform(get("/api/users/{id}", userId)).andReturn()).get("blogCount").asInt()).isEqualTo(1);
        JsonNode updatedBlog = json(mvc.perform(put("/api/blogs/{id}", blogId).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"userId":%d,"title":"Updated","body":"<p>New</p>","tagIds":[2]}
                        """.formatted(userId))).andExpect(status().isOk()).andReturn());
        assertThat(updatedBlog.get("tags").size()).isEqualTo(1);

        mvc.perform(get("/api/blogs/{id}/comments", blogId)).andExpect(status().isOk());
        long commentId = json(mvc.perform(post("/api/blogs/{id}/comments", blogId)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"userId":%d,"body":"First comment"}
                        """.formatted(secondUserId))).andExpect(status().isCreated()).andReturn()).get("id").asLong();
        assertThat(json(mvc.perform(get("/api/blogs/{id}/comments", blogId))
                .andExpect(status().isOk()).andReturn()).size()).isEqualTo(1);
        mvc.perform(delete("/api/comments/{id}", commentId)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/comments/{id}", commentId)).andExpect(status().isNotFound());

        mvc.perform(delete("/api/blogs/{id}", blogId)).andExpect(status().isNoContent());
        mvc.perform(get("/api/blogs/{id}", blogId)).andExpect(status().isNotFound());
        assertThat(json(mvc.perform(get("/api/trash/blogs")).andExpect(status().isOk()).andReturn()).size()).isEqualTo(1);
        mvc.perform(post("/api/trash/blogs/{id}/restore", blogId)).andExpect(status().isOk());
        mvc.perform(delete("/api/blogs/{id}", blogId)).andExpect(status().isNoContent());

        mvc.perform(delete("/api/users/{id}", userId)).andExpect(status().isNoContent());
        mvc.perform(get("/api/users/{id}", userId)).andExpect(status().isNotFound());
        assertThat(json(mvc.perform(get("/api/trash/users")).andExpect(status().isOk()).andReturn()).size()).isEqualTo(1);
        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"Taken","email":"ana@example.com"}
                        """)).andExpect(status().isConflict());
        mvc.perform(post("/api/trash/users/{id}/restore", userId)).andExpect(status().isOk());
        mvc.perform(delete("/api/users/{id}", userId)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/trash/blogs/{id}", blogId)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/trash/users/{id}", userId)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/trash/users/{id}", userId)).andExpect(status().isNotFound());
    }

    @Test
    void validationAndPagination() throws Exception {
        JsonNode invalid = json(mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"","email":"invalid"}
                        """)).andExpect(status().isBadRequest()).andReturn());
        assertThat(invalid.get("errors").has("name")).isTrue();
        assertThat(invalid.get("errors").has("email")).isTrue();
        mvc.perform(get("/api/users").param("page", "0")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/blogs").param("page", "0")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/blogs").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"userId":999999,"title":"Title","body":"<p>Body</p>"}
                        """)).andExpect(status().isBadRequest());

        for (int i = 0; i < 11; i++) {
            mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"name":"Paging User","email":"page%d@example.com"}
                            """.formatted(i))).andExpect(status().isCreated());
        }
        JsonNode first = json(mvc.perform(get("/api/users").param("q", "Paging").param("page", "1"))
                .andExpect(status().isOk()).andReturn());
        JsonNode second = json(mvc.perform(get("/api/users").param("q", "Paging").param("page", "2"))
                .andExpect(status().isOk()).andReturn());
        assertThat(first.get("items").size()).isEqualTo(10);
        assertThat(second.get("items").size()).isEqualTo(1);
        assertThat(first.get("totalPages").asInt()).isEqualTo(2);
        assertThat(second.get("totalItems").asInt()).isEqualTo(11);
    }

    @Test
    void invalidTagAndCascadeDeletion() throws Exception {
        long userId = json(mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"Owner","email":"owner@example.com"}
                        """)).andExpect(status().isCreated()).andReturn()).get("id").asLong();
        mvc.perform(post("/api/blogs").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"userId":%d,"title":"Bad tags","body":"<p>Body</p>","tagIds":[null]}
                        """.formatted(userId))).andExpect(status().isBadRequest());
        long blogId = json(mvc.perform(post("/api/blogs").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"userId":%d,"title":"Cascade","body":"<h2>Heading</h2><p>Body</p>","tagIds":[1]}
                        """.formatted(userId))).andExpect(status().isCreated()).andReturn()).get("id").asLong();
        mvc.perform(post("/api/blogs/{id}/comments", blogId).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"userId":%d,"body":"Comment"}
                        """.formatted(userId))).andExpect(status().isCreated());
        mvc.perform(delete("/api/users/{id}", userId)).andExpect(status().isNoContent());
        assertThat(json(mvc.perform(get("/api/blogs/{id}", blogId)).andExpect(status().isOk()).andReturn())
                .get("author").get("name").asText()).isEqualTo("Owner");
        mvc.perform(delete("/api/blogs/{id}", blogId)).andExpect(status().isNoContent());
        assertThat(json(mvc.perform(post("/api/trash/blogs/{id}/restore", blogId))
                .andExpect(status().isOk()).andReturn()).get("body").asText()).contains("<h2>Heading</h2>");
        mvc.perform(delete("/api/trash/users/{id}", userId)).andExpect(status().isNoContent());
        mvc.perform(get("/api/blogs/{id}", blogId)).andExpect(status().isNotFound());
    }

    private JsonNode json(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsByteArray());
    }
}
