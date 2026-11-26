package vista;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import logica.DatoInvalidoException;
import logica.Restaurante;
import modelo.EstadoPedido;
import modelo.Pedido;

public class PanelConsulta extends JPanel implements ActionListener, ListSelectionListener {

    private static final long serialVersionUID = 1L;

    private Restaurante restaurante;
    private VentanaPrincipal ventana;
    private ArrayList<Pedido> pedidosMostrados;

    private JComboBox<String> cmbFiltro;
    private TablaNoEditable modeloTabla;
    private JTable tabla;
    private JLabel lblTotales;
    private JTextArea areaTicket;
    private JButton btnAvanzar;

    public PanelConsulta(Restaurante restaurante, VentanaPrincipal ventana) {
        this.restaurante = restaurante;
        this.ventana = ventana;
        this.pedidosMostrados = new ArrayList<Pedido>();
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        add(Estilo.titulo("Consulta de pedidos"), BorderLayout.NORTH);
        add(crearLista(), BorderLayout.CENTER);
        add(crearTicket(), BorderLayout.EAST);
    }

    private JPanel crearLista() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        Estilo.marco(panel, "Pedidos registrados");

        JPanel filtro = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtro.setOpaque(false);
        cmbFiltro = new JComboBox<String>();
        cmbFiltro.addItem("Todos los estados");
        EstadoPedido[] estados = EstadoPedido.values();
        for (int i = 0; i < estados.length; i++) {
            cmbFiltro.addItem(estados[i].getNombre());
        }
        cmbFiltro.addActionListener(this);
        filtro.add(new JLabel("Ver:"));
        filtro.add(cmbFiltro);
        panel.add(filtro, BorderLayout.NORTH);

        String[] columnas = {"Pedido", "Fecha", "Modalidad", "Destino", "Artículos", "Total", "Estado"};
        modeloTabla = new TablaNoEditable(columnas);
        tabla = new JTable(modeloTabla);
        tabla.setRowHeight(24);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setDefaultRenderer(Object.class, new RenderizadorColores(6));
        tabla.getSelectionModel().addListSelectionListener(this);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(190);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(150);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);

        lblTotales = new JLabel();
        lblTotales.setFont(Estilo.SUBTITULO);
        panel.add(lblTotales, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearTicket() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        Estilo.marco(panel, "Ticket y estado");
        areaTicket = new JTextArea();
        areaTicket.setEditable(false);
        areaTicket.setFont(Estilo.TICKET);
        areaTicket.setText("Selecciona un pedido de la tabla\npara ver su ticket.");
        JScrollPane scroll = new JScrollPane(areaTicket);
        scroll.setPreferredSize(new Dimension(340, 300));
        panel.add(scroll, BorderLayout.CENTER);

        JPanel botones = new JPanel(new GridLayout(1, 1));
        botones.setOpaque(false);
        btnAvanzar = Estilo.boton("Avanzar estado");
        btnAvanzar.setEnabled(false);
        btnAvanzar.addActionListener(this);
        botones.add(btnAvanzar);
        panel.add(botones, BorderLayout.SOUTH);
        return panel;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == cmbFiltro) {
            refrescar();
        } else if (e.getSource() == btnAvanzar) {
            avanzar();
        }
    }

    @Override
    public void valueChanged(ListSelectionEvent e) {
        if (!e.getValueIsAdjusting()) {
            mostrarSeleccionado();
        }
    }

    private Pedido pedidoSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= pedidosMostrados.size()) {
            return null;
        }
        return pedidosMostrados.get(fila);
    }

    private void mostrarSeleccionado() {
        Pedido pedido = pedidoSeleccionado();
        if (pedido == null) {
            areaTicket.setText("Selecciona un pedido de la tabla\npara ver su ticket.");
            btnAvanzar.setText("Avanzar estado");
            btnAvanzar.setEnabled(false);
            return;
        }
        areaTicket.setText(pedido.generarTicket());
        areaTicket.setCaretPosition(0);
        if (pedido.getEstado().esFinal()) {
            btnAvanzar.setText("Pedido entregado (estado final)");
            btnAvanzar.setEnabled(false);
        } else {
            btnAvanzar.setText("Avanzar a: " + pedido.getEstado().siguiente().getNombre());
            btnAvanzar.setEnabled(true);
        }
    }

    private void avanzar() {
        Pedido pedido = pedidoSeleccionado();
        if (pedido == null) {
            return;
        }
        try {
            restaurante.avanzarEstado(pedido);
            ventana.datosModificados();
            seleccionar(pedido);
        } catch (DatoInvalidoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se puede cambiar", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void seleccionar(Pedido pedido) {
        int posicion = pedidosMostrados.indexOf(pedido);
        if (posicion >= 0) {
            tabla.setRowSelectionInterval(posicion, posicion);
        }
        mostrarSeleccionado();
    }

    public void refrescar() {
        Pedido antes = pedidoSeleccionado();
        EstadoPedido filtro = null;
        int indice = cmbFiltro.getSelectedIndex();
        if (indice > 0) {
            filtro = EstadoPedido.values()[indice - 1];
        }
        pedidosMostrados = restaurante.pedidosCon(filtro);
        modeloTabla.setRowCount(0);
        for (int i = 0; i < pedidosMostrados.size(); i++) {
            Pedido p = pedidosMostrados.get(i);
            Object[] fila = {p.getIdentificador(), p.getFechaTexto(), p.getModalidad().getNombre(), p.getUbicacion(),
                p.contarArticulos(), Pedido.dinero(p.calcularTotal()), p.getEstado().getNombre()};
            modeloTabla.addRow(fila);
        }
        lblTotales.setText(pedidosMostrados.size() + " pedido(s) en la lista  ·  Importe de la lista: "
                + Pedido.dinero(restaurante.sumarVentas(pedidosMostrados)));
        if (antes != null) {
            seleccionar(antes);
        } else {
            mostrarSeleccionado();
        }
    }
}
