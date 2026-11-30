package com.gabrielk.banco.common.excepcion;

/**
 * Raíz de todas las excepciones de negocio del banco.
 *
 * <p>Hereda de {@link RuntimeException} (excepción no comprobada) por dos motivos:
 * <ol>
 *   <li><b>Rollback automático:</b> {@code @Transactional} solo deshace la transacción,
 *       por defecto, ante excepciones no comprobadas. Si una transferencia falla a mitad
 *       (por ejemplo, tras cargar ya la cuenta origen), no queda nada guardado a medias.</li>
 *   <li><b>Sin {@code throws} en cada capa:</b> la excepción sube sola desde la entidad o el
 *       servicio hasta el {@link GlobalExceptionHandler}, el único sitio que la traduce a HTTP.</li>
 * </ol>
 *
 * <p>Es {@code abstract} porque nunca se lanza directamente: siempre se lanza una subclase
 * concreta que dice QUÉ ha pasado. Esas subclases no conocen HTTP (ni códigos de estado):
 * la traducción a 404, 409 o 422 es responsabilidad exclusiva del handler.
 */
public abstract class BancoException extends RuntimeException {

    /**
     * @param mensaje explicación legible del problema. Se devuelve al cliente en el campo
     *                {@code detail} del ProblemDetail, así que nunca debe contener datos
     *                internos (consultas, nombres de clases, trazas).
     */
    protected BancoException(String mensaje) {
        super(mensaje);
    }
}
