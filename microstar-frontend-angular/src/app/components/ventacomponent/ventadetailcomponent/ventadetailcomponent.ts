import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { MatButtonModule } from '@angular/material/button';
import { Venta } from '../../../models/Venta';
import { VentaService } from '../../../services/venta.service';
import { mensajeError } from '../../../services/mensaje';

// HU-18: detalle de una venta (el Vendedor solo abre las propias)
@Component({
  selector: 'app-ventadetailcomponent',
  imports: [CurrencyPipe, DatePipe, RouterLink, MatButtonModule],
  templateUrl: './ventadetailcomponent.html',
})
export class Ventadetailcomponent implements OnInit {
  private route = inject(ActivatedRoute);
  private ventaService = inject(VentaService);

  venta = signal<Venta | null>(null);
  error = signal('');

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
}
