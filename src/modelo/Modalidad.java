package modelo;

public enum Modalidad {
    ESTABLECIMIENTO("Consumo en el establecimiento", 0.0),
    DOMICILIO("Pedido a domicilio", 40.0);

    private final String nombre;
    private final double cargoEnvio;

    Modalidad(String nombre, double cargoEnvio) {
        this.nombre = nombre;
        this.cargoEnvio = cargoEnvio;
    }

    public String getNombre() {
        return nombre;
    }

    public double getCargoEnvio() {
        return cargoEnvio;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
