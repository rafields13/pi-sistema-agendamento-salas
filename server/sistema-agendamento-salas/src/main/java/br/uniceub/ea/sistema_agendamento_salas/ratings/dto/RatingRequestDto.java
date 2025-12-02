package br.uniceub.ea.sistema_agendamento_salas.ratings.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RatingRequestDto {
    @NotNull(message = "O ID da sala é obrigatório.")
    private Long roomId;

    @NotNull(message = "A nota é obrigatória.")
    @Min(value = 1, message = "A nota deve ser no mínimo 1.")
    @Max(value = 5, message = "A nota deve ser no máximo 5.")
    private Integer score;

    @Size(max = 500, message = "O comentário não pode ter mais de 500 caracteres.")
    private String comment;
}

