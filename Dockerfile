# CC-10: un solo contenedor con las pantallas (Angular) y la API (Spring Boot).
# La base de datos va aparte, en Supabase (PostgreSQL), con las variables DB_URL, DB_USER y DB_PASSWORD.

# 1) Compilar las pantallas de Angular
FROM node:22-alpine AS frontend
WORKDIR /frontend
COPY microstar-frontend-angular/package.json microstar-frontend-angular/package-lock.json ./
RUN npm ci
COPY microstar-frontend-angular/ ./
RUN npx ng build

# 2) Compilar Spring Boot con las pantallas dentro (carpeta static)
FROM maven:3.9-eclipse-temurin-21 AS backend
WORKDIR /backend
COPY microstar-backend-springboot/pom.xml ./
RUN mvn -q dependency:go-offline
COPY microstar-backend-springboot/src ./src
COPY --from=frontend /frontend/dist/microstar-frontend-angular/browser ./src/main/resources/static
RUN mvn -q -DskipTests package && cp target/microstar-backend-springboot-*.jar /app.jar

# 3) Imagen final: solo Java y el programa
FROM eclipse-temurin:21-jre
COPY --from=backend /app.jar /app/app.jar
# Vercel envia el trafico al puerto 80 (se puede cambiar con la variable PORT)
ENV PORT=80
EXPOSE 80
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
