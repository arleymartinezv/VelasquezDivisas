package co.edu.udistrital.divisas.service;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

import co.edu.udistrital.divisas.model.Divisa;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * SERVICIO (Modelo) - Logica de negocio de la conversion de divisas.
 *
 * Esta clase concentra TODA la regla de negocio (calculo), manteniendola
 * separada de la presentacion (patron MVC). El backing bean nunca calcula:
 * solo delega aqui.
 *
 * Usa inyeccion de dependencias (@Inject) para obtener la tasa de cambio,
 * cumpliendo el principio de Inversion de Control.
 *
 * @author Brayan Arley Velasquez Martinez - Cod. 20172578001
 */
@ApplicationScoped
public class ConversionService implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Numero de decimales del resultado. */
    private static final int ESCALA = 2;

    /** Servicio que provee la tasa configurable (inyectado por CDI). */
    @Inject
    private TasaCambioService tasaCambioService;

    /**
     * Convierte un monto de una divisa de origen a una de destino.
     *
     * Reglas:
     * <ul>
     *   <li>COP -> USD: monto / tasa</li>
     *   <li>USD -> COP: monto * tasa</li>
     *   <li>Misma divisa: devuelve el mismo monto</li>
     * </ul>
     *
     * @param monto   cantidad a convertir (debe ser &gt; 0)
     * @param origen  divisa de origen
     * @param destino divisa de destino
     * @return monto convertido con 2 decimales
     * @throws IllegalArgumentException si los parametros son invalidos
     */
    public BigDecimal convertir(BigDecimal monto, Divisa origen, Divisa destino) {
        if (monto == null || origen == null || destino == null) {
            throw new IllegalArgumentException("Parametros de conversion nulos.");
        }
        if (monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero.");
        }

        BigDecimal tasa = tasaCambioService.getTasaUsdCop();

        // Caso 1: misma divisa, no hay conversion
        if (origen == destino) {
            return monto.setScale(ESCALA, RoundingMode.HALF_UP);
        }

        // Caso 2: COP -> USD  =>  dividir entre la tasa
        if (origen == Divisa.COP && destino == Divisa.USD) {
            return monto.divide(tasa, ESCALA, RoundingMode.HALF_UP);
        }

        // Caso 3: USD -> COP  =>  multiplicar por la tasa
        return monto.multiply(tasa).setScale(ESCALA, RoundingMode.HALF_UP);
    }
}
