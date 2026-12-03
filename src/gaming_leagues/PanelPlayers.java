package gaming_leagues;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class PanelPlayers extends JPanel {
    //Declaramos nuestras variables
    Connection con;
    JTable tabla;
    DefaultTableModel modelo;
    JTextField txtPlayerId, txtFirstName, txtLastName, txtAddress, txtOtherDetails;
    JComboBox<String> cbGender;
    JButton btnGuardar, btnActualizar, btnEliminar, btnLimpiar;

    public PanelPlayers() {
        con = conexion.conectar();
        setLayout(new BorderLayout(10, 10));

        // ==============================================================================================================
        // --- 1. VARIABLES DE VENTANA PANELPLAYERS ---
        // ==============================================================================================================
        
        //Declarar que tipo de atributo es cada uno
        JPanel form = new JPanel(new GridLayout(4, 4, 5, 5));
        txtPlayerId = new JTextField(); txtPlayerId.setEditable(false);
        txtFirstName = new JTextField();
        txtLastName = new JTextField();
        cbGender = new JComboBox<>(new String[]{"M", "F", "O"});
        txtAddress = new JTextField();
        txtOtherDetails = new JTextField();

        //Añadimos nuestros campos de texto
        form.add(new JLabel("ID:")); form.add(txtPlayerId);
        form.add(new JLabel("Nombre:")); form.add(txtFirstName);
        form.add(new JLabel("Apellido:")); form.add(txtLastName);
        form.add(new JLabel("Género:")); form.add(cbGender);
        form.add(new JLabel("Dirección:")); form.add(txtAddress);
        form.add(new JLabel("Detalles:")); form.add(txtOtherDetails);

        //Añadimos uestros botones
        btnGuardar = new JButton("Guardar");
        btnActualizar = new JButton("Actualizar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar");
        form.add(btnGuardar); form.add(btnActualizar);
        form.add(btnEliminar); form.add(btnLimpiar);

        add(form, BorderLayout.NORTH);

        //Configurar la tabla
        modelo = new DefaultTableModel(new Object[]{"ID", "Nombre", "Apellido", "Género", "Dirección", "Detalles"}, 0);
        tabla = new JTable(modelo);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        
        tabla.getColumnModel().getColumn(0).setPreferredWidth(10);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(20);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(20);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(10);

        //Agregamos los listeners para que el boron funcione correctamente
        btnGuardar.addActionListener(e -> guardar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());

        //Al seleccionar una fila los campos se rellenaran automaticamente para poder visualizarlos mejor
        //Lo podemos ver como si fuera un método de "seleccionar fila"
        tabla.getSelectionModel().addListSelectionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila != -1) {
                txtPlayerId.setText(modelo.getValueAt(fila, 0).toString());
                txtFirstName.setText(modelo.getValueAt(fila, 1).toString());
                txtLastName.setText(modelo.getValueAt(fila, 2).toString());
                cbGender.setSelectedItem(modelo.getValueAt(fila, 3).toString());
                txtAddress.setText(modelo.getValueAt(fila, 4) != null ? modelo.getValueAt(fila, 4).toString() : "");
                txtOtherDetails.setText(modelo.getValueAt(fila, 5) != null ? modelo.getValueAt(fila, 5).toString() : "");
            }
        });

        consultar();
    }

    // ==============================================================================================================
    // --- 2. MÉTODOS ---
    // ==============================================================================================================
        
    //Nuestro metodo para consultar X información en la tabla
    void consultar() {
        modelo.setRowCount(0);
        try (PreparedStatement ps = con.prepareStatement("SELECT * FROM Players ORDER BY player_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getInt("player_id"), rs.getString("first_name"), rs.getString("last_name"),
                    rs.getString("gender"), rs.getString("address"), rs.getString("other_details")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al consultar: " + e.getMessage());
        }
    }

    //Nuestro método para guardar un jugador
    void guardar() {
        String sql = "INSERT INTO Players (first_name, last_name, gender, address, other_details) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtFirstName.getText());
            ps.setString(2, txtLastName.getText());
            ps.setString(3, cbGender.getSelectedItem().toString());
            ps.setString(4, txtAddress.getText());
            ps.setString(5, txtOtherDetails.getText());
            ps.executeUpdate();
            consultar(); limpiar();
            JOptionPane.showMessageDialog(this, "Jugador registrado");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    //Nuestro método para que se aactualice la tabla tanto visualmente como en la BD
    void actualizar() {
        String sql = "UPDATE Players SET first_name=?, last_name=?, gender=?, address=?, other_details=? WHERE player_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtFirstName.getText());
            ps.setString(2, txtLastName.getText());
            ps.setString(3, cbGender.getSelectedItem().toString());
            ps.setString(4, txtAddress.getText());
            ps.setString(5, txtOtherDetails.getText());
            ps.setInt(6, Integer.parseInt(txtPlayerId.getText()));
            ps.executeUpdate();
            consultar();
            JOptionPane.showMessageDialog(this, "Jugador actualizado");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    //Método para eliminar por ID  (nuestro identificador)
    void eliminar() {
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM Players WHERE player_id=?")) {
            ps.setInt(1, Integer.parseInt(txtPlayerId.getText()));
            ps.executeUpdate();
            consultar(); limpiar();
            JOptionPane.showMessageDialog(this, "Jugador eliminado");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "No se puede eliminar (tiene registros asociados): " + e.getMessage());
        }
    }

    //Método para limpiar toda la tabla
    void limpiar() {
        txtPlayerId.setText(""); 
        txtFirstName.setText(""); 
        txtLastName.setText("");
        txtAddress.setText(""); 
        txtOtherDetails.setText(""); 
        cbGender.setSelectedIndex(0);
    }
}