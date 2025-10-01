package de.sopro.integrationtests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import de.sopro.repository.FormRepository;
import de.sopro.model.Form;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@SpringBootTest
@AutoConfigureMockMvc
public class UserFormTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FormRepository formRepository;

    // @BeforeEach
    // public void clearDatabase() {
    // formRepository.deleteAll();
    // }

    @Test
    @DisplayName("TestNr 7 - The user chooses a form and opens it to fill it out")
    @WithMockUser(username = "user", roles = "USER")
    public void userOpensForm() throws Exception {
        // System.out.println("TEST123");
        formRepository.save(new Form("BESCHREIBUNG", "FORMULARNAME7"));

        mockMvc.perform(MockMvcRequestBuilders.get("/user/meldeformulare/FORMULARNAME7").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("FORMULARNAME")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Pflichtfelder")));
        // testing that it is not a error message
    }

    @Test
    @DisplayName("TestNr 6 - The user opens the list of forms")
    @WithMockUser(username = "user", roles = "USER")
    public void testFormList() throws Exception {
        formRepository.save(new Form("BESCHREIBUNG", "FORMULARNAME6"));

        mockMvc.perform(MockMvcRequestBuilders.get("/user/meldeformulare").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("FORMULARNAME6")));
    }

    @Test
    public void testDatabase() throws Exception {

        formRepository.save(new Form("BESCHREIBUNG", "FORMULARNAME"));
        Optional<Form> formOptional = formRepository.findByName("FORMULARNAME");

        assertTrue(formOptional.isPresent());
        if (formOptional.isPresent()) {
            assertEquals(formOptional.get().getDescription(), "BESCHREIBUNG");
        }
    }
}
