package br.uniceub.ea.sistema_agendamento_salas.bookings.service;

import br.uniceub.ea.sistema_agendamento_salas.auth.dto.UserDto;
import br.uniceub.ea.sistema_agendamento_salas.auth.model.User;
import br.uniceub.ea.sistema_agendamento_salas.auth.repository.UserRepository;
import br.uniceub.ea.sistema_agendamento_salas.bookings.dto.BookingRequestDto;
import br.uniceub.ea.sistema_agendamento_salas.bookings.dto.BookingResponseDto;
import br.uniceub.ea.sistema_agendamento_salas.bookings.model.Booking;
import br.uniceub.ea.sistema_agendamento_salas.bookings.model.BookingStatus;
import br.uniceub.ea.sistema_agendamento_salas.bookings.model.RecurrenceType;
import br.uniceub.ea.sistema_agendamento_salas.bookings.repository.BookingRepository;
import br.uniceub.ea.sistema_agendamento_salas.exceptions.ResourceNotFoundException;
import br.uniceub.ea.sistema_agendamento_salas.rooms.dto.RoomDto;
import br.uniceub.ea.sistema_agendamento_salas.rooms.model.Room;
import br.uniceub.ea.sistema_agendamento_salas.rooms.repository.RoomRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final RoomRepository roomRepository;

    public BookingService(BookingRepository bookingRepository,
                          UserRepository userRepository,
                          RoomRepository roomRepository) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.roomRepository = roomRepository;
    }

    @Transactional
    public BookingResponseDto createBooking(BookingRequestDto bookingRequestDto, String userEmail) {
        if (!bookingRequestDto.getEndTime().isAfter(bookingRequestDto.getStartTime())) {
            throw new IllegalArgumentException("O horário de término deve ser" +
                    " posterior ao horário de início.");
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não" +
                        " encontrado com o email: " + userEmail));

        Room room = roomRepository.findById(bookingRequestDto.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Sala não " +
                        "encontrada com o id: " + bookingRequestDto.getRoomId()));

        RecurrenceType recurrenceType = bookingRequestDto.getRecurrenceType() != null
                ? bookingRequestDto.getRecurrenceType()
                : RecurrenceType.NONE;

        LocalDateTime recurrenceEndDate = bookingRequestDto.getRecurrenceEndDate();

        List<LocalDateTime> bookingDates = generateBookingDates(
                bookingRequestDto.getStartTime(),
                recurrenceEndDate,
                recurrenceType
        );

        List<Booking> bookingsToCreate = new ArrayList<>();
        for (LocalDateTime startTime : bookingDates) {
            LocalDateTime endTime = startTime.plus(Duration.between(
                    bookingRequestDto.getStartTime(),
                    bookingRequestDto.getEndTime()
            ));

            List<Booking> conflictingBookings =
                    bookingRepository.findConflictingBookings(
                            bookingRequestDto.getRoomId(),
                            startTime,
                            endTime
                    );

            if (!conflictingBookings.isEmpty()) {
                throw new IllegalStateException("Conflito de agendamento. A sala " +
                        "já está reservada para o horário " + startTime + ".");
            }

            Booking newBooking = new Booking();
            newBooking.setUser(user);
            newBooking.setRoom(room);
            newBooking.setStartTime(startTime);
            newBooking.setEndTime(endTime);
            newBooking.setPurpose(bookingRequestDto.getPurpose());
            newBooking.setRecurrenceType(recurrenceType);
            newBooking.setRecurrenceEndDate(recurrenceEndDate);
            newBooking.setCheckinDueDate(startTime.plusMinutes(15));

            bookingsToCreate.add(newBooking);
        }

        bookingRepository.saveAll(bookingsToCreate);

        // Retorna o primeiro booking criado
        return convertToDto(bookingsToCreate.get(0));
    }

    private List<LocalDateTime> generateBookingDates(LocalDateTime startTime,
                                                      LocalDateTime recurrenceEndDate,
                                                      RecurrenceType recurrenceType) {
        List<LocalDateTime> dates = new ArrayList<>();
        dates.add(startTime);

        if (recurrenceType == null || recurrenceType == RecurrenceType.NONE) {
            return dates;
        }

        if (recurrenceEndDate == null || !recurrenceEndDate.isAfter(startTime)) {
            return dates;
        }

        LocalDateTime currentDate = startTime;
        while (true) {
            currentDate = getNextRecurrenceDate(currentDate, recurrenceType);

            if (currentDate.isAfter(recurrenceEndDate)) {
                break;
            }

            dates.add(currentDate);
        }

        return dates;
    }

    private LocalDateTime getNextRecurrenceDate(LocalDateTime currentDate, RecurrenceType recurrenceType) {
        switch (recurrenceType) {
            case WEEKLY:
                return currentDate.plusWeeks(1);
            case BIWEEKLY:
                return currentDate.plusWeeks(2);
            case MONTHLY:
                return currentDate.plusMonths(1);
            default:
                return currentDate;
        }
    }

    @Transactional(readOnly = true)
    public List<BookingResponseDto> findBookingsByUser(String userEmail) {
        return bookingRepository.findByUser_EmailOrderByStartTimeDesc(userEmail)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BookingResponseDto> findFutureBookingsByUser(String userEmail) {
        return bookingRepository.findByUser_EmailAndStartTimeAfterOrderByStartTimeAsc(userEmail, LocalDateTime.now())
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BookingResponseDto findBookingById(Long bookingId, String userEmail) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Agendamento não encontrado com o id: " + bookingId));

        if (!booking.getUser().getEmail().equals(userEmail)) {
            throw new SecurityException("Acesso negado. Você só pode ver seus próprios agendamentos.");
        }

        return convertToDto(booking);
    }

    @Transactional
    public BookingResponseDto updateBooking(Long bookingId, BookingRequestDto bookingRequestDto, String userEmail) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Agendamento não encontrado com o id: " + bookingId));

        if (!booking.getUser().getEmail().equals(userEmail)) {
            throw new SecurityException("Acesso negado. Você só pode editar seus próprios agendamentos.");
        }

        if (booking.getStartTime().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("Não é possível editar agendamentos passados.");
        }

        if (!bookingRequestDto.getEndTime().isAfter(bookingRequestDto.getStartTime())) {
            throw new IllegalArgumentException("O horário de término deve ser posterior ao horário de início.");
        }

        // Verifica conflitos, excluindo o próprio agendamento da verificação
        List<Booking> conflictingBookings = bookingRepository.findConflictingBookings(
                        booking.getRoom().getId(),
                        bookingRequestDto.getStartTime(),
                        bookingRequestDto.getEndTime()
                ).stream()
                .filter(b -> !b.getId().equals(bookingId))
                .collect(Collectors.toList());

        if (!conflictingBookings.isEmpty()) {
            throw new IllegalStateException("Conflito de agendamento. A sala já está reservada para o novo horário.");
        }

        Room room = roomRepository.findById(bookingRequestDto.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Sala não encontrada com o id: " + bookingRequestDto.getRoomId()));

        booking.setRoom(room);
        booking.setStartTime(bookingRequestDto.getStartTime());
        booking.setEndTime(bookingRequestDto.getEndTime());
        booking.setPurpose(bookingRequestDto.getPurpose());

        bookingRepository.save(booking);
        return convertToDto(booking);
    }

    @Transactional
    public void deleteBooking(Long bookingId, String userEmail) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Agendamento" +
                        " não encontrado com o id: " + bookingId));

        if (!booking.getUser().getEmail().equals(userEmail)) {
            throw new SecurityException("Acesso negado. Você só pode cancelar" +
                    " seus próprios agendamentos.");
        }

        if (booking.getStartTime().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("Não é possível cancelar " +
                    "agendamentos passados.");
        }

        bookingRepository.delete(booking);
    }

    @Transactional
    public BookingResponseDto checkIn(Long bookingId, String userEmail) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Agendamento não encontrado com o id: " + bookingId));

        if (!booking.getUser().getEmail().equals(userEmail)) {
            throw new SecurityException("Acesso negado. Você só pode fazer check-in em seus próprios agendamentos.");
        }

