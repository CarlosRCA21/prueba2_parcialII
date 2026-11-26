package modelo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class Pedido implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int numero;
    private LocalDateTime fecha;
    private ArrayList<LineaPedido> lineas;
    private Modalidad modalidad;
    private String ubicacion;
    private EstadoPedido estado;
    private ArrayList<String> bitacora;

    public Pedido() {
        this.numero = 0;
        this.fecha = null;
        this.lineas = new ArrayList<LineaPedido>();
        this.modalidad = Modalidad.ESTABLECIMIENTO;
        this.ubicacion = "";
        this.estado = EstadoPedido.PENDIENTE;
        this.bitacora = new ArrayList<String>();
    }

    public void agregarProducto(Producto producto, int cantidad) {
        LineaPedido existente = buscarLinea(producto.getCodigo(), 0);
        if (existente != null) {
            existente.sumarCantidad(cantidad);
        } else {
            lineas.add(new LineaPedido(producto, cantidad));
        }
    }

    private LineaPedido buscarLinea(String codigo, int indice) {
        if (indice >= lineas.size()) {
            return null;
        }
        LineaPedido actual = lineas.get(indice);
        if (actual.getProducto().getCodigo().equalsIgnoreCase(codigo)) {
            return actual;
        }
        return buscarLinea(codigo, indice + 1);
    }

    public void quitarLinea(int indice) {
        lineas.remove(indice);
    }

    public boolean estaVacio() {
        return lineas.isEmpty();
    }

    public double calcularSubtotal() {
        return sumarDesde(0);
    }

    private double sumarDesde(int indice) {
        if (indice >= lineas.size()) {
            return 0;
        }
        return lineas.get(indice).getSubtotal() + sumarDesde(indice + 1);
    }

    public double calcularTotal() {
        return calcularSubtotal() + modalidad.getCargoEnvio();
    }

    public int contarArticulos() {
        return contarDesde(0);
    }

    private int contarDesde(int indice) {
        if (indice >= lineas.size()) {
            return 0;
        }
        return lineas.get(indice).getCantidad() + contarDesde(indice + 1);
    }

    public void confirmar(int numero, Modalidad modalidad, String ubicacion) {
        this.numero = numero;
        this.modalidad = modalidad;
        this.ubicacion = ubicacion;
        this.fecha = LocalDateTime.now();
        this.estado = EstadoPedido.PENDIENTE;
        anotar("Pedido registrado como " + estado.getNombre());
    }

    public void avanzarEstado() {
        EstadoPedido anterior = estado;
        estado = estado.siguiente();
        anotar(anterior.getNombre() + " -> " + estado.getNombre());
    }

    private void anotar(String texto) {
        String hora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        bitacora.add("[" + hora + "] " + texto);
    }

    public void setModalidad(Modalidad modalidad) {
        this.modalidad = modalidad;
    }

    public int getNumero() {
        return numero;
    }

    public String getIdentificador() {
        return String.format("P-%04d", numero);
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getFechaTexto() {
        if (fecha == null) {
            return "(sin registrar)";
        }
        return fecha.format(FORMATO_FECHA);
    }

    public ArrayList<LineaPedido> getLineas() {
        ArrayList<LineaPedido> copia = new ArrayList<LineaPedido>();
        for (int i = 0; i < lineas.size(); i++) {
            copia.add(lineas.get(i));
        }
        return copia;
    }

    public Modalidad getModalidad() {
        return modalidad;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public ArrayList<String> getBitacora() {
        ArrayList<String> copia = new ArrayList<String>();
        for (int i = 0; i < bitacora.size(); i++) {
            copia.add(bitacora.get(i));
        }
        return copia;
    }

    public String generarTicket() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("              RESTAURANTE\n");
        sb.append("========================================\n");
        sb.append("Pedido:    ").append(getIdentificador()).append("\n");
        sb.append("Fecha:     ").append(getFechaTexto()).append("\n");
        sb.append("Servicio:  ").append(modalidad.getNombre()).append("\n");
        sb.append("Destino:   ").append(ubicacion).append("\n");
        sb.append("Estado:    ").append(estado.getNombre()).append("\n");
        sb.append("----------------------------------------\n");
        for (int i = 0; i < lineas.size(); i++) {
            LineaPedido linea = lineas.get(i);
            String nombre = linea.getCantidad() + " x " + linea.getProducto().getNombre();
            if (nombre.length() > 28) {
                nombre = nombre.substring(0, 28);
            }
            sb.append(String.format("%-28s%12s%n", nombre, dinero(linea.getSubtotal())));
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-28s%12s%n", "Subtotal", dinero(calcularSubtotal())));
        sb.append(String.format("%-28s%12s%n", "Envío", dinero(modalidad.getCargoEnvio())));
        sb.append(String.format("%-28s%12s%n", "TOTAL", dinero(calcularTotal())));
        sb.append(String.format("%-28s%12d%n", "Artículos", contarArticulos()));
        sb.append("========================================\n");
        sb.append("Bitácora del pedido:\n");
        for (int i = 0; i < bitacora.size(); i++) {
            sb.append("  ").append(bitacora.get(i)).append("\n");
        }
        return sb.toString();
    }

    public static String dinero(double valor) {
        return String.format("L %,.2f", valor);
    }
}
