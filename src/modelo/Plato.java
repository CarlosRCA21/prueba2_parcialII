package modelo;

public class Plato extends Producto {

    private static final long serialVersionUID = 1L;

    private int minutosPreparacion;
    private boolean picante;

    public Plato(String codigo, String nombre, double precio, int minutosPreparacion, boolean picante) {
        super(codigo, nombre, precio);
        this.minutosPreparacion = minutosPreparacion;
        this.picante = picante;
    }

    public int getMinutosPreparacion() {
        return minutosPreparacion;
    }

    public boolean isPicante() {
        return picante;
    }

    @Override
    public Categoria getCategoria() {
        return Categoria.PLATO;
    }

    @Override
    public String getDetalle() {
        String texto = minutosPreparacion + " min de preparación";
        if (picante) {
            texto = texto + " · picante";
        }
        return texto;
    }
}
