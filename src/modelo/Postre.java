package modelo;

public class Postre extends Producto {

    private static final long serialVersionUID = 1L;

    private int calorias;
    private boolean sinAzucar;

    public Postre(String codigo, String nombre, double precio, int calorias, boolean sinAzucar) {
        super(codigo, nombre, precio);
        this.calorias = calorias;
        this.sinAzucar = sinAzucar;
    }

    public int getCalorias() {
        return calorias;
    }

    public boolean isSinAzucar() {
        return sinAzucar;
    }

    @Override
    public Categoria getCategoria() {
        return Categoria.POSTRE;
    }

    @Override
    public String getDetalle() {
        String texto = calorias + " kcal";
        if (sinAzucar) {
            texto = texto + " · sin azúcar";
        }
        return texto;
    }
}
