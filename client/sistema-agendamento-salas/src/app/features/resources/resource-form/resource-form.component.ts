import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Resource } from '../../../core/models/resource.model';

@Component({
  selector: 'app-resource-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './resource-form.component.html',
})
export class ResourceFormComponent implements OnInit {
  @Input() resource: Resource | null = null;
  @Output() close = new EventEmitter<void>();
  @Output() save = new EventEmitter<Omit<Resource, 'id'>>();

  resourceForm: FormGroup;
  isEditMode = false;

  // ALTERAÇÃO: Lista de ícones disponíveis para seleção
  availableIcons = [
    { name: 'Televisão / Tela', class: 'fas fa-tv' },
    { name: 'Ar-Condicionado', class: 'fas fa-snowflake' },
    { name: 'Projetor de Vídeo', class: 'fas fa-video' },
    { name: 'Quadro Branco', class: 'fas fa-chalkboard-user' },
    { name: 'Computador', class: 'fas fa-desktop' },
    { name: 'Câmera de Web', class: 'fas fa-camera' },
    { name: 'Wi-Fi', class: 'fas fa-wifi' },
  ];

  constructor(private fb: FormBuilder) {
    this.resourceForm = this.fb.group({
      name: ['', Validators.required],
      description: [''],
      iconClass: ['', Validators.required], // ALTERAÇÃO
    });
  }

  ngOnInit(): void {
    this.isEditMode = !!this.resource;
    if (this.isEditMode && this.resource) {
      this.resourceForm.patchValue(this.resource);
    }
  }

  onSubmit(): void {
    if (this.resourceForm.valid) {
      this.save.emit(this.resourceForm.value);
    }
  }

  onCancel(): void {
    this.close.emit();
  }
}