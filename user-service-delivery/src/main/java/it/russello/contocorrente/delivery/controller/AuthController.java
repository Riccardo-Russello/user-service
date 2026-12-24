package it.russello.contocorrente.delivery.controller;

import io.swagger.v3.oas.annotations.Operation;
import it.russello.contocorrente.delivery.dto.LoginRequest;
import it.russello.contocorrente.domain.model.LoginResponse;
import it.russello.contocorrente.delivery.dto.PersonRequest;
import it.russello.contocorrente.domain.model.PersonResponse;
import it.russello.contocorrente.domain.port.in.LoginPort;
import it.russello.contocorrente.domain.port.in.SignupPort;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final LoginPort loginUseCase;
    private final SignupPort signupUseCase;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return loginUseCase.login(request.username(), request.password());
    }

    @Operation(summary = "Registra un nuovo utente")
    @PostMapping("/signup")
    @PreAuthorize("isAnonymous() or hasRole('admin')")
    public ResponseEntity<PersonResponse> signup(@Validated(PersonRequest.Create.class) @RequestBody PersonRequest request) {
        PersonResponse response = signupUseCase.signup(request.toData(), request.username(), request.password());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

}
