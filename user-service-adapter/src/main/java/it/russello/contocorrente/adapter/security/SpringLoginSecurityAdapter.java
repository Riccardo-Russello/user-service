package it.russello.contocorrente.adapter.security;

import it.russello.contocorrente.domain.application.port.out.LoginSecurity;
import it.russello.contocorrente.domain.exception.ApiException;
import it.russello.contocorrente.domain.exception.ApiException.Code;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SpringLoginSecurityAdapter implements LoginSecurity {
    private final AuthenticationManager authenticationManager;
    private final JwtTokenIssuer tokenIssuer;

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
        return tokenIssuer.issueToken(user, personId, expiresIn);
    }
}