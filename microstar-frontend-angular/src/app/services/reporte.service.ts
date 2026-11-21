import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from '../config';
import { Producto } from '../models/Producto';
import { ReporteVentas } from '../models/ReporteVentas';

@Injectable({
  providedIn: 'root',
})
export class ReporteService {
  private http = inject(HttpClient);
  private url = `${API_URL}/reportes`;

  // HU-10
  stockBajo(): Observable<Producto[]> {
    return this.http.get<Producto[]>(`${this.url}/stock-bajo`);
  }

  // HU-26
  ventas(desde: string = '', hasta: string = ''): Observable<ReporteVentas> {
    let params = new HttpParams();
    if (desde) params = params.set('desde', desde);
    if (hasta) params = params.set('hasta', hasta);
    return this.http.get<ReporteVentas>(`${this.url}/ventas`, { params });
  }
}
