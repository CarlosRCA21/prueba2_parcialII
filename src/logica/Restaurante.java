package logica;

import java.util.ArrayList;
import modelo.Bebida;
import modelo.Categoria;
import modelo.EstadoPedido;
import modelo.LineaPedido;
import modelo.Modalidad;
import modelo.Pedido;
import modelo.Plato;
import modelo.Postre;
import modelo.Producto;

public class Restaurante {

    public static final int MESAS = 20;

    private ArrayList<Producto> productos;
    private ArrayList<Pedido> pedidos;
    private int siguienteNumero;

    public Restaurante() {
        productos = new ArrayList<Producto>();
        pedidos = new ArrayList<Pedido>();
        siguienteNumero = 1;
    }

    public Producto crearProducto(Categoria categoria, String codigo, String nombre,
            String textoPrecio, String textoDato, boolean opcion) throws DatoInvalidoException {
        String codigoLimpio = validarCodigo(codigo);
        String nombreLimpio = nombre.trim();
        if (nombreLimpio.length() < 3) {
            throw new DatoInvalidoException("El nombre debe tener al menos 3 letras.");
        }
        double precio = leerPrecio(textoPrecio);
        int dato = leerEnteroPositivo(textoDato, nombreDelDato(categoria));

        Producto nuevo = null;
        switch (categoria) {
            case PLATO:
                nuevo = new Plato(codigoLimpio, nombreLimpio, precio, dato, opcion);
                break;
            case BEBIDA:
                nuevo = new Bebida(codigoLimpio, nombreLimpio, precio, dato, opcion);
                break;
            default:
                nuevo = new Postre(codigoLimpio, nombreLimpio, precio, dato, opcion);
                break;
        }
        return nuevo;
    }

    public static String nombreDelDato(Categoria categoria) {
        String nombre = "Calorías";
        if (categoria == Categoria.PLATO) {
            nombre = "Minutos de preparación";
        } else if (categoria == Categoria.BEBIDA) {
            nombre = "Mililitros";
        }
        return nombre;
    }

    public static String nombreDeOpcion(Categoria categoria) {
        String nombre = "Sin azúcar";
        if (categoria == Categoria.PLATO) {
            nombre = "Es picante";
        } else if (categoria == Categoria.BEBIDA) {
            nombre = "Se sirve fría";
        }
        return nombre;
    }

    public Producto eliminarProducto(String codigo) throws DatoInvalidoException {
        Producto producto = buscarProducto(codigo);
        if (producto == null) {
            throw new DatoInvalidoException("No existe un producto con el código " + codigo + ".");
        }
        productos.remove(producto);
        return producto;
    }

    public void registrarProducto(Producto producto) throws DatoInvalidoException {
        if (buscarProducto(producto.getCodigo()) != null) {
            throw new DatoInvalidoException("Ya existe un producto con el código " + producto.getCodigo() + ".");
        }
        productos.add(producto);
    }

    public Producto buscarProducto(String codigo) {
        for (int i = 0; i < productos.size(); i++) {
            if (productos.get(i).getCodigo().equalsIgnoreCase(codigo.trim())) {
                return productos.get(i);
            }
        }
        return null;
    }

    public String sugerirCodigo(Categoria categoria) {
        int numero = 1;
        String codigo = String.format("%s-%02d", categoria.getPrefijo(), numero);
        while (buscarProducto(codigo) != null) {
            numero++;
            codigo = String.format("%s-%02d", categoria.getPrefijo(), numero);
        }
        return codigo;
    }

    public ArrayList<Producto> productosDe(Categoria categoria) {
        ArrayList<Producto> lista = new ArrayList<Producto>();
        for (int i = 0; i < productos.size(); i++) {
            if (categoria == null || productos.get(i).getCategoria() == categoria) {
                lista.add(productos.get(i));
            }
        }
        return lista;
    }

    public int cantidadProductos() {
        return productos.size();
    }

    public Pedido registrarPedido(Pedido borrador, Modalidad modalidad, int mesa, String direccion)
            throws DatoInvalidoException {
        if (borrador.estaVacio()) {
            throw new DatoInvalidoException("No se puede crear un pedido sin productos.");
        }
        ArrayList<LineaPedido> lineas = borrador.getLineas();
        for (int i = 0; i < lineas.size(); i++) {
            Producto producto = lineas.get(i).getProducto();
            if (buscarProducto(producto.getCodigo()) == null) {
                throw new DatoInvalidoException("El producto " + producto.getNombre()
                        + " ya no está en el menú. Quítalo del pedido.");
            }
        }
        String ubicacion = "";
        if (modalidad == Modalidad.ESTABLECIMIENTO) {
            if (mesa < 1 || mesa > MESAS) {
                throw new DatoInvalidoException("La mesa debe estar entre 1 y " + MESAS + ".");
            }
            ubicacion = "Mesa " + mesa;
        } else {
            String limpia = direccion.trim();
            if (limpia.length() < 8) {
                throw new DatoInvalidoException("Escribe una dirección de entrega más completa (mínimo 8 letras).");
            }
            ubicacion = limpia;
        }
        borrador.confirmar(siguienteNumero, modalidad, ubicacion);
        siguienteNumero++;
        pedidos.add(borrador);
        return borrador;
    }

