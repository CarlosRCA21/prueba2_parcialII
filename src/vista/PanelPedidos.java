package vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import logica.DatoInvalidoException;
import logica.Restaurante;
import modelo.Categoria;
import modelo.LineaPedido;
import modelo.Modalidad;
import modelo.Pedido;
import modelo.Producto;

public class PanelPedidos extends JPanel implements ActionListener {

    private static final long serialVersionUID = 1L;

    private Restaurante restaurante;
    private VentanaPrincipal ventana;
    private Pedido borrador;
    private ArrayList<Producto> productosMostrados;

    private JComboBox<String> cmbFiltro;
    private TablaNoEditable modeloCatalogo;
    private JTable tablaCatalogo;
    private JSpinner spnCantidad;
    private JButton btnAgregar;

    private TablaNoEditable modeloDetalle;
    private JTable tablaDetalle;
    private JButton btnQuitar;
    private JRadioButton rbLocal;
    private JRadioButton rbDomicilio;
    private JSpinner spnMesa;
    private JTextField txtDireccion;
    private JLabel lblSubtotal;
    private JLabel lblEnvio;
    private JLabel lblTotal;
    private JLabel lblArticulos;
    private JButton btnRegistrar;
    private JButton btnVaciar;

    public PanelPedidos(Restaurante restaurante, VentanaPrincipal ventana) {
        this.restaurante = restaurante;
        this.ventana = ventana;
        this.borrador = new Pedido();
        this.productosMostrados = new ArrayList<Producto>();
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        add(Estilo.titulo("Nuevo pedido"), BorderLayout.NORTH);
        JPanel cuerpo = new JPanel(new GridLayout(1, 2, 12, 0));
        cuerpo.setOpaque(false);
        cuerpo.add(crearCatalogo());
        cuerpo.add(crearDetalle());
        add(cuerpo, BorderLayout.CENTER);
        actualizarModalidad();
    }

    private JPanel crearCatalogo() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        Estilo.marco(panel, "1. Elige productos del menú");

        JPanel filtro = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtro.setOpaque(false);
        cmbFiltro = new JComboBox<String>();
        cmbFiltro.addItem("Todo el menú");
        Categoria[] categorias = Categoria.values();
        for (int i = 0; i < categorias.length; i++) {
            cmbFiltro.addItem(categorias[i].getNombre() + "s");
        }
        cmbFiltro.addActionListener(this);
        filtro.add(new JLabel("Mostrar:"));
        filtro.add(cmbFiltro);
        panel.add(filtro, BorderLayout.NORTH);

        String[] columnas = {"Código", "Producto", "Categoría", "Precio"};
        modeloCatalogo = new TablaNoEditable(columnas);
        tablaCatalogo = new JTable(modeloCatalogo);
        tablaCatalogo.setRowHeight(24);
        tablaCatalogo.setDefaultRenderer(Object.class, new RenderizadorColores(2));
        panel.add(new JScrollPane(tablaCatalogo), BorderLayout.CENTER);

