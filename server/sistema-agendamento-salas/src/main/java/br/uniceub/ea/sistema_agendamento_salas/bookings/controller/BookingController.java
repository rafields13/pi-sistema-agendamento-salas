package br.uniceub.ea.sistema_agendamento_salas.bookings.controller;

import br.uniceub.ea.sistema_agendamento_salas.bookings.dto.BookingExtensionRequestDto;
import br.uniceub.ea.sistema_agendamento_salas.bookings.dto.BookingRequestDto;
import br.uniceub.ea.sistema_agendamento_salas.bookings.dto.BookingResponseDto;
import br.uniceub.ea.sistema_agendamento_salas.bookings.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@PreAuthorize("isAuthenticated()")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<BookingResponseDto> createBooking(@Valid @RequestBody BookingRequestDto bookingRequestDto, Authentication authentication) {
        String userEmail = authentication.getName();

        BookingResponseDto createdBooking =
                bookingService.createBooking(bookingRequestDto, userEmail);

        return new ResponseEntity<>(createdBooking, HttpStatus.CREATED);
    }

    @GetMapping("/my-bookings")
    public ResponseEntity<List<BookingResponseDto>> getMyBookings(Authentication authentication) {
        String userEmail = authentication.getName();
        List<BookingResponseDto> bookings =
                bookingService.findBookingsByUser(userEmail);
        return ResponseEntity.ok(bookings);
    }

    @GetMapping("/my-future-bookings")
    public ResponseEntity<List<BookingResponseDto>> getMyFutureBookings(Authentication authentication) {
        String userEmail = authentication.getName();
        List<BookingResponseDto> bookings =
                bookingService.findFutureBookingsByUser(userEmail);
        return ResponseEntity.ok(bookings);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponseDto> getBookingById(@PathVariable Long id, Authentication authentication) {
        String userEmail = authentication.getName();
        BookingResponseDto booking = bookingService.findBookingById(id, userEmail);
        return ResponseEntity.ok(booking);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookingResponseDto> updateBooking(@PathVariable Long id, @Valid @RequestBody BookingRequestDto bookingRequestDto, Authentication authentication) {
        String userEmail = authentication.getName();
        BookingResponseDto updatedBooking = bookingService.updateBooking(id, bookingRequestDto, userEmail);
        return ResponseEntity.ok(updatedBooking);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelBooking(@PathVariable Long id,
                                              Authentication authentication) {
        String userEmail = authentication.getName();
        bookingService.deleteBooking(id, userEmail);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/check-in")
    public ResponseEntity<BookingResponseDto> checkIn(@PathVariable Long id, Authentication authentication) {
        String userEmail = authentication.getName();
        BookingResponseDto booking = bookingService.checkIn(id, userEmail);
        return ResponseEntity.ok(booking);
    }

    @PutMapping("/{id}/extend")
    public ResponseEntity<BookingResponseDto> extendBooking(@PathVariable Long id, @Valid @RequestBody BookingExtensionRequestDto extensionRequestDto, Authentication authentication) {
        String userEmail = authentication.getName();
        BookingResponseDto booking = bookingService.extendBooking(id, extensionRequestDto.getNewEndTime(), userEmail);
        return ResponseEntity.ok(booking);
    }
}
