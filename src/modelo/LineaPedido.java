package modelo;

import java.io.Serializable;

public class LineaPedido implements Serializable {

    private static final long serialVersionUID = 1L;

    private Producto producto;
    private int cantidad;

    public LineaPedido(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void sumarCantidad(int extra) {
        cantidad = cantidad + extra;
    }

    public double getSubtotal() {
        return producto.getPrecio() * cantidad;
    }
}
