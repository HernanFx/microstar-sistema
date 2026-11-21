import { HttpErrorResponse } from '@angular/common/http';

// RNF-03: muestra el mensaje del backend o uno comprensible si no hay conexion
export function mensajeError(e: HttpErrorResponse): string {
  if (e.status === 0) {
    return 'No se pudo conectar con el servidor.';
  }
  if (e.status === 403) {
    return 'Su rol no tiene permiso para esta operación.';
  }
  return e.error?.mensaje ?? 'Ocurrió un error inesperado.';
}
