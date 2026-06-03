package co.edu.udistrital.divisas.model;

/**
 * MODELO - Enumeracion de divisas soportadas por el sistema.
 *
 * Representa las monedas con las que opera el conversor. Al ser un enum
 * se garantiza un conjunto cerrado y seguro de valores (no se aceptan
 * codigos de moneda invalidos en tiempo de compilacion).
 *
 * @author Brayan Arley Velasquez Martinez - Cod. 20172578001
 */
public enum Divisa {

    /** Peso Colombiano. */
    COP("Peso Colombiano (COP)", "$"),

    /** Dolar Estadounidense. */
    USD("Dolar Estadounidense (USD)", "$");

    /** Nombre legible que se muestra en la interfaz (SelectOneMenu). */
    private final String etiqueta;

    /** Simbolo monetario usado al formatear resultados. */
    private final String simbolo;

    /**
     * Constructor del enum.
     *
     * @param etiqueta texto descriptivo para la vista
     * @param simbolo  simbolo de la moneda
     */
    Divisa(String etiqueta, String simbolo) {
        this.etiqueta = etiqueta;
        this.simbolo = simbolo;
    }

    /** @return etiqueta legible de la divisa. */
    public String getEtiqueta() {
        return etiqueta;
    }

    /** @return simbolo monetario de la divisa. */
    public String getSimbolo() {
        return simbolo;
    }
}
