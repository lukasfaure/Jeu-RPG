package eu.telecomnancy.rpg.gui.controllers;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Contrôleur responsable de la gestion des logs de combat.
 * Gère l'affichage et l'animation des messages de log.
 */
public class LogController {
    
    private final VBox combatLogBox;
    private final ScrollPane combatLogScrollPane;
    
    public LogController(VBox combatLogBox, ScrollPane combatLogScrollPane) {
        this.combatLogBox = combatLogBox;
        this.combatLogScrollPane = combatLogScrollPane;
    }
    
    /**
     * Ajoute un message au journal de combat.
     * 
     * @param message le message à ajouter
     */
    public void addLogMessage(String message) {
        Platform.runLater(() -> {
            Label logLabel = new Label(message);
            logLabel.setStyle("-fx-padding: 3 0;");
            
            // Ajouter une animation pour les nouveaux messages
            FadeTransition fadeIn = new FadeTransition(Duration.millis(500), logLabel);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();
            
            combatLogBox.getChildren().add(0, logLabel); // Ajoute au début pour que les messages les plus récents soient en haut
        });
    }
    
    /**
     * Efface tous les messages du journal de combat.
     */
    public void clearLog() {
        Platform.runLater(() -> combatLogBox.getChildren().clear());
    }
}
