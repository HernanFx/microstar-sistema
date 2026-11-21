import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from '../config';
import { Producto } from '../models/Producto';

@Injectable({
  providedIn: 'root',
})
export class ProductoService {
  private http = inject(HttpClient);
  private url = `${API_URL}/productos`;

  // HU-05: listar productos con busqueda por codigo o nombre
  list(buscar: string = ''): Observable<Producto[]> {
    const params = buscar ? new HttpParams().set('buscar', buscar) : undefined;
    return this.http.get<Producto[]>(this.url, { params });
  }

  // HU-06
  detalle(id: number): Observable<Producto> {
    return this.http.get<Producto>(`${this.url}/${id}`);
  }

  // HU-07: registrar un producto nuevo
  insert(p: { codigo: string; nombre: string; precio: number; stockMinimo: number }): Observable<Producto> {
    return this.http.post<Producto>(this.url, p);
  }

  // HU-08
  actualizarPrecio(id: number, precio: number): Observable<Producto> {
    return this.http.patch<Producto>(`${this.url}/${id}/precio`, { precio });
  }
}
