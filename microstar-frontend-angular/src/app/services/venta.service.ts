import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from '../config';
import { Venta } from '../models/Venta';

@Injectable({
  providedIn: 'root',
})
export class VentaService {
  private http = inject(HttpClient);
  private url = `${API_URL}/ventas`;

  // HU-11 a HU-16: solo se envian productos y cantidades; el precio lo asigna el backend
  registrar(detalles: { idProducto: number; cantidad: number }[]): Observable<Venta> {
    return this.http.post<Venta>(this.url, { detalles });
  }

  // HU-18
  detalle(id: number): Observable<Venta> {
    return this.http.get<Venta>(`${this.url}/${id}`);
  }

  // HU-20: solo el Administrador
  anular(id: number, motivo: string): Observable<Venta> {
    return this.http.patch<Venta>(`${this.url}/${id}/anular`, { motivo });
  }

  // HU-17
  list(desde: string = '', hasta: string = ''): Observable<Venta[]> {
    let params = new HttpParams();
    if (desde) params = params.set('desde', desde);
    if (hasta) params = params.set('hasta', hasta);
    return this.http.get<Venta[]>(this.url, { params });
  }
}
