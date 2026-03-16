package ee.johan.veebipood.service;

import ee.johan.veebipood.entity.Person;
import ee.johan.veebipood.repository.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
class PersonServiceTest {

    @Mock // jaljendab andmebaasi
    private PersonRepository personRepository;

    @InjectMocks // teeb ikka @Autowired (injectib dependency), aga votab koik mockitud asjad kaasa
    private PersonService personService;

    @BeforeEach
    void setUp() {
    }

    @Test
    void throwsExceptionIfIdIsGiven() {
        Person person = new Person();
        person.setId(1L);

        String message = assertThrows(RuntimeException.class, () -> personService.savePerson(person)).getMessage();
        assertEquals("Cannot signup with ID", message);
    }

    @Test
    void throwsExceptionIfEmailIsMissing() {
        Person person = new Person();

        String message = assertThrows(RuntimeException.class, () -> personService.savePerson(person)).getMessage();
        assertEquals("Cannot signup without email", message);
    }

    // nimetused: funktsiooni nimi
    // given_when_then: givenPasswordIsMissing_whenSigningUp_thenCannotSignupExceptionIsThrown
    @Test
    void throwsExceptionIfPasswordIsMissing() {
        Person person = new Person();
        person.setEmail("email@email.com");

        String message = assertThrows(RuntimeException.class, () -> personService.savePerson(person)).getMessage();
        assertEquals("Cannot signup without password", message);
    }

    @Test
    void throwsExceptionIfPasswordIsBlank() {
        Person person = new Person();
        person.setEmail("email@email.com");
        person.setPassword("");

        String message = assertThrows(RuntimeException.class, () -> personService.savePerson(person)).getMessage();
        assertEquals("Cannot signup without password", message);
    }

    @Test
    void throwsExceptionIfEmailInvalid() {
        Person person = new Person();
        person.setEmail("email@.com");
        person.setPassword("password");

        String message = assertThrows(RuntimeException.class, () -> personService.savePerson(person)).getMessage();
        assertEquals("Invalid email", message);
    }

    @Test
    void throwsExceptionIfPersonCodeInvalid() {
        Person person = new Person();
        person.setEmail("email@email.com");
        person.setPassword("password");
        person.setPersonCode("4750803004");

        String message = assertThrows(RuntimeException.class, () -> personService.savePerson(person)).getMessage();
        assertEquals("Invalid personal code", message);
    }

    @Test
    void returnsPersonIfSavedToDatabase() {
        Person person = new Person();
        person.setEmail("email@email.com");
        person.setPassword("password");
        person.setPersonCode("47508030046");

        Person mockPerson = new Person();
        when(personRepository.save(any())).thenReturn(mockPerson);

        Person dbPerson = personService.savePerson(person);

        assertNotNull(dbPerson);
    }
}