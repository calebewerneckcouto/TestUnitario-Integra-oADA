package com.study.service;

import com.study.dto.v3.*;
import com.study.mapper.AlunoMapper;
import com.study.model.Aluno;
import com.study.model.Professor;
import com.study.repository.AlunoRepository;
import com.study.repository.ProfessorRepository;

import org.junit.jupiter.api.*;
import org.mockito.*;
import javax.persistence.EntityNotFoundException;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AlunoServiceV1Test {

    @Mock
    private AlunoMapper mapper;

    @Mock
    private AlunoRepository repository;

    @Mock
    private ProfessorRepository professorRepository;

    @InjectMocks
    private AlunoServiceV1 service;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // ===========================================================
    // retrieveAll()
    // ===========================================================
    @Test
    @DisplayName("retrieveAll - Should return list of AlunoResponse")
    void retrieveAllSuccess() {
        List<Aluno> alunos = List.of(Aluno.builder().id(1).name("John").build());
        List<AlunoResponse> responses = List.of(new AlunoResponse());

        when(repository.findAll()).thenReturn(alunos);
        when(mapper.toResponse(alunos)).thenReturn(responses);

        var result = service.retrieveAll();

        assertEquals(1, result.size());
        verify(repository, times(1)).findAll();
        verify(mapper, times(1)).toResponse(alunos);
    }

    // ===========================================================
    // save()
    // ===========================================================
    @Test
    @DisplayName("save - Should save aluno and return response")
    void saveSuccess() {
        AlunoRequest request = new AlunoRequest();
        request.setName("Maria");

        Aluno entity = Aluno.builder().id(1).name("Maria").build();
        AlunoResponse response = new AlunoResponse();

        when(repository.save(any(Aluno.class))).thenReturn(entity);
        when(mapper.toResponse(any(Aluno.class))).thenReturn(response);

        var result = service.save(request);

        assertNotNull(result);
        verify(repository, times(1)).save(any(Aluno.class));
        verify(mapper, times(1)).toResponse(any(Aluno.class));
    }

    @Test
    @DisplayName("save - Should throw NullPointerException when request is null")
    void saveNullRequest() {
        assertThrows(NullPointerException.class, () -> service.save(null));
    }

    // ===========================================================
    // getById()
    // ===========================================================
    @Test
    @DisplayName("getById - Should return alunoResponse when found")
    void getByIdSuccess() {
        var aluno = Aluno.builder().id(10).name("Carlos").build();
        var response = new AlunoResponse();

        when(repository.findById(10)).thenReturn(Optional.of(aluno));
        when(mapper.toResponse(aluno)).thenReturn(response);

        var result = service.getById(10);

        assertNotNull(result);
        verify(repository).findById(10);
        verify(mapper).toResponse(aluno);
    }

    @Test
    @DisplayName("getById - Should throw EntityNotFoundException when not found")
    void getByIdNotFound() {
        when(repository.findById(1)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.getById(1));
    }

    // ===========================================================
    // updateTutor()
    // ===========================================================
    @Test
    @DisplayName("updateTutor - Should update tutor successfully")
    void updateTutorSuccess() {

        var aluno = Aluno.builder().id(1).name("Joao").build();
        var professor = Professor.builder().id(2).name("Dr. Smith").build();
        var response = new TutorResponse();

        when(repository.findById(1)).thenReturn(Optional.of(aluno));
        when(professorRepository.findById(2)).thenReturn(Optional.of(professor));
        when(mapper.toResponse(professor)).thenReturn(response);

        var result = service.updateTutor(1, 2);

        assertNotNull(result);
        assertEquals(professor, aluno.getTutor());
        verify(repository).save(aluno);
        verify(mapper).toResponse(professor);
    }

    @Test
    @DisplayName("updateTutor - Should throw exception when aluno not found")
    void updateTutorAlunoNotFound() {
        when(repository.findById(1)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.updateTutor(1, 2));
    }

    @Test
    @DisplayName("updateTutor - Should throw exception when professor not found")
    void updateTutorProfessorNotFound() {
        when(repository.findById(1)).thenReturn(Optional.of(new Aluno()));
        when(professorRepository.findById(2)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.updateTutor(1, 2));
    }

    // ===========================================================
    // getTutoradosByProfessorId()
    // ===========================================================
    @Test
    @DisplayName("getTutoradosByProfessorId - Should return list of alunos")
    void getTutoradosSuccess() {

        var professor = Professor.builder().id(1).name("Marcos").build();
        List<Aluno> alunos = List.of(Aluno.builder().id(3).name("Aluno").build());
        List<AlunoResponse> responses = List.of(new AlunoResponse());

        when(professorRepository.findById(1)).thenReturn(Optional.of(professor));
        when(repository.findAlunosByTutor(professor)).thenReturn(alunos);
        when(mapper.toResponse(alunos)).thenReturn(responses);

        var result = service.getTutoradosByProfessorId(1);

        assertEquals(1, result.size());
        verify(repository).findAlunosByTutor(professor);
    }

    @Test
    @DisplayName("getTutoradosByProfessorId - Should throw exception when professor not found")
    void getTutoradosProfessorNotFound() {
        when(professorRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.getTutoradosByProfessorId(1));
    }
}
