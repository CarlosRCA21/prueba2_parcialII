package vista;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import logica.Almacen;
import logica.Restaurante;
import modelo.Pedido;
import modelo.Producto;

public class PanelAlmacenamiento extends JPanel implements ActionListener {

    private static final long serialVersionUID = 1L;

    private Restaurante restaurante;
    private Almacen almacen;
    private VentanaPrincipal ventana;

    private JButton btnGuardarTodo;
    private JButton btnRecuperarTodo;
    private JButton btnGuardarCatalogo;
    private JButton btnGuardarPedidos;
    private JButton btnEjemplo;
    private JTextArea areaRegistro;

    public PanelAlmacenamiento(Restaurante restaurante, Almacen almacen, VentanaPrincipal ventana) {
        this.restaurante = restaurante;
        this.almacen = almacen;
        this.ventana = ventana;
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        add(Estilo.titulo("Almacenamiento de información"), BorderLayout.NORTH);

        JPanel izquierda = new JPanel(new BorderLayout(8, 8));
        Estilo.marco(izquierda, "Operaciones");
        JPanel botones = new JPanel(new GridLayout(0, 1, 8, 8));
        botones.setOpaque(false);
        btnGuardarTodo = Estilo.boton("Guardar todo");
        btnRecuperarTodo = Estilo.boton("Recuperar todo");
        btnGuardarCatalogo = new JButton("Guardar solo el catálogo");
        btnGuardarPedidos = new JButton("Guardar solo los pedidos");
        btnEjemplo = new JButton("Cargar menú de ejemplo");
        JButton[] lista = {btnGuardarTodo, btnRecuperarTodo, btnGuardarCatalogo, btnGuardarPedidos, btnEjemplo};
        for (int i = 0; i < lista.length; i++) {
            lista[i].addActionListener(this);
            botones.add(lista[i]);
        }
        izquierda.add(botones, BorderLayout.NORTH);

        JLabel formato = new JLabel("<html><b>Archivos (en la carpeta del proyecto):</b><br>"
                + "• catalogo.dat: productos<br>• pedidos.dat: pedidos<br><br>"
                + "<b>Formato de cada archivo:</b><br>1) firma de texto<br>2) cantidad de objetos<br>"
                + "3) cada objeto serializado</html>");
        formato.setFont(Estilo.NORMAL);
        izquierda.add(formato, BorderLayout.CENTER);
        add(izquierda, BorderLayout.WEST);

        JPanel derecha = new JPanel(new BorderLayout());
        Estilo.marco(derecha, "Registro de operaciones");
        areaRegistro = new JTextArea();
        areaRegistro.setEditable(false);
        areaRegistro.setFont(Estilo.TICKET);
        derecha.add(new JScrollPane(areaRegistro), BorderLayout.CENTER);
        add(derecha, BorderLayout.CENTER);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnGuardarTodo) {
            guardarTodo(false);
        } else if (e.getSource() == btnRecuperarTodo) {
            recuperarTodo();
        } else if (e.getSource() == btnGuardarCatalogo) {
            guardarCatalogo(true);
        } else if (e.getSource() == btnGuardarPedidos) {
            guardarPedidos(true);
        } else if (e.getSource() == btnEjemplo) {
            cargarEjemplo();
        }
    }

    public boolean guardarTodo(boolean alSalir) {
        boolean catalogoOk = guardarCatalogo(false);
        boolean pedidosOk = guardarPedidos(false);
        if (catalogoOk && pedidosOk) {
            ventana.datosGuardados();
            if (!alSalir) {
                JOptionPane.showMessageDialog(this, "Se guardaron " + restaurante.cantidadProductos() + " productos y "
                        + restaurante.cantidadPedidos() + " pedidos.", "Datos guardados", JOptionPane.INFORMATION_MESSAGE);
            }
            return true;
        }
        JOptionPane.showMessageDialog(this, "No se pudo guardar todo. Revisa el registro de operaciones.",
                "Error al guardar", JOptionPane.ERROR_MESSAGE);
        return false;
    }

    private boolean guardarCatalogo(boolean avisar) {
        try {
            almacen.guardarCatalogo(restaurante.getProductos());
            anotar("Catálogo guardado: " + restaurante.cantidadProductos() + " productos -> " + almacen.getArchivoCatalogo().getName());
            if (avisar) {
                JOptionPane.showMessageDialog(this, "Catálogo guardado en " + almacen.getArchivoCatalogo().getName(),
                        "Catálogo guardado", JOptionPane.INFORMATION_MESSAGE);
            }
            return true;
        } catch (IOException ex) {
            anotar("ERROR al guardar el catálogo: " + ex.getMessage());
            if (avisar) {
                JOptionPane.showMessageDialog(this, "No se pudo guardar el catálogo:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
            return false;
        }
    }

    private boolean guardarPedidos(boolean avisar) {
        try {
            almacen.guardarPedidos(restaurante.getPedidos());
            anotar("Pedidos guardados: " + restaurante.cantidadPedidos() + " pedidos -> " + almacen.getArchivoPedidos().getName());
            if (avisar) {
                JOptionPane.showMessageDialog(this, "Pedidos guardados en " + almacen.getArchivoPedidos().getName(),
                        "Pedidos guardados", JOptionPane.INFORMATION_MESSAGE);
            }
            return true;
        } catch (IOException ex) {
            anotar("ERROR al guardar los pedidos: " + ex.getMessage());
            if (avisar) {
                JOptionPane.showMessageDialog(this, "No se pudieron guardar los pedidos:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
            return false;
        }
    }

    private void recuperarTodo() {
        int respuesta = JOptionPane.showConfirmDialog(this,
                "Se reemplazarán los datos en pantalla por los guardados en los archivos. ¿Continuar?",
                "Recuperar datos", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        String resultado = recuperar();
        JOptionPane.showMessageDialog(this, resultado, "Recuperar datos", JOptionPane.INFORMATION_MESSAGE);
    }

    public void recuperarAlIniciar() {
        anotar("Programa iniciado. Buscando datos guardados...");
        recuperar();
    }

    private String recuperar() {
        String resultado = "";
        if (!almacen.getArchivoCatalogo().exists()) {
            resultado = resultado + "No hay catálogo guardado todavía.\n";
        } else {
            try {
                ArrayList<Producto> productos = almacen.cargarCatalogo();
                restaurante.reemplazarProductos(productos);
                resultado = resultado + "Catálogo recuperado: " + productos.size() + " productos.\n";
            } catch (IOException ex) {
                resultado = resultado + "No se pudo leer el catálogo: " + ex.getMessage() + "\n";
            }
        }
        if (!almacen.getArchivoPedidos().exists()) {
            resultado = resultado + "No hay pedidos guardados todavía.\n";
        } else {
            try {
                ArrayList<Pedido> pedidos = almacen.cargarPedidos();
                restaurante.reemplazarPedidos(pedidos);
                resultado = resultado + "Pedidos recuperados: " + pedidos.size() + " pedidos.\n";
            } catch (IOException ex) {
                resultado = resultado + "No se pudieron leer los pedidos: " + ex.getMessage() + "\n";
            }
        }
        anotar(resultado.trim().replace("\n", " | "));
        ventana.refrescarTodo();
        ventana.datosGuardados();
        return resultado.trim();
    }

    private void cargarEjemplo() {
        int agregados = restaurante.cargarMenuDeEjemplo();
        anotar("Menú de ejemplo: se agregaron " + agregados + " productos (Plato, Bebida y Postre).");
        if (agregados > 0) {
            ventana.datosModificados();
        }
        JOptionPane.showMessageDialog(this, "Se agregaron " + agregados + " productos de ejemplo.\n"
                + "Los códigos que ya existían no se tocaron.", "Menú de ejemplo", JOptionPane.INFORMATION_MESSAGE);
    }

    private void anotar(String texto) {
        String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        areaRegistro.append("[" + hora + "] " + texto + "\n");
    }
}
