package br.uniceub.ea.sistema_agendamento_salas.shared.service;

import br.uniceub.ea.sistema_agendamento_salas.auth.service.EmailService;
import br.uniceub.ea.sistema_agendamento_salas.bookings.model.Booking;
import br.uniceub.ea.sistema_agendamento_salas.bookings.repository.BookingRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class NotificationService {

    private final BookingRepository bookingRepository;
    private final EmailService emailService;

    public NotificationService(BookingRepository bookingRepository, EmailService emailService) {
        this.bookingRepository = bookingRepository;
        this.emailService = emailService;
    }

    @Scheduled(cron = "0 * * * * *") // Runs every minute for testing
    @Transactional
    public void sendBookingReminders() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reminderTime = now.plusMinutes(15);

        List<Booking> upcomingBookings = bookingRepository.findByStartTimeBetweenAndNotificationSentIsFalse(now, reminderTime);

        for (Booking booking : upcomingBookings) {
            String userEmail = booking.getUser().getEmail();
            String subject = "Lembrete de Agendamento de Sala";
            String text = "Olá, " + booking.getUser().getName() + "!\n\n" +
                    "Este é um lembrete para o seu agendamento de sala:\n\n" +
                    "Sala: " + booking.getRoom().getName() + "\n" +
                    "Data de Início: " + formatDateTime(booking.getStartTime()) + "\n" +
                    "Data de Fim: " + formatDateTime(booking.getEndTime()) + "\n\n" +
                    "Atenciosamente,\n" +
                    "Sistema de Agendamento de Salas";

            emailService.sendEmail(userEmail, subject, text);
            booking.setNotificationSent(true);
            bookingRepository.save(booking);
        }
    }

    private String formatDateTime(LocalDateTime dateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return dateTime.format(formatter);
    }
}
