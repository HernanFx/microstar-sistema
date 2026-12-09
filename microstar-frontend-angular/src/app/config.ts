// Direccion del backend Spring Boot.
// En desarrollo (ng serve en el puerto 4200) el backend esta en localhost:8083.
// Desplegado (CC-10), Angular y Spring Boot comparten la misma direccion, por eso basta con /api.
export const API_URL =
  typeof window !== 'undefined' && window.location.port === '4200' ? 'http://localhost:8083/api' : '/api';

// false = modo pruebas: no se pide login (igual que app.seguridad.activa=false en el backend)
// true  = se exige iniciar sesion y se muestran solo las opciones del rol
export const SEGURIDAD_ACTIVA = false;
