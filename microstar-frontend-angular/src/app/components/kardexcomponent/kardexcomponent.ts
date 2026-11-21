import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { Producto } from '../../models/Producto';
import { Movimiento } from '../../models/Movimiento';
import { ProductoService } from '../../services/producto.service';
import { MovimientoService } from '../../services/movimiento.service';
import { mensajeError } from '../../services/mensaje';

// HU-25: movimientos de un producto, del mas reciente al mas antiguo
@Component({
  selector: 'app-kardexcomponent',
  imports: [DatePipe, FormsModule, MatFormFieldModule, MatSelectModule],
  templateUrl: './kardexcomponent.html',
})
export class Kardexcomponent implements OnInit {
  private productoService = inject(ProductoService);
  private movimientoService = inject(MovimientoService);

  productos = signal<Producto[]>([]);
  movimientos = signal<Movimiento[]>([]);
  error = signal('');
  idProducto = 0;

  ngOnInit(): void {
    this.productoService.list().subscribe((p) => this.productos.set(p));
  }

  cargar(): void {
    this.error.set('');
    this.movimientoService.kardex(this.idProducto).subscribe({
      next: (m) => this.movimientos.set(m),
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }

  // El ultimo stock resultante debe coincidir con el stock actual
  stockActual(): number | null {
    return this.productos().find((p) => p.idProducto === this.idProducto)?.stock ?? null;
  }
}
