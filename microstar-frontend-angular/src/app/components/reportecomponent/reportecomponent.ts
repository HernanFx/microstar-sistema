import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { Producto } from '../../models/Producto';
import { ReporteVentas } from '../../models/ReporteVentas';
import { ReporteService } from '../../services/reporte.service';
import { AuthService } from '../../services/auth.service';
import { mensajeError } from '../../services/mensaje';

// HU-10 (Administrador y Almacenero) y HU-26 (solo Administrador)
@Component({
  selector: 'app-reportecomponent',
  imports: [CurrencyPipe, DatePipe, FormsModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  templateUrl: './reportecomponent.html',
})
export class Reportecomponent implements OnInit {
  private reporteService = inject(ReporteService);
  auth = inject(AuthService);

  stockBajo = signal<Producto[]>([]);
  reporte = signal<ReporteVentas | null>(null);
  errorStock = signal('');
  errorVentas = signal('');
  desde = '';
  hasta = '';

  ngOnInit(): void {
    this.reporteService.stockBajo().subscribe({
      next: (p) => this.stockBajo.set(p),
      error: (e: HttpErrorResponse) => this.errorStock.set(mensajeError(e)),
    });
    if (this.auth.tieneRol('ADMINISTRADOR')) {
      this.cargarVentas();
    }
  }

  cargarVentas(): void {
    this.errorVentas.set('');
    this.reporteService.ventas(this.desde, this.hasta).subscribe({
      next: (r) => this.reporte.set(r),
      error: (e: HttpErrorResponse) => {
        this.reporte.set(null);
        this.errorVentas.set(mensajeError(e));
      },
    });
  }
}
