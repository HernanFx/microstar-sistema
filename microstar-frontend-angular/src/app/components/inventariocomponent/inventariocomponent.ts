import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { Producto } from '../../models/Producto';
import { Proveedor } from '../../models/Proveedor';
import { Movimiento } from '../../models/Movimiento';
import { ProductoService } from '../../services/producto.service';
import { ProveedorService } from '../../services/proveedor.service';
import { MovimientoService } from '../../services/movimiento.service';
import { mensajeError } from '../../services/mensaje';

@Component({
  selector: 'app-inventariocomponent',
  imports: [FormsModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, MatButtonToggleModule],
  templateUrl: './inventariocomponent.html',
})
export class Inventariocomponent implements OnInit {
  private productoService = inject(ProductoService);
  private proveedorService = inject(ProveedorService);
  private movimientoService = inject(MovimientoService);

  productos = signal<Producto[]>([]);
  proveedores = signal<Proveedor[]>([]);
  tipo: 'ENTRADA' | 'SALIDA' = 'ENTRADA';
  datos = { idProducto: 0, idProveedor: 0, cantidad: 1, motivo: '' };
  ultimo = signal<Movimiento | null>(null);
  error = signal('');

  ngOnInit(): void {
    this.cargar();
    this.proveedorService.list().subscribe((p) => (this.proveedores.set(p)));
  }

  cargar(): void {
    this.productoService.list().subscribe((p) => (this.productos.set(p)));
  }

  stockActual(): number | null {
    return this.productos().find((p) => p.idProducto === this.datos.idProducto)?.stock ?? null;
  }

  // HU-23 y HU-24
  registrar(): void {
    this.error.set('');
    this.ultimo.set(null);
    const peticion =
      this.tipo === 'ENTRADA'
        ? this.movimientoService.entrada({ idProducto: this.datos.idProducto, idProveedor: this.datos.idProveedor, cantidad: this.datos.cantidad })
        : this.movimientoService.salida({
            idProducto: this.datos.idProducto,
            cantidad: this.datos.cantidad,
            motivo: this.datos.motivo,
            idProveedor: this.datos.idProveedor || null,
          });
    peticion.subscribe({
      next: (m) => {
        this.ultimo.set(m);
        this.datos = { idProducto: 0, idProveedor: 0, cantidad: 1, motivo: '' };
        this.cargar();
      },
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }
}
