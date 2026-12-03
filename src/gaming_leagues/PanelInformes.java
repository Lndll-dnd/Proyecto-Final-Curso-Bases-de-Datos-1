package gaming_leagues;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

//------------------ TRES INFORMES ------------------
public class PanelInformes extends JPanel {
    //Declaramos nuestras variables
    Connection con;
    JComboBox<String> cbTipoReporte;
    JButton btnGenerar;
    JTable tablaReporte;
    DefaultTableModel modelo;

    public PanelInformes() {
        con = conexion.conectar();
        setLayout(new BorderLayout(10, 10));

        // ==============================================================================================================
        // --- 1. VARIABLES DE VENTANA PANELINFORMES ---
        // ==============================================================================================================
        
        //Declarar que tipo de atributo es cada uno
        JPanel panelTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        cbTipoReporte = new JComboBox<>(new String[]{
            "Informe: Tabla de Raking",
            "Informe: Victorias por Jugador",
            "Plantillas Activas e Historial de Equipos"
        });

        btnGenerar = new JButton("Generar Informe");

        panelTop.add(new JLabel("Seleccionar Informe: "));
        panelTop.add(cbTipoReporte);
        panelTop.add(btnGenerar);

        add(panelTop, BorderLayout.NORTH);

        //Modelo de tabla
        modelo = new DefaultTableModel();
        tablaReporte = new JTable(modelo);
        JScrollPane sp = new JScrollPane(tablaReporte);
        add(sp, BorderLayout.CENTER);

        //Solo muestra la tabla del informe al hacer clic en el boton "Generar"
        btnGenerar.addActionListener(e -> generarInforme());
    }

    // ==============================================================================================================
    // --- 2. MÉTODOS ---
    // ==============================================================================================================
     
    //El método que nos permitira hacer los 3 informes dependiendo de la opcion que escogimos
    public void generarInforme() {
        int seleccion = cbTipoReporte.getSelectedIndex();
        modelo.setRowCount(0);
        modelo.setColumnCount(0);

        try {
            if (seleccion == 0) {
                //Este es el primer informe, organiza a los jugadores por cada juego y pone el de más alto rnago arriba
                modelo.setColumnIdentifiers(new Object[]{"Código", "Videojuego", "Posición", "Jugador", "Género", "Ubicación"});
                String sql = "SELECT g.game_code, g.game_name, pgr.ranking, " +
                             "CONCAT(p.first_name, ' ', p.last_name) AS jugador, p.gender, p.address " +
                             "FROM Players_Game_Ranking pgr " +
                             "JOIN Games g ON pgr.game_code = g.game_code " +
                             "JOIN Players p ON pgr.player_id = p.player_id " +
                             "ORDER BY g.game_name ASC, pgr.ranking DESC";
                try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                    while (rs.next()) {
                        modelo.addRow(new Object[]{
                            rs.getString("game_code"),
                            rs.getString("game_name"),
                            "#" + rs.getInt("ranking"),
                            rs.getString("jugador"),
                            rs.getString("gender"),
                            rs.getString("address")
                        });
                    }
                }

            } else if (seleccion == 1) {
                //Informe 2: Vemos las victorias de todos los jugadores.
                modelo.setColumnIdentifiers(new Object[]{"ID", "Jugador", "Partidas Jugadas", "Victorias", "Empates", "Derrotas"});
                String sql = "SELECT p.player_id, CONCAT(p.first_name, ' ', p.last_name) AS jugador, " +
                             "COUNT(m.match_id) AS jugadas, " +
                             "SUM(CASE WHEN (m.player_1_id = p.player_id AND m.result = 'Gana Jugador 1') OR " +
                             "              (m.player_2_id = p.player_id AND m.result = 'Gana Jugador 2') THEN 1 ELSE 0 END) AS victorias, " +
                             "SUM(CASE WHEN m.result = 'Empate' THEN 1 ELSE 0 END) AS empates, " +
                             "SUM(CASE WHEN (m.player_1_id = p.player_id AND m.result = 'Gana Jugador 2') OR " +
                             "              (m.player_2_id = p.player_id AND m.result = 'Gana Jugador 1') THEN 1 ELSE 0 END) AS derrotas " +
                             "FROM Players p " +
                             "LEFT JOIN Matches m ON (p.player_id = m.player_1_id OR p.player_id = m.player_2_id) " +
                             "AND m.result IN ('Gana Jugador 1', 'Gana Jugador 2', 'Empate') " +
                             "GROUP BY p.player_id, p.first_name, p.last_name " +
                             "ORDER BY victorias DESC, jugadas DESC";
                try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                    while (rs.next()) {
                        modelo.addRow(new Object[]{
                            rs.getInt("player_id"),
                            rs.getString("jugador"),
                            rs.getInt("jugadas"),
                            rs.getInt("victorias"),
                            rs.getInt("empates"),
                            rs.getInt("derrotas")
                        });
                    }
                }

            } else if (seleccion == 2) {
                //Informe 3: Vemos el historial de equipos y si estan activos o no.
                modelo.setColumnIdentifiers(new Object[]{"Equipo", "Estado Equipo", "Jugador", "Fecha Ingreso", "Fecha Salida", "Rol / Detalles"});
                String sql = "SELECT t.team_name, " +
                             "CASE WHEN t.date_disbanded IS NULL THEN 'Activo' ELSE 'Disuelto' END AS estado_eq, " +
                             "CONCAT(p.first_name, ' ', p.last_name) AS jugador, " +
                             "tp.date_from, tp.date_to, tp.other_details " +
                             "FROM Team_Players tp " +
                             "JOIN Teams t ON tp.team_id = t.team_id " +
                             "JOIN Players p ON tp.player_id = p.player_id " +
                             "ORDER BY t.team_name ASC, tp.date_from DESC";
                try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                    while (rs.next()) {
                        modelo.addRow(new Object[]{
                            rs.getString("team_name"),
                            rs.getString("estado_eq"),
                            rs.getString("jugador"),
                            rs.getDate("date_from"),
                            rs.getDate("date_to") != null ? rs.getDate("date_to") : "Vigente",
                            rs.getString("other_details")
                        });
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al generar informe: " + e.getMessage());
        }
    }
}