//        if (booking.getStartTime().isAfter(LocalDateTime.now())) {
//            throw new IllegalStateException("O check-in só pode ser feito a partir do horário de início do agendamento.");
//        }

        if (booking.getCheckinDueDate().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("O prazo para check-in expirou.");
        }

        booking.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);

        return convertToDto(booking);
    }

    @Transactional
    public BookingResponseDto extendBooking(Long bookingId, LocalDateTime newEndTime, String userEmail) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Agendamento não encontrado com o id: " + bookingId));

        if (!booking.getUser().getEmail().equals(userEmail)) {
            throw new SecurityException("Acesso negado. Você só pode estender seus próprios agendamentos.");
        }

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalStateException("Só é possível estender agendamentos confirmados.");
        }

        if (!newEndTime.isAfter(booking.getEndTime())) {
            throw new IllegalArgumentException("O novo horário de término deve ser posterior ao horário de término atual.");
        }

        List<Booking> conflictingBookings = bookingRepository.findConflictingBookings(
                booking.getRoom().getId(),
                booking.getEndTime(),
                newEndTime
        );

        if (!conflictingBookings.isEmpty()) {
            throw new IllegalStateException("Não é possível estender o agendamento, pois a sala já está reservada para o período solicitado.");
        }

        booking.setEndTime(newEndTime);
        bookingRepository.save(booking);

        return convertToDto(booking);
    }

    @Scheduled(cron = "0 * * * * *") // Executa a cada minuto
    @Transactional
    public void sendBookingEndingSoonNotification() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime fifteenMinutesFromNow = now.plusMinutes(15);

        List<Booking> bookingsEndingSoon = bookingRepository.findAllByStatusAndEndTimeBetween(BookingStatus.CONFIRMED, now, fifteenMinutesFromNow);

        for (Booking booking : bookingsEndingSoon) {
            // Log da notificação
            System.out.println("Notificação: O agendamento da sala " + booking.getRoom().getName() + " está prestes a terminar.");
        }
    }

    @Scheduled(cron = "0 * * * * *") // Executa a cada minuto
    @Transactional
    public void cancelPendingBookings() {
        LocalDateTime now = LocalDateTime.now();
        List<Booking> pendingBookings = bookingRepository.findAllByStatusAndCheckinDueDateBefore(BookingStatus.PENDING, now);

        for (Booking booking : pendingBookings) {
            booking.setStatus(BookingStatus.CANCELED);
            bookingRepository.save(booking);
        }
    }

    private BookingResponseDto convertToDto(Booking booking) {
        BookingResponseDto dto = new BookingResponseDto();
        dto.setId(booking.getId());
        dto.setStartTime(booking.getStartTime());
        dto.setEndTime(booking.getEndTime());
        dto.setPurpose(booking.getPurpose());
        dto.setRecurrenceType(booking.getRecurrenceType());
        dto.setRecurrenceEndDate(booking.getRecurrenceEndDate());
        dto.setStatus(booking.getStatus());
        dto.setCheckinDueDate(booking.getCheckinDueDate());

        User user = booking.getUser();
        UserDto userDto = new UserDto(user.getId(), user.getName(),
                user.getEmail(), user.getRole());
        dto.setUser(userDto);

        Room room = booking.getRoom();
        RoomDto roomDto = new RoomDto();
        roomDto.setId(room.getId());
        roomDto.setName(room.getName());
        roomDto.setCapacity(room.getCapacity());
        dto.setRoom(roomDto);

        return dto;
    }
}
