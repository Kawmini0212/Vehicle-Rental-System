/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package rent;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.Connection;
import java.sql.PreparedStatement;

/**
 *
 * @author Kaveesha
 */
public class TableActions {

    public static void deleteSelectedRow(JTable table, String tableName, String primaryKeyColumn) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow != -1) {
            int confirm = JOptionPane.showConfirmDialog(null, "Are you sure you want to delete this record?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                String id = table.getValueAt(selectedRow, 0).toString(); // Assuming ID is in the first column
                try {
                    Connection con = DBConnection.getConnection();
                    String sql = "DELETE FROM " + tableName + " WHERE " + primaryKeyColumn + " = ?";
                    PreparedStatement pst = con.prepareStatement(sql);
                    pst.setString(1, id);
                    pst.executeUpdate();
                    JOptionPane.showMessageDialog(null, "Record deleted successfully!");
                    
                    // Remove from table model
                    DefaultTableModel model = (DefaultTableModel) table.getModel();
                    model.removeRow(selectedRow);
                    
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Error deleting record.");
                }
            }
        } else {
            JOptionPane.showMessageDialog(null, "Please select a row to delete.");
        }
    }

    public static void editSelectedRow(JTable table, String tableName, String primaryKeyColumn) {
    int selectedRow = table.getSelectedRow();
    if (selectedRow != -1) {
        try {
            Connection con = DBConnection.getConnection();
            DefaultTableModel model = (DefaultTableModel) table.getModel();

            int columnCount = model.getColumnCount();
            StringBuilder sql = new StringBuilder("UPDATE " + tableName + " SET ");
            for (int i = 1; i < columnCount; i++) { // Skip ID (column 0)
                sql.append("`").append(model.getColumnName(i)).append("` = ?");
                if (i < columnCount - 1) {
                    sql.append(", ");
                }
            }
            sql.append(" WHERE `" + primaryKeyColumn + "` = ?");

            PreparedStatement pst = con.prepareStatement(sql.toString());

            // Set values for columns
            for (int i = 1; i < columnCount; i++) {
                Object value = model.getValueAt(selectedRow, i);
                if (value == null) {
                    pst.setNull(i, java.sql.Types.VARCHAR);
                } else {
                    pst.setObject(i, value);
                }
            }

            // Set ID value for WHERE condition
            Object idValue = model.getValueAt(selectedRow, 0);
            pst.setObject(columnCount, idValue);

            int updated = pst.executeUpdate();
            if (updated > 0) {
                JOptionPane.showMessageDialog(null, "Record updated successfully!");
            } else {
                JOptionPane.showMessageDialog(null, "No record updated. Check primary key.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error updating: " + e.getMessage());
        }
    } else {
        JOptionPane.showMessageDialog(null, "Please select a row to edit.");
    }
}


}
