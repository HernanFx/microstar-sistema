import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { Venta } from '../../../models/Venta';
import { VentaService } from '../../../services/venta.service';
import { AuthService } from '../../../services/auth.service';
import { mensajeError } from '../../../services/mensaje';

// HU-18: detalle de una venta (el Vendedor solo abre las propias)
// HU-20: el Administrador puede anularla indicando el motivo
@Component({
  selector: 'app-ventadetailcomponent',
  imports: [CurrencyPipe, DatePipe, FormsModule, RouterLink, MatButtonModule, MatFormFieldModule, MatInputModule],
  templateUrl: './ventadetailcomponent.html',
})
export class Ventadetailcomponent implements OnInit {
  private route = inject(ActivatedRoute);
  private ventaService = inject(VentaService);
  auth = inject(AuthService);

  venta = signal<Venta | null>(null);
  error = signal('');
  exito = signal('');
  motivo = '';

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.ventaService.detalle(id).subscribe({
      next: (v) => this.venta.set(v),
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }

  anular(): void {
    const v = this.venta();
    if (!v) return;
    this.error.set('');
    this.exito.set('');
    if (!this.motivo.trim()) {
      this.error.set('Indique el motivo de la anulación.');
      return;
    }
    this.ventaService.anular(v.idVenta, this.motivo).subscribe({
      next: (a) => {
        this.venta.set(a);
        this.motivo = '';
        this.exito.set(`Venta ${a.numeroVenta} anulada. El stock fue restituido.`);
      },
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }
}
