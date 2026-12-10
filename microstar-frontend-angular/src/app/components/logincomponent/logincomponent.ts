import { MatIconModule } from '@angular/material/icon';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { SEGURIDAD_ACTIVA } from '../../config';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-logincomponent',
  imports: [FormsModule, RouterLink, MatFormFieldModule, MatInputModule, MatButtonModule, MatIconModule],
  templateUrl: './logincomponent.html',
  styleUrl: './logincomponent.css',
})
export class Logincomponent {
  private auth = inject(AuthService);
  private router = inject(Router);

  nombreUsuario = '';
  contrasena = '';
  error = signal('');
  // Si el login no es obligatorio, se puede volver sin iniciar sesion
  puedeVolver = !SEGURIDAD_ACTIVA;

  ingresar(): void {
    this.error.set('');
    this.auth.login(this.nombreUsuario, this.contrasena).subscribe({
      next: () => this.router.navigate(['/']),
      error: (e) => this.error.set(e.error?.mensaje ?? 'No se pudo conectar con el servidor'),
    });
  }
}
