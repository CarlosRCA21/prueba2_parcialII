package vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import logica.DatoInvalidoException;
import logica.Restaurante;
import modelo.Categoria;
import modelo.Pedido;
import modelo.Producto;

public class PanelProductos extends JPanel implements ActionListener {

    private static final long serialVersionUID = 1L;

    private Restaurante restaurante;
    private VentanaPrincipal ventana;

    private JComboBox<Categoria> cmbCategoria;
    private JTextField txtCodigo;
    private JButton btnSugerir;
    private JTextField txtNombre;
    private JTextField txtPrecio;
    private JLabel lblDato;
    private JTextField txtDato;
    private JCheckBox chkOpcion;
    private JButton btnRegistrar;
    private JButton btnLimpiar;

    private JComboBox<String> cmbFiltro;
    private TablaNoEditable modeloTabla;
    private JTable tabla;
    private JLabel lblConteo;
    private JButton btnEliminar;

    public PanelProductos(Restaurante restaurante, VentanaPrincipal ventana) {
        this.restaurante = restaurante;
        this.ventana = ventana;
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        add(Estilo.titulo("Gestión de productos"), BorderLayout.NORTH);
        add(crearFormulario(), BorderLayout.WEST);
        add(crearCatalogo(), BorderLayout.CENTER);
        actualizarCamposDeCategoria();
    }

    private JPanel crearFormulario() {
        JPanel formulario = new JPanel(new BorderLayout(6, 10));
        Estilo.marco(formulario, "Nuevo producto");

        JPanel campos = new JPanel(new GridLayout(0, 1, 4, 4));
        campos.setOpaque(false);

        cmbCategoria = new JComboBox<Categoria>(Categoria.values());
        cmbCategoria.addActionListener(this);
        campos.add(new JLabel("Categoría"));
        campos.add(cmbCategoria);

        txtCodigo = new JTextField(12);
        btnSugerir = new JButton("Sugerir");
        btnSugerir.addActionListener(this);
        JPanel filaCodigo = new JPanel(new BorderLayout(4, 0));
        filaCodigo.setOpaque(false);
        filaCodigo.add(txtCodigo, BorderLayout.CENTER);
        filaCodigo.add(btnSugerir, BorderLayout.EAST);
        campos.add(new JLabel("Código"));
        campos.add(filaCodigo);

        txtNombre = new JTextField(16);
        campos.add(new JLabel("Nombre"));
        campos.add(txtNombre);

        txtPrecio = new JTextField(8);
        campos.add(new JLabel("Precio (Lempiras)"));
        campos.add(txtPrecio);

        lblDato = new JLabel();
        txtDato = new JTextField(8);
        campos.add(lblDato);
        campos.add(txtDato);

        chkOpcion = new JCheckBox();
        chkOpcion.setOpaque(false);
        campos.add(chkOpcion);

        formulario.add(campos, BorderLayout.NORTH);

        JPanel botones = new JPanel(new GridLayout(1, 2, 8, 0));
        botones.setOpaque(false);
        btnRegistrar = Estilo.boton("Registrar");
        btnLimpiar = new JButton("Limpiar");
        btnRegistrar.addActionListener(this);
        btnLimpiar.addActionListener(this);
        botones.add(btnRegistrar);
        botones.add(btnLimpiar);
        formulario.add(botones, BorderLayout.SOUTH);
        return formulario;
    }

