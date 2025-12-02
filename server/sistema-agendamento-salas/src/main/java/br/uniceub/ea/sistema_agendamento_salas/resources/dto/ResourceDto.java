package br.uniceub.ea.sistema_agendamento_salas.resources.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class ResourceDto {

    private Long id;

    @NotEmpty(message = "O nome do recurso não pode ser vazio.")
    private String name;

    private String description;

    private String iconClass;

}
