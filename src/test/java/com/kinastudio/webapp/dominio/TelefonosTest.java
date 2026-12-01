package com.kinastudio.webapp.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.kinastudio.webapp.dominio.excepciones.ClienteException;

class TelefonosTest {

    @ParameterizedTest
    @CsvSource({
        "099 123 456, 59899123456",
        "+598 99 123 456, 59899123456",
        "0059899123456, 59899123456",
        "99123456, 59899123456",
        "2400 1234, 59824001234",
        "+54 9 11 2345 6789, 5491123456789"
    })
    void normalizaDistintosFormatos(String entrada, String esperado) throws ClienteException {
        assertEquals(esperado, Telefonos.normalizar(entrada));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "123", "abc", "099 12"})
    void rechazaTelefonosInvalidos(String entrada) {
        assertThrows(ClienteException.class, () -> Telefonos.normalizar(entrada));
    }

    @Test
    void rechazaNull() {
        assertThrows(ClienteException.class, () -> Telefonos.normalizar(null));
    }
}