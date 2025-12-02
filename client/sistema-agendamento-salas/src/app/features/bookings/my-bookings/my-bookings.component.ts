import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { interval, Subscription } from 'rxjs';
import { BookingService } from '../booking.service';
import { BookingResponse } from '../../../core/models/booking.model';
import { BookingExtensionModalComponent } from '../booking-extension-modal/booking-extension-modal.component';
import { RatingFormComponent } from '../../ratings/rating-form/rating-form.component';
import { BookingStatusPipe } from '../../../shared/pipes/booking-status.pipe';

@Component({
  selector: 'app-my-bookings',
  standalone: true,
  imports: [
    CommonModule,
    RatingFormComponent,
    BookingExtensionModalComponent,
    BookingStatusPipe,
  ],
  templateUrl: './my-bookings.component.html',
})
export class MyBookingsComponent implements OnInit, OnDestroy {
  upcomingBookings: BookingResponse[] = [];
  pastBookings: BookingResponse[] = [];
  isLoading = true;
  errorMessage: string | null = null;
  isRatingModalOpen = false;
  selectedRoomId: number | null = null;
  selectedRoomName: string = '';
  roomsRated = new Set<number>();

  isExtensionModalOpen = false;
  selectedBookingForExtension: BookingResponse | null = null;

  private timer: Subscription | undefined;

  constructor(private bookingService: BookingService) {}

  ngOnInit(): void {
    this.loadMyBookings();
    this.timer = interval(60000).subscribe(() => this.loadMyBookings());
  }

  ngOnDestroy(): void {
    if (this.timer) {
      this.timer.unsubscribe();
    }
  }

  loadMyBookings(): void {
    this.isLoading = true;
    this.errorMessage = null;
    this.bookingService.getMyBookings().subscribe({
      next: (bookings) => {
        const now = new Date();
        this.upcomingBookings = bookings
          .filter((b) => new Date(b.endTime) >= now)
          .sort((a, b) => +new Date(a.startTime) - +new Date(b.startTime));
        this.pastBookings = bookings
          .filter((b) => new Date(b.endTime) < now)
          .sort((a, b) => +new Date(b.startTime) - +new Date(a.startTime));
        this.isLoading = false;
      },
      error: (err) => {
        this.errorMessage = 'Não foi possível carregar seus agendamentos.';
        this.isLoading = false;
        console.error(err);
      },
    });
  }

  checkIn(bookingId: number): void {
    this.bookingService.checkIn(bookingId).subscribe({
      next: (updatedBooking) => {
        alert('Check-in realizado com sucesso!');
        this.updateBookingInList(updatedBooking);
      },
      error: (err) => {
        alert(err.error?.message || 'Não foi possível fazer o check-in.');
      },
    });
  }

  extendBooking(booking: BookingResponse): void {
    this.selectedBookingForExtension = booking;
    this.isExtensionModalOpen = true;
  }

  closeExtensionModal(): void {
    this.isExtensionModalOpen = false;
    this.selectedBookingForExtension = null;
  }

  onBookingExtended(updatedBooking: BookingResponse): void {
    this.updateBookingInList(updatedBooking);
    this.closeExtensionModal();
  }

  cancelBooking(bookingId: number): void {
    if (confirm('Tem certeza que deseja cancelar este agendamento?')) {
      this.bookingService.cancelBooking(bookingId).subscribe({
        next: () => {
          alert('Agendamento cancelado com sucesso!');
          this.loadMyBookings();
        },
        error: (err) => {
          alert(
            err.error?.message || 'Não foi possível cancelar o agendamento.'
          );
        },
      });
    }
  }

  isCheckInTime(booking: BookingResponse): boolean {
    const now = new Date();
    const startTime = new Date(booking.startTime);
    const fifteenMinutes = 15 * 60 * 1000;
    const checkInStartTime = new Date(startTime.getTime() - fifteenMinutes);

    const isTimeWindow = now >= checkInStartTime && now < startTime;
    const isPending = booking.status === 'PENDING';

    return isTimeWindow && isPending;
  }

  isExtensionAvailable(booking: BookingResponse): boolean {
    const now = new Date();
    const endTime = new Date(booking.endTime);
    const fifteenMinutes = 15 * 60 * 1000;
    return (
      booking.status === 'CONFIRMED' &&
      !booking.extended &&
      now >= new Date(endTime.getTime() - fifteenMinutes) &&
      now < endTime
    );
  }

  openRatingModal(roomId: number, roomName: string): void {
    this.selectedRoomId = roomId;
    this.selectedRoomName = roomName;
    this.isRatingModalOpen = true;
  }

  closeRatingModal(): void {
    this.isRatingModalOpen = false;
  }

  onRatingSuccess(): void {
    if (this.selectedRoomId) {
      this.roomsRated.add(this.selectedRoomId);
    }
    this.closeRatingModal();
    alert('Avaliação enviada com sucesso!');
  }

  private updateBookingInList(updatedBooking: BookingResponse): void {
    const index = this.upcomingBookings.findIndex(
      (b) => b.id === updatedBooking.id
    );
    if (index > -1) {
      this.upcomingBookings[index] = updatedBooking;
      this.upcomingBookings = [...this.upcomingBookings];
    }
  }
}
