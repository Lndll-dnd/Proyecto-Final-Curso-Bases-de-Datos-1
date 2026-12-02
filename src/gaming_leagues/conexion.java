package gaming_leagues;

import java.sql.Connection;
import java.sql.DriverManager;
import javax.swing.JOptionPane;

public class conexion {
    public static Connection conectar() {
        Connection con = null;
        
        //Try catch para que el programa no se bloquee en caso de haber error de conexión
        try {
            Class.forName("org.postgresql.Driver");
            con = DriverManager.getConnection(
                "jdbc:postgresql://localhost:5432/gaming_leagues", 
                "Programador", 
                "1234"
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error de Conexión a Postgres: " + e.getMessage());
        }
        return con;
    }
}