package helper;

import mx.puntodeventa.entity.DetalleVenta;
import mx.puntodeventa.entity.Usuario;
import mx.puntodeventa.entity.Venta;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.time.LocalDateTime;
import java.util.List;

public class RespaldoHelper {
    private static final String RUTA = "C:\\RespaldosPOS\\";
    private static double VENTAFINAL = 0;
    private static double TOTALUSD = 0;

    public static double getVENTAFINAL() {
        return VENTAFINAL;
    }

    public static double getTOTALUSD() {
        return TOTALUSD;
    }

    public static void guardarVenta(Venta venta, List<DetalleVenta> detalles, Usuario u) {
        guardarVenta(venta, detalles, u, venta.getTotal(), 0.0, 0.0, 0.0);
    }

    public static void guardarVenta(Venta venta, List<DetalleVenta> detalles, Usuario u,
                                    double pagoMxn, double pagoUsd, double tipoCambio, double cambioMxn) {
        try {
            File carpeta = new File(RUTA);
            if (!carpeta.exists()) {
                carpeta.mkdirs();
            }

            String nombreArchivo = RUTA + "Caja_" + venta.getIdCaja() + "_ACTIVA.csv";
            boolean archivoNuevo = !new File(nombreArchivo).exists();

            try (FileWriter fw = new FileWriter(nombreArchivo, true);
                 BufferedWriter bw = new BufferedWriter(fw)) {

                if (archivoNuevo) {
                    bw.write("Caja,Fecha,Usuario,Producto,Cantidad,Preciounitario,Subtotal,PagoMXN,PagoUSD,TipoCambio,CambioMXN");
                    bw.newLine();
                }

                for (int i = 0; i < detalles.size(); i++) {
                    DetalleVenta d = detalles.get(i);
                    double subtotal = d.getCantidad() * d.getPrecioUnitario();
                    VENTAFINAL += subtotal;

                    String infoPago = (i == 0)
                            ? String.format("%.2f,%.2f,%.2f,%.2f", pagoMxn, pagoUsd, tipoCambio, cambioMxn)
                            : "0.00,0.00,0.00,0.00";

                    String linea = venta.getIdCaja() + "," +
                            LocalDateTime.now() + "," +
                            u.getNombre() + "," +
                            d.getProducto().getNombre() + "," +
                            d.getCantidad() + " Unidades," +
                            d.getPrecioUnitario() + "," +
                            subtotal + "," +
                            infoPago;

                    bw.write(linea);
                    bw.newLine();
                }

                if (pagoUsd > 0) {
                    TOTALUSD += pagoUsd;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}