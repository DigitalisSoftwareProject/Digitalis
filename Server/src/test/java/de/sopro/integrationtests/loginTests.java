package de.sopro.integrationtests;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class loginTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void validUserLogin() throws Exception {
        String loginData = "{'username': 'user', 'password': password}";

        mockMvc.perform(MockMvcRequestBuilders.post("/login")
                .contentType("application/json")
                .content(loginData))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/user/home"));
        // .andExpect();
    }
}
