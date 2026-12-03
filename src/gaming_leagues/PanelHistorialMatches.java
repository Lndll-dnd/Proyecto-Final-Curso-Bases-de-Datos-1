package gaming_leagues;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

//------------------ PRIMER PROCESO DE NEGOCIOS ------------------
//---------------- Historial de Partidas y Registro -----------------
public class PanelHistorialMatches extends JPanel {
    //Declaramos nuestras variables
    Connection con;
    JTable tabla;
    DefaultTableModel modelo;
    JComboBox<String> cbTipoPartida, cbLeague_name, cbGame_name, cbPlayer1, cbPlayer2, cbMatchesResult;
    JTextField txtOtherDetails;
    JButton btnRegistrar, btnRefrescar;

    public PanelHistorialMatches() {
        con = conexion.conectar();
        setLayout(new BorderLayout(10, 10));
        
        // ==============================================================================================================
        // --- 1. VARIABLES DE VENTANA PANELHISTORIALMATCHES ---
        // ==============================================================================================================
        
        //Declarar que tipo de atributo es cada uno
        JPanel form = new JPanel(new GridLayout(5, 4, 6, 6));
        cbTipoPartida = new JComboBox<>(new String[]{"Oficial", "No Oficial"});
        cbLeague_name = new JComboBox<>();
        cbGame_name = new JComboBox<>();
        cbPlayer1 = new JComboBox<>();
        cbPlayer2 = new JComboBox<>();
        cbMatchesResult = new JComboBox<>(new String[]{"Gana Jugador 1", "Gana Jugador 2", "Empate"});
        txtOtherDetails = new JTextField();

        //Añadimos nuestros botoncitos
        btnRegistrar = new JButton("Guardar en Historial");
        btnRefrescar = new JButton("Actualizar Datos");

        //Añadimos todas nuestras variables con su caja de texto
        form.add(new JLabel("Tipo de Partida: ")); 
        form.add(cbTipoPartida);
        form.add(new JLabel("Liga: ")); 
        form.add(cbLeague_name);
        form.add(new JLabel("Juego: ")); 
        form.add(cbGame_name);
        form.add(new JLabel("Resultado: ")); 
        form.add(cbMatchesResult);
        form.add(new JLabel("Jugador 1:")); 
        form.add(cbPlayer1);
        form.add(new JLabel("Jugador 2: ")); 
        form.add(cbPlayer2);
        form.add(new JLabel("Marcador: ")); 
        form.add(txtOtherDetails);
        form.add(new JLabel(""));
        form.add(new JLabel(""));
        form.add(new JLabel(""));
        form.add(btnRegistrar); 
        form.add(btnRefrescar);
        form.add(new JLabel(""));

        add(form, BorderLayout.NORTH);

        //Aquí se esta creando la tabla para el historial de partidas.
        modelo = new DefaultTableModel(new Object[]{
            "ID", "Videojuego", "Jugador 1", "Jugador 2", "Tipo de Partida", "Resultado", "Fecha"
        }, 0);
        tabla = new JTable(modelo);
        JScrollPane sp = new JScrollPane(tabla);
        add(sp, BorderLayout.CENTER);
        
        tabla.getColumnModel().getColumn(0).setPreferredWidth(10);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(50);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(40);

        //Si es oficial, activa la caja de opciones de "League", si no es oficial, lo desactiva
        cbTipoPartida.addActionListener(e -> {
            boolean esOficial = cbTipoPartida.getSelectedIndex() == 0;
            cbLeague_name.setEnabled(esOficial);
        });

        //Agregamos los listeners para que los metodos funcionen dependiendo de su boton funcione correctamente
        btnRegistrar.addActionListener(e -> registrarPartidaHistorial());
        btnRefrescar.addActionListener(e -> { cargar(); consultar(); });
        
        cbTipoPartida.addActionListener(e -> {
            boolean esOficial = cbTipoPartida.getSelectedIndex() == 0;
            cbLeague_name.setEnabled(esOficial);
            cargarJuegosDeLiga(); // Actualiza los juegos permitidos
        });

        cbLeague_name.addActionListener(e -> {
            if (cbTipoPartida.getSelectedIndex() == 0) {
            cargarJuegosDeLiga(); // Filtra los juegos al cambiar de liga
            }
        });

        cargar();
        consultar();
    }

