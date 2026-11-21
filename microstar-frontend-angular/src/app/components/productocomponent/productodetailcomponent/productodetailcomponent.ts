import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { Producto } from '../../../models/Producto';
import { ProductoService } from '../../../services/producto.service';
import { AuthService } from '../../../services/auth.service';
import { mensajeError } from '../../../services/mensaje';

@Component({
  selector: 'app-productodetailcomponent',
  imports: [CurrencyPipe, FormsModule, RouterLink, MatFormFieldModule, MatInputModule, MatButtonModule],
  templateUrl: './productodetailcomponent.html',
})
export class Productodetailcomponent implements OnInit {
  private route = inject(ActivatedRoute);
  private productoService = inject(ProductoService);
  auth = inject(AuthService);

  producto = signal<Producto | null>(null);
  error = signal('');
  aviso = signal('');
  nuevoPrecio = 0;

  // HU-06: detalle del producto; si no existe se muestra el mensaje del backend
  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.productoService.detalle(id).subscribe({
      next: (p) => {
        this.producto.set(p);
        this.nuevoPrecio = p.precio;
      },
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }

  // HU-08: solo el Administrador modifica el precio
  guardarPrecio(): void {
    const p = this.producto();
    if (!p) return;
    this.error.set('');
    this.aviso.set('');
    this.productoService.actualizarPrecio(p.idProducto, this.nuevoPrecio).subscribe({
      next: (r) => {
        this.producto.set(r);
        this.aviso.set('Precio actualizado. Las ventas anteriores conservan su precio.');
      },
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }
}
