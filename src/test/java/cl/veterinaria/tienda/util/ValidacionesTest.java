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
}
