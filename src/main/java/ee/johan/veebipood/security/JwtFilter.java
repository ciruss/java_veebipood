package ee.johan.veebipood.security;

import ee.johan.veebipood.entity.Person;
import ee.johan.veebipood.entity.PersonRole;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {

        if (request.getHeader(HttpHeaders.AUTHORIZATION) != null && request.getHeader(HttpHeaders.AUTHORIZATION).startsWith("Bearer ")) {
            String token = request.getHeader(HttpHeaders.AUTHORIZATION).replace("Bearer ", "");

            Person person = jwtService.parseToken(token);

            // siit filtrist ja funktsioonist k2iakse iga p2ring l2bi.
            // GET localhost:8080/products (permitAll), aga siit k2iakse ikka l2bi
            // POST localhost:8080/categories --> siit tullakse kusima kas on authenticated

            List<GrantedAuthority> authorities = new ArrayList<>(); // oigused, kes kuhu ligi p22seb

            if (person.getRole().equals(PersonRole.ADMIN)) {
                authorities.add(new SimpleGrantedAuthority("ADMIN"));
            }
            if (person.getRole().equals(PersonRole.SUPERADMIN)) {
                authorities.add(new SimpleGrantedAuthority("ADMIN"));
                authorities.add(new SimpleGrantedAuthority("SUPERADMIN"));
            }

            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    person.getId(),
                    person.getFirstName() + " " + person.getLastName(),
                    authorities);

            SecurityContextHolder.getContext().setAuthentication(authentication); // see rida utleb, et p2ringu tegija on authenticated
        }

        filterChain.doFilter(request, response);
    }
}
