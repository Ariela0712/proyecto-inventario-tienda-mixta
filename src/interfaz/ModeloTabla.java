package interfaz;

import javax.swing.table.AbstractTableModel;

class ModeloTabla extends AbstractTableModel {
    private final String[] columnas;
    private Object[][] datos = new Object[0][];

    ModeloTabla(String[] columnas) {
        this.columnas = columnas;
    }

    void setDatos(Object[][] datos) {
        this.datos = datos;
        fireTableDataChanged();
    }

    @Override public int getRowCount() { 
        return datos.length; 
    }
    @Override public int getColumnCount() { 
        return columnas.length; 
    }
    @Override public String getColumnName(int c) { 
        return columnas[c]; 
    }
    @Override public Object getValueAt(int fila, int col) { 
        return datos[fila][col]; 
    }
}
