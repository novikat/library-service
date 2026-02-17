/*
package novikat.library_service.controllers;

import novikat.library_service.ContainersConfiguration;
import novikat.library_service.clients.FileLoadClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.shaded.org.hamcrest.Matchers;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_CLASS;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = ContainersConfiguration.class)
@Sql(scripts = "/testdata.sql", executionPhase = BEFORE_TEST_CLASS)
@ExtendWith(MockitoExtension.class)
public class BookControllerITest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;
    @MockitoBean
    private FileLoadClient fileLoadClient;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();}

    @Test
    @Transactional
    void create() throws Exception {
        this.mockMvc.perform(post("/book")
                .with(jwt().authorities(List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "title": "Fahrenheit 451",
                            "authors": ["4b1770b6-ce0c-4ec6-bc10-f87bb9d9b9e6"],
                            "categories": ["ccc2c202-38e3-494f-bee6-dbf306250dea"]
                        }
                        """)
                )
                .andExpectAll(
                        status().isOk(),
                        content().contentType(MediaType.APPLICATION_JSON),
                        jsonPath("id").isNotEmpty(),
                        jsonPath("title").value("Fahrenheit 451"),
                        jsonPath("authors").isArray(),
                        jsonPath("authors.length()").value(1),
                        jsonPath("authors[0].id").value("4b1770b6-ce0c-4ec6-bc10-f87bb9d9b9e6"),
                        jsonPath("categories.length()").value(1),
                        jsonPath("categories[0].id").value("ccc2c202-38e3-494f-bee6-dbf306250dea")
                );
    }

    @Test
    @Transactional
    void update() throws Exception {
        this.mockMvc.perform(put("/book")
                .with(jwt().authorities(List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "id": "b85498c5-a021-46bf-a020-72d511ac56da",
                            "title": "New title",
                            "authors": ["4b1770b6-ce0c-4ec6-bc10-f87bb9d9b9e6", "c598bb64-9368-447f-92a5-3d157c6b61da"],
                            "categories": []
                        }
                        """))
                .andExpectAll(
                        status().isOk(),
                        content().contentType(MediaType.APPLICATION_JSON),
                        jsonPath("id").value("b85498c5-a021-46bf-a020-72d511ac56da"),
                        jsonPath("title").value("New title"),
                        jsonPath("authors").isArray(),
                        jsonPath("authors.length()").value(2),
                        jsonPath("categories").isArray(),
                        jsonPath("categories").isEmpty()
                );
    }

    @Test
    @Transactional
    void deleteBook() throws Exception {
        doNothing().when(this.fileLoadClient).delete(eq(UUID.fromString("b85498c5-a021-46bf-a020-72d511ac56da")));
        this.mockMvc.perform(delete("/book")
                .with(jwt().authorities(List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .param("id", "b85498c5-a021-46bf-a020-72d511ac56da"))
                .andExpect(status().isOk());
    }

    @Test
    void findById() throws Exception {
        this.mockMvc.perform(get("/book")
                .param("id", "1fdb1644-46c7-4ad9-8f91-b2b966c4596e"))
                .andExpectAll(
                        status().isOk(),
                        content().contentType(MediaType.APPLICATION_JSON),
                        content().json("""
                                {
                                    "id": "1fdb1644-46c7-4ad9-8f91-b2b966c4596e",
                                    "title": "Dandelion wine",
                                    "authors":  [{
                                        "id": "4b1770b6-ce0c-4ec6-bc10-f87bb9d9b9e6",
                                        "firstName": "Ray",
                                        "lastName": "Bradbury"
                                    }],
                                    "categories": [{
                                        "id": "ccc2c202-38e3-494f-bee6-dbf306250dea",
                                        "name": "novel"
                                    }]
                                }
                                """)
                );
    }

    @Test
    void findAll() throws Exception {
        this.mockMvc.perform(get("/book/all")
                .param("titleLike", "Dandelion")
                .param("categoriesIn", "ccc2c202-38e3-494f-bee6-dbf306250dea"))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("content[0].bookId").value("1fdb1644-46c7-4ad9-8f91-b2b966c4596e"),
                        jsonPath("content[0].title").value("Dandelion wine"),
                        jsonPath("content[0].authors[0].id").value("4b1770b6-ce0c-4ec6-bc10-f87bb9d9b9e6"),
                        jsonPath("content[0].authors[0].firstName").value("Ray"),
                        jsonPath("content[0].authors[0].lastName").value("Bradbury")
                );
    }
}
*/
