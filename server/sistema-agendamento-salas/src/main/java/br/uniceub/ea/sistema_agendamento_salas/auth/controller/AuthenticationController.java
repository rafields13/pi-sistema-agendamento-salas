package br.uniceub.ea.sistema_agendamento_salas.auth.controller;

import br.uniceub.ea.sistema_agendamento_salas.auth.dto.*;
import br.uniceub.ea.sistema_agendamento_salas.auth.service.AuthenticationService;
import br.uniceub.ea.sistema_agendamento_salas.auth.service.PasswordResetService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final PasswordResetService passwordResetService;

    public AuthenticationController(AuthenticationService authenticationService, PasswordResetService passwordResetService) {
        this.authenticationService = authenticationService;
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/register")
    public ResponseEntity<MessageResponseDto> register(@Valid @RequestBody SignUpRequest request) {
        authenticationService.signup(request);

        MessageResponseDto response = new MessageResponseDto("Usuário " +
                "registrado com sucesso!");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<JwtAuthenticationResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authenticationService.login(request));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponseDto> forgotPassword(@Valid @RequestBody PasswordResetRequest request) {
        passwordResetService.createPasswordResetTokenForUser(request.getEmail());

        MessageResponseDto response = new MessageResponseDto("Um e-mail de " +
                "redefinição de senha foi enviado.");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponseDto> resetPassword(@Valid @RequestBody PasswordResetDto request) {
        passwordResetService.resetPassword(request);

        MessageResponseDto response = new MessageResponseDto("Senha " +
                "redefinida com sucesso.");
        return ResponseEntity.ok(response);
    }
}
