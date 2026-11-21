import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { API_URL, SEGURIDAD_ACTIVA } from '../config';
import { LoginResponse } from '../models/LoginResponse';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  private url = `${API_URL}/auth/login`;

  // HU-01: inicio de sesion
  login(nombreUsuario: string, contrasena: string): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(this.url, { nombreUsuario, contrasena }).pipe(
      tap((r) => {
        localStorage.setItem('token', r.token);
        localStorage.setItem('usuario', r.nombreUsuario);
        localStorage.setItem('rol', r.rol);
        localStorage.setItem('vence', r.vence);
      }),
    );
  }

  logout(): void {
    localStorage.clear();
    this.router.navigate(['/login']);
  }

  token(): string | null {
    return localStorage.getItem('token');
  }

  usuario(): string {
    return localStorage.getItem('usuario') ?? (SEGURIDAD_ACTIVA ? '' : 'modo pruebas');
  }

  rol(): string {
    return localStorage.getItem('rol') ?? '';
  }

  // HU-02 y HU-03: la sesion es valida solo si existe y no ha vencido
  sesionValida(): boolean {
    const vence = localStorage.getItem('vence');
    return !!this.token() && !!vence && new Date(vence).getTime() > Date.now();
  }

  // HU-04: en modo pruebas se muestran todas las opciones
  tieneRol(...roles: string[]): boolean {
    return !SEGURIDAD_ACTIVA || roles.includes(this.rol());
  }
}
