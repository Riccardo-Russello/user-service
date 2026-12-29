package it.russello.contocorrente.delivery.grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import it.russello.contocorrente.delivery.grpc.generated.AuthServiceGrpc;
import it.russello.contocorrente.delivery.grpc.generated.LoginRequest;
import it.russello.contocorrente.delivery.grpc.generated.LoginResponse;
import it.russello.contocorrente.domain.exception.ApiException;
import it.russello.contocorrente.domain.port.in.LoginPort;
import lombok.RequiredArgsConstructor;
import org.springframework.grpc.server.service.GrpcService;

@GrpcService
@RequiredArgsConstructor
public class AuthGrpcService extends AuthServiceGrpc.AuthServiceImplBase {

    private final LoginPort loginUseCase;

    @Override
    public void login(LoginRequest request,
                      StreamObserver<LoginResponse> responseObserver) {

        if (request.getUsername().isBlank() || request.getPassword().isBlank()) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Username e password obbligatori")
                    .asRuntimeException());
            return;
        }

        try {
            var result = loginUseCase.login(
                    request.getUsername(),
                    request.getPassword()
            );

            LoginResponse response = LoginResponse.newBuilder()
                    .setToken(result.token())
                    .setTokenType(result.tokenType())
                    .setExpiresIn(result.expiresIn())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (ApiException e) {
            Status status = e.getCode() == ApiException.Code.INVALID_CREDENTIALS
                    ? Status.UNAUTHENTICATED.withDescription("Credenziali non valide")
                    : Status.INTERNAL.withDescription("Errore interno");

            responseObserver.onError(status.asRuntimeException());

        } catch (RuntimeException e) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Errore interno")
                    .asRuntimeException());
        }
    }
}