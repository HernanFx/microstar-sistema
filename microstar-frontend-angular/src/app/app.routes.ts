import { Routes } from '@angular/router';
import { Homecomponent } from './components/homecomponent/homecomponent';
import { Logincomponent } from './components/logincomponent/logincomponent';
import { Productolistcomponent } from './components/productocomponent/productolistcomponent/productolistcomponent';
import { Productoinsertcomponent } from './components/productocomponent/productoinsertcomponent/productoinsertcomponent';
import { Productodetailcomponent } from './components/productocomponent/productodetailcomponent/productodetailcomponent';
import { Proveedorcomponent } from './components/proveedorcomponent/proveedorcomponent';
import { Inventariocomponent } from './components/inventariocomponent/inventariocomponent';
import { Kardexcomponent } from './components/kardexcomponent/kardexcomponent';
import { Ventainsertcomponent } from './components/ventacomponent/ventainsertcomponent/ventainsertcomponent';
import { Ventalistcomponent } from './components/ventacomponent/ventalistcomponent/ventalistcomponent';
import { Ventadetailcomponent } from './components/ventacomponent/ventadetailcomponent/ventadetailcomponent';
import { Usuariocomponent } from './components/usuariocomponent/usuariocomponent';
import { Reportecomponent } from './components/reportecomponent/reportecomponent';
import { authGuard, rolGuard } from './guards/auth.guard';

const ADMIN = ['ADMINISTRADOR'];
const ALMACEN = ['ADMINISTRADOR', 'ALMACENERO'];
const VENTAS = ['ADMINISTRADOR', 'VENDEDOR'];

export const routes: Routes = [
  { path: 'login', component: Logincomponent },
  { path: '', component: Homecomponent, canActivate: [authGuard] },
  { path: 'productos', component: Productolistcomponent, canActivate: [authGuard] },
  { path: 'productos/nuevo', component: Productoinsertcomponent, canActivate: [authGuard, rolGuard], data: { roles: ADMIN } },
  { path: 'productos/:id', component: Productodetailcomponent, canActivate: [authGuard] },
  { path: 'proveedores', component: Proveedorcomponent, canActivate: [authGuard, rolGuard], data: { roles: ALMACEN } },
  { path: 'inventario', component: Inventariocomponent, canActivate: [authGuard, rolGuard], data: { roles: ALMACEN } },
  { path: 'kardex', component: Kardexcomponent, canActivate: [authGuard, rolGuard], data: { roles: ALMACEN } },
  { path: 'ventas/nueva', component: Ventainsertcomponent, canActivate: [authGuard, rolGuard], data: { roles: VENTAS } },
  { path: 'ventas/:id', component: Ventadetailcomponent, canActivate: [authGuard, rolGuard], data: { roles: VENTAS } },
  { path: 'ventas', component: Ventalistcomponent, canActivate: [authGuard, rolGuard], data: { roles: VENTAS } },
  { path: 'usuarios', component: Usuariocomponent, canActivate: [authGuard, rolGuard], data: { roles: ADMIN } },
  { path: 'reportes', component: Reportecomponent, canActivate: [authGuard, rolGuard], data: { roles: ALMACEN } },
  { path: '**', redirectTo: '' },
];
