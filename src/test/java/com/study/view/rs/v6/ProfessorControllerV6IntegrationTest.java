package com.study.view.rs.v6;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.study.dto.v3.ProfessorRequest;
import com.study.dto.v3.ProfessorResponse;
import com.study.service.AlunoService;
import com.study.service.DisciplinaService;
import com.study.service.ProfessorService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Integration Tests - ProfessorControllerV6")
class ProfessorControllerV6IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProfessorService professorService;

    @MockBean
    private AlunoService alunoService;

  ;
    @MockBean
    private DisciplinaService disciplinaService;

    //------------------------------
    //  GET ALL
    //------------------------------
    @Test
    @DisplayName("GET /v6/professores - Should return list of professors")
    void shouldReturnListOfProfessors() throws Exception {

        List<ProfessorResponse> list = List.of(
                ProfessorResponse.builder().id(1).name("João").email("j@j.com").cpf("123").build(),
                ProfessorResponse.builder().id(2).name("Maria").email("m@m.com").cpf("456").build()
        );

        when(professorService.retrieveAll()).thenReturn(list);

        mockMvc.perform(get("/v6/professores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("João"))
                .andExpect(jsonPath("$[1].name").value("Maria"));

        verify(professorService, times(1)).retrieveAll();
    }

    //------------------------------
    //  GET BY ID
    //------------------------------
    @Test
    @DisplayName("GET /v6/professores/{id} - Should return professor when found")
    void shouldReturnProfessorById() throws Exception {

        ProfessorResponse response = ProfessorResponse.builder()
                .id(1).name("Carlos").email("c@c.com").cpf("111").build();

        when(professorService.getById(1)).thenReturn(response);

        mockMvc.perform(get("/v6/professores/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Carlos"));

        verify(professorService, times(1)).getById(1);
    }

    @Test
    @DisplayName("GET /v6/professores/{id} - Should return empty when not found")
    void shouldReturnEmptyWhenProfessorNotFound() throws Exception {

        when(professorService.getById(999))
                .thenReturn(new ProfessorResponse());

        mockMvc.perform(get("/v6/professores/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(0))
                .andExpect(jsonPath("$.name").doesNotExist());

        verify(professorService).getById(999);
    }

    @Test
    @DisplayName("Should create professor successfully")
    void shouldCreateProfessor() throws Exception {

        ProfessorRequest request = ProfessorRequest.builder()
                .name("Novo Professor")
                .email("professor@gmail.com")
                .cpf("39053344705") // CPF válido
                .build();

        ProfessorResponse response = ProfessorResponse.builder()
                .name("Novo Professor")
                .email("professor@gmail.com")
                .cpf("39053344705")
                .build();

        when(professorService.save(any(ProfessorRequest.class))).thenReturn(response);

        mockMvc.perform(post("/v6/professores")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Novo Professor"))
                .andExpect(jsonPath("$.email").value("professor@gmail.com"))
                .andExpect(jsonPath("$.cpf").value("39053344705"));
    }

 // -------------------------------------------------------
 // PUT /v6/professores/{id} - Update Professor
 // -------------------------------------------------------
 @Test
 @DisplayName("PUT /v6/professores/{id} - Should update professor successfully")
 void shouldUpdateProfessor() throws Exception {

     // Arrange
     int id = 1;

     ProfessorRequest request = ProfessorRequest.builder()
             .name("Atualizado")
             .email("att@email.com")
             .cpf("39053344705")
             .build();

     ProfessorResponse expectedResponse = ProfessorResponse.builder()
    	        .id(id)
    	        .name("Atualizado")
    	        .email("att@email.com")
    	        .cpf("39053344705")
    	        .build();


     when(professorService.update(eq(id), any(ProfessorRequest.class)))
             .thenReturn(expectedResponse);

     // Act & Assert
     mockMvc.perform(
             put("/v6/professores/{id}", id)
                     .contentType(MediaType.APPLICATION_JSON)
                     .content(objectMapper.writeValueAsString(request))
     )
             .andExpect(status().isOk())
             .andExpect(jsonPath("$.id").value(id))
             .andExpect(jsonPath("$.name").value("Atualizado"))
             .andExpect(jsonPath("$.email").value("att@email.com"))
             .andExpect(jsonPath("$.cpf").value("39053344705"));

     verify(professorService).update(eq(id), any(ProfessorRequest.class));
 }


    //------------------------------
    //  DELETE
    //------------------------------
    @Test
    @DisplayName("DELETE /v6/professores/{id} - Should delete professor successfully")
    void shouldDeleteProfessor() throws Exception {

        doNothing().when(professorService).delete(1);

        mockMvc.perform(delete("/v6/professores/1"))
                .andExpect(status().isNoContent());

        verify(professorService).delete(1);
    }
}
