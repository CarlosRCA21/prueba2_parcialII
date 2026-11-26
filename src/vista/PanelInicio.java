package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import logica.Restaurante;
import modelo.EstadoPedido;
import modelo.Pedido;

public class PanelInicio extends JPanel {

    private static final long serialVersionUID = 1L;

    private Restaurante restaurante;
    private JLabel[] numeros;
    private JLabel lblResumen;

    public PanelInicio(Restaurante restaurante) {
        this.restaurante = restaurante;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel arriba = new JPanel(new GridLayout(2, 1));
        arriba.setOpaque(false);
        arriba.add(Estilo.titulo("Tablero de cocina"));
        JLabel ayuda = new JLabel("Usa el menú de la izquierda: registra productos, arma pedidos, cambia su estado y guarda los datos.");
        ayuda.setFont(Estilo.NORMAL);
        arriba.add(ayuda);
        add(arriba, BorderLayout.NORTH);

        EstadoPedido[] estados = EstadoPedido.values();
        JPanel tablero = new JPanel(new GridLayout(1, estados.length, 14, 14));
        tablero.setOpaque(false);
        numeros = new JLabel[estados.length];
        for (int i = 0; i < estados.length; i++) {
            JPanel tarjeta = new JPanel(new BorderLayout());
            tarjeta.setBackground(RenderizadorColores.colorPara(estados[i].getNombre()));
            tarjeta.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
            JLabel nombre = new JLabel(estados[i].getNombre(), SwingConstants.CENTER);
            nombre.setFont(Estilo.SUBTITULO);
            numeros[i] = new JLabel("0", SwingConstants.CENTER);
            numeros[i].setFont(new Font("SansSerif", Font.BOLD, 54));
            tarjeta.add(nombre, BorderLayout.NORTH);
            tarjeta.add(numeros[i], BorderLayout.CENTER);
            tablero.add(tarjeta);
        }
        add(tablero, BorderLayout.CENTER);

        lblResumen = new JLabel();
        lblResumen.setFont(Estilo.SUBTITULO);
        add(lblResumen, BorderLayout.SOUTH);
    }

    public void refrescar() {
        EstadoPedido[] estados = EstadoPedido.values();
        for (int i = 0; i < estados.length; i++) {
            numeros[i].setText(String.valueOf(restaurante.pedidosCon(estados[i]).size()));
        }
        double entregado = restaurante.sumarVentas(restaurante.pedidosCon(EstadoPedido.ENTREGADO));
        lblResumen.setText("Productos en el menú: " + restaurante.cantidadProductos()
                + "      Pedidos registrados: " + restaurante.cantidadPedidos()
                + "      Cobrado (entregados): " + Pedido.dinero(entregado));
    }
}
