package br.uniceub.ea.sistema_agendamento_salas.bookings.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BookingExtensionRequestDto {

    @NotNull(message = "O novo horário de término não pode ser nulo.")
    @Future(message = "O novo horário de término deve ser no futuro.")
    private LocalDateTime newEndTime;
}
