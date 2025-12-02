import { Component, OnInit } from '@angular/core';
import { ResourceService } from '../resource.service';
import { Resource } from '../../../core/models/resource.model';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../../core/services/auth.service';
import { ResourceFormComponent } from '../resource-form/resource-form.component';

@Component({
  selector: 'app-resource-list',
  standalone: true,
  imports: [CommonModule, ResourceFormComponent],
  templateUrl: './resource-list.component.html',
})
export class ResourceListComponent implements OnInit {
  resources: Resource[] = [];
  isLoading = true;
  isUserAdmin = false;

  isModalOpen = false;
  currentResource: Resource | null = null;

  constructor(
    private resourceService: ResourceService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.isUserAdmin = this.authService.isAdmin();
    this.loadResources();
  }

  loadResources(): void {
    this.isLoading = true;
    this.resourceService.getResources().subscribe({
      next: (data) => {
        this.resources = data;
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Erro ao carregar recursos', err);
        this.isLoading = false;
      },
    });
  }

  deleteResource(id: number): void {
    if (confirm('Tem certeza que deseja excluir este recurso?')) {
      this.resourceService.deleteResource(id).subscribe({
        next: () => {
          this.resources = this.resources.filter(
            (resource) => resource.id !== id
          );
          alert('Recurso excluído com sucesso!');
        },
        error: (err) => {
          console.error('Erro ao excluir recurso', err);
          alert('Não foi possível excluir o recurso.');
        },
      });
    }
  }

  openAddModal(): void {
    this.currentResource = null;
    this.isModalOpen = true;
  }

  openEditModal(resource: Resource): void {
    this.currentResource = resource;
    this.isModalOpen = true;
  }

  closeModal(): void {
    this.isModalOpen = false;
    this.currentResource = null;
  }

  onSaveResource(resourceData: Omit<Resource, 'id'>): void {
    const operation = this.currentResource
      ? this.resourceService.updateResource(
          this.currentResource.id,
          resourceData
        )
      : this.resourceService.createResource(resourceData);

    operation.subscribe({
      next: () => {
        this.loadResources();
        this.closeModal();
      },
      error: (err) => {
        console.error('Erro ao salvar recurso', err);
      },
    });
  }
}
