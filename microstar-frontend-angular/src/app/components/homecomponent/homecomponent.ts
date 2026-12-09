import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { AuthService } from '../../services/auth.service';
import { VentaService } from '../../services/venta.service';
import { ReporteService } from '../../services/reporte.service';
import { Venta } from '../../models/Venta';
import { Producto } from '../../models/Producto';

interface Acceso {
  texto: string;
  detalle: string;
  ruta: string;
  icono: string;
  roles: string[];
}

// Inicio: resumen del dia segun el rol (ventas para Administrador y Vendedor, reposicion para Administrador y Almacenero)
@Component({
  selector: 'app-homecomponent',
  imports: [RouterLink, MatButtonModule, MatIconModule, CurrencyPipe, DatePipe],
  templateUrl: './homecomponent.html',
  styleUrl: './homecomponent.css',
})
export class Homecomponent implements OnInit {
  auth = inject(AuthService);
  private ventaService = inject(VentaService);
  private reporteService = inject(ReporteService);

  hoy = new Date();
  verVentas = this.auth.tieneRol('ADMINISTRADOR', 'VENDEDOR');
  verStock = this.auth.tieneRol('ADMINISTRADOR', 'ALMACENERO');

  ventasHoy = signal<Venta[] | null>(null);
  stockBajo = signal<Producto[] | null>(null);
  errorVentas = signal(false);
  errorStock = signal(false);

  registradas = computed(() => (this.ventasHoy() ?? []).filter((v) => v.estado !== 'ANULADA'));
  montoHoy = computed(() => this.registradas().reduce((t, v) => t + Number(v.total), 0));

  accesos: Acceso[] = [
    { texto: 'Registrar una venta', detalle: 'Productos, cantidades y total', ruta: '/ventas/nueva', icono: 'point_of_sale', roles: ['ADMINISTRADOR', 'VENDEDOR'] },
    { texto: 'Registrar mercadería', detalle: 'Entradas, salidas y ajustes', ruta: '/inventario', icono: 'swap_vert', roles: ['ADMINISTRADOR', 'ALMACENERO'] },
    { texto: 'Consultar productos', detalle: 'Precio y stock disponible', ruta: '/productos', icono: 'inventory_2', roles: ['ADMINISTRADOR', 'VENDEDOR', 'ALMACENERO'] },
    { texto: 'Ver reportes', detalle: 'Stock bajo y ventas por periodo', ruta: '/reportes', icono: 'assessment', roles: ['ADMINISTRADOR', 'ALMACENERO'] },
  ];

  accesosVisibles = this.accesos.filter((a) => this.auth.tieneRol(...a.roles));

  ngOnInit(): void {
    const fecha = this.hoy.toLocaleDateString('en-CA');
    if (this.verVentas) {
      this.ventaService.list(fecha, fecha).subscribe({
        next: (v) => this.ventasHoy.set(v),
        error: () => this.errorVentas.set(true),
      });
    }
    if (this.verStock) {
      this.reporteService.stockBajo().subscribe({
        next: (p) => this.stockBajo.set(p),
        error: () => this.errorStock.set(true),
      });
    }
  }
}
