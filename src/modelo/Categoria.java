package modelo;

public enum Categoria {
    PLATO("Plato", "PL"),
    BEBIDA("Bebida", "BE"),
    POSTRE("Postre", "PO");

    private final String nombre;
    private final String prefijo;

    Categoria(String nombre, String prefijo) {
        this.nombre = nombre;
        this.prefijo = prefijo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getPrefijo() {
        return prefijo;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
