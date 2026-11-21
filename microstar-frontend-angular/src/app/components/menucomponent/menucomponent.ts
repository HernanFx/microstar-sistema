import { Component, inject } from '@angular/core';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatMenuModule } from '@angular/material/menu';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { SEGURIDAD_ACTIVA } from '../../config';

interface Opcion {
  texto: string;
  ruta: string;
  roles: string[];
}

const TODOS = ['ADMINISTRADOR', 'VENDEDOR', 'ALMACENERO'];

@Component({
  selector: 'app-menucomponent',
  imports: [MatToolbarModule, MatIconModule, MatButtonModule, MatMenuModule, RouterLink],
  templateUrl: './menucomponent.html',
  styleUrl: './menucomponent.css',
})
export class Menucomponent {
  auth = inject(AuthService);
  modoPruebas = !SEGURIDAD_ACTIVA;

  // HU-04: cada opcion indica los roles que la pueden ver
  opciones: Opcion[] = [
    { texto: 'Inicio', ruta: '/', roles: TODOS },
    { texto: 'Productos', ruta: '/productos', roles: TODOS },
  ];

  visibles(): Opcion[] {
    return this.opciones.filter((o) => this.auth.tieneRol(...o.roles));
  }
}
