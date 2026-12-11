package it.russello.contocorrente.support;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class TestJwt {

    public static RequestPostProcessor admin(Long personId) {
        return jwt()
                .jwt(builder -> builder
                        .subject("test.admin")
                        .claim("personId", personId.toString()))
                .authorities(new SimpleGrantedAuthority("ROLE_admin"));
    }

    public static RequestPostProcessor user(Long personId) {
        return jwt()
                .jwt(builder -> builder
                        .subject("test.user")
                        .claim("personId", personId.toString()))
                .authorities(new SimpleGrantedAuthority("ROLE_user"));
    }
}