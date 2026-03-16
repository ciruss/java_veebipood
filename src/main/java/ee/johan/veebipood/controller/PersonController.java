package ee.johan.veebipood.controller;

import ee.johan.veebipood.dto.AuthToken;
import ee.johan.veebipood.dto.PersonLoginRecord;
import ee.johan.veebipood.entity.Person;
import ee.johan.veebipood.repository.PersonRepository;
import ee.johan.veebipood.service.PersonService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = {"http://localhost:4200", "https://java-veebipood-front.onrender.com"})
@RestController
@AllArgsConstructor
public class PersonController {

    private PersonService personService;
    private PersonRepository personRepository;

    @GetMapping("persons")
    public List<Person> getPersons() {
        return personRepository.findAll();
    }

    @PostMapping("signup")
    public Person signup(@RequestBody Person person) {
        return personService.savePerson(person);
    }

    @DeleteMapping("persons/{id}")
    public List<Person> deletePerson(@PathVariable Long id) {
        personRepository.deleteById(id);
        return personRepository.findAll();
    }

    @PostMapping("login")
    public AuthToken login(@RequestBody PersonLoginRecord loginCredentials) {
        if (loginCredentials.email() == null) {
            throw new RuntimeException("Cannot login without email");
        }

        Person person = personRepository.findByEmail(loginCredentials.email());

        if (person == null) {
            throw new RuntimeException("Email invalid");
        }
        if (!person.getPassword().equals(loginCredentials.password())) {
            throw new RuntimeException("Password invalid");
        }

        AuthToken authToken = new AuthToken();
        authToken.setToken("token123");
        authToken.setExpiration(System.currentTimeMillis() + 9999);

        return authToken;
    }
}