    // ==============================================================================================================
    // --- 2. MÉTODOS ---
    // ==============================================================================================================
     
    //Nuestro método para que cargue la tabla, ocupamos resultados de 3 tablas distintas.
    public void cargar() {
        cbLeague_name.removeAllItems();
        cbGame_name.removeAllItems();
        cbPlayer1.removeAllItems();
        cbPlayer2.removeAllItems();

        try (Statement st = con.createStatement()) {
            ResultSet rsLigas = st.executeQuery("SELECT league_id, league_name FROM Leagues ORDER BY league_id");
            while (rsLigas.next()) {
                cbLeague_name.addItem(rsLigas.getInt("league_id") + " - " + rsLigas.getString("league_name"));
            }

            ResultSet rsJuegos = st.executeQuery("SELECT game_code, game_name FROM Games ORDER BY game_name");
            while (rsJuegos.next()) {
                cbGame_name.addItem(rsJuegos.getString("game_code") + " - " + rsJuegos.getString("game_name"));
            }

            ResultSet rsPlayers = st.executeQuery("SELECT player_id, first_name, last_name FROM Players ORDER BY player_id");
            while (rsPlayers.next()) {
                String item = rsPlayers.getInt("player_id") + " - " + rsPlayers.getString("first_name") + " " + rsPlayers.getString("last_name");
                cbPlayer1.addItem(item);
                cbPlayer2.addItem(item);
            }
            
            cargarJuegosDeLiga();
            
        }catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error cargando listas: " + e.getMessage());
        }
    }
    
    //Si es oficial este metodo solo te deja seleccionar juegos de esa liga escogida
    void cargarJuegosDeLiga() {
    cbGame_name.removeAllItems();
    boolean esOficial = cbTipoPartida.getSelectedIndex() == 0;

    try {
        if (esOficial) {
            if (cbLeague_name.getSelectedItem() == null) return;
            int leagueId = Integer.parseInt(cbLeague_name.getSelectedItem().toString().split(" - ")[0]);

            String sql = "SELECT g.game_code, g.game_name " +
                         "FROM Leagues_Games lg " +
                         "JOIN Games g ON lg.game_code = g.game_code " +
                         "WHERE lg.league_id = ? ORDER BY g.game_name";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, leagueId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    cbGame_name.addItem(rs.getString("game_code") + " - " + rs.getString("game_name"));
                }
            }
        } else {
            //Si no es oficial simplemente muestra todos los juegos :3
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT game_code, game_name FROM Games ORDER BY game_name")) {
                while (rs.next()) {
                    cbGame_name.addItem(rs.getString("game_code") + " - " + rs.getString("game_name"));
                }
            }
        }
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Error cargando juegos: " + e.getMessage());
    }
    }

    //-------------------- PROCESO DE NEGOCIO --------------------
    //------------------ PROCESO DE TRANSACCION ------------------
    //El método uarda en el historial las partidas registradas y ajusta el rango en caso de que sea oficial
    //Es decir, +1 al ganador, -1 al perdedor y +0 en caso de empate
    void registrarPartidaHistorial() {
        String gameCode = cbGame_name.getSelectedItem().toString().split(" - ")[0];
        int p1Id = Integer.parseInt(cbPlayer1.getSelectedItem().toString().split(" - ")[0]);
        int p2Id = Integer.parseInt(cbPlayer2.getSelectedItem().toString().split(" - ")[0]);
        String resultado = cbMatchesResult.getSelectedItem().toString();
        boolean esOficial = cbTipoPartida.getSelectedIndex() == 0;

        if (p1Id == p2Id) {
            JOptionPane.showMessageDialog(this, "Un jugador no puede enfrentarse a sí mismo.");
            return;
        }

        //Con la variable other_details especificaremos si es oficial o no, lo guardamos en una variable para despues.
        String etiquetaTipo;
        if (esOficial && cbLeague_name.getSelectedItem() != null) {
            String nombreLiga = cbLeague_name.getSelectedItem().toString().split(" - ")[1];
            etiquetaTipo = "[OFICIAL - " + nombreLiga + "] " + txtOtherDetails.getText();
        } else {
            etiquetaTipo = "[NO OFICIAL] " + txtOtherDetails.getText();
        }

        try {
            con.setAutoCommit(false); //Inicia TRANSACCION (agregar a documentacion)

            //Aqui la partida que se realizo se registrara en nuestra tabla Matches
            String sqlMatch = "INSERT INTO Matches (game_code, player_1_id, player_2_id, result, other_details) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement psMatch = con.prepareStatement(sqlMatch)) {
                psMatch.setString(1, gameCode);
                psMatch.setInt(2, p1Id);
                psMatch.setInt(3, p2Id);
                psMatch.setString(4, resultado);
                psMatch.setString(5, etiquetaTipo); //Ahora aqui se usa la variable para insertarla en other_details y se guarde.
                psMatch.executeUpdate();
            }

            //Aqui es donde se ajusta el rango dependiendo de si fue oficial o no.
            String mensajeRango = "Partida no oficial: sin cambios en el ranking.";
            if (esOficial && !resultado.equals("Empate")) {
                int ganador = resultado.equals("Gana Jugador 1") ? p1Id : p2Id;
                int perdedor = resultado.equals("Gana Jugador 1") ? p2Id : p1Id;

                PreparedStatement psSubir = con.prepareStatement(
                    "UPDATE Players_Game_Ranking SET ranking = GREATEST(1, ranking + 1) WHERE player_id=? AND game_code=?");
                psSubir.setInt(1, ganador);
                psSubir.setString(2, gameCode);
                psSubir.executeUpdate();

                PreparedStatement psBajar = con.prepareStatement(
                    "UPDATE Players_Game_Ranking SET ranking = ranking - 1 WHERE player_id=? AND game_code=?");
                psBajar.setInt(1, perdedor);
                psBajar.setString(2, gameCode);
                psBajar.executeUpdate();

                mensajeRango = "Partida oficial: El ganador subió de rango y el perdedor bajó.";
            }

            con.commit(); //Realizado el commit podemos decir que la TRANSACCION finalizo :p
            txtOtherDetails.setText("");
            consultar();
            JOptionPane.showMessageDialog(this, "Partida guardada en el historial.\n" + mensajeRango);

        } catch (SQLException e) {
            try { 
                con.rollback(); //Aquí esta el rollback
            }catch (SQLException ex) {}  
            JOptionPane.showMessageDialog(this, "Error al registrar (Rollback): " + e.getMessage());
        }finally {
            try { con.setAutoCommit(true); } catch (SQLException ex) {}
        }
    }
    //------------------ FIN DEL PROCESO TRANSACCION ------------------

    //Ahora si el método de consulta para poder ver todos los datos en tabla
    public void consultar() {
        modelo.setRowCount(0);
        String sql = "SELECT m.match_id, g.game_name, " +
                     "CONCAT(p1.first_name, ' ', p1.last_name, ' (#', COALESCE(r1.ranking::text, 'S/R'), ')') AS j1_rango, " +
                     "CONCAT(p2.first_name, ' ', p2.last_name, ' (#', COALESCE(r2.ranking::text, 'S/R'), ')') AS j2_rango, " +
                     "m.other_details, m.result, m.match_date " +
                     "FROM Matches m " +
                     "JOIN Games g ON m.game_code = g.game_code " +
                     "JOIN Players p1 ON m.player_1_id = p1.player_id " +
                     "JOIN Players p2 ON m.player_2_id = p2.player_id " +
                     "LEFT JOIN Players_Game_Ranking r1 ON m.player_1_id = r1.player_id AND m.game_code = r1.game_code " +
                     "LEFT JOIN Players_Game_Ranking r2 ON m.player_2_id = r2.player_id AND m.game_code = r2.game_code " +
                     "ORDER BY m.match_date DESC";
        
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getInt("match_id"),
                    rs.getString("game_name"),
                    rs.getString("j1_rango"),
                    rs.getString("j2_rango"),
                    rs.getString("other_details"),
                    rs.getString("result"),
                    rs.getTimestamp("match_date")
                });
            }
        }catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error. No se pudo consultar el historial: " + e.getMessage());
        }
    }
}