        JPanel agregar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        agregar.setOpaque(false);
        spnCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
        btnAgregar = Estilo.boton("Agregar al pedido  >>");
        btnAgregar.addActionListener(this);
        agregar.add(new JLabel("Cantidad:"));
        agregar.add(spnCantidad);
        agregar.add(btnAgregar);
        panel.add(agregar, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearDetalle() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        Estilo.marco(panel, "2. Detalle del pedido");

        String[] columnas = {"Producto", "Cant.", "Precio", "Subtotal"};
        modeloDetalle = new TablaNoEditable(columnas);
        tablaDetalle = new JTable(modeloDetalle);
        tablaDetalle.setRowHeight(24);
        tablaDetalle.getColumnModel().getColumn(0).setPreferredWidth(170);
        panel.add(new JScrollPane(tablaDetalle), BorderLayout.CENTER);

        JPanel abajo = new JPanel(new GridLayout(0, 1, 4, 4));
        abajo.setOpaque(false);

        btnQuitar = new JButton("Quitar producto seleccionado");
        btnQuitar.addActionListener(this);
        abajo.add(btnQuitar);

        rbLocal = new JRadioButton(Modalidad.ESTABLECIMIENTO.getNombre(), true);
        rbDomicilio = new JRadioButton(Modalidad.DOMICILIO.getNombre() + "  (+" + Pedido.dinero(Modalidad.DOMICILIO.getCargoEnvio()) + " de envío)");
        rbLocal.setOpaque(false);
        rbDomicilio.setOpaque(false);
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(rbLocal);
        grupo.add(rbDomicilio);
        rbLocal.addActionListener(this);
        rbDomicilio.addActionListener(this);
        abajo.add(rbLocal);

        JPanel filaMesa = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        filaMesa.setOpaque(false);
        spnMesa = new JSpinner(new SpinnerNumberModel(1, 1, Restaurante.MESAS, 1));
        filaMesa.add(new JLabel("Número de mesa:"));
        filaMesa.add(spnMesa);
        abajo.add(filaMesa);

        abajo.add(rbDomicilio);
        JPanel filaDireccion = new JPanel(new BorderLayout(6, 0));
        filaDireccion.setOpaque(false);
        txtDireccion = new JTextField();
        filaDireccion.add(new JLabel("      Dirección:"), BorderLayout.WEST);
        filaDireccion.add(txtDireccion, BorderLayout.CENTER);
        abajo.add(filaDireccion);

        JPanel totales = new JPanel(new GridLayout(2, 2, 6, 2));
        totales.setOpaque(false);
        lblSubtotal = new JLabel();
        lblEnvio = new JLabel();
        lblArticulos = new JLabel();
        lblTotal = new JLabel();
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 20));
        totales.add(lblSubtotal);
        totales.add(lblArticulos);
        totales.add(lblEnvio);
        totales.add(lblTotal);
        abajo.add(totales);

        JPanel botones = new JPanel(new GridLayout(1, 2, 8, 0));
        botones.setOpaque(false);
        btnRegistrar = Estilo.boton("Registrar pedido");
        btnVaciar = new JButton("Vaciar pedido");
        btnRegistrar.addActionListener(this);
        btnVaciar.addActionListener(this);
        botones.add(btnVaciar);
        botones.add(btnRegistrar);
        abajo.add(botones);

        panel.add(abajo, BorderLayout.SOUTH);
        return panel;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == cmbFiltro) {
            refrescar();
        } else if (e.getSource() == btnAgregar) {
            agregar();
        } else if (e.getSource() == btnQuitar) {
            quitar();
        } else if (e.getSource() == rbLocal || e.getSource() == rbDomicilio) {
            actualizarModalidad();
        } else if (e.getSource() == btnVaciar) {
            vaciar();
        } else if (e.getSource() == btnRegistrar) {
            registrar();
        }
    }

    private Modalidad modalidadElegida() {
        Modalidad modalidad = Modalidad.ESTABLECIMIENTO;
        if (rbDomicilio.isSelected()) {
            modalidad = Modalidad.DOMICILIO;
        }
        return modalidad;
    }

    private void actualizarModalidad() {
        boolean domicilio = rbDomicilio.isSelected();
        spnMesa.setEnabled(!domicilio);
        txtDireccion.setEnabled(domicilio);
        borrador.setModalidad(modalidadElegida());
        mostrarDetalle();
    }

    private void agregar() {
        int fila = tablaCatalogo.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un producto del menú.", "Sin selección", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int cantidad = (Integer) spnCantidad.getValue();
        borrador.agregarProducto(productosMostrados.get(fila), cantidad);
        spnCantidad.setValue(1);
        mostrarDetalle();
    }

    private void quitar() {
        int fila = tablaDetalle.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona en el detalle el producto que quieres quitar.", "Sin selección", JOptionPane.WARNING_MESSAGE);
            return;
        }
        borrador.quitarLinea(fila);
        mostrarDetalle();
    }

    private void vaciar() {
        if (borrador.estaVacio()) {
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this, "¿Vaciar el pedido que estás armando?", "Vaciar", JOptionPane.YES_NO_OPTION);
        if (respuesta == JOptionPane.YES_OPTION) {
            reiniciarBorrador();
        }
    }

    private void registrar() {
        try {
            Pedido registrado = restaurante.registrarPedido(borrador, modalidadElegida(),
                    (Integer) spnMesa.getValue(), txtDireccion.getText());
            JOptionPane.showMessageDialog(this, "Pedido " + registrado.getIdentificador() + " registrado.\nTotal: "
                    + Pedido.dinero(registrado.calcularTotal()) + "\nEstado: " + registrado.getEstado().getNombre(),
                    "Pedido registrado", JOptionPane.INFORMATION_MESSAGE);
            reiniciarBorrador();
            ventana.datosModificados();
        } catch (DatoInvalidoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se puede registrar", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void reiniciarBorrador() {
        borrador = new Pedido();
        borrador.setModalidad(modalidadElegida());
        txtDireccion.setText("");
        spnMesa.setValue(1);
        mostrarDetalle();
    }

    private void mostrarDetalle() {
        ArrayList<LineaPedido> lineas = borrador.getLineas();
        modeloDetalle.setRowCount(0);
        for (int i = 0; i < lineas.size(); i++) {
            LineaPedido linea = lineas.get(i);
            Object[] fila = {linea.getProducto().getNombre(), linea.getCantidad(),
                Pedido.dinero(linea.getProducto().getPrecio()), Pedido.dinero(linea.getSubtotal())};
            modeloDetalle.addRow(fila);
        }
        lblSubtotal.setText("Subtotal: " + Pedido.dinero(borrador.calcularSubtotal()));
        lblEnvio.setText("Envío: " + Pedido.dinero(borrador.getModalidad().getCargoEnvio()));
        lblArticulos.setText("Artículos: " + borrador.contarArticulos());
        lblTotal.setText("TOTAL: " + Pedido.dinero(borrador.calcularTotal()));
    }

    public void refrescar() {
        Categoria filtro = null;
        int indice = cmbFiltro.getSelectedIndex();
        if (indice > 0) {
            filtro = Categoria.values()[indice - 1];
        }
        productosMostrados = restaurante.productosDe(filtro);
        modeloCatalogo.setRowCount(0);
        for (int i = 0; i < productosMostrados.size(); i++) {
            Producto p = productosMostrados.get(i);
            Object[] fila = {p.getCodigo(), p.getNombre(), p.getCategoria().getNombre(), Pedido.dinero(p.getPrecio())};
            modeloCatalogo.addRow(fila);
        }
    }
}
