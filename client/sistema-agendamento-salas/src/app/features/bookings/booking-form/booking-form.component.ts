import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import {
  AbstractControl,
  FormBuilder,
  FormGroup,
  ReactiveFormsModule,
  ValidationErrors,
  ValidatorFn,
  Validators,
} from '@angular/forms';
import { CommonModule, Location } from '@angular/common'; // Import Location
import { BookingRequest, BookingResponse } from '../../../core/models/booking.model';
import { BookingService } from '../booking.service';
import { ActivatedRoute, Router } from '@angular/router'; // Import Router
import { Observable } from 'rxjs';

export const endTimeAfterStartTimeValidator: ValidatorFn = (
  control: AbstractControl
): ValidationErrors | null => {
  const startTime = control.get('startTime')?.value;
  const endTime = control.get('endTime')?.value;
  return startTime && endTime && new Date(startTime) >= new Date(endTime)
    ? { endTimeBeforeStartTime: true }
    : null;
};

@Component({
  selector: 'app-booking-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './booking-form.component.html',
})
export class BookingFormComponent implements OnInit {
  @Input() roomId!: number;
  @Input() bookingId?: number; // Optional booking ID for editing
  @Output() close = new EventEmitter<void>();
  @Output() saveSuccess = new EventEmitter<void>();

  bookingForm: FormGroup;
  errorMessage: string | null = null;
  isLoading = false;
  isModal = true; // Property to check if it's a modal

  constructor(
    private fb: FormBuilder,
    private bookingService: BookingService,
    private route: ActivatedRoute,
    private router: Router, // Inject Router
    private location: Location // Inject Location
  ) {
    this.bookingForm = this.fb.group(
      {
        startTime: ['', [Validators.required]],
        endTime: ['', [Validators.required]],
        purpose: [''],
        recurrenceType: ['NONE'],
        recurrenceEndDate: [''],
      },
      { validators: endTimeAfterStartTimeValidator }
    );
  }

  ngOnInit(): void {
    if (this.bookingId) {
      this.isModal = false;
      this.loadBookingForEdit(this.bookingId);
    } else if (this.route.snapshot.paramMap.has('id')) {
      this.isModal = false;
      this.bookingId = Number(this.route.snapshot.paramMap.get('id'));
      this.loadBookingForEdit(this.bookingId);
    } else if (!this.roomId) {
      console.error(
        'Room ID não foi fornecido para o formulário de agendamento!'
      );
    }
  }

  loadBookingForEdit(id: number): void {
    this.isLoading = true;
    this.bookingService.getBookingById(id).subscribe({
      next: (booking) => {
        this.bookingForm.patchValue({
          startTime: this.formatDateForInput(booking.startTime),
          endTime: this.formatDateForInput(booking.endTime),
          purpose: booking.purpose,
          recurrenceType: booking.recurrenceType || 'NONE',
          recurrenceEndDate: booking.recurrenceEndDate,
        });
        this.roomId = booking.room.id;
        this.isLoading = false;
      },
      error: (err) => {
        this.errorMessage = 'Não foi possível carregar o agendamento para edição.';
        this.isLoading = false;
        console.error(err);
      },
    });
  }

  async onSubmit(): Promise<void> {
    if (this.bookingForm.invalid) {
      this.bookingForm.markAllAsTouched();
      return;
    }

    this.isLoading = true;
    this.errorMessage = null;

    const formValue = this.bookingForm.value;
    const bookingRequest: BookingRequest = {
      roomId: this.roomId,
      startTime: formValue.startTime,
      endTime: formValue.endTime,
      purpose: formValue.purpose,
      recurrenceType: formValue.recurrenceType === 'NONE' ? undefined : formValue.recurrenceType,
      recurrenceEndDate: formValue.recurrenceEndDate || undefined,
    };

    let operation: Observable<any>;

    if (this.bookingId) {
      operation = this.bookingService.updateBooking(this.bookingId, bookingRequest);
    } else {
      operation = this.bookingService.createBooking(bookingRequest);
    }

    operation.subscribe({
      next: () => {
        this.isLoading = false;
        if (this.bookingId) {
          alert('Agendamento atualizado com sucesso!');
          this.router.navigate(['/app/meu-painel']);
        } else {
          this.saveSuccess.emit();
          this.close.emit();
        }
      },
      error: (err) => {
        this.errorMessage =
          err.error?.message ||
          'Ocorreu um erro ao tentar agendar/atualizar. Tente novamente.';
        this.isLoading = false;
      },
    });
  }

  onCancel(): void {
    if (this.bookingId) {
      this.location.back();
    } else {
      this.close.emit();
    }
  }

  private formatDateForInput(dateStr: string): string {
    const date = new Date(dateStr);
    const timezoneOffset = date.getTimezoneOffset() * 60000;
    const localDate = new Date(date.getTime() - timezoneOffset);
    return localDate.toISOString().slice(0, 16);
  }
}
