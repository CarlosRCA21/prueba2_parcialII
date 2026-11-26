package modelo;

public class Bebida extends Producto {

    private static final long serialVersionUID = 1L;

    private int mililitros;
    private boolean fria;

    public Bebida(String codigo, String nombre, double precio, int mililitros, boolean fria) {
        super(codigo, nombre, precio);
        this.mililitros = mililitros;
        this.fria = fria;
    }

    public int getMililitros() {
        return mililitros;
    }

    public boolean isFria() {
        return fria;
    }

    @Override
    public Categoria getCategoria() {
        return Categoria.BEBIDA;
    }

    @Override
    public String getDetalle() {
        String temperatura = "caliente";
        if (fria) {
            temperatura = "fría";
        }
        return mililitros + " ml · " + temperatura;
    }
}
