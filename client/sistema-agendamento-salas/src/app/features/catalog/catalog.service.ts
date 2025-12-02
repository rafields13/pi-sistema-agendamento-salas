import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Room } from '../../core/models/room.model';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class CatalogService {
  private apiUrl = `${environment.apiUrl}/rooms/search`;

  constructor(private http: HttpClient) { }

  searchRooms(params: any): Observable<Room[]> {
    let httpParams = new HttpParams();
    if (params.capacity) {
      httpParams = httpParams.set('capacity', params.capacity);
    }
    if (params.building) {
      httpParams = httpParams.set('building', params.building);
    }
    if (params.floor) {
      httpParams = httpParams.set('floor', params.floor);
    }
    if (params.resources) {
      httpParams = httpParams.set('resources', params.resources.join(','));
    }
    return this.http.get<Room[]>(this.apiUrl, { params: httpParams });
  }
}
