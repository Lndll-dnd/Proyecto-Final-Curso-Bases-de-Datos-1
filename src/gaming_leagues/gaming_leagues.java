package gaming_leagues;

import javax.swing.*;
import java.awt.*;

public class gaming_leagues extends javax.swing.JFrame {

    //Declaramos la tabla que vamos a usar y los paneles de nuestras clases
    private JTabbedPane tabs;
    private PanelPlayers panelPlayers;
    private PanelHistorialMatches panelHistorialMatches;
    private PanelInscripcionTorneo panelInscriipcionTorneo;
    private PanelInformes panelInformes;
    private PanelGestionEquipos panelGestionEquipos;

    public gaming_leagues() {
        // ==============================================================================================================
        // --- 1. AJUSTES DE VENTANA ---
        // ==============================================================================================================
        
        setTitle("Gaming Leagues - Proyecto Final");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        //Declaramos nuestros paneles y el tabs
        //El tabs sirve para poder crear multiples ventanas, sirve cuando tenemos tantas tablas en la BD
        tabs = new JTabbedPane();
        panelPlayers = new PanelPlayers();
        panelHistorialMatches = new PanelHistorialMatches();
        panelInscriipcionTorneo = new PanelInscripcionTorneo();
        panelInformes = new PanelInformes();
        panelGestionEquipos = new PanelGestionEquipos();

        //Agregamos las ventanas
        tabs.addTab("Jugadores", panelPlayers);
        tabs.addTab("Historial de Partidas", panelHistorialMatches);
        tabs.addTab("Inscripción a Torneo", panelInscriipcionTorneo);
        tabs.addTab("Gestionar Equipos", panelGestionEquipos);
        tabs.addTab("Informes", panelInformes);

        //Listener para que las ventanas funcionen en cuanto hagamos la accion
        //En este caso es en caso de que seleccionemos esa ventana se pueda cargar la clase correspondiente
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == panelHistorialMatches) {
                panelHistorialMatches.cargar();
                panelHistorialMatches.consultar();
            }
            
            if (tabs.getSelectedComponent() == panelInscriipcionTorneo) {
                panelInscriipcionTorneo.cargar();
                panelInscriipcionTorneo.consultarClasificados();
            }
            
            if (tabs.getSelectedComponent() == panelGestionEquipos) {
                panelGestionEquipos.cargar();
            }
        });
        

        //Centramos el Jframe en el centro de la pantalla del monitor
        add(tabs, BorderLayout.CENTER);
        setLocationRelativeTo(null);
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    //El main para que se ejecute el Swing
    public static void main(String args[]) {
    java.awt.EventQueue.invokeLater(() -> {
        new gaming_leagues().setVisible(true);
    });
}
    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
