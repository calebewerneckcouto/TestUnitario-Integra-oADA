package com.study.view.rs;

import com.study.dto.CorDto;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import javax.validation.constraints.Null;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CorControllerTest {
    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private Map<Integer, CorDto> repository;

    private String url;

    @Value("${local.server.port}")
    private int port;

    @BeforeEach
    void setup(){
        url = "http://localhost:" + port + "/cores";
        repository.put(1,new CorDto(1,"Verde"));
        repository.put(2,new CorDto(2,"Amarelo"));
        repository.put(3,new CorDto(3,"Vermelho"));
        repository.put(4,new CorDto(4,"Cinza"));
        repository.put(5,new CorDto(5,"Branco"));
    }

    @AfterEach
    void tearDown(){
        repository.clear();
    }

    @Test
    void getAllTest(){
        //GIVEN
        //WHEN
        var response = restTemplate.getForEntity(url, CorDto[].class);

        //THEN
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(repository.size(),response.getBody().length);
    }

    @Test
    void getEmptyTest(){
        //GIVEN
        repository.clear();

        //WHEN
        var response = restTemplate.getForEntity(url, CorDto[].class);

        //THEN
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(repository.size(),response.getBody().length);
    }

    @Test
    void getByIdTest(){
        //GIVEN
        var counter = repository.size();
        CorDto expected = repository.values().stream().findFirst().get();
        var id = expected.getId();

        //WHEN
        var response = restTemplate.getForEntity(url + "/{id}", CorDto.class, id);
        var actual = response.getBody();

        //THEN
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(repository.size(),counter);
        assertEquals(expected, actual);
    }

    @Test
    void getByIdNotFoundTest(){
        //GIVEN
        var counter = repository.size();

        //WHEN
        var response = restTemplate.getForEntity(url + "/{id}", CorDto.class, 9999);

        //THEN
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(repository.size(),counter);
    }

    @Test
    void deleteTest(){
        //GIVEN
        var counter = repository.size();
        CorDto expected = repository.values().stream().findFirst().get();
        var id = expected.getId();

        //WHEN
        var response = restTemplate.exchange(url + "/{id}", HttpMethod.DELETE, null, Void.class, id);
//        restTemplate.delete(url + "/{id}", id);

        //THEN
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertEquals(repository.size(),counter - 1);
    }

    @Test
    void deleteNotFoundTest(){
        //GIVEN
        var counter = repository.size();

        //WHEN
        var response = restTemplate.exchange(url + "/{id}", HttpMethod.DELETE, null, Void.class, 9999);

        //THEN
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(repository.size(),counter);
    }

    @Test
    void saveTest(){
        //GIVEN
        var newDto = new CorDto(9999, "Gray");
        var counter = repository.size();

        //WHEN
        var response = restTemplate.postForEntity(url, newDto, CorDto.class);

        //THEN
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(repository.size(), counter + 1);
        assertEquals(newDto, response.getBody());
    }

    @Test
    void saveExistTest(){
        //GIVEN
        CorDto dto = repository.values().stream().findFirst().get();
        var counter = repository.size();

        //WHEN
        var response = restTemplate.postForEntity(url, dto, CorDto.class);

        //THEN
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(repository.size(), counter);
    }

    @Test
    void updateTest(){
        //GIVEN
        CorDto dto = repository.values().stream().findFirst().get();
        var counter = repository.size();

        //WHEN
        var response = restTemplate.exchange(url + "/{id}", HttpMethod.PUT, new HttpEntity<>(dto), CorDto.class, dto.getId());

        //THEN
        assertEquals(HttpStatus.OK,response.getStatusCode());
        assertEquals(repository.size(), counter);
        assertEquals(dto, response.getBody());
    }

    @Test
    void updateNotFoundTest(){
        //GIVEN
        CorDto dto = repository.values().stream().findFirst().get();
        var counter = repository.size();

        //WHEN
        var response = restTemplate.exchange(url + "/{id}", HttpMethod.PUT, new HttpEntity<>(dto), CorDto.class, 9999);

        //THEN
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(repository.size(),counter);
    }
}