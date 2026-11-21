# AGENTS.md

## Objetivo
Sistema de Gestión de Ventas e Inventario de MicroStar: backend Spring Boot, frontend Angular y PostgreSQL (`bdmicrostar`).

## Decisiones
- Estilo y estructura tomados de los proyectos del curso `apiRestSecurity` y `demoFrontUntelsFelix`.
- Modelo de datos igual al punto 4.3.7 del trabajo aplicativo (siete tablas).
- `app.seguridad.activa=false` por defecto (modo pruebas, pedido del usuario); el login, los roles y el horario se activan con `true`.
- Un commit y una etiqueta por Sprint: v0.1.0, v0.2.0, v0.3.0 y v1.0.0.

## Estado
Sprint 1 (v0.1.0), Sprint 2 (v0.2.0) y Sprint 3 (v0.3.0) terminados. Pantallas con `signal` porque Angular 21 no detecta solo los cambios asíncronos.

## Próximos pasos
Sprint 4: HU-10 stock bajo, HU-26 reporte por periodo, HU-20 anulación, RNF-01/04/05, TS-08, TS-10, TS-11.
