package smartquiz;

import javax.swing.table.AbstractTableModel;

/** Table model backed by a plain String[][] array (no Collections). */
public class ArrayTableModel extends AbstractTableModel {
    private String[] columns;
    private String[][] data;

    public ArrayTableModel(String[] columns) {
        this.columns = columns;
        this.data = new String[0][];
    }

    public void setData(String[][] newData) {
        this.data = newData;
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() { return data.length; }

    @Override
    public int getColumnCount() { return columns.length; }

    @Override
    public String getColumnName(int col) { return columns[col]; }

    @Override
    public Object getValueAt(int row, int col) { return data[row][col]; }
}
