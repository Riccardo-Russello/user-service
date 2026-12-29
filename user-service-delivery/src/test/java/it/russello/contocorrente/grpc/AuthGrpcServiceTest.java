package it.russello.contocorrente.grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import it.russello.contocorrente.delivery.grpc.AuthGrpcService;
import it.russello.contocorrente.delivery.grpc.generated.LoginRequest;
import it.russello.contocorrente.delivery.grpc.generated.LoginResponse;
import it.russello.contocorrente.domain.exception.ApiException;
import it.russello.contocorrente.domain.port.in.LoginPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthGrpcServiceTest {

    @Mock
    private LoginPort loginUseCase;

    @Mock
    private StreamObserver<LoginResponse> responseObserver;

    @InjectMocks
    private AuthGrpcService authGrpcService;

    private final LoginRequest request = LoginRequest.newBuilder()
            .setUsername("mario.grpc")
            .setPassword("Password123!")
            .build();

    @Test
    void loginSuccess() {
        when(loginUseCase.login("mario.grpc", "Password123!"))
                .thenReturn(new it.russello.contocorrente.domain.model.LoginResponse(
                        "token", "Bearer", 3600));

        authGrpcService.login(request, responseObserver);

        verify(responseObserver).onNext(LoginResponse.newBuilder()
                .setToken("token")
                .setTokenType("Bearer")
                .setExpiresIn(3600)
                .build());

        verify(responseObserver).onCompleted();
    }

    @Test
    void loginWithEmptyFields() {
        authGrpcService.login(LoginRequest.getDefaultInstance(), responseObserver);

        verify(responseObserver).onError(argThat(error ->
                Status.fromThrowable(error).getCode() == Status.Code.INVALID_ARGUMENT));

        verifyNoInteractions(loginUseCase);
    }

    @Test
    void loginWithInvalidCredentials() {
        when(loginUseCase.login("mario.grpc", "Password123!"))
                .thenThrow(new ApiException(
                        ApiException.Code.INVALID_CREDENTIALS, "Credenziali non valide"));

        authGrpcService.login(request, responseObserver);

        verify(responseObserver).onError(argThat(error ->
                Status.fromThrowable(error).getCode() == Status.Code.UNAUTHENTICATED));
    }

    @Test
    void loginWithInternalError() {
        when(loginUseCase.login("mario.grpc", "Password123!"))
                .thenThrow(new RuntimeException());

        authGrpcService.login(request, responseObserver);

        verify(responseObserver).onError(argThat(error ->
                Status.fromThrowable(error).getCode() == Status.Code.INTERNAL));
    }
}
