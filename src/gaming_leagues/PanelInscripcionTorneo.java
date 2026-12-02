package gaming_leagues;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

//------------------ SEGUNDO PROCESO DE NEGOCIOS ------------------
//-------------------- Inscripcion a una liga --------------------
public class PanelInscripcionTorneo extends JPanel {
    //Declaramos nuestras variables
    Connection con;
    JComboBox<String> cbLeagueName, cbGameName, cbPlayer, cbRival;
    JButton btnInscribir, btnRefrescar;
    JTable tablaInscritos;
    DefaultTableModel modelo;

    public PanelInscripcionTorneo() {
        con = conexion.conectar();
        setLayout(new BorderLayout(10, 10));

        // ==============================================================================================================
        // --- 1. VARIABLES DE VENTANA PANELINscripciónTORNEO ---
        // ==============================================================================================================
        
        //Declarar que tipo de atributo es cada uno
        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        cbLeagueName = new JComboBox<>();
        cbGameName = new JComboBox<>();
        cbPlayer = new JComboBox<>();
        cbRival = new JComboBox<>();

        //Añadimos nuestros botoncitos
        btnInscribir = new JButton("Inscribir");
        btnRefrescar = new JButton("Actualizar");

        //Añadimos nuestras cajas de opciones y los bloques de texto
        form.add(new JLabel("Seleccionar Liga:"));
        form.add(cbLeagueName);
        form.add(new JLabel("Seleccionar Juego de Liga:"));
        form.add(cbGameName);
        form.add(new JLabel("Jugador que se Inscribe: "));
        form.add(cbPlayer);
        form.add(new JLabel("Contricante"));
        form.add(cbRival);
        form.add(new JLabel(""));
        form.add(btnInscribir);
        form.add(btnRefrescar);
        form.add(new JLabel(""));

        add(form, BorderLayout.NORTH);

        //Modelo de tabla
        modelo = new DefaultTableModel(new Object[]{"Juego", "Ranking", "Jugador Inscrito", "Estado en Liga"}, 0);
        tablaInscritos = new JTable(modelo);
        JScrollPane sp = new JScrollPane(tablaInscritos);
        sp.setBorder(BorderFactory.createTitledBorder("Jugadores Clasificados por Juego (Players_Game_Ranking)"));
        add(sp, BorderLayout.CENTER);

        //Agregamos los listeners para que los metodos funcionen dependiendo de su boton funcione correctamente
        cbLeagueName.addActionListener(e -> cargarJuegosDeLiga());
        btnInscribir.addActionListener(e -> ejecutarInscripcion());
        btnRefrescar.addActionListener(e -> {
            cargar();
            consultarClasificados();
        });

        cargar();
        consultarClasificados();
    }

    // ==============================================================================================================
    // --- 2. MÉTODOS ---
    // ==============================================================================================================
     
