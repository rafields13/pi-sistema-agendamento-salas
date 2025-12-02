package br.uniceub.ea.sistema_agendamento_salas.resources.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResourceSummaryDto {
    private Long id;
    private String name;
    private String iconClass; // ALTERAÇÃO: Campo adicionado
}