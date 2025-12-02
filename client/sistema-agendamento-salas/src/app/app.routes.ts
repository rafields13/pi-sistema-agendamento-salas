import { Routes } from '@angular/router';
import { LoginComponent } from './features/auth/login/login.component';
import { RegisterComponent } from './features/auth/register/register.component';
import { HomeComponent } from './features/home/home.component';
import { authGuard } from './core/guards/auth.guard';
import { MainLayoutComponent } from './core/layout/main-layout/main-layout.component';
import { RoomListComponent } from './features/rooms/room-list/room-list.component';
import { ResourceListComponent } from './features/resources/resource-list/resource-list.component';
import { MyBookingsComponent } from './features/bookings/my-bookings/my-bookings.component';
import { MyPanelComponent } from "./features/bookings/my-panel/my-panel.component";
import { BookingFormComponent } from './features/bookings/booking-form/booking-form.component';
import { CatalogComponent } from './features/catalog/catalog.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  {
    path: 'app',
    component: MainLayoutComponent,
    canActivate: [authGuard],
    children: [
      { path: 'dashboard', component: HomeComponent },
      { path: 'salas', component: RoomListComponent },
      { path: 'recursos', component: ResourceListComponent },
      { path: 'catalogo', component: CatalogComponent },
      { path: 'meus-agendamentos', component: MyBookingsComponent },
      { path: 'meu-painel', component: MyPanelComponent },
      { path: 'agendamentos/editar/:id', component: BookingFormComponent }, // New route for editing bookings
      { path: '', redirectTo: 'salas', pathMatch: 'full' },
    ],
  },
  { path: '', redirectTo: '/app/salas', pathMatch: 'full' },
  { path: '**', redirectTo: '/login' },
];
