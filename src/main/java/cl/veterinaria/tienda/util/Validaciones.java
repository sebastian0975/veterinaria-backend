// ============ QUÉ ES ============
// Reglas de validación reutilizables del servidor (lanzan error 400).
// ============ SE COMUNICA CON ============
// Recibe de: AuthService, ProductoService, UsuarioService
// Llama a:   nadie (solo guarda datos)
// ============ DÓNDE ESTÁ ============
// obligatorio, maximo, rangoLargo, noNegativo -> reglas básicas
// correoPermitido() -> dominio permitido
// runValido() / esRunValido() / calcularDigitoVerificador() -> RUN

package cl.veterinaria.tienda.util;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// [VALIDAR] Reglas reutilizables del servidor.
// Cada método revisa UNA regla. Si la regla no se cumple, lanza un error 400 con un mensaje claro.
// Así todos los servicios validan de la misma forma.
public class Validaciones {

    // Dominios de correo permitidos según el PDF del curso
    private static final List<String> DOMINIOS_PERMITIDOS =
            List.of("@duoc.cl", "@profesor.duoc.cl", "@gmail.com");

    private Validaciones() {
        // Clase de utilidades: no se crean objetos
    }

    // [VALIDAR] El valor no puede estar vacío
    public static void obligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw error(campo + " es obligatorio");
        }
    }

    // [VALIDAR] El texto no puede superar el máximo de caracteres
    public static void maximo(String valor, int max, String campo) {
        if (valor != null && valor.length() > max) {
            throw error(campo + " no puede tener más de " + max + " caracteres");
        }
    }

    // [VALIDAR] El texto debe tener entre min y max caracteres
    public static void rangoLargo(String valor, int min, int max, String campo) {
        if (valor == null || valor.length() < min || valor.length() > max) {
            throw error(campo + " debe tener entre " + min + " y " + max + " caracteres");
        }
    }

    // [VALIDAR] Un número no puede ser negativo
    public static void noNegativo(int valor, String campo) {
        if (valor < 0) {
            throw error(campo + " no puede ser negativo");
        }
    }

    // [VALIDAR] Un precio con decimales no puede ser negativo
    public static void noNegativo(double valor, String campo) {
        if (valor < 0) {
            throw error(campo + " no puede ser negativo");
        }
    }

    // [VALIDAR] El correo debe tener formato válido y uno de los dominios permitidos
    public static void correoPermitido(String correo) {
        obligatorio(correo, "El correo");
        String minusculas = correo.trim().toLowerCase();

        if (!minusculas.matches("^[^\\s@]+@[^\\s@]+\\.[a-z]{2,}$")) {
            throw error("El correo no tiene un formato válido");
        }

        boolean dominioValido = DOMINIOS_PERMITIDOS.stream().anyMatch(minusculas::endsWith);
        if (!dominioValido) {
            throw error("Solo se permiten correos @duoc.cl, @profesor.duoc.cl o @gmail.com");
        }
    }

    // [VALIDAR] El RUN debe tener formato válido y dígito verificador correcto (módulo 11).
    // Se escribe sin puntos ni guion: 7 u 8 dígitos y un último carácter que es dígito o K.
    public static void runValido(String run) {
        obligatorio(run, "El RUN");
        if (!esRunValido(run)) {
            throw error("El RUN no es válido. Escríbelo sin puntos ni guion, por ejemplo 190110222");
        }
    }

    // [VALIDAR] Calcula si un RUN es válido. Devuelve true o false (no lanza error).
    public static boolean esRunValido(String run) {
        if (run == null || !run.matches("^[0-9]{7,8}[0-9Kk]$")) {
            return false;
        }
        String cuerpo = run.substring(0, run.length() - 1);
        char verificador = Character.toUpperCase(run.charAt(run.length() - 1));
        return calcularDigitoVerificador(cuerpo) == verificador;
    }

    // [VALIDAR - algoritmo] Multiplica cada dígito por 2,3,4,5,6,7 (desde la derecha, en ciclo),
    // suma todo y calcula 11 - (suma módulo 11). 11 se vuelve 0 y 10 se vuelve K.
    private static char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * factor;
            factor = factor < 7 ? factor + 1 : 2;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return (char) ('0' + resto);
    }

    // Crea el error que Spring convierte en respuesta HTTP 400
    private static ResponseStatusException error(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }
}
