package gaming_leagues;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

//------------------ SEGUNDO PROCESO DE NEGOCIOS ------------------
//---------------------- Gestionar Equipos ----------------------
public class PanelGestionEquipos extends JPanel {
    //Declaramos nuestras variables
    Connection con;
    JComboBox<String> cbTeam = new JComboBox<>(), cbPlayer = new JComboBox<>();
    JTable tablaEquipos;
    DefaultTableModel modeloEquipos;

    public PanelGestionEquipos() {
        con = conexion.conectar();
        setLayout(new BorderLayout(10, 10));

        // ==============================================================================================================
        // --- 1. VARIABLES DE VENTANA PANELIGESTIONEQUIPOS ---
        // ==============================================================================================================
        JPanel superior = new JPanel();
        superior.setLayout(new BoxLayout(superior, BoxLayout.Y_AXIS));

        //Añadir todas nuestras variables con su campo de texto
        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        fila1.add(new JLabel("Equipo:")); 
        fila1.add(cbTeam);
        fila1.add(new JLabel("Jugador:")); 
        fila1.add(cbPlayer);

        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnDisolver = new JButton("Disolver Equipo");
        JButton btnAgregar = new JButton("Agregar Integrante");
        JButton btnQuitar = new JButton("Quitar Integrante");
        JButton btnRefrescar = new JButton("Actualizar");
        
        fila2.add(btnDisolver);
        fila2.add(btnAgregar);
        fila2.add(btnQuitar);
        fila2.add(btnRefrescar);

        superior.add(fila1);
        superior.add(fila2);
        add(superior, BorderLayout.NORTH);

        //Modelo de tabla
        modeloEquipos = new DefaultTableModel(new Object[]{"ID", "Equipo", "Creador", "Estado", "Integrantes Activos"}, 0);
        tablaEquipos = new JTable(modeloEquipos);
        tablaEquipos.getColumnModel().getColumn(0).setMaxWidth(45);
        tablaEquipos.getColumnModel().getColumn(3).setMaxWidth(85);

        JScrollPane sp = new JScrollPane(tablaEquipos);
        sp.setBorder(BorderFactory.createTitledBorder("Equipos y Plantillas Completas"));
        add(sp, BorderLayout.CENTER);

        //Listeners para los botones
        btnDisolver.addActionListener(e -> disolverEquipo());
        btnAgregar.addActionListener(e -> agregarIntegrante());
        btnQuitar.addActionListener(e -> quitarIntegrante());
        btnRefrescar.addActionListener(e -> cargar());

        cargar();
    }

    // ==============================================================================================================
    // --- 2. MÉTODOS ---
    // ==============================================================================================================
     
    //Metodo para cargar la tabla
    public void cargar() {
        cargarCombo(cbPlayer, "SELECT player_id, CONCAT(first_name, ' ', last_name) FROM Players ORDER BY player_id");
        cargarCombo(cbTeam, "SELECT team_id, team_name FROM Teams WHERE date_disbanded IS NULL ORDER BY team_id");
        consultarEquipos();
    }

