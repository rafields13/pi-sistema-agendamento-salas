package br.uniceub.ea.sistema_agendamento_salas.rooms.dto;

import br.uniceub.ea.sistema_agendamento_salas.resources.dto.ResourceSummaryDto;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
public class RoomDto {

    private Long id;

    @NotEmpty(message = "O nome da sala não pode ser vazio.")
    private String name;

    @Min(value = 1, message = "A capacidade da sala deve ser de pelo menos 1.")
    private int capacity;

    @NotEmpty(message = "O bloco não pode ser vazio.")
    private String building;

    @NotNull(message = "O andar não pode ser nulo.")
    private Integer floor;

    private String status;
    
    private Integer gridRow;
    private Integer gridCol;

    private Set<Long> resourceIds;

    private List<ResourceSummaryDto> resources;
    
    private Double averageRating;
    private Long ratingCount;
}