import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { RatingRequest, RatingResponse } from '../../core/models/rating.model';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class RatingService {
  private apiUrl = `${environment.apiUrl}/ratings`;

  constructor(private http: HttpClient) {}

  createRating(ratingRequest: RatingRequest): Observable<RatingResponse> {
    const headers = new HttpHeaders().set('Content-Type', 'application/json');
    return this.http.post<RatingResponse>(this.apiUrl, ratingRequest, { headers });
  }

  getRatingsByRoomId(roomId: number): Observable<RatingResponse[]> {
    return this.http.get<RatingResponse[]>(`${this.apiUrl}/room/${roomId}`);
  }

  getAverageRating(roomId: number): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/room/${roomId}/average`);
  }
}

