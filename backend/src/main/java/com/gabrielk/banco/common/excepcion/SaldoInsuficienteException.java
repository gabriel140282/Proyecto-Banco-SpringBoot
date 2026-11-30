package com.gabrielk.banco.common.excepcion;

/**
 * La cuenta no tiene saldo suficiente para la operación (retirada o transferencia).
 *
 * <p>Se traduce a <b>422 Unprocessable Content</b>: la petición está bien formada y no
 * choca con ningún otro recurso, pero incumple una regla de negocio según el estado de
 * la propia cuenta. La misma petición funcionaría si el saldo fuera mayor.
 *
 * <p>La lanza la entidad {@code Cuenta} (en {@code cargar()}), no el servicio: es la
 * entidad la que protege su regla de "el saldo nunca queda en negativo".
 */
public class SaldoInsuficienteException extends BancoException {

    public SaldoInsuficienteException(String mensaje) {
        super(mensaje);
    }
}
