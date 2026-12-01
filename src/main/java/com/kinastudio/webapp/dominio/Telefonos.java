package com.kinastudio.webapp.dominio;

import com.kinastudio.webapp.dominio.excepciones.ClienteException;

public final class Telefonos {

    private static final String PREFIJO_URUGUAY = "598";

    private Telefonos() {}
/**
Devuelve el teléfono como "598" + 8 dígitos, sin espacios, guiones ni "+".
099 123 456, +598 99 123 456 y 00598 99123456 dan todos 59899123456.
Si viene con "+" de otro país, se guarda solo con dígitos.*/
public static String normalizar(String telefono) throws ClienteException {
    if (telefono == null || telefono.isBlank()) {
        throw new ClienteException("El teléfono es obligatorio.");}
    String original = telefono.trim();
    String digitos = soloDigitos(original);

        boolean internacional = original.startsWith("+");
        if (digitos.startsWith("00")) {
            digitos = digitos.substring(2);
            internacional = true;
        }

        if (internacional && !digitos.startsWith(PREFIJO_URUGUAY)) {
            if (digitos.length() < 8 || digitos.length() > 15) {
                throw new ClienteException("El teléfono no es válido.");
            }
            return digitos;
        }

        if (digitos.startsWith(PREFIJO_URUGUAY)) {
            digitos = digitos.substring(PREFIJO_URUGUAY.length());
        }
        if (digitos.startsWith("0")) {
            digitos = digitos.substring(1);
        }
        if (digitos.length() != 8) {
            throw new ClienteException("El teléfono no es válido.");
        }
        return PREFIJO_URUGUAY + digitos;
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