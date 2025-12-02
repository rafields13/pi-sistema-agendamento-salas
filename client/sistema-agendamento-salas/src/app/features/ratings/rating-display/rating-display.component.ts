import { Component, Input, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RatingService } from '../rating.service';
import { RatingResponse } from '../../../core/models/rating.model';

@Component({
  selector: 'app-rating-display',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './rating-display.component.html',
})
export class RatingDisplayComponent implements OnInit {
  @Input() roomId!: number;
  @Input() averageRating?: number;
  
  ratings: RatingResponse[] = [];
  isLoading = true;

  constructor(private ratingService: RatingService) {}

 ngOnInit(): void {
    this.loadRatings();
  }

  loadRatings() {
    if (!this.roomId) return;
    this.isLoading = true;
    this.ratingService.getRatingsByRoomId(this.roomId).subscribe({
      next: (ratings: RatingResponse[]) => {
        this.ratings = ratings;
        this.isLoading = false;
        console.log('Avaliações carregadas:', this.ratings);
      },
      error: (err: any) => {
        console.error('Erro ao carregar avaliações:', err);
        this.isLoading = false;
      }
    });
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
}

