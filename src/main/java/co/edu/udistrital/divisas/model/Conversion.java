package co.edu.udistrital.divisas.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * MODELO - Representa una operacion de conversion ya realizada.
 *
 * Es una clase POJO inmutable usada para construir el historial de
 * conversiones de la sesion. Implementa {@link Serializable} porque
 * sus instancias viven dentro de un bean @ViewScoped/@SessionScoped,
 * y JSF puede serializar el estado de la vista.
 *
 * @author Brayan Arley Velasquez Martinez - Cod. 20172578001
 */
public class Conversion implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Formato de fecha/hora para mostrar en el historial. */
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private final BigDecimal montoOrigen;
    private final Divisa divisaOrigen;
    private final BigDecimal montoDestino;
    private final Divisa divisaDestino;
    private final LocalDateTime fecha;

    /**
     * Crea un registro de conversion.
     *
     * @param montoOrigen   monto ingresado por el usuario
     * @param divisaOrigen  divisa de origen
     * @param montoDestino  monto resultante de la conversion
     * @param divisaDestino divisa de destino
     */
    public Conversion(BigDecimal montoOrigen, Divisa divisaOrigen,
                      BigDecimal montoDestino, Divisa divisaDestino) {
        this.montoOrigen = montoOrigen;
        this.divisaOrigen = divisaOrigen;
        this.montoDestino = montoDestino;
        this.divisaDestino = divisaDestino;
        this.fecha = LocalDateTime.now();
    }

    public BigDecimal getMontoOrigen() {
        return montoOrigen;
    }

    public Divisa getDivisaOrigen() {
        return divisaOrigen;
    }

    public BigDecimal getMontoDestino() {
        return montoDestino;
    }

    public Divisa getDivisaDestino() {
        return divisaDestino;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    /** @return hora formateada (HH:mm:ss) para mostrar en la tabla. */
    public String getHoraFormateada() {
        return fecha.format(FORMATO);
    }

    /**
     * Formatea un monto con separadores al estilo colombiano:
     * punto (.) como separador de miles, apostrofo (') antes del grupo de
     * millones y coma (,) como separador decimal cuando la parte fraccionaria
     * es distinta de cero. Se conservan hasta 2 decimales significativos.
     *
     * Ejemplos:
     *   20752500.00 -> "20'752.500"
     *      1.20    -> "1,20"
     *    240.94    -> "240,94"
     *   4819.00    -> "4.819"
     *
     * @param valor monto a formatear
     * @return cadena formateada (vacia si el valor es nulo)
     */
    private static String formatear(BigDecimal valor) {
        if (valor == null) {
            return "";
        }
        // Redondear a 2 decimales y separar parte entera y fraccionaria.
        BigDecimal redondeado = valor.setScale(2, RoundingMode.HALF_UP);
        boolean negativo = redondeado.signum() < 0;
        BigDecimal absVal = redondeado.abs();
        BigInteger parteEntera = absVal.toBigInteger();

        // Centavos (0..99): la parte fraccionaria en dos digitos.
        int centavos = absVal.remainder(BigDecimal.ONE)
                             .multiply(new BigDecimal("100"))
                             .setScale(0, RoundingMode.HALF_UP)
                             .intValue();

        // Formatear parte entera con separadores colombianos.
        String digitos = parteEntera.toString();
        StringBuilder sb = new StringBuilder();
        int n = digitos.length();
        for (int i = 0; i < n; i++) {
            sb.append(digitos.charAt(i));
            int restantes = n - i - 1;   // digitos que quedan a la derecha
            if (restantes > 0 && restantes % 3 == 0) {
                sb.append(restantes == 6 ? '\'' : '.');
            }
        }

        String resultado = (negativo ? "-" : "") + sb.toString();
        // Agregar decimales solo si son distintos de cero.
        return centavos > 0 ? resultado + "," + String.format("%02d", centavos) : resultado;
    }

    /** @return monto de origen formateado (sin decimales y con separadores). */
    public String getMontoOrigenFormateado() {
        return formatear(montoOrigen);
    }

    /** @return monto de destino formateado (sin decimales y con separadores). */
    public String getMontoDestinoFormateado() {
        return formatear(montoDestino);
    }
}
