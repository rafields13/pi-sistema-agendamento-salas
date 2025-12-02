package br.uniceub.ea.sistema_agendamento_salas.bookings.dto;

import br.uniceub.ea.sistema_agendamento_salas.auth.dto.UserDto;
import br.uniceub.ea.sistema_agendamento_salas.bookings.model.BookingStatus;
import br.uniceub.ea.sistema_agendamento_salas.bookings.model.RecurrenceType;
import br.uniceub.ea.sistema_agendamento_salas.rooms.dto.RoomDto;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BookingResponseDto {

    private Long id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String purpose;
    private RecurrenceType recurrenceType;
    private LocalDateTime recurrenceEndDate;
    private UserDto user;
    private RoomDto room;
    private BookingStatus status;
    private LocalDateTime checkinDueDate;
}
