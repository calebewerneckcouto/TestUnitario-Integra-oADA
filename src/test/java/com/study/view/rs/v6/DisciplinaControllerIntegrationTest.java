package com.study.view.rs.v6;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.study.dto.v5.DisciplinaRequest;
import com.study.model.Disciplina;
import com.study.model.Professor;
import com.study.repository.DisciplinaRepository;
import com.study.repository.ProfessorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import javax.transaction.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DisciplinaControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DisciplinaRepository disciplinaRepository;

    @Autowired
    private ProfessorRepository professorRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Disciplina disciplina;
    private Professor professor;

    @BeforeEach
    void cleanAndSetup() {
        disciplinaRepository.deleteAll();
        professorRepository.deleteAll();

        disciplina = disciplinaRepository.save(
                Disciplina.builder().name("Matemática").build()
        );

        professor = professorRepository.save(
                Professor.builder().name("Carlos").build()
        );
    }


    // -------------------------------------------------------
    // GET /v1/disciplinas
    // -------------------------------------------------------
    @Test
    @DisplayName("GET /v1/disciplinas - deve listar todas disciplinas")
    void shouldListAll() throws Exception {

        mockMvc.perform(get("/v1/disciplinas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Matemática"));
    }

    @Test
    void shouldSaveDisciplina() throws Exception {

        String json = """
                {
                    "name": "History"
                }
                """;

        mockMvc.perform(post("/v1/disciplinas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("History"));
    }


    // -------------------------------------------------------
    // GET /v1/disciplinas/{id}
    // -------------------------------------------------------
    @Test
    @DisplayName("GET /v1/disciplinas/{id} - deve retornar disciplina")
    void shouldGetById() throws Exception {

        mockMvc.perform(get("/v1/disciplinas/" + disciplina.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(disciplina.getId()))
                .andExpect(jsonPath("$.name").value("Matemática"));
    }

    // -------------------------------------------------------
    // PATCH /v1/disciplinas/{id}/titular/{idProfessor}
    // -------------------------------------------------------
    @Test
    @DisplayName("PATCH /v1/disciplinas/{id}/titular/{idProfessor} - deve atualizar o titular")
    void shouldUpdateTitular() throws Exception {

        mockMvc.perform(
                        patch("/v1/disciplinas/" + disciplina.getId() + "/titular/" + professor.getId()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titular").value("Carlos"));
    }

    // -------------------------------------------------------
    // GET /v1/disciplinas/pagination
    // -------------------------------------------------------
    @Test
    @DisplayName("GET /v1/disciplinas/pagination - deve retornar página")
    void shouldGetPage() throws Exception {

        mockMvc.perform(get("/v1/disciplinas/pagination?pageNo=0&pageSize=1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Matemática"));
    }
}
