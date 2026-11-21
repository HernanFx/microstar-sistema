import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { ProductoService } from '../../../services/producto.service';
import { mensajeError } from '../../../services/mensaje';

@Component({
  selector: 'app-productoinsertcomponent',
  imports: [FormsModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  templateUrl: './productoinsertcomponent.html',
})
export class Productoinsertcomponent {
  private productoService = inject(ProductoService);
  private router = inject(Router);

  producto = { codigo: '', nombre: '', precio: 0, stockMinimo: 0 };
  error = signal('');

  // HU-07: el producto se crea con stock 0
  guardar(): void {
    this.error.set('');
    this.productoService.insert(this.producto).subscribe({
      next: () => this.router.navigate(['/productos']),
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }

  cancelar(): void {
    this.router.navigate(['/productos']);
  }
}
