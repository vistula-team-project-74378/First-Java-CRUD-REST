package pl.vistula.crud;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CustomerRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void infoEndpointReturnsMetadata() throws Exception {
        mockMvc.perform(get("/api/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value("74378"))
                .andExpect(jsonPath("$.applicationName").value("First Java CRUD REST"))
                .andExpect(jsonPath("$.version").value("1.0.0"));
    }

    @Test
    void fullCrudLifecycleAndFilteringWork() throws Exception {
        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3))));

        mockMvc.perform(get("/api/customers").param("name", "John"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("John"));

        String createPayload = """
                {
                  "firstName": "Maria",
                  "lastName": "Wisniewska",
                  "email": "maria.w@example.com"
                }
                """;

        MvcResult createdResult = mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/customers/")))
                .andExpect(jsonPath("$.firstName").value("Maria"))
                .andReturn();

        JsonNode createdJson = objectMapper.readTree(createdResult.getResponse().getContentAsString());
        long createdId = createdJson.get("id").asLong();

        mockMvc.perform(get("/api/customers/{id}", createdId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("maria.w@example.com"));

        String updatePayload = """
                {
                  "firstName": "Maria",
                  "lastName": "Kaminska",
                  "email": "maria.k@example.com"
                }
                """;

        mockMvc.perform(put("/api/customers/{id}", createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Kaminska"));

        mockMvc.perform(delete("/api/customers/{id}", createdId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/customers/{id}", createdId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void validationAndNotFoundReturnProperErrorCodes() throws Exception {
        String invalidPayload = """
                {
                  "firstName": "",
                  "lastName": "Test",
                  "email": "not-an-email"
                }
                """;

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.firstName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists());

        mockMvc.perform(get("/api/customers/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void webGuiAndRestApiShareSameData() throws Exception {
        mockMvc.perform(post("/customers")
                        .param("firstName", "Tomasz")
                        .param("lastName", "Lewandowski")
                        .param("email", "tomasz.l@example.com"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/api/customers").param("name", "Tomasz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("tomasz.l@example.com"));
    }
}
