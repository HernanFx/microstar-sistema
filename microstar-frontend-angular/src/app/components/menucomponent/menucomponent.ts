import { Component, inject, output } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatMenuModule } from '@angular/material/menu';
import { MatDividerModule } from '@angular/material/divider';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { SEGURIDAD_ACTIVA } from '../../config';

interface Opcion {
  texto: string;
  ruta: string;
  icono: string;
  roles: string[];
  exacta?: boolean;
}

interface Grupo {
  nombre: string;
  opciones: Opcion[];
}

const TODOS = ['ADMINISTRADOR', 'VENDEDOR', 'ALMACENERO'];
const VENTAS = ['ADMINISTRADOR', 'VENDEDOR'];
const ALMACEN = ['ADMINISTRADOR', 'ALMACENERO'];

@Component({
  selector: 'app-menucomponent',
  imports: [MatIconModule, MatButtonModule, MatMenuModule, MatDividerModule, RouterLink, RouterLinkActive],
  templateUrl: './menucomponent.html',
  styleUrl: './menucomponent.css',
})
export class Menucomponent {
  auth = inject(AuthService);
  // Sin inicio de sesion se puede cambiar de perfil; con sesion, se cierra la sesion
  modoPerfiles = !SEGURIDAD_ACTIVA;

  // Avisa al contenedor para cerrar el menu en pantallas angostas
  navegar = output<void>();

  // HU-04: cada opcion indica los roles que la pueden ver
  grupos: Grupo[] = [
    {
      nombre: 'Ventas',
      opciones: [
        { texto: 'Inicio', ruta: '/', icono: 'space_dashboard', roles: TODOS, exacta: true },
        { texto: 'Nueva venta', ruta: '/ventas/nueva', icono: 'point_of_sale', roles: VENTAS },
        { texto: 'Historial de ventas', ruta: '/ventas', icono: 'receipt_long', roles: VENTAS, exacta: true },
      ],
    },
    {
      nombre: 'Inventario',
      opciones: [
        { texto: 'Productos', ruta: '/productos', icono: 'inventory_2', roles: TODOS },
        { texto: 'Movimientos', ruta: '/inventario', icono: 'swap_vert', roles: ALMACEN },
        { texto: 'Kardex', ruta: '/kardex', icono: 'history', roles: ALMACEN },
        { texto: 'Proveedores', ruta: '/proveedores', icono: 'local_shipping', roles: ALMACEN },
      ],
    },
    {
      nombre: 'Gestión',
      opciones: [
        { texto: 'Reportes', ruta: '/reportes', icono: 'assessment', roles: ALMACEN },
        { texto: 'Usuarios', ruta: '/usuarios', icono: 'manage_accounts', roles: ['ADMINISTRADOR'] },
      ],
    },
  ];

  visibles(g: Grupo): Opcion[] {
    return g.opciones.filter((o) => this.auth.tieneRol(...o.roles));
  }
}
