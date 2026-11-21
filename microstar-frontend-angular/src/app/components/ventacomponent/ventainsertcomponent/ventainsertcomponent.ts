import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { Producto } from '../../../models/Producto';
import { Venta } from '../../../models/Venta';
import { ProductoService } from '../../../services/producto.service';
import { VentaService } from '../../../services/venta.service';
import { mensajeError } from '../../../services/mensaje';

interface Linea {
  producto: Producto;
  cantidad: number;
}

@Component({
  selector: 'app-ventainsertcomponent',
  imports: [CurrencyPipe, FormsModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, MatIconModule],
  templateUrl: './ventainsertcomponent.html',
})
export class Ventainsertcomponent implements OnInit {
  private productoService = inject(ProductoService);
  private ventaService = inject(VentaService);

  // Las senales (signal) actualizan la pantalla cuando llega la respuesta del backend
  productos = signal<Producto[]>([]);
  registrada = signal<Venta | null>(null);
  error = signal('');
  seleccion: Producto | null = null;
  cantidad = 1;
  lineas: Linea[] = [];

  ngOnInit(): void {
    this.cargarProductos();
  }

  cargarProductos(): void {
    this.productoService.list().subscribe((p) => this.productos.set(p));
  }

  // HU-11: si el producto ya esta en la venta, aumenta su cantidad
  agregar(): void {
    this.error.set('');
    if (!this.seleccion) return;
    // HU-12: la cantidad debe ser un entero mayor que 0
    if (!Number.isInteger(this.cantidad) || this.cantidad < 1) {
      this.error.set('La cantidad debe ser un número entero mayor que 0.');
      return;
    }
    const existente = this.lineas.find((l) => l.producto.idProducto === this.seleccion!.idProducto);
    if (existente) {
      existente.cantidad += this.cantidad;
    } else {
      this.lineas.push({ producto: this.seleccion, cantidad: this.cantidad });
    }
    this.seleccion = null;
    this.cantidad = 1;
  }

  quitar(l: Linea): void {
    this.lineas = this.lineas.filter((x) => x !== l);
  }

  // HU-13: referencia en pantalla; el total definitivo lo calcula el backend con los precios vigentes
  total(): number {
    return this.lineas.reduce((s, l) => s + l.producto.precio * l.cantidad, 0);
  }

  registrar(): void {
    this.error.set('');
    this.ventaService.registrar(this.lineas.map((l) => ({ idProducto: l.producto.idProducto, cantidad: l.cantidad }))).subscribe({
      next: (v) => {
        this.lineas = [];
        this.registrada.set(v);
        this.cargarProductos();
      },
      // HU-14: si no hay stock suficiente se informa cuantas unidades hay
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }

  nueva(): void {
    this.registrada.set(null);
  }
}
