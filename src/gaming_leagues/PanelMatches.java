package gaming_leagues;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class PanelMatches extends JPanel {
    //Declaramos nuestras variables
    Connection con;
    JTable tabla;
    DefaultTableModel modelo;
    JTextField txtMatchId, txtOtherDetails;
    JComboBox<String> cbJuego, cbJugador1, cbJugador2, cbResultado;
    JButton btnGuardar, btnActualizar, btnEliminar, btnRecargar;

    public PanelMatches() {
        con = conexion.conectar();
        setLayout(new BorderLayout(10, 10));

        // ==============================================================================================================
        // --- 1. VARIABLES DE VENTANA PANELMATCHES ---
        // ==============================================================================================================
        
        //Declarar que tipo de atributo es cada uno
        JPanel form = new JPanel(new GridLayout(4, 4, 5, 5));
        txtMatchId = new JTextField(); txtMatchId.setEditable(false);
        cbJuego = new JComboBox<>();
        cbJugador1 = new JComboBox<>();
        cbJugador2 = new JComboBox<>();
        cbResultado = new JComboBox<>(new String[]{"Pendiente", "Gana Jugador 1", "Gana Jugador 2", "Empate", "Cancelado"});
        txtOtherDetails = new JTextField();

        //Añadimos nuestros campos de texto
        form.add(new JLabel("ID Partida:")); form.add(txtMatchId);
        form.add(new JLabel("Juego:")); form.add(cbJuego);
        form.add(new JLabel("Jugador 1:")); form.add(cbJugador1);
        form.add(new JLabel("Jugador 2:")); form.add(cbJugador2);
        form.add(new JLabel("Resultado:")); form.add(cbResultado);
        form.add(new JLabel("Detalles:")); form.add(txtOtherDetails);

        //Añadimos uestros botones
        btnGuardar = new JButton("Registrar Partida");
        btnActualizar = new JButton("Actualizar Resultado");
        btnEliminar = new JButton("Eliminar");
        btnRecargar = new JButton("Refrescar Listas");

        form.add(btnGuardar); 
        form.add(btnActualizar);
        form.add(btnEliminar); 
        form.add(btnRecargar);

        add(form, BorderLayout.NORTH);

        //Configurar la tabla
        modelo = new DefaultTableModel(new Object[]{"ID", "Juego", "Jugador 1", "Jugador 2", "Resultado", "Fecha", "Detalles"}, 0);
        tabla = new JTable(modelo);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        //Agregamos los listeners para que el boron funcione correctamente
        btnGuardar.addActionListener(e -> guardar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnRecargar.addActionListener(e -> { cargar(); consultar(); });

        //Al seleccionar una fila los campos se rellenaran automaticamente para poder visualizarlos mejor
        //Lo podemos ver como si fuera un método de "seleccionar fila"
        tabla.getSelectionModel().addListSelectionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila != -1) {
                txtMatchId.setText(modelo.getValueAt(fila, 0).toString());
                cbResultado.setSelectedItem(modelo.getValueAt(fila, 4).toString());
                txtOtherDetails.setText(modelo.getValueAt(fila, 6) != null ? modelo.getValueAt(fila, 6).toString() : "");
            }
        });

        cargar();
        consultar();
    }

    // ==============================================================================================================
    // --- 2. MÉTODOS ---
    // ==============================================================================================================
     
    //Un método para poder cargar llaves foraneas
    //Lo que hace es llamar de la tabla Players para mostrar una opcion a elegir en las cajas de seleccion
    public void cargar() {
        cbJuego.removeAllItems();
        cbJugador1.removeAllItems();
        cbJugador2.removeAllItems();
        try {
            Statement st = con.createStatement();
            ResultSet rsJuegos = st.executeQuery("SELECT game_code, game_name FROM Games");
            while (rsJuegos.next()) {
                cbJuego.addItem(rsJuegos.getString("game_code") + " - " + rsJuegos.getString("game_name"));
            }

            ResultSet rsPlayers = st.executeQuery("SELECT player_id, first_name, last_name FROM Players ORDER BY player_id");
            while (rsPlayers.next()) {
                String item = rsPlayers.getInt("player_id") + " - " + rsPlayers.getString("first_name") + " " + rsPlayers.getString("last_name");
                cbJugador1.addItem(item);
                cbJugador2.addItem(item);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error cargando listas: " + e.getMessage());
        }
    }

    //Nuestro metodo para consultar X información en la tabla
    void consultar() {
        modelo.setRowCount(0);
        String sql = "SELECT m.match_id, g.game_name, " +
                     "CONCAT(p1.first_name, ' ', p1.last_name) AS j1, " +
                     "CONCAT(p2.first_name, ' ', p2.last_name) AS j2, " +
                     "m.result, m.match_date, m.other_details " +
                     "FROM Matches m " +
                     "JOIN Games g ON m.game_code = g.game_code " +
                     "JOIN Players p1 ON m.player_1_id = p1.player_id " +
                     "JOIN Players p2 ON m.player_2_id = p2.player_id " +
                     "ORDER BY m.match_date DESC";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getInt("match_id"), rs.getString("game_name"),
                    rs.getString("j1"), rs.getString("j2"),
                    rs.getString("result"), rs.getTimestamp("match_date"),
                    rs.getString("other_details")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error. No se pudo consultar la partida: " + e.getMessage());
        }
    }

    //Nuestro método para guardar una match
    void guardar() {
        String gameCode = cbJuego.getSelectedItem().toString().split(" - ")[0];
        int p1Id = Integer.parseInt(cbJugador1.getSelectedItem().toString().split(" - ")[0]);
        int p2Id = Integer.parseInt(cbJugador2.getSelectedItem().toString().split(" - ")[0]);

        if (p1Id == p2Id) {
            JOptionPane.showMessageDialog(this, "Un jugador no puede enfrentarse a sí mismo.");
            return;
        }

        String sql = "INSERT INTO Matches (game_code, player_1_id, player_2_id, result, other_details) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, gameCode);
            ps.setInt(2, p1Id);
            ps.setInt(3, p2Id);
            ps.setString(4, cbResultado.getSelectedItem().toString());
            ps.setString(5, txtOtherDetails.getText());
            ps.executeUpdate();
            consultar();
            JOptionPane.showMessageDialog(this, "Partida registrada");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al guardar: " + e.getMessage());
        }
    }

    //Nuestro método para que se aactualice la tabla tanto visualmente como en la BD
    void actualizar() {
        String sql = "UPDATE Matches SET result=?, other_details=? WHERE match_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cbResultado.getSelectedItem().toString());
            ps.setString(2, txtOtherDetails.getText());
            ps.setInt(3, Integer.parseInt(txtMatchId.getText()));
            ps.executeUpdate();
            consultar();
            JOptionPane.showMessageDialog(this, "Partida actualizada");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Selecciona una partida primero.");
        }
    }

    //Nuestro método para eliminar una match por ID
    void eliminar() {
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM Matches WHERE match_id=?")) {
            ps.setInt(1, Integer.parseInt(txtMatchId.getText()));
            ps.executeUpdate();
            consultar();
            txtMatchId.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al eliminar: " + e.getMessage());
        }
    }
}