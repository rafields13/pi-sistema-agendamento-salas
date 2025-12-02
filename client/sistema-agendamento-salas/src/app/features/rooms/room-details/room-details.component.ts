import { Component, Input, OnInit, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Room } from '../../../core/models/room.model';
import { RatingService } from '../../ratings/rating.service';
import { RatingResponse } from '../../../core/models/rating.model';

@Component({
  selector: 'app-room-details',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './room-details.component.html',
  styleUrls: ['./room-details.component.css']
})
export class RoomDetailsComponent implements OnInit {
  @Input() room!: Room;
  @Output() close = new EventEmitter<void>();
  
  ratings: RatingResponse[] = [];
  isLoading = false;
  
  // Distribuição de avaliações por nota
  ratingDistribution: { star: number; count: number }[] = [];
  averageRating = 0;
  
  constructor(private ratingService: RatingService) {}
  
  ngOnInit(): void {
    if (this.room?.id) {
      this.loadRatings();
    }
  }
  
  loadRatings(): void {
    this.isLoading = true;
    this.ratingService.getRatingsByRoomId(this.room.id).subscribe({
      next: (ratings: RatingResponse[]) => {
        this.ratings = ratings;
        this.calculateDistribution();
        this.isLoading = false;
      },
      error: (err: any) => {
        console.error('Erro ao carregar avaliações', err);
        this.isLoading = false;
      }
    });
  }
  
  calculateDistribution(): void {
    // Inicializa contador para cada estrela
    const counts = [0, 0, 0, 0, 0];
    let total = 0;
    let sum = 0;
    
    this.ratings.forEach(rating => {
      if (rating.score >= 1 && rating.score <= 5) {
        counts[rating.score - 1]++;
        sum += rating.score;
        total++;
      }
    });
    
    // Cria array de distribuição
    this.ratingDistribution = [5, 4, 3, 2, 1].map(star => ({
      star,
      count: counts[star - 1]
    }));
    
    // Calcula média
    this.averageRating = total > 0 ? sum / total : 0;
  }
  
  formatDate(dateString: string): string {
    const date = new Date(dateString);
    return new Intl.DateTimeFormat('pt-BR', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    }).format(date);
  }
  
  getStarFilled(stars: number): string {
    const fullStars = Math.floor(stars);
    const hasHalfStar = stars % 1 >= 0.5;
    
    let result = '⭐'.repeat(fullStars);
    if (hasHalfStar) {
      result += '⭐';
    }
    return result;
  }
  
  getPercentage(count: number): number {
    if (this.ratings.length === 0) return 0;
    return (count / this.ratings.length) * 100;
  }
  
  getBarColor(star: number): string {
    const colors: { [key: number]: string } = {
      5: '#22c55e', // green
      4: '#84cc16', // lime
      3: '#f59e0b', // amber
      2: '#f97316', // orange
      1: '#ef4444'  // red
    };
    return colors[star] || '#667eea';
  }
  
  onClose(): void {
    this.close.emit();
  }
}

