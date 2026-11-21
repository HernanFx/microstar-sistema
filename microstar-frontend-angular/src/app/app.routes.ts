import { Routes } from '@angular/router';
import { Homecomponent } from './components/homecomponent/homecomponent';
import { Logincomponent } from './components/logincomponent/logincomponent';
import { Productolistcomponent } from './components/productocomponent/productolistcomponent/productolistcomponent';
import { authGuard } from './guards/auth.guard';

export const routes: Routes = [
  { path: 'login', component: Logincomponent },
  { path: '', component: Homecomponent, canActivate: [authGuard] },
  { path: 'productos', component: Productolistcomponent, canActivate: [authGuard] },
  { path: '**', redirectTo: '' },
];
