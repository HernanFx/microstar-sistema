import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { Proveedor } from '../../models/Proveedor';
import { ProveedorService } from '../../services/proveedor.service';
import { mensajeError } from '../../services/mensaje';

@Component({
  selector: 'app-proveedorcomponent',
  imports: [FormsModule, MatTableModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  templateUrl: './proveedorcomponent.html',
})
export class Proveedorcomponent implements OnInit {
  private proveedorService = inject(ProveedorService);

  displayedColumns: string[] = ['ruc', 'razonSocial'];
  dataSource = new MatTableDataSource<Proveedor>([]);
  nuevo = { ruc: '', razonSocial: '' };
  aviso = signal('');
  error = signal('');

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.proveedorService.list().subscribe({
      next: (data) => (this.dataSource.data = data),
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }

  // HU-22: completa la razon social desde la API externa; si no responde, se escribe a mano
  consultarRuc(): void {
    this.aviso.set('');
    this.error.set('');
    this.proveedorService.consultarRuc(this.nuevo.ruc.trim()).subscribe({
      next: (r) => {
        if (r.disponible && r.razonSocial) {
          this.nuevo.razonSocial = r.razonSocial;
        }
        this.aviso.set(r.mensaje);
      },
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }

  // HU-21
  guardar(): void {
    this.aviso.set('');
    this.error.set('');
    this.proveedorService.insert({ ruc: this.nuevo.ruc.trim(), razonSocial: this.nuevo.razonSocial }).subscribe({
      next: () => {
        this.aviso.set('Proveedor registrado.');
        this.nuevo = { ruc: '', razonSocial: '' };
        this.cargar();
      },
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }
}
