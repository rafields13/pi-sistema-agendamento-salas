import { Room } from './room.model';
import { User } from '../services/auth.service';

export type RecurrenceType = 'NONE' | 'WEEKLY' | 'BIWEEKLY' | 'MONTHLY';

export interface BookingRequest {
  roomId: number;
  startTime: string;
  endTime: string;
  purpose?: string;
  recurrenceType?: RecurrenceType;
  recurrenceEndDate?: string;
}

export interface BookingResponse {
  id: number;
  startTime: string;
  endTime: string;
  purpose?: string;
  recurrenceType?: RecurrenceType;
  recurrenceEndDate?: string;
  user: User;
  room: Room;
  status: 'CONFIRMED' | 'PENDING' | 'CANCELED' | 'COMPLETED';
  extended: boolean;
}
