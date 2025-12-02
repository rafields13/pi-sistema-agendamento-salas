package br.uniceub.ea.sistema_agendamento_salas.auth.service;

import br.uniceub.ea.sistema_agendamento_salas.auth.dto.PasswordResetDto;
import br.uniceub.ea.sistema_agendamento_salas.auth.model.PasswordResetToken;
import br.uniceub.ea.sistema_agendamento_salas.auth.model.User;
import br.uniceub.ea.sistema_agendamento_salas.auth.repository.PasswordResetTokenRepository;
import br.uniceub.ea.sistema_agendamento_salas.auth.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    public PasswordResetService(UserRepository userRepository,
                                PasswordResetTokenRepository tokenRepository,
                                EmailService emailService,
                                PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    public void createPasswordResetTokenForUser(String email) {
        User user =
                userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

        String token = UUID.randomUUID().toString();
        PasswordResetToken myToken = new PasswordResetToken(token, user);
        tokenRepository.save(myToken);

        String resetUrl = "http://localhost:4200/reset-password?token=" + token;
        emailService.sendEmail(user.getEmail(), "Redefinição de Senha", "Para"
                + " redefinir sua senha, clique no link: " + resetUrl);
    }

    public void resetPassword(PasswordResetDto passwordResetDto) {
        PasswordResetToken token =
                tokenRepository.findByToken(passwordResetDto.getToken()).orElseThrow(() -> new IllegalArgumentException("Token inválido."));

        if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Token expirado.");
        }

        User user = token.getUser();
        user.setPassword(passwordEncoder.encode(passwordResetDto.getNewPassword()));
        userRepository.save(user);

        tokenRepository.delete(token);
    }
}
