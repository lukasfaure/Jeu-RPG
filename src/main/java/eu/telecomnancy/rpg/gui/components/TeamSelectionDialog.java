package eu.telecomnancy.rpg.gui.components;

import eu.telecomnancy.rpg.domain.team.Team;
import eu.telecomnancy.rpg.facade.TeamManager;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Dialogue permettant de sélectionner deux équipes pour un combat.
 */
public class TeamSelectionDialog {
    
    private Stage stage;
    private TeamManager teamManager;
    private Team team1;
    private Team team2;
    
    /**
     * Crée un nouveau dialogue de sélection d'équipes.
     * 
     * @param teamManager le gestionnaire d'équipes
     */
    public TeamSelectionDialog(TeamManager teamManager) {
        this.teamManager = teamManager;
        
        stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Select Teams for Combat");
        stage.setMinWidth(400);
        stage.setMinHeight(300);
        
        VBox mainLayout = new VBox(15);
        mainLayout.setPadding(new Insets(20));
        
        // Titre
        Label titleLabel = new Label("Select Teams for Combat");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        // Grille de sélection des équipes
        GridPane teamsGrid = new GridPane();
        teamsGrid.setHgap(10);
        teamsGrid.setVgap(20);
        teamsGrid.setPadding(new Insets(10));
        
        // Récupérer la liste des équipes
        Collection<Team> teams = teamManager.getTeams();
        List<String> teamNames = new ArrayList<>();
        for (Team team : teams) {
            teamNames.add(team.getName());
        }
        
        // Équipe 1
        Label team1Label = new Label("Team 1 (Heroes):");
        team1Label.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        ComboBox<String> team1Combo = new ComboBox<>(FXCollections.observableArrayList(teamNames));
        if (!teamNames.isEmpty()) {
            team1Combo.setValue(teamNames.get(0));
        }
        
        // Équipe 2
        Label team2Label = new Label("Team 2 (Monsters):");
        team2Label.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        ComboBox<String> team2Combo = new ComboBox<>(FXCollections.observableArrayList(teamNames));
        if (teamNames.size() > 1) {
            team2Combo.setValue(teamNames.get(1));
        } else if (!teamNames.isEmpty()) {
            team2Combo.setValue(teamNames.get(0));
        }
        
        teamsGrid.add(team1Label, 0, 0);
        teamsGrid.add(team1Combo, 1, 0);
        teamsGrid.add(team2Label, 0, 1);
        teamsGrid.add(team2Combo, 1, 1);
        
        // Boutons de confirmation
        HBox buttonsBox = new HBox(10);
        buttonsBox.setAlignment(Pos.CENTER_RIGHT);
        
        Button startCombatButton = new Button("Start Combat");
        startCombatButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        Button cancelButton = new Button("Cancel");
        
        buttonsBox.getChildren().addAll(cancelButton, startCombatButton);
        
        // Ajouter tous les éléments au layout principal
        mainLayout.getChildren().addAll(titleLabel, teamsGrid, buttonsBox);
        
        // Événements
        startCombatButton.setOnAction(e -> {
            String team1Name = team1Combo.getValue();
            String team2Name = team2Combo.getValue();
            
            if (team1Name == null || team2Name == null) {
                showError("Please select both teams");
                return;
            }
            
            if (team1Name.equals(team2Name)) {
                showError("Please select different teams");
                return;
            }
            
            // Trouver les équipes sélectionnées
            for (Team team : teams) {
                if (team.getName().equals(team1Name)) {
                    team1 = team;
                } else if (team.getName().equals(team2Name)) {
                    team2 = team;
                }
            }
            
            stage.close();
        });
        
        cancelButton.setOnAction(e -> {
            team1 = null;
            team2 = null;
            stage.close();
        });
        
        Scene scene = new Scene(mainLayout);
        stage.setScene(scene);
    }
    
    /**
     * Affiche un message d'erreur.
     */
    private void showError(String message) {
        Stage errorStage = new Stage();
        errorStage.initModality(Modality.APPLICATION_MODAL);
        errorStage.setTitle("Error");
        errorStage.setMinWidth(300);
        
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.CENTER);
        
        Label errorLabel = new Label(message);
        Button okButton = new Button("OK");
        okButton.setOnAction(e -> errorStage.close());
        
        layout.getChildren().addAll(errorLabel, okButton);
        
        Scene scene = new Scene(layout);
        errorStage.setScene(scene);
        errorStage.showAndWait();
    }
    
    /**
     * Affiche le dialogue et retourne les équipes sélectionnées.
     * 
     * @return un tableau contenant les deux équipes sélectionnées, ou null si annulé
     */
    public Team[] showAndWait() {
        stage.showAndWait();
        
        if (team1 != null && team2 != null) {
            return new Team[] { team1, team2 };
        }
        
        return null;
    }
}
