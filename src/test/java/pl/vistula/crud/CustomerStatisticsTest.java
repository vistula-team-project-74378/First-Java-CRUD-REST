package pl.vistula.crud;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pl.vistula.crud.customer.CustomerRepository;

@SpringBootTest
@AutoConfigureMockMvc
class CustomerStatisticsTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository repository;

    @Test
    void statisticsEndpointReturnsDynamicCountAndContributorId() throws Exception {
        long initialCount = repository.count();

        mockMvc.perform(get("/api/customers/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCustomers").value(initialCount))
                .andExpect(jsonPath("$.contributorStudentId").value("72564"));

        String payload = """
                {
                  "firstName": "Ewa",
                  "lastName": "Mazur",
                  "email": "ewa.mazur.stats@example.com"
                }
                """;

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/customers/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCustomers").value(initialCount + 1))
                .andExpect(jsonPath("$.contributorStudentId").value("72564"));
    }
}
