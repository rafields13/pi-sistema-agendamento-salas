
import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import {
  FormBuilder,
  FormGroup,
  ReactiveFormsModule,
  Validators,
  FormArray,
} from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Room } from '../../../core/models/room.model';
import { Resource } from '../../../core/models/resource.model';
import { ResourceService } from '../../resources/resource.service';

@Component({
  selector: 'app-room-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './room-form.component.html',
})
export class RoomFormComponent implements OnInit {
  @Input() room: Room | null = null;
  @Output() close = new EventEmitter<void>();
  @Output() save = new EventEmitter<Omit<Room, 'id'>>();

  roomForm: FormGroup;
  isEditMode = false;
  allResources: Resource[] = [];

  constructor(
    private fb: FormBuilder,
    private resourceService: ResourceService
  ) {
    this.roomForm = this.fb.group({
      name: ['', [Validators.required]],
      // location: [''], // Campo antigo, pode ser removido se não for mais usado
      
      // NOVOS CONTROLES NO FORMULÁRIO
      building: ['', [Validators.required]],
      floor: [null, [Validators.required]],

      capacity: [1, [Validators.required, Validators.min(1)]],
      resources: this.fb.array([]),
    });
  }

  ngOnInit(): void {
    this.isEditMode = !!this.room;

    this.resourceService.getResources().subscribe((resources) => {
      this.allResources = resources;
      this.addResourceCheckboxes();

      if (this.isEditMode && this.room) {
        // O patchValue irá preencher os novos campos automaticamente se eles existirem no objeto 'room'
        this.roomForm.patchValue(this.room);
        this.checkInitialResources();
      }
    });
  }

  private addResourceCheckboxes() {
    this.allResources.forEach(() =>
      this.resourcesFormArray.push(this.fb.control(false))
    );
  }



  private checkInitialResources() {
    if (this.room && this.room.resourceIds) {
      this.allResources.forEach((resource, index) => {
        if (this.room!.resourceIds!.includes(resource.id)) {
          this.resourcesFormArray.at(index).setValue(true);
        }
      });
    }
  }

  get resourcesFormArray(): FormArray {
    return this.roomForm.controls['resources'] as FormArray;
  }

  onSubmit(): void {
    if (this.roomForm.invalid) {
      this.roomForm.markAllAsTouched();
      return;
    }

    const selectedResourceIds = this.roomForm.value.resources
      .map((checked: boolean, i: number) =>
        checked ? this.allResources[i].id : null
      )
      .filter((id: number | null) => id !== null);

    // PAYLOAD ATUALIZADO PARA INCLUIR OS NOVOS CAMPOS
    const payload = {
      name: this.roomForm.value.name,
      // location: this.roomForm.value.location,
      building: this.roomForm.value.building,
      floor: this.roomForm.value.floor,
      capacity: this.roomForm.value.capacity,
      resourceIds: selectedResourceIds,
    };

    this.save.emit(payload);
  }

  onCancel(): void {
    this.close.emit();
  }
}