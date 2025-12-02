package br.uniceub.ea.sistema_agendamento_salas.bookings.repository;

import br.uniceub.ea.sistema_agendamento_salas.bookings.model.Booking;
import br.uniceub.ea.sistema_agendamento_salas.bookings.model.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("SELECT b FROM Booking b WHERE b.room.id = :roomId AND b.startTime < :endTime AND b.endTime > :startTime")
    List<Booking> findConflictingBookings(@Param("roomId") Long roomId,
                                          @Param("startTime") LocalDateTime startTime,
                                          @Param("endTime") LocalDateTime endTime);

    List<Booking> findByUser_EmailOrderByStartTimeDesc(String userEmail);

    List<Booking> findByUser_EmailAndStartTimeAfterOrderByStartTimeAsc(String userEmail, LocalDateTime startTime);

    @Query("SELECT b.room.id FROM Booking b WHERE :now BETWEEN b.startTime AND b.endTime")
    Set<Long> findOccupiedRoomIds(@Param("now") LocalDateTime now);

    @Query("SELECT DISTINCT b.room.id FROM Booking b WHERE b.startTime < :endTime AND b.endTime > :startTime")
    Set<Long> findRoomIdsWithConflicts(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    List<Booking> findAllByStatusAndEndTimeBetween(BookingStatus status, LocalDateTime now, LocalDateTime fifteenMinutesFromNow);

    List<Booking> findAllByStatusAndCheckinDueDateBefore(BookingStatus status, LocalDateTime now);

    List<Booking> findByStartTimeBetweenAndNotificationSentIsFalse(LocalDateTime now, LocalDateTime reminderTime);
}