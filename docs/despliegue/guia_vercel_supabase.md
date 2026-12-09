# Guía de despliegue del MVP: Vercel + Supabase (CC-10)

## Cómo queda armado

```
Navegador --> Vercel (un contenedor: pantallas Angular + API Spring Boot) --> Supabase (PostgreSQL)
```

- **Vercel** corre el `Dockerfile.vercel` de la raíz del repositorio. Ese archivo compila Angular, mete las pantallas dentro de Spring Boot y arranca el programa. Todo queda en una sola dirección: las pantallas en `/` y la API en `/api`.
- **Supabase** solo guarda los datos. Spring Boot se conecta a su PostgreSQL como a cualquier base de datos y crea las tablas al iniciar.

> Importante: la URL del proyecto y la `anon key` de Supabase sirven para su API REST. Spring Boot **no** las usa; usa la conexión directa a PostgreSQL (host, usuario y contraseña de la base de datos).

## Paso 1. Supabase

1. En supabase.com, crear un proyecto nuevo (por ejemplo `microstar`). Anotar la **contraseña de la base de datos** que se elige al crearlo.
2. Abrir **Connect** y elegir **Session pooler** (funciona con IPv4, que es lo que usa Vercel).
3. De esa cadena tomar el **host**, el **puerto** y el **usuario** (tiene la forma `postgres.<id-del-proyecto>`).
4. Armar la dirección JDBC:

   ```
   jdbc:postgresql://<host>:5432/postgres?sslmode=require
   ```

No hace falta crear tablas: Spring Boot las crea al arrancar y carga los usuarios y productos de prueba.

## Paso 2. Vercel

En una terminal, dentro de la carpeta `microstar-sistema`:

```powershell
vercel login
```

```powershell
vercel link
```

Luego cargar las variables de entorno (Vercel las pide una por una):

```powershell
vercel env add DB_URL production
```

```powershell
vercel env add DB_USER production
```

```powershell
vercel env add DB_PASSWORD production
```

```powershell
vercel env add JWT_SECRET production
```

| Variable | Valor |
|---|---|
| `DB_URL` | La dirección JDBC del paso 1 |
| `DB_USER` | `postgres.<id-del-proyecto>` |
| `DB_PASSWORD` | La contraseña de la base de datos de Supabase |
| `JWT_SECRET` | Un texto largo al azar (64 caracteres o más) |
| `APP_SEGURIDAD_ACTIVA` | Opcional. `true` exige login y roles; si no se pone, queda en modo pruebas |

Finalmente, publicar:

```powershell
vercel --prod
```

Vercel muestra la dirección pública al terminar.

## Paso 3. Verificar

| Qué abrir | Qué debe pasar |
|---|---|
| `https://<tu-proyecto>.vercel.app/` | Carga el sistema MicroStar |
| `https://<tu-proyecto>.vercel.app/swagger-ui.html` | Muestra la documentación de la API |
| `https://<tu-proyecto>.vercel.app/api/productos` | Devuelve los productos de prueba |
| Supabase, **Table Editor** | Aparecen las 7 tablas |

## Antes de exponer

- Abrir la página **5 minutos antes**: la primera visita después de un rato sin uso tarda unos segundos porque Spring Boot arranca.
- Supabase gratuito pausa el proyecto tras una semana sin uso. Entrar a supabase.com el día anterior.
- **Plan B (R-13):** si Vercel falla, ejecutar el backend en la laptop con la misma base de Supabase:

  ```powershell
  $env:DB_URL="jdbc:postgresql://<host>:5432/postgres?sslmode=require"; $env:DB_USER="postgres.<id>"; $env:DB_PASSWORD="<contraseña>"; ./mvnw spring-boot:run
  ```

## Probar el contenedor en la PC (opcional)

```powershell
docker build -t microstar:local .
```

```powershell
docker run -p 8090:80 -e DB_URL=jdbc:postgresql://host.docker.internal:5432/bdmicrostar -e DB_PASSWORD=1234 microstar:local
```

Abrir `http://localhost:8090`.
