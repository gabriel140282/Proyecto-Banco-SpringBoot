package com.gabrielk.banco.common.iban;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests unitarios de {@link Iban}. No arrancan Spring ni usan base de datos: son
 * métodos estáticos puros, así que se prueban directamente (milisegundos).
 *
 * <p>Se usa como referencia el IBAN de ejemplo de la documentación oficial
 * ES91 2100 0418 4502 0005 1332, cuyos dígitos de control se conocen.
 */
class IbanTest {

    private static final String IBAN_EJEMPLO = "ES9121000418450200051332";

    // ---------------------------------------------------------------------
    //  Algoritmos de control, contra un ejemplo conocido
    // ---------------------------------------------------------------------

    @Test
    void calculaLosDigitosDeControlNacionalesDelEjemplo() {
        // entidad 2100, oficina 0418, cuenta 0200051332 → control nacional "45"
        assertThat(Iban.digitosControlNacionales("2100", "0418", "0200051332")).isEqualTo("45");
    }

    @Test
    void calculaLosDigitosDeControlIbanDelEjemplo() {
        assertThat(Iban.digitosControlIban("21000418450200051332")).isEqualTo("91");
    }

    // ---------------------------------------------------------------------
    //  Generar
    // ---------------------------------------------------------------------

    @Test
    void generaUnIbanValidoConNuestraEntidadFicticia() {
        String iban = Iban.generar();

        assertThat(iban).hasSize(24).startsWith("ES");
        assertThat(iban.substring(4, 8)).isEqualTo(Iban.ENTIDAD);
        assertThat(iban.substring(8, 12)).isEqualTo(Iban.OFICINA);
        assertThat(Iban.esValido(iban)).isTrue();
    }

    @Test
    void losIbanGeneradosSonSiempreValidosYAleatorios() {
        Set<String> generados = new HashSet<>();
        for (int i = 0; i < 1_000; i++) {
            String iban = Iban.generar();
            assertThat(Iban.esValido(iban)).as("IBAN generado inválido: %s", iban).isTrue();
            generados.add(iban);
        }
        // Con 10.000 millones de combinaciones, 1.000 IBAN aleatorios no deberían repetirse
        // (y desde luego no serían consecutivos, como pasaría con un número secuencial).
        assertThat(generados).hasSize(1_000);
    }

    // ---------------------------------------------------------------------
    //  Validar y normalizar
    // ---------------------------------------------------------------------

    @Test
    void aceptaUnIbanValidoAunqueTengaEspaciosYMinusculas() {
        assertThat(Iban.esValido(IBAN_EJEMPLO)).isTrue();
        assertThat(Iban.esValido("es91 2100 0418 4502 0005 1332")).isTrue();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "ES9221000418450200051332", // dígitos de control del IBAN alterados
            "ES9121000418450200051333", // último dígito alterado
            "ES912100041845020005133",  // le falta un dígito
            "FR7630006000011234567890189", // IBAN válido, pero no español
            "ES91210004184502000513AB", // letras donde van números
            "esto no es un iban"
    })
    void rechazaIbanInvalidos(String iban) {
        assertThat(Iban.esValido(iban)).isFalse();
    }

    @Test
    void normalizaQuitandoEspaciosYPasandoAMayusculas() {
        assertThat(Iban.normalizar(" es91 2100 0418 4502 0005 1332 ")).isEqualTo(IBAN_EJEMPLO);
    }

    // ---------------------------------------------------------------------
    //  Enmascarar
    // ---------------------------------------------------------------------

    @Test
    void enmascaraDejandoPaisControlYUltimosCuatroDigitos() {
        assertThat(Iban.enmascarar(IBAN_EJEMPLO)).isEqualTo("ES91****1332");
        assertThat(Iban.enmascarar("es91 2100 0418 4502 0005 1332")).isEqualTo("ES91****1332");
    }

    @Test
    void enmascarar_textosRarosNoRompenNiRevelanNada() {
        assertThat(Iban.enmascarar(null)).isEqualTo("****");
        assertThat(Iban.enmascarar("ES91")).isEqualTo("****");
    }

    @Test
    void enmascaraTodosLosIbanDeUnTexto() {
        String mensaje = "Transferencia de ES9121000418450200051332 a ES7699990001450000000123 rechazada";

        assertThat(Iban.enmascararEnTexto(mensaje))
                .isEqualTo("Transferencia de ES91****1332 a ES76****0123 rechazada")
                .doesNotContain("21000418450200051332");
    }
}
