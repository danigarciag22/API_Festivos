# API Festivos (Spring Boot + PostgreSQL)

API RESTful para gestionar festivos con PostgreSQL en Docker. Capas: Dominio, Repositorios, Servicios, Controladores.

## Requisitos
- Java 17
- Maven 3.9+
- Docker Desktop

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
