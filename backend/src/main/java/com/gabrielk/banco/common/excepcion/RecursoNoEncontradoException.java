package com.gabrielk.banco.common.excepcion;

/**
 * Lo que se pide no existe: un cliente con ese id o una cuenta con ese IBAN.
 *
 * <p>Se traduce a <b>404 Not Found</b>. En la fase 2 también se usará cuando un cliente
 * pida una cuenta que existe pero NO es suya: responder 404 (y no 403) evita revelar
 * que esa cuenta existe.
 *
 * <p>Uso típico en un servicio:
 * <pre>{@code
 * Cuenta cuenta = cuentaRepository.findByIban(iban)
 *         .orElseThrow(() -> new RecursoNoEncontradoException("No existe la cuenta " + iban));
 * }</pre>
 */
public class RecursoNoEncontradoException extends BancoException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
