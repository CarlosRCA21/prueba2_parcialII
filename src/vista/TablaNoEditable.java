package vista;

import javax.swing.table.DefaultTableModel;

public class TablaNoEditable extends DefaultTableModel {

    private static final long serialVersionUID = 1L;

    public TablaNoEditable(String[] columnas) {
        super(columnas, 0);
    }

    @Override
    public boolean isCellEditable(int fila, int columna) {
        return false;
    }
}
