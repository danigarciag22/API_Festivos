# API Festivos (Spring Boot + PostgreSQL)

API RESTful para gestionar festivos con PostgreSQL en Docker. Capas: Dominio, Repositorios, Servicios, Controladores.

## Requisitos
- Java 21 (LTS)
- Maven 3.9+
- Docker Desktop
 - Node.js 20+ (para el cliente Angular)

## Arranque rápido
1. Levanta PostgreSQL con Docker:
```powershell
docker compose -f .\docker-compose.yml up -d
```
2. Ejecuta la app (descarga dependencias y arranca):
```powershell
mvn spring-boot:run
```
La app expone por defecto http://localhost:8080.

Las credenciales de DB están en `src/main/resources/application.yml`.

## Modelo
- Pais(id, nombre)
- TipoFestivo(id, tipo)  // 1=fijo, 2=trasladado, 3=pascua, 4=pascua+lunes
- Festivo(id, pais, tipoFestivo, nombre, dia, mes, diasPascua)

## Endpoints
- CRUD País: `/api/paises`
- CRUD TipoFestivo: `/api/tipos-festivo`
- CRUD Festivo: `/api/festivos`
- Validar fecha: `GET /api/festivos/validar?paisId=1&fecha=2023-06-12`
- Listar por año: `GET /api/festivos/listar?paisId=1&anio=2023`

## Lógica de festivos
- Tipo 1: fecha fija
- Tipo 2: se traslada al siguiente lunes
- Tipo 3: relativo a Domingo de Pascua (offset `diasPascua`)
- Tipo 4: relativo a Pascua y trasladado al lunes si no cae lunes

Cálculo de Pascua (según enunciado):
```
a = año MOD 19
b = año MOD 4
c = año MOD 7
d = (19a + 24) MOD 30
dias = d + (2b + 4c + 6d + 5) MOD 7
Domingo de Ramos = 15 de marzo + dias
Domingo de Pascua = Domingo de Ramos + 7 días
```

## Datos de ejemplo
Se insertan automáticamente al iniciar:
- País: Colombia (id=1)
- Tipos (1..4)
- Festivos ejemplo de Colombia (fijos, trasladables, relativos a Pascua)

## Casos de prueba en Postman
- GET válido (28/02/2023):
```
GET http://localhost:8080/api/festivos/validar?paisId=1&fecha=2023-02-28
```
- GET con fecha inválida (35/02/2023) -> 400:
```
GET http://localhost:8080/api/festivos/validar?paisId=1&fecha=2023-02-35
```
- Listar festivos de Colombia 2023:
```
GET http://localhost:8080/api/festivos/listar?paisId=1&anio=2023
```

## Notas
- Si cambias el puerto de Postgres o credenciales, actualiza `application.yml`.
- `ddl-auto: update` crea/actualiza tablas automáticamente en desarrollo.

---

# Cliente Web (Angular)

Se incluye una SPA Angular en `festivos-web/` que permite:
- Verificar si una fecha es festivo.
- Listar los festivos de un año.

Usa Angular Material y `@swimlane/ngx-datatable` para la UI.

## Ejecutar el cliente
1) Arranca la API (ver arriba).
2) Instala dependencias del cliente:
```powershell
cd .\festivos-web
npm ci
```
3) Levanta el servidor de desarrollo:
```powershell
npm start
```
Abre http://localhost:4200.

El cliente detecta automáticamente el entorno:
- En desarrollo (http://localhost:4200) llama a `http://localhost:8080/api`.
- En producción (servido por Spring Boot) usa rutas relativas `/api` (mismo origen).

## CORS
Se habilitó CORS para `http://localhost:4200` en los controladores `PaisController` y `FestivoController`. Si expones el cliente en otro origen, ajusta el `@CrossOrigin` o configura CORS global.

---

## ¿Cómo ejecutar todo (paso a paso)?

Requisitos previos:
- Java 21 (LTS)
- Maven 3.9+
- Docker Desktop (para PostgreSQL)
- Node.js 20 LTS + npm (recomendado; Node 25 muestra advertencias pero funciona en dev)

1) Base de datos (Docker):
```powershell
docker compose -f .\docker-compose.yml up -d
```

2) Backend (Spring Boot):
```powershell
mvn spring-boot:run
```
Deja este proceso corriendo; la API quedará en http://localhost:8080.

3) Frontend (Angular dev server):
En otra terminal:
```powershell
cd .\festivos-web
npm ci
npm start
```
Abre http://localhost:4200.

4) Probar funcionalidades:
- Verificar fecha: selecciona País y Fecha, pulsa “Verificar” → la app indicará si es festivo.
- Listar por año: selecciona País y Año, pulsa “Listar” → la tabla mostrará las fechas devueltas.

### Opcional: build de producción del frontend
```powershell
cd .\festivos-web
npm run build
```
Los archivos se generan en `festivos-web/dist/festivos-web`.

### Solución de problemas
- CORS: ya está permitido `http://localhost:4200`. Si cambias el origen, actualiza `@CrossOrigin` en los controladores o configura CORS global.
- Puerto de la API en desarrollo: si no usas `8080`, ajusta el target en un proxy de Angular o cambia la URL dev (`window.location.port==='4200'`) en `festivos-web/src/app/services/festivos-api.ts`.
- Node LTS: se recomienda Node 20 LTS para evitar advertencias durante `ng serve`/`ng build`.

---

## Empaquetar y servir el frontend desde Spring Boot (JAR único)

El build de Maven ahora compila el cliente Angular y empaqueta los archivos en `classpath:/static`, de modo que el JAR sirve la SPA y la API en el mismo puerto (8080 por defecto).

Requisitos:
- Tener instalado JDK 21 y que Maven lo use (JAVA_HOME/JAVA 21 en PATH). Si ves el error `release version 21 not supported`, actualiza tu JDK.

Pasos:
1) Compilar y empaquetar (esto ejecuta `npm install` y `npm run build` en `festivos-web/` automáticamente):
```powershell
mvn -DskipTests package
```
2) Ejecutar el JAR resultante:
```powershell
java -jar .\target\festivos-*.jar
```
3) Abre el navegador en http://localhost:8080 (la SPA) y las APIs siguen bajo `/api`.

Detalles técnicos:
- Se usa `frontend-maven-plugin` para instalar Node/npm y construir Angular durante el ciclo de Maven.
- Los archivos compilados se copian a `static/` dentro del JAR mediante `maven-resources-plugin`.
- Se añadió una regla de fallback (WebMvc) que reenvía rutas no-API a `index.html` para soportar el enrutamiento del cliente.
