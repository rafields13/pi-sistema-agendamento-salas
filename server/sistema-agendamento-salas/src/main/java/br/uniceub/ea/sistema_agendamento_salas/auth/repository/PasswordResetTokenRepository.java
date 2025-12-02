package br.uniceub.ea.sistema_agendamento_salas.auth.repository;

import br.uniceub.ea.sistema_agendamento_salas.auth.model.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByToken(String token);
}
