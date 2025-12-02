import { Component, OnInit, NgZone } from '@angular/core';
import { RoomService } from '../room.service';
import { Room } from '../../../core/models/room.model';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../../core/services/auth.service';
import { RoomFormComponent } from '../room-form/room-form.component';
import { BookingFormComponent } from '../../bookings/booking-form/booking-form.component';
import { RoomDetailsComponent } from '../room-details/room-details.component';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-room-list',
  standalone: true,
  imports: [CommonModule, RoomFormComponent, BookingFormComponent, RoomDetailsComponent, FormsModule],
  templateUrl: './room-list.component.html',
})
export class RoomListComponent implements OnInit {
  rooms: Room[] = [];
  filteredRooms: Room[] = [];
  availableBlocks: string[] = [];
  availableFloors: (string | number)[] = [];
  selectedBlock: string | null = null;
  selectedFloor: string | number | null = null;
  isLoading = true;
  isUserAdmin = false;
  isModalOpen = false;
  currentRoom: Room | null = null;
  isBookingModalOpen = false;
  selectedRoomForBookingId: number | null = null;
  selectedRoomForDetails: Room | null = null;
  
  selectedDate: string;
  startTime: string;
  endTime: string;
  
  layoutDefinitions: { [key: string]: { rows: number, cols: number, mainCorridorRow: number, mainCorridorCol: number, quadrantCorridorRows?: number[], quadrantCorridorCols?: number[] } } = {
    'Prédio Principal-1': { rows: 7, cols: 9, mainCorridorRow: 4, mainCorridorCol: 5, quadrantCorridorRows: [2, 6], quadrantCorridorCols: [3, 7] },
    'Bloco A-1': { rows: 7, cols: 7, mainCorridorRow: 4, mainCorridorCol: 4, quadrantCorridorRows: [2, 6], quadrantCorridorCols: [2, 6] },
    'Bloco A-2': { rows: 7, cols: 7, mainCorridorRow: 4, mainCorridorCol: 4, quadrantCorridorRows: [2, 6], quadrantCorridorCols: [2, 6] },
    'Bloco B-1': { rows: 7, cols: 7, mainCorridorRow: 4, mainCorridorCol: 4, quadrantCorridorRows: [2, 6], quadrantCorridorCols: [2, 6] },
    'Bloco B-2': { rows: 7, cols: 7, mainCorridorRow: 4, mainCorridorCol: 4, quadrantCorridorRows: [2, 6], quadrantCorridorCols: [2, 6] },
    'Bloco B-3': { rows: 5, cols: 7, mainCorridorRow: 3, mainCorridorCol: 4, quadrantCorridorRows: [1, 5], quadrantCorridorCols: [3, 5] },
    'Bloco C-1': { rows: 7, cols: 7, mainCorridorRow: 4, mainCorridorCol: 4, quadrantCorridorRows: [2, 6], quadrantCorridorCols: [2, 6] },
    'Bloco C-2': { rows: 7, cols: 7, mainCorridorRow: 4, mainCorridorCol: 4, quadrantCorridorRows: [2, 6], quadrantCorridorCols: [2, 6] },
    'Bloco C-3': { rows: 5, cols: 7, mainCorridorRow: 3, mainCorridorCol: 4, quadrantCorridorRows: [1, 5], quadrantCorridorCols: [3, 5] },
  };

  legendIcons = [
    { name: 'Televisão / Tela', class: 'fas fa-tv' },
    { name: 'Ar-Condicionado', class: 'fas fa-snowflake' },
    { name: 'Projetor de Vídeo', class: 'fas fa-video' },
    { name: 'Quadro Branco', class: 'fas fa-chalkboard-user' },
    { name: 'Computador', class: 'fas fa-desktop' },
    { name: 'Câmera de Web', class: 'fas fa-camera' },
    { name: 'Wi-Fi', class: 'fas fa-wifi' },
  ];
  
  currentLayout: any = { rows: 1, cols: 1 };
  isLayoutDefined = true;

  constructor(
    private roomService: RoomService,
    private authService: AuthService,
    private zone: NgZone
  ) {
    const now = new Date();
    this.selectedDate = `${now.getFullYear()}-${(now.getMonth() + 1).toString().padStart(2, '0')}-${now.getDate().toString().padStart(2, '0')}`;
    
    const startHour = Math.min(now.getHours() + 1, 22);
    const endHour = Math.min(startHour + 2, 23);
    
    this.startTime = `${startHour.toString().padStart(2, '0')}:00`;
    this.endTime = `${endHour.toString().padStart(2, '0')}:00`;
  }

