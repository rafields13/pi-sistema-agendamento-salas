import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { RatingService } from '../rating.service';
import { RatingRequest } from '../../../core/models/rating.model';

@Component({
  selector: 'app-rating-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './rating-form.component.html',
  styleUrls: ['./rating-form.component.css'],
})
export class RatingFormComponent implements OnInit {
  @Input() roomId!: number;
  @Input() roomName!: string;
  @Output() close = new EventEmitter<void>();
  @Output() saveSuccess = new EventEmitter<void>();

  ratingForm!: FormGroup;
  isLoading = false;
  errorMessage: string | null = null;
  hoveredStar = 0;

  constructor(private fb: FormBuilder, private ratingService: RatingService) {
    this.ratingForm = this.fb.group({
      score: ['', [Validators.required, Validators.min(1), Validators.max(5)]],
      comment: ['', [Validators.maxLength(500)]],
    });
  }

  ngOnInit(): void {
    console.log('RatingFormComponent inicializado com roomId:', this.roomId, 'roomName:', this.roomName);
    if (!this.roomId) {
      console.error('Room ID não foi fornecido para o formulário de avaliação!');
    }

    // Observa mudanças no campo 'score'
    this.ratingForm.get('score')?.valueChanges.subscribe(score => {
      const commentControl = this.ratingForm.get('comment');
      if (score === 5) {
        // Se a nota for 5, limpa e desabilita o comentário
        commentControl?.setValue('');
        commentControl?.disable();
      } else {
        // Se for menor que 5, habilita o campo
        commentControl?.enable();
      }
    });
  }

  async onSubmit(): Promise<void> {
    if (this.ratingForm.invalid) {
      this.ratingForm.markAllAsTouched();
      return;
    }

    this.isLoading = true;
    this.errorMessage = null;

    const formValue = this.ratingForm.value;
    const ratingRequest: RatingRequest = {
      roomId: this.roomId,
      score: parseInt(formValue.score),
      comment: formValue.comment,
    };

    this.ratingService.createRating(ratingRequest).subscribe({
      next: () => {
        this.isLoading = false;
        this.saveSuccess.emit();
      },
      error: (err) => {
        this.errorMessage =
          err.error?.message || 'Ocorreu um erro ao tentar avaliar a sala.';
        this.isLoading = false;
      },
    });
  }

  onCancel(): void {
    this.close.emit();
  }

  setScore(score: number): void {
    this.ratingForm.patchValue({ score });
  }
}

