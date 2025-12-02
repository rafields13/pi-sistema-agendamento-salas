import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { BookingExtensionRequestDto } from '../../core/models/booking-extension-request.dto';
import {
  BookingRequest,
  BookingResponse,
} from '../../core/models/booking.model';

@Injectable({
  providedIn: 'root',
})
export class BookingService {
  private apiUrl = `${environment.apiUrl}/bookings`;

  constructor(private http: HttpClient) {}

  createBooking(bookingData: BookingRequest): Observable<BookingResponse> {
    return this.http.post<BookingResponse>(this.apiUrl, bookingData);
  }

  getMyBookings(): Observable<BookingResponse[]> {
    return this.http.get<BookingResponse[]>(`${this.apiUrl}/my-bookings`);
  }

  getMyFutureBookings(): Observable<BookingResponse[]> {
    return this.http.get<BookingResponse[]>(`${this.apiUrl}/my-future-bookings`);
  }

  getBookingById(bookingId: number): Observable<BookingResponse> {
    return this.http.get<BookingResponse>(`${this.apiUrl}/${bookingId}`);
  }

  updateBooking(bookingId: number, bookingData: BookingRequest): Observable<BookingResponse> {
    return this.http.put<BookingResponse>(`${this.apiUrl}/${bookingId}`, bookingData);
  }

  cancelBooking(bookingId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${bookingId}`);
  }

  checkIn(bookingId: number): Observable<BookingResponse> {
    return this.http.put<BookingResponse>(
      `${this.apiUrl}/${bookingId}/check-in`,
      {}
    );
  }

  extendBooking(
    bookingId: number,
    payload: BookingExtensionRequestDto
  ): Observable<BookingResponse> {
    return this.http.put<BookingResponse>(
      `${this.apiUrl}/${bookingId}/extend`,
      payload
    );
  }
}
