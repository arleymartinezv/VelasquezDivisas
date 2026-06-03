package co.edu.udistrital.divisas.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * SERVICIO (Modelo) - Provee la tasa de cambio configurable.
 *
 * La tasa NO esta "quemada" en el codigo: se carga desde el archivo
 * {@code tasas.properties} ubicado en el classpath. Si existe la variable
 * de entorno {@code TASA_USD_COP} esta tiene prioridad, permitiendo
 * actualizar el valor sin recompilar ni redesplegar.
 *
 * Al ser {@code @ApplicationScoped} existe una unica instancia compartida
 * por toda la aplicacion.
 *
 * @author Brayan Arley Velasquez Martinez - Cod. 20172578001
 */
@ApplicationScoped
public class TasaCambioService implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final Logger LOG =
            Logger.getLogger(TasaCambioService.class.getName());

    /** Nombre del archivo de propiedades en el classpath. */
    private static final String ARCHIVO = "tasas.properties";

    /** Clave dentro del .properties / nombre de la variable de entorno. */
    private static final String CLAVE = "tasa.usd.cop";
    private static final String VAR_ENTORNO = "TASA_USD_COP";

    /** Valor por defecto si no se encuentra configuracion alguna. */
    private static final BigDecimal TASA_POR_DEFECTO = new BigDecimal("4000.00");

    /** Cuantos COP equivalen a 1 USD. */
    private BigDecimal tasaUsdCop;

    /**
     * Inicializacion: se ejecuta una sola vez al construir el bean.
     * Orden de prioridad: variable de entorno > archivo properties > defecto.
     */
    @PostConstruct
    public void cargarTasa() {
        // 1) Variable de entorno (prioridad maxima)
        String desdeEntorno = System.getenv(VAR_ENTORNO);
        if (desdeEntorno != null && !desdeEntorno.isBlank()) {
            this.tasaUsdCop = parsear(desdeEntorno, "variable de entorno");
            if (this.tasaUsdCop != null) {
                return;
            }
        }

        // 2) Archivo .properties en el classpath
        try (InputStream in = getClass().getClassLoader()
                .getResourceAsStream(ARCHIVO)) {
            if (in != null) {
                Properties props = new Properties();
                props.load(in);
                String valor = props.getProperty(CLAVE);
                this.tasaUsdCop = parsear(valor, "archivo " + ARCHIVO);
            }
        } catch (IOException e) {
            LOG.log(Level.WARNING, "No se pudo leer " + ARCHIVO, e);
        }

        // 3) Valor por defecto
        if (this.tasaUsdCop == null) {
            this.tasaUsdCop = TASA_POR_DEFECTO;
            LOG.warning("Usando tasa por defecto: " + TASA_POR_DEFECTO);
        }
    }

    /**
     * Convierte texto a BigDecimal de forma segura.
     *
     * @param valor  texto a convertir
     * @param origen descripcion del origen (para logs)
     * @return la tasa, o {@code null} si el texto no es valido
     */
    private BigDecimal parsear(String valor, String origen) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            BigDecimal t = new BigDecimal(valor.trim());
            LOG.info("Tasa USD->COP cargada desde " + origen + ": " + t);
            return t;
        } catch (NumberFormatException e) {
            LOG.warning("Valor de tasa invalido en " + origen + ": " + valor);
            return null;
        }
    }

    /** @return cuantos pesos (COP) equivalen a 1 dolar (USD). */
    public BigDecimal getTasaUsdCop() {
        return tasaUsdCop;
    }
}
