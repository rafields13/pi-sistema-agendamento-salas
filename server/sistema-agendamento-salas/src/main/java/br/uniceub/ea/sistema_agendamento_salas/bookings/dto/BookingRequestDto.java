package br.uniceub.ea.sistema_agendamento_salas.bookings.dto;

import br.uniceub.ea.sistema_agendamento_salas.bookings.model.RecurrenceType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BookingRequestDto {
    @NotNull(message = "O ID da sala é obrigatório.")
    private Long roomId;

    @NotNull(message = "O horário de início é obrigatório.")
    @Future(message = "O agendamento não pode ser feito no passado.")
    private LocalDateTime startTime;

    @NotNull(message = "O horário de término é obrigatório.")
    private LocalDateTime endTime;

    private String purpose;

    private RecurrenceType recurrenceType;

    private LocalDateTime recurrenceEndDate;
}
