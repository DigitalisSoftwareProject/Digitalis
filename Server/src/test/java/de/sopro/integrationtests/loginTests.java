package de.sopro.integrationtests;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@SpringBootTest
@AutoConfigureMockMvc
public class loginTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void validUserLogin() throws Exception {
        // String loginData = """
        // {"username": "user", "password": "password"}
        // """;

        mockMvc.perform(MockMvcRequestBuilders.post("/login")
                .param("username", "user").param("password", "password").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/user/home"));
    }

    @Test
    public void invalidUserLogin() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/login")
                .param("username", "user").param("password", "WRONGpassword").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    public void unauthorizedRequest() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/user/home").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    public void registerAndThenLogin() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/register")
                .param("firstname", "TestVorname")
                .param("lastname", "TestNachname")
                .param("address", "TestAdresse")
                .param("birthdate", "2025-01-01")
                .param("username", "TestUsername")
                .param("password", "TestPasswort")
                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(MockMvcRequestBuilders.post("/login")
                .param("username", "TestUsername")
                .param("password", "TestPasswort")
                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/user/home"));
    }

    @Test
    public void incorrectRegister() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/register")
                .param("firstname", "TestVorname")
                .param("lastname", "TestNachname")
                .param("address", "TestAdresse")
                .param("birthdate", "NOT-A-VALID-DATE")
                .param("username", "TestUsername")
                .param("password", "TestPasswort")
                .with(csrf()))
                .andExpect(status().isBadRequest());
        // .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    public void testMockUser() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/user/home").with(csrf()))
                .andExpect(status().isOk());
    }
}