    private JPanel crearCatalogo() {
        JPanel catalogo = new JPanel(new BorderLayout(6, 6));
        Estilo.marco(catalogo, "Catálogo del restaurante");

        JPanel filtro = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtro.setOpaque(false);
        cmbFiltro = new JComboBox<String>();
        cmbFiltro.addItem("Todas las categorías");
        Categoria[] categorias = Categoria.values();
        for (int i = 0; i < categorias.length; i++) {
            cmbFiltro.addItem(categorias[i].getNombre() + "s");
        }
        cmbFiltro.addActionListener(this);
        filtro.add(new JLabel("Mostrar:"));
        filtro.add(cmbFiltro);
        lblConteo = new JLabel();
        filtro.add(lblConteo);
        catalogo.add(filtro, BorderLayout.NORTH);

        String[] columnas = {"Código", "Nombre", "Categoría", "Precio", "Detalle"};
        modeloTabla = new TablaNoEditable(columnas);
        tabla = new JTable(modeloTabla);
        tabla.setRowHeight(24);
        tabla.setAutoCreateRowSorter(true);
        tabla.setDefaultRenderer(Object.class, new RenderizadorColores(2));
        tabla.getColumnModel().getColumn(1).setPreferredWidth(180);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(200);
        catalogo.add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel abajo = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        abajo.setOpaque(false);
        btnEliminar = new JButton("Eliminar producto seleccionado");
        btnEliminar.addActionListener(this);
        abajo.add(btnEliminar);
        catalogo.add(abajo, BorderLayout.SOUTH);
        return catalogo;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == cmbCategoria) {
            actualizarCamposDeCategoria();
        } else if (e.getSource() == btnSugerir) {
            txtCodigo.setText(restaurante.sugerirCodigo(categoriaElegida()));
        } else if (e.getSource() == btnRegistrar) {
            registrar();
        } else if (e.getSource() == btnLimpiar) {
            limpiar();
        } else if (e.getSource() == btnEliminar) {
            eliminar();
        } else if (e.getSource() == cmbFiltro) {
            refrescar();
        }
    }

    private Categoria categoriaElegida() {
        return (Categoria) cmbCategoria.getSelectedItem();
    }

    private void actualizarCamposDeCategoria() {
        Categoria categoria = categoriaElegida();
        lblDato.setText(Restaurante.nombreDelDato(categoria));
        chkOpcion.setText(Restaurante.nombreDeOpcion(categoria));
        chkOpcion.setSelected(false);
        txtCodigo.setText(restaurante.sugerirCodigo(categoria));
    }

    private void registrar() {
        try {
            Producto nuevo = restaurante.crearProducto(categoriaElegida(), txtCodigo.getText(),
                    txtNombre.getText(), txtPrecio.getText(), txtDato.getText(), chkOpcion.isSelected());
            restaurante.registrarProducto(nuevo);
            JOptionPane.showMessageDialog(this, nuevo.getCategoria().getNombre() + " registrado: " + nuevo.getNombre(),
                    "Producto registrado", JOptionPane.INFORMATION_MESSAGE);
            limpiar();
            ventana.datosModificados();
        } catch (DatoInvalidoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dato no válido", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void eliminar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona en la tabla el producto que quieres eliminar.",
                    "Sin selección", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int filaModelo = tabla.convertRowIndexToModel(fila);
        String codigo = String.valueOf(modeloTabla.getValueAt(filaModelo, 0));
        String nombre = String.valueOf(modeloTabla.getValueAt(filaModelo, 1));
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Eliminar " + codigo + " - " + nombre + " del menú?\nLos pedidos ya registrados no cambian.",
                "Eliminar producto", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            restaurante.eliminarProducto(codigo);
            JOptionPane.showMessageDialog(this, "Se eliminó " + nombre + " del menú.",
                    "Producto eliminado", JOptionPane.INFORMATION_MESSAGE);
            ventana.datosModificados();
        } catch (DatoInvalidoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo eliminar", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void limpiar() {
        txtNombre.setText("");
        txtPrecio.setText("");
        txtDato.setText("");
        chkOpcion.setSelected(false);
        txtCodigo.setText(restaurante.sugerirCodigo(categoriaElegida()));
        txtNombre.requestFocus();
    }

    public void refrescar() {
        Categoria filtro = null;
        int indice = cmbFiltro.getSelectedIndex();
        if (indice > 0) {
            filtro = Categoria.values()[indice - 1];
        }
        ArrayList<Producto> lista = restaurante.productosDe(filtro);
        modeloTabla.setRowCount(0);
        for (int i = 0; i < lista.size(); i++) {
            Producto p = lista.get(i);
            Object[] fila = {p.getCodigo(), p.getNombre(), p.getCategoria().getNombre(),
                Pedido.dinero(p.getPrecio()), p.getDetalle()};
            modeloTabla.addRow(fila);
        }
        lblConteo.setText("   Mostrando " + lista.size() + " de " + restaurante.cantidadProductos() + " productos");
        if (restaurante.buscarProducto(txtCodigo.getText()) != null) {
            txtCodigo.setText(restaurante.sugerirCodigo(categoriaElegida()));
        }
    }
}
