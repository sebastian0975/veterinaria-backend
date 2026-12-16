// ============ QUÉ ES ============
// Pruebas unitarias (JUnit + Mockito) de Validaciones.
// ============ SE COMUNICA CON ============
// Recibe de: Maven (mvn test)
// Llama a:   Validaciones
// ============ DÓNDE ESTÁ ============
// @Test correoConDominioPermitidoEsValido()
// @Test correoConOtroDominioNoEsValido()
// @Test contrasenaFueraDeRangoNoEsValida()
// @Test runConDigitoVerificadorCorrectoEsValido()
// @Test runInvalidoSeRechaza()

package cl.veterinaria.tienda.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.springframework.web.server.ResponseStatusException;

// [PRUEBAS] Pruebas de las reglas de validación compartidas.
class ValidacionesTest {

    // [PRUEBA - VALIDAR] Acepta los dominios permitidos por el curso
    @Test
    void correoConDominioPermitidoEsValido() {
        assertDoesNotThrow(() -> Validaciones.correoPermitido("ana@duoc.cl"));
        assertDoesNotThrow(() -> Validaciones.correoPermitido("ana@profesor.duoc.cl"));
        assertDoesNotThrow(() -> Validaciones.correoPermitido("ana@gmail.com"));
    }

    // [PRUEBA - VALIDAR] Rechaza otros dominios
    @Test
    void correoConOtroDominioNoEsValido() {
        assertThrows(ResponseStatusException.class, () -> Validaciones.correoPermitido("ana@hotmail.com"));
    }

    // [PRUEBA - VALIDAR] La contraseña debe tener entre 4 y 10 caracteres
    @Test
    void contrasenaFueraDeRangoNoEsValida() {
        assertThrows(ResponseStatusException.class, () -> Validaciones.rangoLargo("abc", 4, 10, "La contraseña"));
        assertThrows(ResponseStatusException.class,
                () -> Validaciones.rangoLargo("12345678901", 4, 10, "La contraseña"));
        assertDoesNotThrow(() -> Validaciones.rangoLargo("1234", 4, 10, "La contraseña"));
    }

    // [PRUEBA - VALIDAR] El RUN se acepta solo si el dígito verificador es correcto
    @Test
    void runConDigitoVerificadorCorrectoEsValido() {
        assertDoesNotThrow(() -> Validaciones.runValido("190110222"));
        assertDoesNotThrow(() -> Validaciones.runValido("123456785"));
    }

    // [PRUEBA - VALIDAR] Un RUN con puntos, guion o dígito verificador incorrecto se rechaza
    @Test
    void runInvalidoSeRechaza() {
        assertThrows(ResponseStatusException.class, () -> Validaciones.runValido("190110223"));
        assertThrows(ResponseStatusException.class, () -> Validaciones.runValido("19.011.022-2"));
        assertThrows(ResponseStatusException.class, () -> Validaciones.runValido("12"));
    }

    // [PRUEBA - VALIDAR] Un precio con decimales negativo se rechaza; uno con decimales válido se acepta
    @Test
    void precioConDecimalesSeValidaSinNegativos() {
        assertDoesNotThrow(() -> Validaciones.noNegativo(4990.5, "El precio"));
        assertThrows(ResponseStatusException.class, () -> Validaciones.noNegativo(-0.5, "El precio"));
    }
}
