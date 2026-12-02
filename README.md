# Veterinaria San Marcos - Backend

Este es el backend de la tienda online de la veterinaria. Lo hice con Spring Boot y MySQL para la Evaluación 3 de Desarrollo Fullstack II.

## Qué usa

- Java 21
- Spring Boot 3.3.5
- MySQL 8
- JWT para el inicio de sesión
- Swagger para documentar la API

## Antes de ejecutar

1. Tener MySQL encendido.
2. En `src/main/resources/application.properties`, escribir la clave de root en esta línea:

spring.datasource.password=

No subas el archivo con tu clave a GitHub.

## Cómo ejecutarlo

Desde la carpeta del proyecto:

mvn spring-boot:run

Cuando aparezca `Started TiendaApplication`, el backend está funcionando en `http://localhost:8080`.

La base `tienda_fullstack` se crea sola la primera vez, y las tablas y los datos de prueba también.

## Ver los endpoints

Entrar a `http://localhost:8080/swagger-ui/index.html`.

## Usuarios para probar

| Rol      | Correo          | Clave       |
|----------|-----------------|-------------|
| Admin    | admin@vet.cl    | admin123    |
| Vendedor | vendedor@vet.cl | vendedor123 |
| Cliente  | cliente@vet.cl  | cliente123  |

## Rutas principales

- `/api/v1/auth`: login, registro y renovar token.
- `/api/v1/productos`: ver productos (público) y crear, editar o eliminar (solo admin).
- `/api/v1/ordenes`: crear órdenes (cliente y admin), ver órdenes (admin y vendedor), editar y eliminar (solo admin).
- `/api/v1/usuarios`: ver, editar y eliminar usuarios (solo admin).