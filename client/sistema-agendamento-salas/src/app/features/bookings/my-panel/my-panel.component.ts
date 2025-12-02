import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { BookingService } from '../booking.service';
import { BookingResponse } from '../../../core/models/booking.model';
import { BookingStatusPipe } from '../../../shared/pipes/booking-status.pipe';

@Component({
  selector: 'app-my-panel',
  standalone: true,
  imports: [CommonModule, BookingStatusPipe],
  templateUrl: './my-panel.component.html',
  styleUrl: './my-panel.component.css'
})
export class MyPanelComponent implements OnInit {
  futureBookings: BookingResponse[] = [];
  isLoading = true;
  errorMessage: string | null = null;

  constructor(private bookingService: BookingService, private router: Router) {}

  ngOnInit(): void {
    this.loadFutureBookings();
  }

  loadFutureBookings(): void {
    this.isLoading = true;
    this.errorMessage = null;
    this.bookingService.getMyFutureBookings().subscribe({
      next: (bookings) => {
        this.futureBookings = bookings;
        this.isLoading = false;
      },
      error: (err) => {
        this.errorMessage = 'Não foi possível carregar os agendamentos futuros.';
        this.isLoading = false;
        console.error(err);
      },
    });
  }

  cancelBooking(bookingId: number): void {
    if (confirm('Tem certeza que deseja cancelar este agendamento?')) {
      this.bookingService.cancelBooking(bookingId).subscribe({
        next: () => {
          alert('Agendamento cancelado com sucesso!');
          this.loadFutureBookings();
        },
        error: (err) => {
          alert(
            err.error?.message || 'Não foi possível cancelar o agendamento.'
          );
        },
      });
    }
  }

  editBooking(bookingId: number): void {
    this.router.navigate(['/app/agendamentos/editar', bookingId]);
  }
}
