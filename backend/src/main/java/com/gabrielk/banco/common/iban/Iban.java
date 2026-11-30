package com.gabrielk.banco.common.iban;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.regex.Pattern;

/**
 * Utilidades para IBAN españoles: generar, validar, normalizar y enmascarar.
 *
 * <p>Estructura de un IBAN español (24 caracteres):
 * <pre>
 * ES 76  9999  0001  45  0000000123
 * │  │   │     │     │   └─ número de cuenta (10 dígitos, ALEATORIO)
 * │  │   │     │     └─ dígitos de control nacionales (2)
 * │  │   │     └─ oficina (4)
 * │  │   └─ entidad: 9999, FICTICIA (no pertenece a ningún banco real)
 * │  └─ dígitos de control del IBAN (2), algoritmo "módulo 97" (ISO 13616)
 * └─ país
 * </pre>
 *
 * <p>Es una clase de utilidades sin estado: {@code final} (no se hereda) y con el constructor
 * privado (no se instancia). Se usa así: {@code Iban.generar()}, {@code Iban.esValido(texto)}.
 */
public final class Iban {

    /** Código de entidad ficticio: el banco es simulado y no debe hacerse pasar por uno real. */
    static final String ENTIDAD = "9999";

    /** Oficina única: el banco simulado no tiene sucursales. */
    static final String OFICINA = "0001";

    private static final String PAIS = "ES";
    private static final int LONGITUD = 24;

    /** Formato de un IBAN español ya normalizado: "ES" + 22 dígitos. */
    private static final Pattern FORMATO = Pattern.compile("ES\\d{22}");

    /** Para buscar IBAN dentro de un texto libre (por ejemplo, un mensaje de log). */
    private static final Pattern IBAN_EN_TEXTO = Pattern.compile("ES\\d{22}");

    /** Pesos oficiales para calcular los dígitos de control nacionales (norma bancaria española). */
    private static final int[] PESOS = {1, 2, 4, 8, 5, 10, 9, 7, 3, 6};

    private static final BigInteger NOVENTA_Y_SIETE = BigInteger.valueOf(97);

    /**
     * Generador aleatorio CRIPTOGRÁFICO. A diferencia de {@code Random}, su salida no se puede
     * predecir a partir de valores anteriores: así nadie puede deducir el IBAN de otras cuentas.
     * Es seguro usarlo desde varios hilos a la vez.
     */
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private Iban() {
        // Clase de utilidades: no se instancia.
    }

    // =====================================================================
    //  Generar
    // =====================================================================

    /**
     * Genera un IBAN nuevo, válido, con número de cuenta aleatorio.
     *
     * <p>Que sea aleatorio no garantiza que sea ÚNICO: puede coincidir (con muy poca
     * probabilidad) con el de una cuenta existente. Por eso, quien lo use (el servicio de
     * cuentas, parte 1.4) debe comprobar que no existe y reintentar si coincide, y la tabla
     * tiene además una restricción UNIQUE como última garantía.
     */
    public static String generar() {
        // 10 dígitos aleatorios, con ceros a la izquierda: 0000000000 … 9999999999
        String cuenta = String.format("%010d", ALEATORIO.nextLong(10_000_000_000L));
        String bban = ENTIDAD + OFICINA + digitosControlNacionales(ENTIDAD, OFICINA, cuenta) + cuenta;
        return PAIS + digitosControlIban(bban) + bban;
    }

    // =====================================================================
    //  Validar y normalizar
    // =====================================================================

    /**
     * Comprueba si un texto es un IBAN español válido: formato correcto y dígitos de control
     * del IBAN correctos. Acepta espacios y minúsculas ("es76 9999 …").
     *
     * @return {@code false} (nunca excepción) si es {@code null} o no es válido.
     */
    public static boolean esValido(String iban) {
        if (iban == null) {
            return false;
        }
        String normalizado = normalizar(iban);
        if (normalizado.length() != LONGITUD || !FORMATO.matcher(normalizado).matches()) {
            return false;
        }
        // Algoritmo ISO 13616: un IBAN es válido si su "número" módulo 97 da 1.
        return aNumero(normalizado).mod(NOVENTA_Y_SIETE).intValue() == 1;
    }

