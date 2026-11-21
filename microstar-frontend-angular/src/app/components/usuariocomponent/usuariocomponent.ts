import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { Usuario } from '../../models/Usuario';
import { UsuarioService } from '../../services/usuario.service';
import { mensajeError } from '../../services/mensaje';

// HU-27: administrar usuarios y roles (solo Administrador)
@Component({
  selector: 'app-usuariocomponent',
  imports: [FormsModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule],
  templateUrl: './usuariocomponent.html',
})
export class Usuariocomponent implements OnInit {
  private usuarioService = inject(UsuarioService);

  roles = ['ADMINISTRADOR', 'VENDEDOR', 'ALMACENERO'];
  usuarios = signal<Usuario[]>([]);
  aviso = signal('');
  error = signal('');
  nuevo = { nombreUsuario: '', nombreCompleto: '', contrasena: '', rol: 'VENDEDOR' };

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.usuarioService.list().subscribe({
      next: (u) => this.usuarios.set(u),
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }

  private resultado(texto: string) {
    return {
      next: () => {
        this.aviso.set(texto);
        this.cargar();
      },
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    };
  }

  guardar(): void {
    this.aviso.set('');
    this.error.set('');
    this.usuarioService.insert(this.nuevo).subscribe(this.resultado('Usuario creado.'));
    this.nuevo = { nombreUsuario: '', nombreCompleto: '', contrasena: '', rol: 'VENDEDOR' };
  }

  cambiarRol(u: Usuario, rol: string): void {
    this.error.set('');
    this.usuarioService.cambiarRol(u.idUsuario, rol).subscribe(this.resultado('Rol actualizado.'));
  }

  // Un usuario deshabilitado no puede iniciar sesion; su historial se conserva
  cambiarEstado(u: Usuario): void {
    this.error.set('');
    this.usuarioService.cambiarEstado(u.idUsuario, !u.activo).subscribe(this.resultado(u.activo ? 'Usuario deshabilitado.' : 'Usuario habilitado.'));
  }
}
