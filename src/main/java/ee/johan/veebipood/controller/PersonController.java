package ee.johan.veebipood.controller;

import ee.johan.veebipood.dto.AuthToken;
import ee.johan.veebipood.dto.PersonLoginRecord;
import ee.johan.veebipood.entity.Person;
import ee.johan.veebipood.repository.PersonRepository;
import ee.johan.veebipood.security.JwtService;
import ee.johan.veebipood.service.MailService;
import ee.johan.veebipood.service.PersonService;
import jakarta.mail.MessagingException;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Log4j2
@RestController
@AllArgsConstructor
public class PersonController {

    private PersonService personService;
    private PersonRepository personRepository;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final MailService mailService;

    @GetMapping("persons")
    public List<Person> getPersons() {
        log.info("Getting all persons. By: {}", SecurityContextHolder.getContext().getAuthentication().getCredentials());

        return personRepository.findAll();
    }

    @GetMapping("profile")
    public Person getPerson() {
        Long personId = Long.valueOf(SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString());

        return personRepository.findById(personId).orElseThrow();
    }

    @GetMapping("persons/{id}")
    @Cacheable(value = "person", key = "#id")
    public Person getPersonById(@PathVariable Long id) {
        return personRepository.findById(id).orElseThrow();
    }

    @PutMapping("profile")
    @CachePut(value = "person", key = "#person.id")
    public Person updateProfile(@RequestBody Person person) {
        if (person.getId() == null) {
            throw new RuntimeException("Cannot edit without ID");
        }

        person.setPassword(bCryptPasswordEncoder.encode(person.getPassword()));

        return personService.savePerson(person);
    }

    @PostMapping("signup")
    public Person signup(@RequestBody Person person) {
        if (person.getId() != null) {
            throw new RuntimeException("Cannot signup with ID");
        }
        Person dbPerson = personRepository.findById(person.getId()).orElseThrow();
        if (!dbPerson.getPassword().equals(person.getPassword())) {
            person.setPassword(bCryptPasswordEncoder.encode(person.getPassword()));
        }

        return personService.savePerson(person);
    }

    @DeleteMapping("persons/{id}")
    @CacheEvict(value = "person", key = "#id")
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
        if (!bCryptPasswordEncoder.matches(loginCredentials.password(), person.getPassword())) {
            throw new RuntimeException("Password invalid");
        }

        return jwtService.generateAuthToken(person);
    }

    @GetMapping("send-email-text")
    public String sendEmailText() {
        mailService.sendPlainText("johanlaas4@gmail.com", "Pealkiri", "Sisu!");
        return "Saadetud!";
    }

    @GetMapping("send-email-html")
    public String sendEmailHtml() throws MessagingException {
        mailService.sendHtml("johanlaas4@gmail.com", "Pealkiri", "<button>Vajuta</button>");
        return "Saadetud!";
    }
}