    /**
     * Quita espacios y pasa a mayúsculas: "es76 9999 0001 …" → "ES7699990001…".
     * Los IBAN se guardan y comparan SIEMPRE normalizados.
     */
    public static String normalizar(String iban) {
        return iban.replaceAll("\\s+", "").toUpperCase();
    }

    // =====================================================================
    //  Enmascarar (para logs)
    // =====================================================================

    /**
     * Oculta el IBAN dejando solo el país, los dígitos de control y los 4 últimos dígitos:
     * "ES7699990001450000000123" → "ES76****0123".
     *
     * <p>Los logs NUNCA deben contener IBAN completos: cualquiera con acceso a los logs
     * (operaciones, soporte, una herramienta externa) podría recopilarlos.
     */
    public static String enmascarar(String iban) {
        if (iban == null) {
            return "****";
        }
        String normalizado = normalizar(iban);
        if (normalizado.length() < 8) {
            return "****";
        }
        return normalizado.substring(0, 4) + "****" + normalizado.substring(normalizado.length() - 4);
    }

    /**
     * Enmascara todos los IBAN que aparezcan dentro de un texto libre.
     * "No existe la cuenta ES7699990001450000000123" → "No existe la cuenta ES76****0123".
     */
    public static String enmascararEnTexto(String texto) {
        if (texto == null) {
            return null;
        }
        return IBAN_EN_TEXTO.matcher(texto).replaceAll(encontrado -> enmascarar(encontrado.group()));
    }

    // =====================================================================
    //  Algoritmos de control (package-private para poder probarlos)
    // =====================================================================

    /**
     * Dígitos de control del IBAN (ISO 13616):
     * <ol>
     *   <li>Se pone el país y "00" al final del BBAN: {@code BBAN + "ES00"}.</li>
     *   <li>Cada letra se convierte en número (A=10, B=11 … E=14 … S=28).</li>
     *   <li>Los dígitos de control son {@code 98 - (ese número mod 97)}, con dos cifras.</li>
     * </ol>
     */
    static String digitosControlIban(String bban) {
        int resto = aNumero(PAIS + "00" + bban).mod(NOVENTA_Y_SIETE).intValue();
        return String.format("%02d", 98 - resto);
    }

    /**
     * Dígitos de control nacionales (los 2 dígitos del antiguo "CCC" español):
     * el primero controla entidad + oficina y el segundo el número de cuenta.
     */
    static String digitosControlNacionales(String entidad, String oficina, String cuenta) {
        return "" + digitoControl("00" + entidad + oficina) + digitoControl(cuenta);
    }

    /** Un dígito de control: suma ponderada de 10 dígitos, módulo 11. */
    private static int digitoControl(String diezDigitos) {
        int suma = 0;
        for (int i = 0; i < 10; i++) {
            suma += Character.getNumericValue(diezDigitos.charAt(i)) * PESOS[i];
        }
        int digito = 11 - (suma % 11);
        if (digito == 11) {
            return 0;
        }
        if (digito == 10) {
            return 1;
        }
        return digito;
    }

    /**
     * Convierte un IBAN a número para el cálculo módulo 97: mueve los 4 primeros caracteres
     * (país + control) al final y sustituye cada letra por su valor (A=10 … Z=35).
     * El resultado tiene ~30 cifras, por eso se usa {@link BigInteger} (un {@code long} no llega).
     */
    private static BigInteger aNumero(String iban) {
        String reordenado = iban.substring(4) + iban.substring(0, 4);
        StringBuilder numero = new StringBuilder();
        for (char c : reordenado.toCharArray()) {
            numero.append(Character.getNumericValue(c)); // '7' → 7, 'E' → 14, 'S' → 28
        }
        return new BigInteger(numero.toString());
    }
}
