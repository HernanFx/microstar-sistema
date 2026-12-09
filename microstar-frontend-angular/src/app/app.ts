import { Component, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterOutlet } from '@angular/router';
import { filter, map } from 'rxjs';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { Menucomponent } from './components/menucomponent/menucomponent';

// Estructura de la aplicacion: menu lateral fijo en pantallas anchas y desplegable en pantallas angostas (RNF-03)
@Component({
  selector: 'app-root',
  imports: [RouterOutlet, Menucomponent, MatButtonModule, MatIconModule],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  private router = inject(Router);

  menuAbierto = signal(false);

  // La pantalla de inicio de sesion se muestra sin menu
  conMenu = toSignal(
    this.router.events.pipe(
      filter((e) => e instanceof NavigationEnd),
      map((e) => !(e as NavigationEnd).urlAfterRedirects.startsWith('/login')),
    ),
    { initialValue: true },
  );
}
