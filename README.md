\\# Veterinaria San Marcos - Backend







Backend de la tienda online de Veterinaria San Marcos. Está hecho con Spring Boot, MySQL y JWT. Tiene una API REST con CRUD, documentada en Swagger, y control de acceso por roles.







\\## Tecnologías







\\- Java 17



\\- Spring Boot 3.3.5



\\- Spring Security con JWT



\\- Spring Data JPA con MySQL 8



\\- springdoc (Swagger)



\\- JUnit 5 y Mockito para las pruebas







\\## Cómo ejecutarlo







1\\. Tener MySQL corriendo en el puerto 3306.



2\\. Poner la clave de MySQL en la variable de entorno DB\\\_PASSWORD. En IntelliJ: Run, Edit Configurations, Environment variables, y agregar DB\\\_PASSWORD=mi\\\_clave.



3\\. Opcional: poner una clave para el JWT en la variable JWT\\\_SECRET. Si no existe, se usa una clave de desarrollo.



4\\. Ejecutar la clase TiendaApplication.







La primera vez que arranca, crea sola la base tienda\\\_fullstack con sus tablas, roles, usuarios y productos de prueba. Si ya tenías la base de antes, bórrala con DROP DATABASE tienda\\\_fullstack; para que se creen los datos nuevos.







\\## Usuarios de prueba







| Rol | Correo | Clave |



|---|---|---|



| Administrador | admin@duoc.cl | admin123 |



| Vendedor | vendedor@duoc.cl | vend123 |



| Cliente | cliente@duoc.cl | cliente123 |







\\## Endpoints







Todos empiezan con /api/v1.







\\- Auth: POST /auth/login, POST /auth/registro, POST /auth/renovar



\\- Productos: GET, POST, PUT y DELETE en /productos



\\- Categorías: GET en /categorias



\\- Órdenes: GET, POST, PUT y DELETE en /ordenes



\\- Usuarios: GET, POST, PUT y DELETE en /usuarios







La documentación completa está en Swagger: http://localhost:8080/swagger-ui/index.html







\\## Roles







\\- Cliente: puede registrarse, ver la tienda y comprar.



\\- Vendedor: puede ver productos y órdenes.



\\- Administrador: puede todo, incluyendo crear, editar y eliminar productos, órdenes y usuarios.







Las reglas están en config/SecurityConfig.java.







\\## Validaciones







Las reglas del negocio están en util/Validaciones.java y en los servicios:







\\- RUN válido con dígito verificador, sin puntos ni guion.



\\- Correo solo con @duoc.cl, @profesor.duoc.cl o @gmail.com.



\\- Contraseña de 4 a 10 caracteres.



\\- Precio con decimales, pero nunca negativo.



\\- Stock y stock crítico enteros.



\\- La fecha de nacimiento no puede ser futura.







\\## Pruebas







En IntelliJ: clic derecho sobre la carpeta tienda dentro de src/test/java y elegir Run. Son 19 pruebas de órdenes, productos, usuarios, JWT y validaciones.







\\## Carpetas







\\- controller: recibe las peticiones HTTP.



\\- service: aplica las reglas del negocio.



\\- repository: guarda y busca en la base de datos.



\\- model: define las tablas.



\\- dto: datos que llegan desde el frontend.



\\- security: JWT y filtro de autenticación.



\\- config: seguridad, Swagger y datos de prueba.



\\- util: validaciones.

