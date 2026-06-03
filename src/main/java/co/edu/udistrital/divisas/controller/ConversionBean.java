package co.edu.udistrital.divisas.controller;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import co.edu.udistrital.divisas.model.Conversion;
import co.edu.udistrital.divisas.model.Divisa;
import co.edu.udistrital.divisas.service.ConversionService;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/**
 * CONTROLADOR - Backing Bean de la vista de conversion.
 *
 * Es el puente entre la Vista (index.xhtml) y el Modelo (servicios).
 * NO contiene logica de negocio: delega el calculo en {@link ConversionService}
 * (separacion MVC). Su responsabilidad es:
 * <ul>
 *   <li>Mantener el estado del formulario (monto y divisas seleccionadas).</li>
 *   <li>Invocar el servicio y publicar el resultado.</li>
 *   <li>Gestionar el historial de las ultimas 5 conversiones.</li>
 *   <li>Reportar errores a la vista mediante FacesMessage.</li>
 * </ul>
 *
 * Anotaciones:
 * <ul>
 *   <li>{@code @Named} -> expone el bean a EL como #{conversionBean}.</li>
 *   <li>{@code @ViewScoped} -> conserva el estado mientras el usuario
 *       permanece en la misma vista (sobrevive a las peticiones AJAX),
 *       por eso DEBE implementar Serializable.</li>
 * </ul>
 *
 * @author Brayan Arley Velasquez Martinez - Cod. 20172578001
 */
@Named
@ViewScoped
public class ConversionBean implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Maximo de conversiones visibles en el historial. */
    private static final int MAX_HISTORIAL = 5;

    /** Servicio de negocio inyectado por CDI (Inversion de Control). */
    @Inject
    private ConversionService conversionService;

    // -------- Estado del formulario (enlazado con la vista) --------

    /** Monto ingresado por el usuario. */
    private BigDecimal monto;

    /** Divisa de origen seleccionada (por defecto COP). */
    private Divisa divisaOrigen = Divisa.COP;

    /** Divisa de destino seleccionada (por defecto USD). */
    private Divisa divisaDestino = Divisa.USD;

    /** Resultado de la ultima conversion (null si aun no se calcula). */
    private Conversion resultado;

    /** Historial de las ultimas conversiones (la mas reciente primero). */
    private final LinkedList<Conversion> historial = new LinkedList<>();

    /**
     * Accion del boton "Convertir". Se invoca por AJAX.
     * Delega el calculo en el servicio y actualiza resultado e historial.
     */
    public void convertir() {
        try {
            BigDecimal montoDestino =
                    conversionService.convertir(monto, divisaOrigen, divisaDestino);

            this.resultado = new Conversion(
                    monto, divisaOrigen, montoDestino, divisaDestino);

            agregarAlHistorial(this.resultado);
        } catch (IllegalArgumentException e) {
            // Error de negocio: se muestra al usuario via <p:messages>
            this.resultado = null;
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Error de conversion", e.getMessage()));
        }
    }

    /**
     * Inserta una conversion al inicio del historial y mantiene el limite.
     *
     * @param c conversion a registrar
     */
    private void agregarAlHistorial(Conversion c) {
        historial.addFirst(c);
        while (historial.size() > MAX_HISTORIAL) {
            historial.removeLast();
        }
    }

    /**
     * Provee la lista de opciones para los SelectOneMenu de la vista.
     *
     * @return todas las divisas disponibles
     */
    public List<Divisa> getDivisasDisponibles() {
        return new ArrayList<>(List.of(Divisa.values()));
    }

    // ----------------------- Getters / Setters -----------------------

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public Divisa getDivisaOrigen() {
        return divisaOrigen;
    }

    public void setDivisaOrigen(Divisa divisaOrigen) {
        this.divisaOrigen = divisaOrigen;
    }

    public Divisa getDivisaDestino() {
        return divisaDestino;
    }

    public void setDivisaDestino(Divisa divisaDestino) {
        this.divisaDestino = divisaDestino;
    }

    public Conversion getResultado() {
        return resultado;
    }

    public List<Conversion> getHistorial() {
        return historial;
    }
}
