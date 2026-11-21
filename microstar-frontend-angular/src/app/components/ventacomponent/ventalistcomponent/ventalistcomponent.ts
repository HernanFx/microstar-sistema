import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { Venta } from '../../../models/Venta';
import { VentaService } from '../../../services/venta.service';
import { mensajeError } from '../../../services/mensaje';

@Component({
  selector: 'app-ventalistcomponent',
  imports: [CurrencyPipe, DatePipe, FormsModule, RouterLink, MatTableModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  templateUrl: './ventalistcomponent.html',
})
export class Ventalistcomponent implements OnInit {
  private ventaService = inject(VentaService);

  displayedColumns: string[] = ['numeroVenta', 'fecha', 'vendedor', 'total', 'estado'];
  dataSource = new MatTableDataSource<Venta>([]);
  desde = '';
  hasta = '';
  error = signal('');

  ngOnInit(): void {
    this.cargar();
  }

  // HU-17: de la mas reciente a la mas antigua, con filtro por fecha
  cargar(): void {
    this.error.set('');
    this.ventaService.list(this.desde, this.hasta).subscribe({
      next: (data) => (this.dataSource.data = data),
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }
}