    //Nuestro método para que carguen las tablas
    public void cargar() {
        cbLeagueName.removeAllItems();
        cbPlayer.removeAllItems();
        cbRival.removeAllItems();

        try (Statement st = con.createStatement()) {
            // Cargar Ligas
            ResultSet rsLigas = st.executeQuery("SELECT league_id, league_name FROM Leagues ORDER BY league_id");
            while (rsLigas.next()) {
                cbLeagueName.addItem(rsLigas.getInt("league_id") + " - " + rsLigas.getString("league_name"));
            }

            // Cargar Jugadores
            ResultSet rsPlayers = st.executeQuery("SELECT player_id, first_name, last_name FROM Players ORDER BY player_id");
            while (rsPlayers.next()) {
                String item = rsPlayers.getInt("player_id") + " - " + rsPlayers.getString("first_name") + " " + rsPlayers.getString("last_name");
                cbPlayer.addItem(item);
                cbRival.addItem(item);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar datos: " + e.getMessage());
        }
    }

    //Filtra los juegos permitidos dependiendo de la liga escogida
    void cargarJuegosDeLiga() {
        cbGameName.removeAllItems();
        if (cbLeagueName.getSelectedItem() == null) return;

        int leagueId = Integer.parseInt(cbLeagueName.getSelectedItem().toString().split(" - ")[0]);
        String sql = "SELECT g.game_code, g.game_name " +
                     "FROM Leagues_Games lg " +
                     "JOIN Games g ON lg.game_code = g.game_code " +
                     "WHERE lg.league_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, leagueId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                cbGameName.addItem(rs.getString("game_code") + " - " + rs.getString("game_name"));
            }
        }catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error cargando juegos de la liga: " + e.getMessage());
        }
    }
    
    //------------------ PROCESO DE TRANSACCION ------------------
    //Este metodo ejecuta la inscripcion a la liga, todo depende del ranking del jugador
    void ejecutarInscripcion() {
        if (cbLeagueName.getSelectedItem() == null || cbGameName.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "La liga seleccionada no cuenta con juegos asignados.");
            return;
        }

        String leagueName = cbLeagueName.getSelectedItem().toString().split(" - ")[1];
        String gameCode = cbGameName.getSelectedItem().toString().split(" - ")[0];
        int playerId = Integer.parseInt(cbPlayer.getSelectedItem().toString().split(" - ")[0]);
        int rivalId = Integer.parseInt(cbRival.getSelectedItem().toString().split(" - ")[0]);

        if (playerId == rivalId) {
            JOptionPane.showMessageDialog(this, "Un jugador no se puede enfrentar a si mismo.");
            return;
        }

        try {
            con.setAutoCommit(false); //Inicia TRANSACCION (agregar a documentacion)

            //Primero tenemos que verificar el ranking del jugador, si no cuenta con rankingnpasamos al if de abajo
            //Si ya cuenta con ranking simplemente se prepara el statement con el try
            boolean tieneRanking = false;
            String sqlCheck = "SELECT ranking FROM Players_Game_Ranking WHERE player_id = ? AND game_code = ?";
            try (PreparedStatement psCheck = con.prepareStatement(sqlCheck)) {
                psCheck.setInt(1, playerId);
                psCheck.setString(2, gameCode);
                ResultSet rs = psCheck.executeQuery();
                tieneRanking = rs.next();
            }

            //Se inscribw agregandolo en la tabla Players_Game_Ranking cuando no cuenta con rank
            String accionRanking;
            //COALESCE sirve para poder ir al siguiente ranking de forma segura (en este caso proteger ya que el jugador no cuenta con uno y poder asignarle 1
            if (!tieneRanking) {
                String sqlRank = "INSERT INTO Players_Game_Ranking (player_id, game_code, ranking) " +
                                 "VALUES (?, ?, (SELECT COALESCE(MAX(ranking), 0) + 1 FROM Players_Game_Ranking WHERE game_code = ?))";
                try (PreparedStatement psRank = con.prepareStatement(sqlRank)) {
                    psRank.setInt(1, playerId);
                    psRank.setString(2, gameCode);
                    psRank.setString(3, gameCode);
                    psRank.executeUpdate();
                }
                accionRanking = "Nuevo registro en: Players_Game_Ranking.";
            }else {
                accionRanking = "El jugador cuenta con ranking: " + gameCode + ".";
            }

            //Se programa un "debut" para los jugadores de nuevo ranking
            //Parte de la transaccion y completa la TRANSACCION ya que modifica la tabla Player_Game_Ranking y Matches.
            //No es un simple INSERT ya que si llega a fallar se realiza un ROLLBACK, garantizando que todo jugador que se inscriba tenga ranking.
            String sqlMatch = "INSERT INTO Matches (game_code, player_1_id, player_2_id, result, other_details) " +
                              "VALUES (?, ?, ?, 'Pendiente', ?)";
            try (PreparedStatement psMatch = con.prepareStatement(sqlMatch)) {
                psMatch.setString(1, gameCode);
                psMatch.setInt(2, playerId);
                psMatch.setInt(3, rivalId);
                psMatch.setString(4, "Debut oficial en torneo: " + leagueName);
                psMatch.executeUpdate();
            }

            con.commit();   //Realizado el commit podemos decir que la TRANSACCION finalizo :p
            consultarClasificados();

            //Dialogo de éxito. Si no ir al catch
            JOptionPane.showMessageDialog(this,
                "Inscripción completada con éxito:\n" +
                "• Torneo: " + leagueName + " (" + gameCode + ")\n" +
                "• Ranking: " + accionRanking + "\n" +
                "• Partida: Encuentro de debut programado como 'Pendiente'.");

        //Si se presenta problemas se realiza un rollback para mantener la integridad de datos
        }catch (SQLException e) {
            try {
                con.rollback(); //Aqui esta el rollback que se menciono con anterioridad
            }catch (SQLException ex) {
                ex.printStackTrace();
            }
            JOptionPane.showMessageDialog(this, "Error en la inscripción (Rollback ejecutado): " + e.getMessage());
        }finally {
            try {
                con.setAutoCommit(true); //Se restaura os datos.
            }catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
    //------------------ FIN DEL PROCESO TRANSACCION ------------------

    //Consulta los jugadores que estan clasificados. 
    //Este método busca los jugadores ya clasificados para poder agregarlos a la tabla que se muestra abajo.
    void consultarClasificados() {
        modelo.setRowCount(0);
        String sql = "SELECT g.game_name, pgr.ranking, " +
                     "CONCAT(p.first_name, ' ', p.last_name) AS jugador " +
                     "FROM Players_Game_Ranking pgr " +
                     "JOIN Games g ON pgr.game_code = g.game_code " +
                     "JOIN Players p ON pgr.player_id = p.player_id " +
                     "ORDER BY g.game_name, pgr.ranking ASC";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getString("game_name"),
                    "#" + rs.getInt("ranking"),
                    rs.getString("jugador"),
                    "Habilitado para competir"
                });
            }
        }catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error. No se pudo conseguir el Rank: " + e.getMessage());
        }
    }
}




//Dejando este mensaje de ayuda, estoy apoyandome con DEsarrollo de Sistemas para hacer esto ayuda help meeeeeee.