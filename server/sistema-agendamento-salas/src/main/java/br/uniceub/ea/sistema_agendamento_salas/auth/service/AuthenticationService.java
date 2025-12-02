package br.uniceub.ea.sistema_agendamento_salas.auth.service;

import br.uniceub.ea.sistema_agendamento_salas.auth.dto.JwtAuthenticationResponse;
import br.uniceub.ea.sistema_agendamento_salas.auth.dto.LoginRequest;
import br.uniceub.ea.sistema_agendamento_salas.auth.dto.SignUpRequest;
import br.uniceub.ea.sistema_agendamento_salas.auth.dto.UserDto;
import br.uniceub.ea.sistema_agendamento_salas.auth.model.Role;
import br.uniceub.ea.sistema_agendamento_salas.auth.model.User;
import br.uniceub.ea.sistema_agendamento_salas.auth.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final EmailService emailService;

    public AuthenticationService(UserRepository userRepository,
                                 PasswordEncoder passwordEncoder,
                                 JwtService jwtService,
                                 AuthenticationManager authenticationManager,
                                 EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.emailService = emailService;
    }

    public void signup(SignUpRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email já está em uso.");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.ROLE_USER);
        userRepository.save(user);

        emailService.sendEmail(user.getEmail(), "Bem-vindo!", "Sua conta foi " +
                "criada com sucesso.");
    }

    public JwtAuthenticationResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(),
                        request.getPassword()));

        var user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Email ou " +
                        "senha inválidos."));

        var jwt = jwtService.generateToken(user);

        var userDto = UserDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();

        return JwtAuthenticationResponse.builder()
                .token(jwt)
                .user(userDto)
                .build();
    }
}
