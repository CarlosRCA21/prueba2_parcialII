package modelo;

public enum EstadoPedido {
    PENDIENTE("Pendiente"),
    EN_PREPARACION("En preparación"),
    LISTO("Listo"),
    ENTREGADO("Entregado");

    private final String nombre;

    EstadoPedido(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public EstadoPedido siguiente() {
        EstadoPedido[] todos = values();
        int posicion = ordinal() + 1;
        if (posicion >= todos.length) {
            return this;
        }
        return todos[posicion];
    }

    public boolean esFinal() {
        return this == ENTREGADO;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