    void cargarCombo(JComboBox<String> combo, String sql) {
        combo.removeAllItems();
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) combo.addItem(rs.getInt(1) + " - " + rs.getString(2));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error cargando listas: " + e.getMessage());
        }
    }

    //Este método es el que junta los integrantes  del equipo para mostrarlo en tabla
    public void consultarEquipos() {
        modeloEquipos.setRowCount(0);
        String sql = "SELECT t.team_id, t.team_name, " +
                     "CONCAT(c.first_name, ' ', c.last_name) AS creador, " +
                     "CASE WHEN t.date_disbanded IS NULL THEN 'Activo' ELSE 'Disuelto' END AS estado, " +
                     "COALESCE(STRING_AGG(CONCAT('• ', p.first_name, ' ', p.last_name), '<br>' ORDER BY p.player_id), 'Sin integrantes activos') AS lista " +
                     "FROM Teams t " +
                     "LEFT JOIN Players c ON t.created_by_player_id = c.player_id " +
                     "LEFT JOIN Team_Players tp ON t.team_id = tp.team_id AND tp.date_to IS NULL " +
                     "LEFT JOIN Players p ON tp.player_id = p.player_id " +
                     "GROUP BY t.team_id, t.team_name, c.first_name, c.last_name, t.date_disbanded " +
                     "ORDER BY t.team_id";

        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            int fila = 0;
            while (rs.next()) {
                String integrantesHtml = "<html>" + rs.getString("lista") + "</html>";
                modeloEquipos.addRow(new Object[]{
                    rs.getInt("team_id"),
                    rs.getString("team_name"),
                    rs.getString("creador"),
                    rs.getString("estado"),
                    integrantesHtml
                });

                //Ajusta el alto de la fila automáticamente dependiendo de los integrantes ;_;
                int cantidadSaltos = integrantesHtml.split("<br>").length;
                tablaEquipos.setRowHeight(fila, Math.max(25, cantidadSaltos * 20));
                fila++;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al consultar equipos: " + e.getMessage());
        }
    }

    //------------------ PROCESO DE TRANSACCION ------------------
    //Nuestro tercer y ultimo proceso de negocio involucra tabla Teams y Team_Players
    void disolverEquipo() {
        int fila = tablaEquipos.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Haz clic en un equipo de la tabla para disolverlo.");
            return;
        }
        if (modeloEquipos.getValueAt(fila, 3).toString().equals("Disuelto")) {
            JOptionPane.showMessageDialog(this, "Este equipo ya está disuelto.");
            return;
        }

        int teamId = Integer.parseInt(modeloEquipos.getValueAt(fila, 0).toString());

        try {
            con.setAutoCommit(false); //Inicia TRANSACCION

            PreparedStatement ps1 = con.prepareStatement("UPDATE Teams SET date_disbanded = CURRENT_DATE WHERE team_id = ?");
            ps1.setInt(1, teamId);
            ps1.executeUpdate();

            PreparedStatement ps2 = con.prepareStatement("UPDATE Team_Players SET date_to = CURRENT_DATE WHERE team_id = ? AND date_to IS NULL");
            ps2.setInt(1, teamId);
            ps2.executeUpdate();

            con.commit(); //Finaliza TRANSACCION
            cargar();
            JOptionPane.showMessageDialog(this, "Equipo disuelto y todos sus jugadores fueron dados de baja.");
        } catch (SQLException e) {
            try { con.rollback(); //Rollback
            } catch (SQLException ex) {}
            JOptionPane.showMessageDialog(this, "Error al disolver: " + e.getMessage());
        } finally {
            try { con.setAutoCommit(true); } catch (SQLException ex) {}
        }
    }
    //------------------ FIN DEL PROCESO TRANSACCION ------------------

    //Método de agregar un integrante al equipo
    void agregarIntegrante() {
        if (cbTeam.getSelectedItem() == null || cbPlayer.getSelectedItem() == null) return;
        int teamId = Integer.parseInt(cbTeam.getSelectedItem().toString().split(" - ")[0]);
        int playerId = Integer.parseInt(cbPlayer.getSelectedItem().toString().split(" - ")[0]);

        try {
            PreparedStatement psCheck = con.prepareStatement(
                "SELECT 1 FROM Team_Players WHERE team_id = ? AND player_id = ? AND date_to IS NULL");
            psCheck.setInt(1, teamId);
            psCheck.setInt(2, playerId);
            if (psCheck.executeQuery().next()) {
                JOptionPane.showMessageDialog(this, "Este jugador ya pertenece a este equipo.");
                return;
            }

            PreparedStatement psIns = con.prepareStatement(
                "INSERT INTO Team_Players (team_id, player_id, other_details) VALUES (?, ?, 'Integrante')");
            psIns.setInt(1, teamId);
            psIns.setInt(2, playerId);
            psIns.executeUpdate();

            consultarEquipos();
            JOptionPane.showMessageDialog(this, "Integrante agregado.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    //Método para eliminar un integrante
    void quitarIntegrante() {
        if (cbTeam.getSelectedItem() == null || cbPlayer.getSelectedItem() == null) 
            return;
        
        int teamId = Integer.parseInt(cbTeam.getSelectedItem().toString().split(" - ")[0]);
        int playerId = Integer.parseInt(cbPlayer.getSelectedItem().toString().split(" - ")[0]);
        
        try {
            PreparedStatement psCreator = con.prepareStatement("SELECT created_by_player_id FROM Teams WHERE team_id = ?");
            psCreator.setInt(1, teamId);
            ResultSet rs = psCreator.executeQuery();
            if (rs.next() && rs.getInt(1) == playerId) {
                JOptionPane.showMessageDialog(this, "No puedes eliminar al creador del equipo.");
                return;
            }
            
            PreparedStatement psBaja = con.prepareStatement(
            "UPDATE Team_Players SET date_to = CURRENT_DATE WHERE team_id = ? AND player_id = ? AND date_to IS NULL");
            psBaja.setInt(1, teamId);
            psBaja.setInt(2, playerId);
            
            if (psBaja.executeUpdate() > 0) {
                consultarEquipos();
                JOptionPane.showMessageDialog(this, "Integrante dado de baja.");
            } else {
                JOptionPane.showMessageDialog(this, "Ese jugador no es integrante activo de este equipo.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}