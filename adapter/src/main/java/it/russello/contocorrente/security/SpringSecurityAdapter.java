package it.russello.contocorrente.security;

import it.russello.contocorrente.application.port.out.LoginSecurity;
import it.russello.contocorrente.application.port.out.PasswordHasher;
import it.russello.contocorrente.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;
import it.russello.contocorrente.exception.ApiException.Code;

import java.time.Instant;

@Component
public class SpringSecurityAdapter implements LoginSecurity, PasswordHasher {
    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;
    private final PasswordEncoder passwordEncoder;
    private final String issuer;

    public SpringSecurityAdapter(
            AuthenticationManager authenticationManager,
            JwtEncoder jwtEncoder,
            PasswordEncoder passwordEncoder,
            @Value("${security.jwt.issuer}") String issuer
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtEncoder = jwtEncoder;
        this.passwordEncoder = passwordEncoder;
        this.issuer = issuer;
    }

    @Override
    public AuthenticatedUser authenticate(String username, String password) {
        try {
            var authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(username, password));
            return new AuthenticatedUser(
                    authentication.getName(),
                    authentication.getAuthorities().stream()
                            .map(GrantedAuthority::getAuthority)
                            .toList());
        } catch (AuthenticationException e) {
            throw new ApiException(Code.INVALID_CREDENTIALS, "Username o password non corretti");
        }
    }

    @Override
    public String issueToken(AuthenticatedUser user, Long personId, long expiresIn) {
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(user.username())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expiresIn))
                .claim("personId", personId.toString())
                .claim("authorities", user.authorities())
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    @Override
    public String encode(String password) {
        return passwordEncoder.encode(password);
    }
}
