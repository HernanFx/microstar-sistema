import { inject, Injectable, signal } from '@angular/core';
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

  irAlLogin(): void {
    this.router.navigate(['/login']);
  }

  logout(): void {
    ['token', 'usuario', 'rol', 'vence'].forEach((k) => localStorage.removeItem(k));
    this.router.navigate(['/login']);
  }

  token(): string | null {
    return localStorage.getItem('token');
  }

  // Perfiles disponibles sin inicio de sesion: permiten revisar la vista de cada rol
  readonly perfiles = [
    { rol: 'ADMINISTRADOR', nombre: 'Administrador', usuario: 'admin' },
    { rol: 'VENDEDOR', nombre: 'Vendedor', usuario: 'vendedor' },
    { rol: 'ALMACENERO', nombre: 'Almacenero', usuario: 'almacenero' },
  ];
  private perfil = signal(localStorage.getItem('perfil') ?? 'ADMINISTRADOR');

  // Con una sesion iniciada se usa el usuario y el rol del token; sin sesion, el perfil elegido
  usuario(): string {
    if (SEGURIDAD_ACTIVA || this.sesionValida()) return localStorage.getItem('usuario') ?? '';
    return this.perfiles.find((p) => p.rol === this.perfil())?.usuario ?? 'admin';
  }

  rol(): string {
    if (SEGURIDAD_ACTIVA || this.sesionValida()) return localStorage.getItem('rol') ?? '';
    return this.perfil();
  }

  // Nombre del rol para mostrar (Administrador, Vendedor o Almacenero)
  nombreRol(): string {
    return this.perfiles.find((p) => p.rol === this.rol())?.nombre ?? this.rol();
  }

  // Cambia la vista al rol elegido y vuelve al inicio para recalcular el menu y los permisos
  cambiarPerfil(rol: string): void {
    localStorage.setItem('perfil', rol);
    this.perfil.set(rol);
    window.location.assign('/');
  }

  // HU-02 y HU-03: la sesion es valida solo si existe y no ha vencido
  sesionValida(): boolean {
    const vence = localStorage.getItem('vence');
    return !!this.token() && !!vence && new Date(vence).getTime() > Date.now();
  }

  // HU-04: cada opcion se muestra solo a los roles indicados
  tieneRol(...roles: string[]): boolean {
    return roles.includes(this.rol());
  }
}
