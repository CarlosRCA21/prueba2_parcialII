package modelo;

import java.io.Serializable;

public abstract class Producto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String codigo;
    private String nombre;
    private double precio;

    public Producto(String codigo, String nombre, double precio) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precio = precio;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public abstract Categoria getCategoria();

    public abstract String getDetalle();

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