    public void avanzarEstado(Pedido pedido) throws DatoInvalidoException {
        if (pedido.getEstado().esFinal()) {
            throw new DatoInvalidoException("El pedido " + pedido.getIdentificador() + " ya fue entregado.");
        }
        pedido.avanzarEstado();
    }

    public ArrayList<Pedido> pedidosCon(EstadoPedido estado) {
        ArrayList<Pedido> lista = new ArrayList<Pedido>();
        for (int i = 0; i < pedidos.size(); i++) {
            if (estado == null || pedidos.get(i).getEstado() == estado) {
                lista.add(pedidos.get(i));
            }
        }
        return lista;
    }

    public int cantidadPedidos() {
        return pedidos.size();
    }

    public double sumarVentas(ArrayList<Pedido> lista) {
        return sumarVentasDesde(lista, 0);
    }

    private double sumarVentasDesde(ArrayList<Pedido> lista, int indice) {
        if (indice >= lista.size()) {
            return 0;
        }
        return lista.get(indice).calcularTotal() + sumarVentasDesde(lista, indice + 1);
    }

    public ArrayList<Producto> getProductos() {
        return productosDe(null);
    }

    public ArrayList<Pedido> getPedidos() {
        return pedidosCon(null);
    }

    public void reemplazarProductos(ArrayList<Producto> nuevos) {
        productos = nuevos;
    }

    public void reemplazarPedidos(ArrayList<Pedido> nuevos) {
        pedidos = nuevos;
        int mayor = 0;
        for (int i = 0; i < pedidos.size(); i++) {
            if (pedidos.get(i).getNumero() > mayor) {
                mayor = pedidos.get(i).getNumero();
            }
        }
        siguienteNumero = mayor + 1;
    }

    public int cargarMenuDeEjemplo() {
        Producto[] ejemplo = {
            new Plato("PL-01", "Baleada sencilla", 25.00, 5, false),
            new Plato("PL-02", "Baleada con todo", 45.00, 8, false),
            new Plato("PL-03", "Plato típico", 160.00, 20, false),
            new Plato("PL-04", "Pollo chuco", 140.00, 15, true),
            new Plato("PL-05", "Sopa de caracol", 220.00, 30, true),
            new Bebida("BE-01", "Horchata", 30.00, 500, true),
            new Bebida("BE-02", "Café de palo", 20.00, 250, false),
            new Bebida("BE-03", "Licuado de banano", 40.00, 450, true),
            new Bebida("BE-04", "Agua de jamaica", 25.00, 500, true),
            new Postre("PO-01", "Pastel tres leches", 55.00, 380, false),
            new Postre("PO-02", "Torrejas", 45.00, 420, false),
            new Postre("PO-03", "Ensalada de frutas", 40.00, 150, true)
        };
        int agregados = 0;
        for (int i = 0; i < ejemplo.length; i++) {
            try {
                registrarProducto(ejemplo[i]);
                agregados++;
            } catch (DatoInvalidoException e) {
            }
        }
        return agregados;
    }

    private String validarCodigo(String codigo) throws DatoInvalidoException {
        String limpio = codigo.trim().toUpperCase();
        if (limpio.isEmpty()) {
            throw new DatoInvalidoException("Escribe el código del producto.");
        }
        if (limpio.contains(" ")) {
            throw new DatoInvalidoException("El código no puede tener espacios.");
        }
        if (buscarProducto(limpio) != null) {
            throw new DatoInvalidoException("Ya existe un producto con el código " + limpio + ".");
        }
        return limpio;
    }

    private double leerPrecio(String texto) throws DatoInvalidoException {
        double precio = 0;
        try {
            precio = Double.parseDouble(texto.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new DatoInvalidoException("El precio debe ser un número, por ejemplo 45.50");
        }
        if (precio <= 0 || precio > 10000) {
            throw new DatoInvalidoException("El precio debe ser mayor que 0 y menor que 10,000.");
        }
        return precio;
    }

    private int leerEnteroPositivo(String texto, String nombreCampo) throws DatoInvalidoException {
        int valor = 0;
        try {
            valor = Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new DatoInvalidoException(nombreCampo + " debe ser un número entero.");
        }
        if (valor <= 0) {
            throw new DatoInvalidoException(nombreCampo + " debe ser mayor que 0.");
        }
        return valor;
    }
}
