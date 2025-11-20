package com.study.service;

import com.study.dto.v3.ProfessorRequest;
import com.study.dto.v3.ProfessorResponse;
import com.study.mapper.ProfessorMapper;
import com.study.model.Professor;
import com.study.repository.ProfessorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfessorServiceV3UnitTest {

    @Mock
    private ProfessorRepository repository;

    @Mock
    private ProfessorMapper mapper;

    @InjectMocks
    private ProfessorServiceV3 service;

    private ProfessorRequest professorRequest;
    private Professor professor;
    private ProfessorResponse professorResponse;

    @BeforeEach
    void setUp() {
        professorRequest = ProfessorRequest.builder()
                .name("João Silva")
                .email("joao.silva@email.com")
                .cpf("123.456.789-09")
                .build();

        professor = Professor.builder()
                .id(1)
                .name("João Silva")
                .email("joao.silva@email.com")
                .cpf("123.456.789-09")
                .build();

        professorResponse = ProfessorResponse.builder()
                .id(1)
                .name("João Silva")
                .email("joao.silva@email.com")
                .cpf("123.456.789-09")
                .build();
    }

    

    @Test
    @DisplayName("retrieveAll - Deve retornar lista de professores com sucesso")
    void retrieveAll_ShouldReturnListOfProfessors() {
        // Given
        List<Professor> p1 = List.of(professor);
        List<ProfessorResponse> p2 = List.of(professorResponse);

        when(repository.findAll()).thenReturn(p1);
        when(mapper.toResponse(p1)).thenReturn(p2);

        // When
        List<ProfessorResponse> result = service.retrieveAll();

        // Then
        assertThat(result).isEqualTo(p2);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("João Silva");
        verify(repository, times(1)).findAll();
        verify(mapper, times(1)).toResponse(p1);
    }

    @Test
    @DisplayName("retrieveAll - Deve retornar lista vazia quando não há professores")
    void retrieveAll_ShouldReturnEmptyList() {
        // Given
        when(repository.findAll()).thenReturn(List.of());
        when(mapper.toResponse(List.of())).thenReturn(List.of());

        // When
        List<ProfessorResponse> result = service.retrieveAll();

        // Then
        assertThat(result).isEmpty();
        verify(repository, times(1)).findAll();
        verify(mapper, times(1)).toResponse(List.of());
    }

    // TESTS FOR getById()

    @Test
    @DisplayName("getById - Deve retornar professor quando existir")
    void getById_ShouldReturnProfessor_WhenExists() {
        // Given
        when(repository.findById(1)).thenReturn(Optional.of(professor));
        when(mapper.toResponse(professor)).thenReturn(professorResponse);

        // When
        ProfessorResponse result = service.getById(1);

        // Then
        assertThat(result).isEqualTo(professorResponse);
        assertThat(result.getId()).isEqualTo(1);
        assertThat(result.getName()).isEqualTo("João Silva");
        assertThat(result.getCpf()).isEqualTo("123.456.789-09");
        verify(repository, times(1)).findById(1);
        verify(mapper, times(1)).toResponse(professor);
    }

    @Test
    @DisplayName("getById - Deve retornar response vazio quando professor não existir")
    void getById_ShouldReturnEmptyResponse_WhenNotExists() {
        // Given
        when(repository.findById(999)).thenReturn(Optional.empty());

        // When
        ProfessorResponse result = service.getById(999);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).isInstanceOf(ProfessorResponse.class);
        // Verifica que é um objeto vazio (valores default)
        assertThat(result.getId()).isEqualTo(0);
        assertThat(result.getName()).isNull();
        assertThat(result.getEmail()).isNull();
        assertThat(result.getCpf()).isNull();
        verify(repository, times(1)).findById(999);
        verify(mapper, never()).toResponse(any(Professor.class));
    }

    // TESTS FOR save()

    @Test
    @DisplayName("save - Deve salvar professor com sucesso")
    void save_ShouldSaveProfessor() {
        // Given
        when(mapper.toEntity(professorRequest)).thenReturn(professor);
        when(repository.save(professor)).thenReturn(professor);
        when(mapper.toResponse(professor)).thenReturn(professorResponse);

        // When
        ProfessorResponse result = service.save(professorRequest);

        // Then
        assertThat(result).isEqualTo(professorResponse);
        assertThat(result.getName()).isEqualTo("João Silva");
        assertThat(result.getCpf()).isEqualTo("123.456.789-09");
        verify(mapper, times(1)).toEntity(professorRequest);
        verify(repository, times(1)).save(professor);
        verify(mapper, times(1)).toResponse(professor);
    }

    @Test
    @DisplayName("save - Deve lançar exceção quando request for nulo")
    void save_ShouldThrowException_WhenRequestIsNull() {
        // When & Then
        assertThatThrownBy(() -> service.save(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("request must not be null");

        verify(repository, never()).save(any(Professor.class));
        verify(mapper, never()).toEntity(any(ProfessorRequest.class));
    }

    // TESTS FOR update()

    @Test
    @DisplayName("update - Deve atualizar professor com sucesso")
    void update_ShouldUpdateProfessor() {
        // Given
        ProfessorRequest updateRequest = ProfessorRequest.builder()
                .name("João Silva Atualizado")
                .email("joao.atualizado@email.com")
                .cpf("987.654.321-00")
                .build();

        Professor updatedProfessor = Professor.builder()
                .id(1)
                .name("João Silva Atualizado")
                .email("joao.atualizado@email.com")
                .cpf("987.654.321-00")
                .build();

        ProfessorResponse updatedResponse = ProfessorResponse.builder()
                .id(1)
                .name("João Silva Atualizado")
                .email("joao.atualizado@email.com")
                .cpf("987.654.321-00")
                .build();

        when(repository.findById(1)).thenReturn(Optional.of(professor));
        when(mapper.toEntity(updateRequest)).thenReturn(updatedProfessor);
        when(repository.save(updatedProfessor)).thenReturn(updatedProfessor);
        when(mapper.toResponse(updatedProfessor)).thenReturn(updatedResponse);

        // When
        ProfessorResponse result = service.update(1, updateRequest);

        // Then
        assertThat(result).isEqualTo(updatedResponse);
        assertThat(result.getName()).isEqualTo("João Silva Atualizado");
        assertThat(result.getCpf()).isEqualTo("987.654.321-00");
        verify(repository, times(1)).findById(1);
        verify(mapper, times(1)).toEntity(updateRequest);
        verify(repository, times(1)).save(updatedProfessor);
        verify(mapper, times(1)).toResponse(updatedProfessor);
    }

    @Test
    @DisplayName("update - Deve lançar exceção quando professor não for encontrado")
    void update_ShouldThrowException_WhenProfessorNotFound() {
        // Given
        when(repository.findById(999)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(999, professorRequest))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Professor not found.");

        verify(repository, times(1)).findById(999);
        verify(repository, never()).save(any(Professor.class));
        verify(mapper, never()).toEntity(any(ProfessorRequest.class));
    }

    @Test
    @DisplayName("update - Deve lançar exceção quando request for nulo")
    void update_ShouldThrowException_WhenRequestIsNull() {
        // When & Then
        assertThatThrownBy(() -> service.update(1, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("request must not be null");

        verify(repository, never()).findById(anyInt());
        verify(repository, never()).save(any(Professor.class));
        verify(mapper, never()).toEntity(any(ProfessorRequest.class));
    }

    // TESTS FOR delete()

    @Test
    @DisplayName("delete - Deve deletar professor com sucesso")
    void delete_ShouldDeleteProfessor() {
        // Given
        doNothing().when(repository).deleteById(1);

        // When
        service.delete(1);

        // Then
        verify(repository, times(1)).deleteById(1);
    }

    @Test
    @DisplayName("delete - Deve propagar exceção quando repository lançar exceção")
    void delete_ShouldPropagateException_WhenRepositoryFails() {
        // Given
        doThrow(new javax.persistence.EntityNotFoundException("Professor not found"))
                .when(repository).deleteById(999);

        // When & Then
        assertThatThrownBy(() -> service.delete(999))
                .isInstanceOf(javax.persistence.EntityNotFoundException.class)
                .hasMessage("Professor not found");

        verify(repository, times(1)).deleteById(999);
    }

    // EDGE CASE TESTS

    @Test
    @DisplayName("getById - Deve verificar interações corretas quando professor existe")
    void getById_ShouldVerifyInteractions_WhenProfessorExists() {
        // Given
        when(repository.findById(1)).thenReturn(Optional.of(professor));
        when(mapper.toResponse(professor)).thenReturn(professorResponse);

        // When
        ProfessorResponse result = service.getById(1);

        // Then
        assertThat(result).isNotNull();
        verify(repository, times(1)).findById(1);
        verify(mapper, times(1)).toResponse(professor);
        verifyNoMoreInteractions(repository, mapper);
    }

    @Test
    @DisplayName("update - Deve setar ID correto no entity antes de salvar")
    void update_ShouldSetCorrectId_BeforeSaving() {
        // Given
        Professor entityWithoutId = Professor.builder()
                .name("Novo Nome")
                .email("novo@email.com")
                .cpf("111.222.333-44")
                .build();

        Professor entityWithId = Professor.builder()
                .id(1)
                .name("Novo Nome")
                .email("novo@email.com")
                .cpf("111.222.333-44")
                .build();

        ProfessorResponse expectedResponse = ProfessorResponse.builder()
                .id(1)
                .name("Novo Nome")
                .email("novo@email.com")
                .cpf("111.222.333-44")
                .build();

        when(repository.findById(1)).thenReturn(Optional.of(professor));
        when(mapper.toEntity(professorRequest)).thenReturn(entityWithoutId);
        when(repository.save(any(Professor.class))).thenReturn(entityWithId);
        when(mapper.toResponse(entityWithId)).thenReturn(expectedResponse);

        // When
        ProfessorResponse result = service.update(1, professorRequest);

        // Then
        assertThat(result).isEqualTo(expectedResponse);
        // Verifica que o ID foi setado corretamente no entity
        verify(repository).save(argThat(prof -> 
            prof.getId() == 1 && 
            prof.getName().equals("Novo Nome") &&
            prof.getCpf().equals("111.222.333-44")
        ));
    }

    @Test
    @DisplayName("save - Deve validar campos do professor salvo")
    void save_ShouldValidateProfessorFields() {
        // Given
        ProfessorRequest requestWithAllFields = ProfessorRequest.builder()
                .name("Maria Santos")
                .email("maria.santos@email.com")
                .cpf("456.789.123-00")
                .build();

        Professor professorToSave = Professor.builder()
                .name("Maria Santos")
                .email("maria.santos@email.com")
                .cpf("456.789.123-00")
                .build();

        Professor savedProfessor = Professor.builder()
                .id(2)
                .name("Maria Santos")
                .email("maria.santos@email.com")
                .cpf("456.789.123-00")
                .build();

        ProfessorResponse expectedResponse = ProfessorResponse.builder()
                .id(2)
                .name("Maria Santos")
                .email("maria.santos@email.com")
                .cpf("456.789.123-00")
                .build();

        when(mapper.toEntity(requestWithAllFields)).thenReturn(professorToSave);
        when(repository.save(professorToSave)).thenReturn(savedProfessor);
        when(mapper.toResponse(savedProfessor)).thenReturn(expectedResponse);

        // When
        ProfessorResponse result = service.save(requestWithAllFields);

        // Then
        assertThat(result.getId()).isEqualTo(2);
        assertThat(result.getName()).isEqualTo("Maria Santos");
        assertThat(result.getEmail()).isEqualTo("maria.santos@email.com");
        assertThat(result.getCpf()).isEqualTo("456.789.123-00");
    }
}