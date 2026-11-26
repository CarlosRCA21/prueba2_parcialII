package vista;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class RenderizadorColores extends DefaultTableCellRenderer {

    private static final long serialVersionUID = 1L;

    private int columnaClave;

    public RenderizadorColores(int columnaClave) {
        this.columnaClave = columnaClave;
    }

    @Override
    public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
            boolean foco, int fila, int columna) {
        Component celda = super.getTableCellRendererComponent(tabla, valor, seleccionada, foco, fila, columna);
        if (!seleccionada) {
            Object clave = tabla.getValueAt(fila, columnaClave);
            celda.setBackground(colorPara(String.valueOf(clave)));
            celda.setForeground(Color.BLACK);
        }
        return celda;
    }

    public static Color colorPara(String texto) {
        Color color = Color.WHITE;
        if (texto.equals("Plato")) {
            color = new Color(255, 224, 178);
        } else if (texto.equals("Bebida")) {
            color = new Color(187, 222, 251);
        } else if (texto.equals("Postre")) {
            color = new Color(248, 187, 208);
        } else if (texto.equals("Pendiente")) {
            color = new Color(255, 245, 157);
        } else if (texto.equals("En preparación")) {
            color = new Color(255, 204, 128);
        } else if (texto.equals("Listo")) {
            color = new Color(200, 230, 201);
        } else if (texto.equals("Entregado")) {
            color = new Color(224, 224, 224);
        }
        return color;
    }
}
