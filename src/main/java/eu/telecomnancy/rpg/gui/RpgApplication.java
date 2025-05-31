package eu.telecomnancy.rpg.gui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Point d'entrée principal pour l'application graphique du jeu de rôle.
 * Cette classe initialise l'interface utilisateur JavaFX.
 */
public class RpgApplication extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Création du contrôleur principal de l'interface graphique
        MainController mainController = new MainController();
        
        // Création de la scène principale
        Scene scene = new Scene(mainController.getMainPane(), 1024, 768);
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
        
        // Configuration de la fenêtre principale
        primaryStage.setTitle("RPG Game");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Méthode principale pour lancer l'application.
     * 
     * @param args arguments de ligne de commande
     */
    public static void main(String[] args) {
        launch(args);
    }
}
