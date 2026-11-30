package com.gabrielk.banco.common.excepcion;

/**
 * La petición es válida, pero choca con OTRO recurso que ya existe.
 * Ejemplo: dar de alta un cliente con un email que ya está registrado.
 *
 * <p>Se traduce a <b>409 Conflict</b>. Si el recurso con el que choca no existiera,
 * la misma petición funcionaría.
 */
public class ConflictoException extends BancoException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
