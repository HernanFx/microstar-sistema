import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { AuthService } from '../../services/auth.service';
import { SEGURIDAD_ACTIVA } from '../../config';

@Component({
  selector: 'app-logincomponent',
  imports: [FormsModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  templateUrl: './logincomponent.html',
  styleUrl: './logincomponent.css',
})
export class Logincomponent {
  private auth = inject(AuthService);
  private router = inject(Router);

  nombreUsuario = '';
  contrasena = '';
  error = '';
  modoPruebas = !SEGURIDAD_ACTIVA;

  ingresar(): void {
    this.error = '';
    this.auth.login(this.nombreUsuario, this.contrasena).subscribe({
      next: () => this.router.navigate(['/']),
      error: (e) => (this.error = e.error?.mensaje ?? 'No se pudo conectar con el servidor'),
    });
  }
}
