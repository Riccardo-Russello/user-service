package it.russello.contocorrente.client;

import it.russello.contocorrente.adapter.client.AccountRestClient;
import it.russello.contocorrente.domain.exception.ApiException;
import it.russello.contocorrente.domain.model.AccountSummary;
import it.russello.contocorrente.domain.model.PageResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class AccountRestClientTest {
    private static final String BASE_URL = "http://account.test";
    private static final String URL = BASE_URL + "/api/account?personId=10&size=1";
    private MockRestServiceServer server;
    private AccountRestClient client;

    @BeforeEach
    void setUp() {
        var builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new AccountRestClient(builder.build());
        ReflectionTestUtils.setField(client, "accountBaseUrl", BASE_URL);
        var jwt = Jwt.withTokenValue("test-token").header("alg", "HS256").subject("test").build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, List.of()));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
        server.verify();
    }

    @Test
    void getForwardsJwtAndMapsAccountPage() {
        server.expect(requestTo(URL))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer test-token"))
                .andRespond(withSuccess("""
                        {"content":[{"id":7,"personId":10,"accountNumber":"ABC","balance":42}],
                         "page":0,"size":1,"totalElements":3,"totalPages":3}
                        """, MediaType.APPLICATION_JSON));

        var expected = new PageResponse<>(List.of(new AccountSummary(7L, 10L)), 0, 1, 3L, 3);
        assertEquals(expected, client.findByPersonId(10L));
    }

    @Test
    void missingJwtStopsBeforeHttpRequest() {
        SecurityContextHolder.clearContext();
        assertThrows(AuthenticationCredentialsNotFoundException.class, () -> client.findByPersonId(10L));
    }

    @Test
    void httpErrorBecomesUpstreamUnavailable() {
        server.expect(requestTo(URL)).andRespond(withServerError());
        assertUnavailable();
    }

    @Test
    void emptyBodyBecomesUpstreamUnavailable() {
        server.expect(requestTo(URL)).andRespond(withNoContent());
        assertUnavailable();
    }

    @Test
    void missingTotalBecomesUpstreamUnavailable() {
        server.expect(requestTo(URL)).andRespond(withSuccess("""
                {"content":[],"page":0,"size":1,"totalPages":0}
                """, MediaType.APPLICATION_JSON));
        assertUnavailable();
    }

    @Test
    void nullContentBecomesUpstreamUnavailable() {
        server.expect(requestTo(URL)).andRespond(withSuccess("""
                {"content":null,"page":0,"size":1,"totalElements":0,"totalPages":0}
                """, MediaType.APPLICATION_JSON));
        assertUnavailable();
    }

    private void assertUnavailable() {
        var error = assertThrows(ApiException.class, () -> client.findByPersonId(10L));
        assertEquals(ApiException.Code.UPSTREAM_UNAVAILABLE, error.getCode());
    }
}
