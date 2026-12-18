package it.russello.contocorrente.adapter.client;

import it.russello.contocorrente.domain.model.AccountSummary;
import it.russello.contocorrente.domain.port.out.AccountQueryPort;
import it.russello.contocorrente.adapter.model.AccountResponse;
import it.russello.contocorrente.domain.model.PageResponse;
import it.russello.contocorrente.domain.exception.ApiException;
import it.russello.contocorrente.domain.exception.ApiException.Code;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@RequiredArgsConstructor
public class AccountRestClient implements AccountQueryPort {
    private final RestClient restClient;

    @Value("${clients.account.base-url}")
    private String accountBaseUrl;

    @Override
    public PageResponse<AccountSummary> findByPersonId(Long personId) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwt)
                || !jwt.isAuthenticated()) {
            throw new AuthenticationCredentialsNotFoundException(
                    "Autenticazione JWT richiesta");
        }

        try {
            PageResponse<AccountResponse> page = restClient.get()
                    .uri(accountBaseUrl + "/api/account?personId={id}&size=1", personId)
                    .headers(headers -> headers.setBearerAuth(jwt.getToken().getTokenValue()))
                    .retrieve()
                    .body(new ParameterizedTypeReference<PageResponse<AccountResponse>>() {
                    });

            if (page == null || page.totalElements() == null || page.content() == null) {
                throw upstreamUnavailable();
            }
            var accounts = page.content().stream()
                    .map(account -> new AccountSummary(
                            account.id(), account.personId()))
                    .toList();
            return new PageResponse<>(
                    accounts,
                    page.page(),
                    page.size(),
                    page.totalElements(),
                    page.totalPages());
        } catch (RestClientException ex) {
            throw upstreamUnavailable();
        }
    }

    private ApiException upstreamUnavailable() {
        return new ApiException(
                Code.UPSTREAM_UNAVAILABLE,
                "Servizio remoto non disponibile");
    }
}