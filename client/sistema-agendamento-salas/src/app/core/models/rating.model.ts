import { User } from '../services/auth.service';

export interface RatingRequest {
  roomId: number;
  score: number;
  comment?: string;
}

export interface RatingResponse {
  id: number;
  roomId: number;
  score: number;
  comment?: string;
  createdAt: string;
  user: User;
}

