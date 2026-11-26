package vista;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import logica.Almacen;
import logica.Restaurante;
import modelo.Pedido;

public class VentanaPrincipal extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;

    private Restaurante restaurante;
    private Almacen almacen;

    private CardLayout tarjetas;
    private JPanel centro;
    private JLabel lblEstado;

    private JButton btnInicio;
    private JButton btnProductos;
    private JButton btnPedidos;
    private JButton btnConsulta;
    private JButton btnAlmacen;

    private PanelInicio panelInicio;
    private PanelProductos panelProductos;
    private PanelPedidos panelPedidos;
    private PanelConsulta panelConsulta;
    private PanelAlmacenamiento panelAlmacenamiento;

    private boolean hayCambiosSinGuardar;

    public VentanaPrincipal() {
        restaurante = new Restaurante();
        almacen = new Almacen(new File(System.getProperty("user.dir")));
        hayCambiosSinGuardar = false;

        setTitle("Restaurante - Sistema de gestión de pedidos");
        setSize(1180, 720);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new CierreVentana());

        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearMenuLateral(), BorderLayout.WEST);
        add(crearCentro(), BorderLayout.CENTER);
        add(crearBarraEstado(), BorderLayout.SOUTH);

        panelAlmacenamiento.recuperarAlIniciar();
        mostrar("inicio");
    }

    private JPanel crearEncabezado() {
        JPanel encabezado = new JPanel(new GridLayout(2, 1));
        encabezado.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        JLabel nombre = new JLabel("RESTAURANTE");
        nombre.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 28));
        JLabel lema = new JLabel("Sistema de gestión de pedidos");
        lema.setFont(Estilo.NORMAL);
        encabezado.add(nombre);
        encabezado.add(lema);
        return encabezado;
    }

    private JPanel crearMenuLateral() {
        JPanel menu = new JPanel(new GridLayout(8, 1, 0, 8));
        menu.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
        btnInicio = Estilo.boton("Inicio");
        btnProductos = Estilo.boton("Productos");
        btnPedidos = Estilo.boton("Nuevo pedido");
        btnConsulta = Estilo.boton("Consultar pedidos");
        btnAlmacen = Estilo.boton("Almacenamiento");
        JButton[] botones = {btnInicio, btnProductos, btnPedidos, btnConsulta, btnAlmacen};
        for (int i = 0; i < botones.length; i++) {
            botones[i].addActionListener(this);
            botones[i].setPreferredSize(new Dimension(180, 40));
            menu.add(botones[i]);
        }
        return menu;
    }

    private JPanel crearCentro() {
        tarjetas = new CardLayout();
        centro = new JPanel(tarjetas);
        panelInicio = new PanelInicio(restaurante);
        panelProductos = new PanelProductos(restaurante, this);
        panelPedidos = new PanelPedidos(restaurante, this);
        panelConsulta = new PanelConsulta(restaurante, this);
        panelAlmacenamiento = new PanelAlmacenamiento(restaurante, almacen, this);
        centro.add(panelInicio, "inicio");
        centro.add(panelProductos, "productos");
        centro.add(panelPedidos, "pedidos");
        centro.add(panelConsulta, "consulta");
        centro.add(panelAlmacenamiento, "almacen");
        return centro;
    }

    private JPanel crearBarraEstado() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBorder(BorderFactory.createEmptyBorder(5, 14, 5, 14));
        lblEstado = new JLabel();
        lblEstado.setFont(Estilo.NORMAL);
        barra.add(lblEstado, BorderLayout.WEST);
        return barra;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnInicio) {
            mostrar("inicio");
        } else if (e.getSource() == btnProductos) {
            mostrar("productos");
        } else if (e.getSource() == btnPedidos) {
            mostrar("pedidos");
        } else if (e.getSource() == btnConsulta) {
            mostrar("consulta");
        } else if (e.getSource() == btnAlmacen) {
            mostrar("almacen");
        }
    }

    public void mostrar(String nombre) {
        refrescarTodo();
        tarjetas.show(centro, nombre);
    }

    public void refrescarTodo() {
        panelInicio.refrescar();
        panelProductos.refrescar();
        panelPedidos.refrescar();
        panelConsulta.refrescar();
        actualizarBarra();
    }

    public void datosModificados() {
        hayCambiosSinGuardar = true;
        refrescarTodo();
    }

    public void datosGuardados() {
        hayCambiosSinGuardar = false;
        actualizarBarra();
    }

    private void actualizarBarra() {
        String texto = "Productos: " + restaurante.cantidadProductos()
                + "   |   Pedidos: " + restaurante.cantidadPedidos()
                + "   |   Ventas registradas: " + Pedido.dinero(restaurante.sumarVentas(restaurante.getPedidos()));
        if (hayCambiosSinGuardar) {
            texto = texto + "   |   ● Hay cambios sin guardar";
        } else {
            texto = texto + "   |   Todo guardado";
        }
        lblEstado.setText(texto);
    }

    private class CierreVentana extends WindowAdapter {
        @Override
        public void windowClosing(WindowEvent e) {
            if (!hayCambiosSinGuardar) {
                dispose();
                System.exit(0);
                return;
            }
            int respuesta = JOptionPane.showConfirmDialog(VentanaPrincipal.this,
                    "Hay cambios sin guardar. ¿Deseas guardarlos antes de salir?",
                    "Salir", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (respuesta == JOptionPane.YES_OPTION) {
                if (panelAlmacenamiento.guardarTodo(true)) {
                    dispose();
                    System.exit(0);
                }
            } else if (respuesta == JOptionPane.NO_OPTION) {
                dispose();
                System.exit(0);
            }
        }
    }
}
