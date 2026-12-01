package com.kinastudio.webapp.dominio;

import com.kinastudio.webapp.dominio.excepciones.ClienteException;

public final class Telefonos {

    private static final String PREFIJO_URUGUAY = "598";
    // Un número uruguayo sin el 0 inicial ni el prefijo tiene 8 dígitos
    private static final int LARGO_NACIONAL = 8;
    // Largo mínimo de un número que ya trae su código de país (los hay más cortos solo dentro de un país)
    private static final int LARGO_MINIMO_CON_CODIGO = 10;
    private static final int LARGO_MINIMO_INTERNACIONAL = 8;
    private static final int LARGO_MAXIMO_INTERNACIONAL = 15;
    private static final String TELEFONO_INVALIDO = "El teléfono no es válido.";

    private Telefonos() {
    }

    /**
     * Devuelve el teléfono como "598" + 8 dígitos, sin espacios, guiones ni "+".
     * 099 123 456, +598 99 123 456 y 00598 99123456 dan todos 59899123456.
     * Un número de otro país se guarda solo con dígitos, con su código de país.
     * Normalizar un número ya normalizado devuelve el mismo número.
     */
    public static String normalizar(String telefono) throws ClienteException {
        if (telefono == null || telefono.isBlank()) {
            throw new ClienteException("El teléfono es obligatorio.");
        }
        String original = telefono.trim();
        String digitos = soloDigitos(original);

        boolean conCodigoDePais = original.startsWith("+");
        if (digitos.startsWith("00")) {
            digitos = digitos.substring(2);
            conCodigoDePais = true;
        }
        if (conCodigoDePais) {
            return normalizarConCodigoDePais(digitos);
        }

        if (digitos.startsWith("0")) {
            digitos = digitos.substring(1);
        }
        if (digitos.length() == LARGO_NACIONAL) {
            return PREFIJO_URUGUAY + digitos;
        }
        // Sin "+" ni "00" solo se acepta un número que ya trae su código de país; así el resultado
        // de normalizar (por ejemplo uno de otro país) se puede volver a normalizar sin error
        if (digitos.length() >= LARGO_MINIMO_CON_CODIGO) {
            return normalizarConCodigoDePais(digitos);
        }
        throw new ClienteException(TELEFONO_INVALIDO);
    }

    private static String normalizarConCodigoDePais(String digitos) throws ClienteException {
        if (digitos.startsWith(PREFIJO_URUGUAY)) {
            if (digitos.length() != PREFIJO_URUGUAY.length() + LARGO_NACIONAL) {
                throw new ClienteException(TELEFONO_INVALIDO);
            }
            return digitos;
        }
        if (digitos.length() < LARGO_MINIMO_INTERNACIONAL || digitos.length() > LARGO_MAXIMO_INTERNACIONAL) {
            throw new ClienteException(TELEFONO_INVALIDO);
        }
        return digitos;
    }

    private static String soloDigitos(String texto) {
        StringBuilder digitos = new StringBuilder();
        for (char c : texto.toCharArray()) {
            if (c >= '0' && c <= '9') {
                digitos.append(c);
            }
        }
        return digitos.toString();
    }
}