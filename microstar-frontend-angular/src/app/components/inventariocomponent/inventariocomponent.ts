import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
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
  ultimo = signal<Movimiento | null>(null);
  error = signal('');
  tipo: 'ENTRADA' | 'SALIDA' | 'AJUSTE' = 'ENTRADA';
  datos = { idProducto: 0, idProveedor: 0, cantidad: 1, motivo: '' };

  ngOnInit(): void {
    this.cargar();
    this.proveedorService.list().subscribe((p) => this.proveedores.set(p));
  }

  cargar(): void {
    this.productoService.list().subscribe((p) => this.productos.set(p));
  }

  stockActual(): number | null {
    return this.productos().find((p) => p.idProducto === this.datos.idProducto)?.stock ?? null;
  }

  // HU-23 entrada, HU-24 salida y HU-09 ajuste al conteo fisico
  registrar(): void {
    this.error.set('');
    this.ultimo.set(null);
    const d = this.datos;
    let peticion: Observable<Movimiento>;
    if (this.tipo === 'ENTRADA') {
      peticion = this.movimientoService.entrada({ idProducto: d.idProducto, idProveedor: d.idProveedor, cantidad: d.cantidad });
    } else if (this.tipo === 'SALIDA') {
      peticion = this.movimientoService.salida({ idProducto: d.idProducto, cantidad: d.cantidad, motivo: d.motivo, idProveedor: d.idProveedor || null });
    } else {
      peticion = this.movimientoService.ajuste({ idProducto: d.idProducto, cantidadContada: d.cantidad, motivo: d.motivo });
    }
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