  ngOnInit(): void {
    this.isUserAdmin = this.authService.isAdmin();
    this.loadRooms();
  }

  loadRooms(): void {
    this.isLoading = true;
    
    const startDateTime = `${this.selectedDate}T${this.startTime}:00`;
    const endDateTime = `${this.selectedDate}T${this.endTime}:00`;

    this.roomService.getRooms({ startTime: startDateTime, endTime: endDateTime }).subscribe({
      next: (data: Room[]) => {
        this.zone.run(() => {
          this.rooms = Array.isArray(data) ? data : [];
          this.availableBlocks = [...new Set(this.rooms.map(room => room.building).filter(Boolean) as string[])];
          this.applyFilters();
          this.isLoading = false;
        });
      },
      error: (err) => {
        this.zone.run(() => {
          console.error('Erro ao carregar salas', err);
          this.isLoading = false;
        });
      },
    });
  }

  onDateTimeChange(): void {
    this.loadRooms();
  }

  onBlockSelect(event: Event): void {
    const selectElement = event.target as HTMLSelectElement;
    const blockName = selectElement.value;
    this.selectedBlock = blockName || null;
    this.selectedFloor = null;
    this.availableFloors = [];
    if (this.selectedBlock) {
      const floorsInBlock = this.rooms.filter(room => room.building === this.selectedBlock && room.floor != null).map(room => room.floor!);
      this.availableFloors = [...new Set(floorsInBlock)].sort((a, b) => +a - +b);
      if (this.availableFloors.length > 0) {
        this.onFloorSelect(this.availableFloors[0]);
      } else {
        this.applyFilters();
      }
    } else {
      this.applyFilters();
    }
  }
  
  onFloorSelect(floor: string | number | null): void {
    this.selectedFloor = floor;
    this.applyFilters();
  }

  private applyFilters(): void {
    let roomsToFilter = this.rooms;
    if (!this.selectedBlock || this.selectedFloor === null) {
      this.filteredRooms = [];
      return;
    }
    const layoutKey = `${this.selectedBlock}-${this.selectedFloor}`;
    this.currentLayout = this.layoutDefinitions[layoutKey] || { rows: 4, cols: 5, mainCorridorRow: 0, mainCorridorCol: 0 };
    roomsToFilter = roomsToFilter.filter(room => room.building === this.selectedBlock && room.floor === this.selectedFloor);
    this.filteredRooms = roomsToFilter;
  }

  openBookingModal(roomId: number): void {
    const room = this.rooms.find(r => r.id === roomId);
    if (room && room.status === 'ocupada') {
      alert('Esta sala já está ocupada.');
      return;
    }
    this.selectedRoomForBookingId = roomId;
    this.isBookingModalOpen = true;
  }

  deleteRoom(id: number): void {
    if (confirm('Tem certeza que deseja excluir esta sala?')) {
      this.roomService.deleteRoom(id).subscribe({
        next: () => this.loadRooms(),
        error: (err) => {
          console.error('Erro ao excluir sala', err);
          alert('Não foi possível excluir a sala.');
        },
      });
    }
  }

  openAddModal(): void {
    this.currentRoom = null;
    this.isModalOpen = true;
  }

  openEditModal(room: Room): void {
    this.currentRoom = room;
    this.isModalOpen = true;
  }

  closeModal(): void {
    this.isModalOpen = false;
    this.currentRoom = null;
  }

  onSaveRoom(roomData: Omit<Room, 'id'>): void {
    const operation = this.currentRoom
      ? this.roomService.updateRoom(this.currentRoom.id, roomData)
      : this.roomService.createRoom(roomData);

    operation.subscribe({
      next: () => {
        this.loadRooms();
        this.closeModal();
      },
      error: (err) => console.error('Erro ao salvar sala', err),
    });
  }

  closeBookingModal(): void {
    this.isBookingModalOpen = false;
    this.selectedRoomForBookingId = null;
  }

  onBookingSuccess(): void {
    this.closeBookingModal();
    this.loadRooms();
    alert('Sala agendada com sucesso!');
  }
  
  openRoomDetails(room: Room): void {
    this.selectedRoomForDetails = room;
  }
  
  closeRoomDetails(): void {
    this.selectedRoomForDetails = null;
  }
}