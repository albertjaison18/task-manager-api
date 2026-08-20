package com.example.taskmanager;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc
class TaskManagerApplicationTests {
    @Autowired MockMvc mvc; @Autowired ObjectMapper json;
    @Test void registrationAndTaskLifecycle() throws Exception {
        String auth=mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
          {"name":"Ada","email":"ada@example.com","password":"password123"}
          """)).andExpect(status().isCreated()).andExpect(jsonPath("$.token").isString()).andReturn().getResponse().getContentAsString();
        String token=json.readTree(auth).get("token").asText();
        String task=mvc.perform(post("/api/tasks").header("Authorization","Bearer "+token).contentType(MediaType.APPLICATION_JSON).content("""
          {"title":"Ship API","description":"Add tests","dueDate":"2030-01-01","status":"TODO"}
          """)).andExpect(status().isCreated()).andExpect(jsonPath("$.title").value("Ship API")).andReturn().getResponse().getContentAsString();
        long id=json.readTree(task).get("id").asLong();
        mvc.perform(get("/api/tasks/{id}",id).header("Authorization","Bearer "+token)).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("TODO"));
        mvc.perform(delete("/api/tasks/{id}",id).header("Authorization","Bearer "+token)).andExpect(status().isNoContent());
    }
    @Test void tasksRequireAuthentication() throws Exception { mvc.perform(get("/api/tasks")).andExpect(status().isForbidden()); }
}
