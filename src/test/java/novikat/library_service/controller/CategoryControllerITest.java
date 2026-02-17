/*
package novikat.library_service.controllers;

import novikat.library_service.ContainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_CLASS;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = ContainersConfiguration.class)
@Sql(scripts = "/testdata.sql", executionPhase = BEFORE_TEST_CLASS)
public class CategoryControllerITest {
    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();}


    @Test
    void findAll() throws Exception {
        this.mockMvc
                .perform(get("/category/all"))
                .andExpectAll(
                    status().isOk(),
                        content().contentType(MediaType.APPLICATION_JSON),
                        content().json("""
                                [
                                    {"id": "ccc2c202-38e3-494f-bee6-dbf306250dea", "name": "novel"},
                                    {"id": "79ddeb98-bc02-4c13-ac61-3756cf1d2c60", "name": "romance"}
                                ]
                                """)
                );
    }

    @Test
    @Transactional
    void create() throws Exception {
        this.mockMvc.perform(post("/category")
                .param("name", "fantasy")
                .with(jwt().authorities(List.of(new SimpleGrantedAuthority("ROLE_ADMIN")))))
                .andExpectAll(
                        status().isOk(),
                        content().contentType(MediaType.APPLICATION_JSON),
                        jsonPath("id").isNotEmpty(),
                        jsonPath("name").value("fantasy"));
    }

    @Test
    @Transactional
    void update() throws Exception {
        this.mockMvc.perform(put("/category")
                        .with(jwt().authorities(List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                    {
                                        "id": "79ddeb98-bc02-4c13-ac61-3756cf1d2c60",
                                        "name": "drama"
                                    }
                                """))
                .andExpectAll(
                        status().isOk(),
                        content().contentType(MediaType.APPLICATION_JSON),
                        content().json("""
                                {
                                    "id": "79ddeb98-bc02-4c13-ac61-3756cf1d2c60",
                                    "name": "drama"
                                }
                                """)
                );
    }

    @Test
    @Transactional
    void delete() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.delete("/category")
                .with(jwt().authorities(List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .param("id", "ccc2c202-38e3-494f-bee6-dbf306250dea"))
                .andExpect(status().isOk());
    }
}
*/
