package it.russello.contocorrente.domain.application.port.out;

import java.util.List;

public interface LoginSecurity {
    AuthenticatedUser authenticate(String username, String password);

    String issueToken(AuthenticatedUser user, Long personId, long expiresIn);

    record AuthenticatedUser(String username, List<String> authorities) {
    }
}
