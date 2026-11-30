package ui;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;
import jakarta.faces.context.FacesContext;
import jakarta.faces.application.FacesMessage;

import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

@Named("configuracionBean")
@ApplicationScoped
public class ConfiguracionBean {

    private String tema = "azul";
    private BigDecimal tipoCambio = new BigDecimal("18.50");

    private final Path archivo = Path.of(
            System.getProperty("user.home"),
            "PuntoVenta",
            "configuracion.properties"
    );

    @PostConstruct
    public void inicializar() {
        cargarConfiguracion();
    }

    public void cargarConfiguracion() {
        if (!Files.exists(archivo)) {
            return;
        }

        Properties propiedades = new Properties();

        try (InputStream entrada = Files.newInputStream(archivo)) {
            propiedades.load(entrada);

            String temaGuardado = propiedades.getProperty("tema", "azul");

            if (temaGuardado.equals("azul")
                    || temaGuardado.equals("cereza")
                    || temaGuardado.equals("oscuro")) {
                tema = temaGuardado;
            }

            tipoCambio = new BigDecimal(
                    propiedades.getProperty("tipoCambio", "18.50")
            );

        } catch (Exception e) {
            System.err.println("Error al cargar configuración: " + e.getMessage());
        }
    }

    public void seleccionarTema(String nuevoTema) {
        if (nuevoTema.equals("azul")
                || nuevoTema.equals("cereza")
                || nuevoTema.equals("oscuro")) {
            tema = nuevoTema;
        }
    }

    public void guardarConfiguracion() {
        if (tipoCambio == null || tipoCambio.compareTo(BigDecimal.ZERO) <= 0) {
            mostrarMensaje(FacesMessage.SEVERITY_ERROR,
                    "Tipo de cambio inválido",
                    "Introduce un valor mayor que cero.");
            return;
        }

        Properties propiedades = new Properties();

        propiedades.setProperty("tema", tema);
        propiedades.setProperty("tipoCambio", tipoCambio.toPlainString());

        try {
            Files.createDirectories(archivo.getParent());

            try (OutputStream salida = Files.newOutputStream(archivo)) {
                propiedades.store(salida, "Configuracion del Punto de Venta");
            }

            mostrarMensaje(FacesMessage.SEVERITY_INFO,
                    "Configuración guardada",
                    "Los cambios se guardaron correctamente.");

        } catch (Exception e) {
            mostrarMensaje(FacesMessage.SEVERITY_ERROR,
                    "Error",
                    "No fue posible guardar la configuración.");

            e.printStackTrace();
        }
    }

    private void mostrarMensaje(FacesMessage.Severity severidad,
                                String resumen, String detalle) {
        FacesContext.getCurrentInstance().addMessage(
                null,
                new FacesMessage(severidad, resumen, detalle)
        );
    }

    public String getConversionDiezDolares() {
        if (tipoCambio == null) {
            return "0.00";
        }

        return tipoCambio.multiply(new BigDecimal("10"))
                .setScale(2, java.math.RoundingMode.HALF_UP)
                .toPlainString();
    }

    public String getTipoCambioFormateado() {
        if (tipoCambio == null) {
            return "0.00";
        }

        return tipoCambio.setScale(2, java.math.RoundingMode.HALF_UP)
                .toPlainString();
    }

    public String getTema() {
        return tema;
    }

    public void setTema(String tema) {
        this.tema = tema;
    }

    public BigDecimal getTipoCambio() {
        return tipoCambio;
    }

    public void setTipoCambio(BigDecimal tipoCambio) {
        this.tipoCambio = tipoCambio;
    }
}
