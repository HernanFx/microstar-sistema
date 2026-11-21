import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { Producto } from '../../../models/Producto';
import { ProductoService } from '../../../services/producto.service';
import { AuthService } from '../../../services/auth.service';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-productolistcomponent',
  imports: [CurrencyPipe, FormsModule, RouterLink, MatTableModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  templateUrl: './productolistcomponent.html',
  styleUrl: './productolistcomponent.css',
})
export class Productolistcomponent implements OnInit {
  private productoService = inject(ProductoService);
  auth = inject(AuthService);

  displayedColumns: string[] = ['codigo', 'nombre', 'precio', 'stock'];
  dataSource = new MatTableDataSource<Producto>([]);
  buscar = '';
  error = signal('');

  ngOnInit(): void {
    this.cargar();
  }

  // HU-05: lista con precio y stock, con busqueda por codigo o nombre
  cargar(): void {
    this.error.set('');
    this.productoService.list(this.buscar.trim()).subscribe({
      next: (data) => (this.dataSource.data = data),
      error: () => this.error.set('No se pudo cargar la lista de productos.'),
    });
  }
}
