import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { BookingService } from '../booking.service';
import { BookingResponse } from '../../../core/models/booking.model';

@Component({
  selector: 'app-booking-extension-modal',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './booking-extension-modal.component.html',
  styleUrls: ['./booking-extension-modal.component.css']
})
export class BookingExtensionModalComponent {
  @Input() booking!: BookingResponse;
  @Output() close = new EventEmitter<void>();
  @Output() bookingExtended = new EventEmitter<BookingResponse>();

  extensionForm: FormGroup;
  successMessage: string | null = null;
  errorMessage: string | null = null;

  constructor(
    private fb: FormBuilder,
    private bookingService: BookingService
  ) {
    this.extensionForm = this.fb.group({
      newEndTime: ['', Validators.required]
    });
  }

  extendBooking(): void {
    if (this.extensionForm.valid) {
      const { newEndTime } = this.extensionForm.value; // e.g., "14:30"

      // Combine the original booking date with the new time
      const originalDate = new Date(this.booking.startTime);
      const [hours, minutes] = newEndTime.split(':').map(Number);

      const newEndDateTime = new Date(
        originalDate.getFullYear(),
        originalDate.getMonth(),
        originalDate.getDate(),
        hours,
        minutes
      );

      if (newEndDateTime <= new Date(this.booking.endTime)) {
        this.errorMessage = 'O novo horário de término deve ser posterior ao horário de término atual.';
        return;
      }

      // Format the date to a local ISO-like string without timezone conversion
      const pad = (num: number) => num.toString().padStart(2, '0');
      const localISOString = `${newEndDateTime.getFullYear()}-${pad(newEndDateTime.getMonth() + 1)}-${pad(newEndDateTime.getDate())}T${pad(newEndDateTime.getHours())}:${pad(newEndDateTime.getMinutes())}:${pad(newEndDateTime.getSeconds())}`;

      this.bookingService.extendBooking(this.booking.id, { newEndTime: localISOString }).subscribe({
        next: (updatedBooking) => {
          this.successMessage = 'Reserva estendida com sucesso!';
          this.errorMessage = null;
          this.bookingExtended.emit(updatedBooking);
          setTimeout(() => this.closeModal(), 2000);
        },
        error: (err) => {
          this.errorMessage = err.error?.message || 'Falha ao estender a reserva. O horário pode não estar disponível.';
          this.successMessage = null;
        }
      });
    }
  }

  closeModal(): void {
    this.close.emit();
  }
}
