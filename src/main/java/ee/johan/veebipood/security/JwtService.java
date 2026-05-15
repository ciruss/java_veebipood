package ee.johan.veebipood.security;

import ee.johan.veebipood.dto.AuthToken;
import ee.johan.veebipood.entity.Person;
import ee.johan.veebipood.repository.PersonRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class JwtService {

    private final String superSecretKey = "Y29tcG9zaXRpb25lYXJseXNpY2tkYW5jZWZpZ2h0aW5nYmVjb21pbmdkb25lcmFwaWQ";
    private final SecretKey secretKey = Keys.hmacShaKeyFor(Decoders.BASE64URL.decode(superSecretKey));

    private final PersonRepository personRepository;

    public AuthToken generateAuthToken(Person person) {
        long tokenExpiration = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(20);

        String token = Jwts.builder()
                .expiration(new Date(tokenExpiration))
                .subject(person.getId().toString())
                .signWith(secretKey)
                .compact();

        AuthToken authToken = new AuthToken();
        authToken.setToken(token);
        authToken.setExpiration(tokenExpiration);

        return authToken;
    }

    public Person parseToken(String token) {
        Long personId = Long.parseLong(Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject());

        return personRepository.findById(personId).orElseThrow();
    }
}
