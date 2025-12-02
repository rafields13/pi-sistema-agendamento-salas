package br.uniceub.ea.sistema_agendamento_salas.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class PasswordResetRequest {
    @NotEmpty
    @Email
    private String email;
}
