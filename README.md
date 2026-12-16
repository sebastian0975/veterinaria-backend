# Veterinaria San Marcos - Backend

Este es el backend de la tienda online de la veterinaria. Lo hice con Spring Boot y MySQL para la Evaluación 3 de Desarrollo Fullstack II.

## Qué usa

- Java 17
- Spring Boot 3.3.5
- MySQL 8
- JWT para el inicio de sesión
- Swagger para documentar la API

## Antes de ejecutar

1. Tener MySQL encendido.
2. Escribir la clave de root en la variable de entorno `DB_PASSWORD`
   (o cambiar esta línea de `src/main/resources/application.properties`):

spring.datasource.password=

No subas tu clave a GitHub.

## Cómo ejecutarlo

Desde la carpeta del proyecto:

mvn spring-boot:run

Cuando aparezca `Started TiendaApplication`, el backend está funcionando en `http://localhost:8080`.

La base `tienda_fullstack` se crea sola la primera vez, y las tablas y los datos de prueba también.
Si ya tenías la base de una versión anterior, bórrala (`DROP DATABASE tienda_fullstack;`) para que se carguen
los productos nuevos con código y categoría.

## Ver los endpoints

Entrar a `http://localhost:8080/swagger-ui/index.html`.

## Usuarios para probar

| Rol      | Correo           | Clave      |
|----------|------------------|------------|
| Admin    | admin@duoc.cl    | admin123   |
| Vendedor | vendedor@duoc.cl | vend123    |
| Cliente  | cliente@duoc.cl  | cliente123 |

## Rutas principales

- `/api/v1/auth`: login, registro y renovar token.
- `/api/v1/productos`: ver productos (público) y crear, editar o eliminar (solo admin).
- `/api/v1/categorias`: ver las categorías (público).
- `/api/v1/ordenes`: crear órdenes (cliente y admin), ver órdenes (admin y vendedor), editar y eliminar (solo admin).
- `/api/v1/usuarios`: ver, crear, editar y eliminar usuarios (solo admin).

## Pruebas

mvn test
