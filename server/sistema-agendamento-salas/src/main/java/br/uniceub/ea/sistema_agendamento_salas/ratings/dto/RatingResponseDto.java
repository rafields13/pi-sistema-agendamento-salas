package br.uniceub.ea.sistema_agendamento_salas.ratings.dto;

import br.uniceub.ea.sistema_agendamento_salas.auth.dto.UserDto;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RatingResponseDto {
    private Long id;
    private Integer score;
    private String comment;
    private LocalDateTime createdAt;
    private UserDto user;
    private Long roomId;
}

