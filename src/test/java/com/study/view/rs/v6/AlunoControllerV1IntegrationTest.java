package com.study.view.rs.v6;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.study.dto.v3.AlunoRequest;
import com.study.dto.v3.AlunoResponse;
import com.study.dto.v3.TutorResponse;
import com.study.service.AlunoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Integration Tests - AlunoControllerV1")
class AlunoControllerV1IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AlunoService service;

    // ===========================================================
    // GET /v1/alunos
    // ===========================================================
    @Test
    @DisplayName("Should return list of alunos")
    void shouldListAlunos() throws Exception {

        var aluno1 = new AlunoResponse();
        var aluno2 = new AlunoResponse();
        var list = List.of(aluno1, aluno2);

        when(service.retrieveAll()).thenReturn(list);

        mockMvc.perform(get("/v1/alunos"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(service, times(1)).retrieveAll();
    }

 // ===========================================================
 // POST /v1/alunos
 // ===========================================================
 @Test
 @DisplayName("Should create aluno successfully")
 void shouldCreateAluno() throws Exception {

     // Given
     var request = new AlunoRequest();
     request.setName("Joao");

     var response = new AlunoResponse();
     response.setId(1);
     response.setName("Joao");

     when(service.save(any(AlunoRequest.class))).thenReturn(response);

     // When & Then
     mockMvc.perform(post("/v1/alunos")
                     .contentType(MediaType.APPLICATION_JSON)
                     .content(objectMapper.writeValueAsString(request)))
             .andExpect(status().isCreated())
             .andExpect(jsonPath("$.name").value("Joao"))
             .andExpect(jsonPath("$.id").value(1));
 }

    // ===========================================================
    // GET /v1/alunos/{id}
    // ===========================================================
    @Test
    @DisplayName("Should get aluno by id")
    void shouldGetAlunoById() throws Exception {

        var response = new AlunoResponse();
        response.setName("Maria");

        when(service.getById(1)).thenReturn(response);

        mockMvc.perform(get("/v1/alunos/{id}", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Maria"));

        verify(service, times(1)).getById(1);
    }

    // ===========================================================
    // PATCH /v1/alunos/{id}/tutor/{idProfessor}
    // ===========================================================
    @Test
    @DisplayName("Should update tutor successfully")
    void shouldUpdateTutor() throws Exception {

        var response = new TutorResponse();
        response.setTutor("Dr. Marcos");

        when(service.updateTutor(1, 10)).thenReturn(response);

        mockMvc.perform(patch("/v1/alunos/{id}/tutor/{idProfessor}", 1, 10))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tutor").value("Dr. Marcos"));

        verify(service, times(1)).updateTutor(1, 10);
    }
}
