import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from '../config';
import { ConsultaRuc, Proveedor } from '../models/Proveedor';

@Injectable({
  providedIn: 'root',
})
export class ProveedorService {
  private http = inject(HttpClient);
  private url = `${API_URL}/proveedores`;

  list(): Observable<Proveedor[]> {
    return this.http.get<Proveedor[]>(this.url);
  }

  // HU-21
  insert(p: { ruc: string; razonSocial: string }): Observable<Proveedor> {
    return this.http.post<Proveedor>(this.url, p);
  }

  // HU-22
  consultarRuc(ruc: string): Observable<ConsultaRuc> {
    return this.http.get<ConsultaRuc>(`${this.url}/ruc/${ruc}`);
  }
}
