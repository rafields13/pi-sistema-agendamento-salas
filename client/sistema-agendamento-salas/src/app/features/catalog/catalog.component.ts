import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, FormArray, FormControl } from '@angular/forms';
import { CatalogService } from './catalog.service';
import { ResourceService } from '../resources/resource.service';
import { Room } from '../../core/models/room.model';
import { Resource } from '../../core/models/resource.model';
import { Observable } from 'rxjs';
import { tap } from 'rxjs/operators';
import { RoomDetailsComponent } from '../rooms/room-details/room-details.component';

@Component({
  selector: 'app-catalog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RoomDetailsComponent],
  templateUrl: './catalog.component.html',
  styleUrls: ['./catalog.component.css']
})
export class CatalogComponent implements OnInit {
  filterForm: FormGroup;
  rooms$: Observable<Room[]> | undefined;
  resources: Resource[] = [];
  selectedRoomForDetails: Room | null = null;

  constructor(
    private fb: FormBuilder,
    private catalogService: CatalogService,
    private resourceService: ResourceService
  ) {
    this.filterForm = this.fb.group({
      capacity: [null],
      building: [''],
      floor: [null],
      resources: this.fb.array([])
    });
  }

  ngOnInit(): void {
    this.resourceService.getResources().pipe(
      tap(resources => {
        this.resources = resources;
        resources.forEach(() => {
          (this.filterForm.get('resources') as FormArray).push(new FormControl(false));
        });
      })
    ).subscribe();
    this.onSearch();
  }

  onSearch(): void {
    const filters = this.filterForm.value;
    const selectedResources = this.filterForm.value.resources
      .map((checked: boolean, i: number) => checked ? this.resources[i].id : null)
      .filter((id: number | null) => id !== null);

    const params: any = {
      capacity: filters.capacity,
      building: filters.building,
      floor: filters.floor,
      resources: selectedResources
    };

    this.rooms$ = this.catalogService.searchRooms(params);
  }

  openRoomDetails(room: Room): void {
    this.selectedRoomForDetails = room;
  }

  closeRoomDetails(): void {
    this.selectedRoomForDetails = null;
  }
}
