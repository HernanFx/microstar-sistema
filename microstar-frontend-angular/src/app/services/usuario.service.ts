import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from '../config';
import { Usuario } from '../models/Usuario';

// HU-27: administrar usuarios y roles
@Injectable({
  providedIn: 'root',
})
export class UsuarioService {
  private http = inject(HttpClient);
  private url = `${API_URL}/usuarios`;

  list(): Observable<Usuario[]> {
    return this.http.get<Usuario[]>(this.url);
  }

  insert(u: { nombreUsuario: string; nombreCompleto: string; contrasena: string; rol: string }): Observable<Usuario> {
    return this.http.post<Usuario>(this.url, u);
  }

  cambiarRol(id: number, rol: string): Observable<Usuario> {
    return this.http.patch<Usuario>(`${this.url}/${id}/rol`, { rol });
  }

  cambiarEstado(id: number, activo: boolean): Observable<Usuario> {
    return this.http.patch<Usuario>(`${this.url}/${id}/estado`, { activo });
  }
}
