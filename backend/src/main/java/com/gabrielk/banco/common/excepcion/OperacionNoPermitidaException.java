package com.gabrielk.banco.common.excepcion;

/**
 * La operación incumple una regla de negocio distinta del saldo. Ejemplos:
 * <ul>
 *   <li>operar con una cuenta BLOQUEADA o CERRADA;</li>
 *   <li>transferir a la misma cuenta de origen.</li>
 * </ul>
 *
 * <p>Se traduce a <b>422 Unprocessable Content</b>, igual que
 * {@link SaldoInsuficienteException}. Se mantienen separadas porque significan cosas
 * distintas: el cliente puede mostrar un mensaje diferente y, en el log o en las métricas,
 * se distingue "no tenía dinero" de "la operación no estaba permitida".
 */
public class OperacionNoPermitidaException extends BancoException {

    public OperacionNoPermitidaException(String mensaje) {
        super(mensaje);
    }
}
