// ============ QUÉ ES ============
// Arranque del backend (Spring Boot).
// ============ SE COMUNICA CON ============
// Recibe de: la consola (mvn spring-boot:run)
// Llama a:   todo el proyecto (Spring lo busca solo)
// ============ DÓNDE ESTÁ ============
// main() -> SpringApplication.run: levanta el servidor en el puerto 8080

package cl.veterinaria.tienda;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TiendaApplication {

    public static void main(String[] args) {
        SpringApplication.run(TiendaApplication.class, args);
    }
}
