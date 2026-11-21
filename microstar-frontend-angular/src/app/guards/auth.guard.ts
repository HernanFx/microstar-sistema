import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { SEGURIDAD_ACTIVA } from '../config';

// HU-02: sin sesion valida se redirige al inicio de sesion (solo con la seguridad activa)
export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  if (!SEGURIDAD_ACTIVA || auth.sesionValida()) {
    return true;
  }
  localStorage.clear();
  return inject(Router).createUrlTree(['/login']);
};

// HU-04: la ruta indica los roles permitidos en data.roles
export const rolGuard: CanActivateFn = (route) => {
  const roles = (route.data['roles'] as string[]) ?? [];
  return inject(AuthService).tieneRol(...roles) ? true : inject(Router).createUrlTree(['/']);
};
