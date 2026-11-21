import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from '../config';
import { Movimiento } from '../models/Movimiento';

@Injectable({
  providedIn: 'root',
})
export class MovimientoService {
  private http = inject(HttpClient);
  private url = `${API_URL}/movimientos`;

  // HU-23
  entrada(d: { idProducto: number; idProveedor: number; cantidad: number }): Observable<Movimiento> {
    return this.http.post<Movimiento>(`${this.url}/entrada`, d);
  }

  // HU-24
  salida(d: { idProducto: number; cantidad: number; motivo: string; idProveedor?: number | null }): Observable<Movimiento> {
    return this.http.post<Movimiento>(`${this.url}/salida`, d);
  }

  // HU-09
  ajuste(d: { idProducto: number; cantidadContada: number; motivo: string }): Observable<Movimiento> {
    return this.http.post<Movimiento>(`${this.url}/ajuste`, d);
  }

  // HU-25
  kardex(idProducto: number): Observable<Movimiento[]> {
    return this.http.get<Movimiento[]>(`${this.url}/kardex/${idProducto}`);
  }
}
