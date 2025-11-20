package com.study.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import javax.persistence.EntityNotFoundException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.study.dto.v5.DisciplinaRequest;
import com.study.dto.v5.DisciplinaResponse;
import com.study.dto.v5.TitularResponse;
import com.study.mapper.DisciplinaMapper;
import com.study.model.Disciplina;
import com.study.model.Professor;
import com.study.repository.DisciplinaRepository;
import com.study.repository.ProfessorRepository;

@ExtendWith(MockitoExtension.class)
class DisciplinaServiceTest {

    @Mock
    private DisciplinaMapper mapper;

    @Mock
    private DisciplinaRepository repository;

    @Mock
    private ProfessorRepository professorRepository;

    @InjectMocks
    private DisciplinaService service;

    // -------------------------------------------------------
    // retrieveAll()
    // -------------------------------------------------------
    @Test
    @DisplayName("retrieveAll - should return list of DisciplinaResponse")
    void retrieveAll_shouldReturnList() {

        List<Disciplina> entities = List.of(
                Disciplina.builder().id(1).name("Math").build(),
                Disciplina.builder().id(2).name("Physics").build()
        );

        List<DisciplinaResponse> responseList = List.of(
                DisciplinaResponse.builder().id(1).name("Math").build(),
                DisciplinaResponse.builder().id(2).name("Physics").build()
        );

        when(repository.listAll()).thenReturn(entities);
        when(mapper.toResponse(entities)).thenReturn(responseList);

        var result = service.retrieveAll();

        assertEquals(2, result.size());
        assertEquals("Math", result.get(0).getName());
        verify(repository).listAll();
    }

    // -------------------------------------------------------
    // save()
    // -------------------------------------------------------
    @Test
    @DisplayName("save - should persist disciplina and return response")
    void save_shouldPersistAndReturnResponse() {

        DisciplinaRequest request = new DisciplinaRequest("New Disciplina");

        // Entidade recebida e salva
        Disciplina savedEntity = Disciplina.builder()
                .id(1)
                .name("New Disciplina")
                .build();

        // repository.save retorna a entidade com ID setado
        when(repository.save(any(Disciplina.class))).thenAnswer(inv -> {
            Disciplina d = inv.getArgument(0);
            d.setId(1);
            return d;
        });

        // mapper retorna um objeto consistente com a entidade salva
        when(mapper.toResponse(any(Disciplina.class))).thenAnswer(inv -> {
            Disciplina d = inv.getArgument(0);
            return DisciplinaResponse.builder()
                    .id(d.getId())
                    .name(d.getName())
                    .build();
        });

        var result = service.save(request);

        assertNotNull(result);
        assertEquals("New Disciplina", result.getName());
        assertEquals(1, result.getId());
        verify(repository).save(any(Disciplina.class));
    }

    // -------------------------------------------------------
    // getById()
    // -------------------------------------------------------
    @Test
    @DisplayName("getById - should return disciplina when exists")
    void getById_shouldReturnDisciplina() {

        Disciplina entity = Disciplina.builder().id(10).name("History").build();

        DisciplinaResponse response = DisciplinaResponse.builder()
                .id(10)
                .name("History")
                .build();

        when(repository.findByIdNativeQuery(10)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(response);

        var result = service.getById(10);

        assertEquals("History", result.getName());
        assertEquals(10, result.getId());
    }

    @Test
    @DisplayName("getById - should throw when disciplina not found")
    void getById_shouldThrowWhenNotFound() {

        when(repository.findByIdNativeQuery(99)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.getById(99));
    }

    // -------------------------------------------------------
    // updateTitular()
    // -------------------------------------------------------
    @Test
    @DisplayName("updateTitular - should update titular successfully")
    void updateTitular_shouldUpdate() {

        Disciplina disciplina = Disciplina.builder().id(1).name("Math").build();
        Professor professor = Professor.builder().id(100).name("Carlos").build();

        TitularResponse response = TitularResponse.builder()
                .id(100)
                .titular("Carlos")
                .atualizacao("2025-01-01")
                .build();

        when(repository.findById(1)).thenReturn(Optional.of(disciplina));
        when(professorRepository.findById(100)).thenReturn(Optional.of(professor));
        when(repository.findByTitular(professor)).thenReturn(Optional.empty());
        when(mapper.toResponse(professor)).thenReturn(response);

        var result = service.updateTitular(1, 100);

        assertEquals(100, result.getId());
        verify(repository).save(disciplina);
    }

    @Test
    @DisplayName("updateTitular - should throw when professor already has disciplina")
    void updateTitular_shouldThrowAlreadyHasDisciplina() {

        Disciplina disciplina = Disciplina.builder().id(1).name("Math").build();
        Professor professor = Professor.builder().id(100).name("Carlos").build();

        when(repository.findById(1)).thenReturn(Optional.of(disciplina));
        when(professorRepository.findById(100)).thenReturn(Optional.of(professor));
        when(repository.findByTitular(professor)).thenReturn(Optional.of(disciplina));

        assertThrows(IllegalStateException.class, () -> service.updateTitular(1, 100));
    }

    @Test
    @DisplayName("updateTitular - should throw when professor not found")
    void updateTitular_shouldThrowProfessorNotFound() {

        Disciplina disciplina = Disciplina.builder().id(1).name("Math").build();

        when(repository.findById(1)).thenReturn(Optional.of(disciplina));
        when(professorRepository.findById(100)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.updateTitular(1, 100));
    }
}
