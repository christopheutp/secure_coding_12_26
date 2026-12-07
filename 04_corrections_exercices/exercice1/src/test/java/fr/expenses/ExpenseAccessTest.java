package fr.expenses;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ExpenseAccessTest {
    @Autowired MockMvc mvc;

    @Test
    void anonymousAccessRequiresLogin() throws Exception {
        mvc.perform(get("/expenses/101")).andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "lea", roles = "EMPLOYEE")
    void ownerCanReadReport() throws Exception {
        mvc.perform(get("/expenses/101")).andExpect(status().isOk())
                .andExpect(content().string(containsString("48.50")));
    }

    @Test
    @WithMockUser(username = "lea", roles = "EMPLOYEE")
    void employeeCannotReadOtherReport() throws Exception {
        mvc.perform(get("/expenses/102")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "nicolas", roles = "EMPLOYEE")
    void accessRestrictionAppliesToAllEmployees() throws Exception {
        mvc.perform(get("/expenses/101")).andExpect(status().isForbidden());
        mvc.perform(get("/expenses/102")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "lea", roles = "EMPLOYEE")
    void employeeCannotAccessManagement() throws Exception {
        mvc.perform(get("/management")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "sophie", roles = "MANAGER")
    void managerCanReadReportsAndManagement() throws Exception {
        mvc.perform(get("/management")).andExpect(status().isOk());
        mvc.perform(get("/expenses/101")).andExpect(status().isOk());
        mvc.perform(get("/expenses/102")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "lea", roles = "EMPLOYEE")
    void unknownReportReturnsNotFound() throws Exception {
        mvc.perform(get("/expenses/999")).andExpect(status().isNotFound());
    }
}
