# AGENTS.md

## Objetivo
Sistema de Gestión de Ventas e Inventario de MicroStar: backend Spring Boot, frontend Angular y PostgreSQL (`bdmicrostar`).

## Decisiones
- Estilo y estructura tomados de los proyectos del curso `apiRestSecurity` y `demoFrontUntelsFelix`.
- Modelo de datos igual al punto 4.3.7 del trabajo aplicativo (siete tablas).
- `app.seguridad.activa=false` por defecto (modo pruebas, pedido del usuario); el login, los roles y el horario se activan con `true`.
- Un commit y una etiqueta por Sprint: v0.1.0, v0.2.0, v0.3.0 y v1.0.0.

## Estado
Sprints 1 a 4 terminados (v0.1.0, v0.2.0, v0.3.0 y v1.0.0). Pantallas con `signal` porque Angular 21 no detecta solo los cambios asíncronos.

## Próximos pasos
- Configurar el proveedor de la API de RUC (`RUC_API_URL`, `RUC_API_TOKEN`).
- Actualizar el documento del trabajo: ya existe código (RES-07, CC-07, D-11).
