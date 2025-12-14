package eu.telecomnancy.rpg.gui.controllers;

import eu.telecomnancy.rpg.domain.team.Team;
import eu.telecomnancy.rpg.gui.components.TeamView;
import javafx.animation.FadeTransition;
import javafx.animation.RotateTransition;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

/**
 * Contrôleur responsable de la gestion de l'interface utilisateur.
 * Gère les mises à jour visuelles et les animations.
 */
public class UIController {
    
    private final VBox team1Box;
    private final VBox team2Box;
    private final Label combatStatusLabel;
    private final ImageView combatImageView;
    
    // Boutons de l'interface
    private final Button startCombatButton;
    private final Button nextTurnButton;
    private final Button stopCombatButton;
    private final Button buffTeam1Button;
    private final Button healTeam1Button;
    private final Button buffTeam2Button;
    private final Button healTeam2Button;
    private java.util.function.Consumer<eu.telecomnancy.rpg.domain.GameCharacter> onCharacterClicked;
    
    public UIController(VBox team1Box, VBox team2Box, Label combatStatusLabel, ImageView combatImageView,
                        Button startCombatButton, Button nextTurnButton, Button stopCombatButton,
                        Button buffTeam1Button, Button healTeam1Button,
                        Button buffTeam2Button, Button healTeam2Button) {
        this.team1Box = team1Box;
        this.team2Box = team2Box;
        this.combatStatusLabel = combatStatusLabel;
        this.combatImageView = combatImageView;
        this.startCombatButton = startCombatButton;
        this.nextTurnButton = nextTurnButton;
        this.stopCombatButton = stopCombatButton;
        this.buffTeam1Button = buffTeam1Button;
        this.healTeam1Button = healTeam1Button;
        this.buffTeam2Button = buffTeam2Button;
        this.healTeam2Button = healTeam2Button;
        this.onCharacterClicked = null;
    }

    public void setOnCharacterClicked(java.util.function.Consumer<eu.telecomnancy.rpg.domain.GameCharacter> handler) {
        this.onCharacterClicked = handler;
    }
    
    /**
     * Met à jour l'affichage des équipes.
     */
    public void updateTeamViews(Team team1, Team team2) {
        updateTeamViews(team1, team2, this.onCharacterClicked);
    }

    /**
     * Variante qui accepte un handler lorsqu'un personnage est cliqué (frontend selection).
     */
    public void updateTeamViews(Team team1, Team team2, java.util.function.Consumer<eu.telecomnancy.rpg.domain.GameCharacter> onCharacterClicked) {
        team1Box.getChildren().clear();
        team2Box.getChildren().clear();

        // Afficher l'équipe 1 si elle existe
        if (team1 != null) {
            TeamView teamView1 = new eu.telecomnancy.rpg.gui.components.TeamView(team1, onCharacterClicked);
            team1Box.getChildren().add(teamView1);
        }

        // Afficher l'équipe 2 si elle existe
        if (team2 != null) {
            TeamView teamView2 = new eu.telecomnancy.rpg.gui.components.TeamView(team2, onCharacterClicked);
            team2Box.getChildren().add(teamView2);
        }
    }
    
    /**
     * Met à jour le statut du combat affiché.
     */
    public void updateCombatStatus(String status, Color color) {
        combatStatusLabel.setText(status);
        combatStatusLabel.setTextFill(color);
        
        // Animer le label de statut
        FadeTransition fadeTransition = new FadeTransition(Duration.millis(500), combatStatusLabel);
        fadeTransition.setFromValue(0.5);
        fadeTransition.setToValue(1.0);
        fadeTransition.setCycleCount(2);
        fadeTransition.setAutoReverse(true);
        fadeTransition.play();
    }
    
    /**
     * Met à jour l'état des boutons en fonction de l'état du combat.
     * * @param inCombat true si un combat est en cours, false sinon
     */
    public void updateButtonStates(boolean inCombat) {
        startCombatButton.setDisable(inCombat);
        nextTurnButton.setDisable(!inCombat);
        stopCombatButton.setDisable(!inCombat);
        
        // Gestion des boutons de commandes tactiques
        if (buffTeam1Button != null) buffTeam1Button.setDisable(!inCombat);
        if (healTeam1Button != null) healTeam1Button.setDisable(!inCombat);
        if (buffTeam2Button != null) buffTeam2Button.setDisable(!inCombat);
        if (healTeam2Button != null) healTeam2Button.setDisable(!inCombat);
    }
    
    /**
     * Joue une animation de début de combat.
     */
    public void playCombatStartAnimation() {
        if (combatImageView != null) {
            RotateTransition rotateTransition = new RotateTransition(Duration.millis(500), combatImageView);
            rotateTransition.setByAngle(360);
            rotateTransition.setCycleCount(1);
            rotateTransition.play();
        }
    }
    
    /**
     * Joue une animation pour un tour de combat.
     */
    public void playTurnAnimation() {
        if (combatImageView != null) {
            RotateTransition rotateTransition = new RotateTransition(Duration.millis(300), combatImageView);
            rotateTransition.setByAngle(15);
            rotateTransition.setAutoReverse(true);
            rotateTransition.setCycleCount(2);
            rotateTransition.play();
        }
    }
} 