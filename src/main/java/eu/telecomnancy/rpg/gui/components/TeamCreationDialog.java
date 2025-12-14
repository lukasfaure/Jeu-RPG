package eu.telecomnancy.rpg.gui.components;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.Priest;
import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.domain.Wizard;
import eu.telecomnancy.rpg.domain.team.Team;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

/**
 * Dialogue pour créer une nouvelle équipe avec des personnages.
 */
public class TeamCreationDialog {
    
    private Stage stage;
    private Team team;
    private List<GameCharacter> characters = new ArrayList<>();
    private VBox characterListBox;
    
    /**
     * Crée un nouveau dialogue de création d'équipe.
     */
    public TeamCreationDialog() {
        stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Create New Team");
        stage.setMinWidth(400);
        stage.setMinHeight(500);
        
        VBox mainLayout = new VBox(15);
        mainLayout.setPadding(new Insets(20));
        
        // Titre
        Label titleLabel = new Label("Create New Team");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        // Nom de l'équipe
        GridPane teamInfoGrid = new GridPane();
        teamInfoGrid.setHgap(10);
        teamInfoGrid.setVgap(10);
        teamInfoGrid.setPadding(new Insets(10));
        
        Label teamNameLabel = new Label("Team Name:");
        TextField teamNameField = new TextField();
        teamNameField.setPromptText("Enter team name");
        
        teamInfoGrid.add(teamNameLabel, 0, 0);
        teamInfoGrid.add(teamNameField, 1, 0);
        
        // Section pour ajouter des personnages
        Label addCharacterLabel = new Label("Add Character");
        addCharacterLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        GridPane characterGrid = new GridPane();
        characterGrid.setHgap(10);
        characterGrid.setVgap(10);
        characterGrid.setPadding(new Insets(10));
        
        Label characterNameLabel = new Label("Name:");
        TextField characterNameField = new TextField();
        characterNameField.setPromptText("Enter character name");
        
        Label characterTypeLabel = new Label("Type:");
        ComboBox<String> characterTypeCombo = new ComboBox<>(
                FXCollections.observableArrayList("Warrior", "Wizard", "Priest"));
        characterTypeCombo.setValue("Warrior");
        
        Label characterLevelLabel = new Label("Level:");
        TextField characterLevelField = new TextField("1");
        
        Button addCharacterButton = new Button("Add Character");
        
        characterGrid.add(characterNameLabel, 0, 0);
        characterGrid.add(characterNameField, 1, 0);
        characterGrid.add(characterTypeLabel, 0, 1);
        characterGrid.add(characterTypeCombo, 1, 1);
        characterGrid.add(characterLevelLabel, 0, 2);
        characterGrid.add(characterLevelField, 1, 2);
        characterGrid.add(addCharacterButton, 1, 3);
        
        // Liste des personnages ajoutés
        Label charactersListLabel = new Label("Team Characters");
        charactersListLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        characterListBox = new VBox(5);
        characterListBox.setPadding(new Insets(10));
        characterListBox.setStyle("-fx-background-color: #f8f8f8; -fx-border-color: #ddd; -fx-border-radius: 5;");
        
        // Boutons de confirmation
        HBox buttonsBox = new HBox(10);
        buttonsBox.setAlignment(Pos.CENTER_RIGHT);
        
        Button createTeamButton = new Button("Create Team");
        createTeamButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        Button cancelButton = new Button("Cancel");
        
        buttonsBox.getChildren().addAll(cancelButton, createTeamButton);
        
        // Ajouter tous les éléments au layout principal
        mainLayout.getChildren().addAll(
                titleLabel, teamInfoGrid, addCharacterLabel, characterGrid,
                charactersListLabel, characterListBox, buttonsBox);
        
        // Événements
        addCharacterButton.setOnAction(e -> {
            try {
                String name = characterNameField.getText().trim();
                String type = characterTypeCombo.getValue();
                int level = Integer.parseInt(characterLevelField.getText().trim());
                
                if (name.isEmpty()) {
                    showError("Character name cannot be empty");
                    return;
                }
                
                GameCharacter character = createCharacter(name, type, level);
                characters.add(character);
                updateCharacterList();
                
                // Réinitialiser les champs
                characterNameField.clear();
                characterLevelField.setText("1");
            } catch (NumberFormatException ex) {
                showError("Level must be a valid number");
            }
        });
        
        createTeamButton.setOnAction(e -> {
            String teamName = teamNameField.getText().trim();
            if (teamName.isEmpty()) {
                showError("Team name cannot be empty");
                return;
            }
            
            if (characters.isEmpty()) {
                showError("Team must have at least one character");
                return;
            }
            
            team = new Team(teamName);
            for (GameCharacter character : characters) {
                team.addPlayer(character);
            }
            
            stage.close();
        });
        
        cancelButton.setOnAction(e -> {
            team = null;
            stage.close();
        });
        
        Scene scene = new Scene(mainLayout);
        stage.setScene(scene);
    }
    
    /**
     * Crée un personnage en fonction du type spécifié.
     */
    private GameCharacter createCharacter(String name, String type, int level) {
        GameCharacter character;
        
        switch (type) {
            case "Warrior":
                character = new Warrior(name);
                break;
            case "Wizard":
                character = new Wizard(name);
                break;
            case "Priest":
                character = new Priest(name);
                break;
            default:
                character = new Warrior(name);
        }
        
        character.setLevel(level);
        return character;
    }
    
    /**
     * Met à jour la liste des personnages dans l'interface.
     */
    private void updateCharacterList() {
        characterListBox.getChildren().clear();
        
        for (int i = 0; i < characters.size(); i++) {
            GameCharacter character = characters.get(i);
            final int index = i;
            
            HBox characterRow = new HBox(10);
            characterRow.setAlignment(Pos.CENTER_LEFT);
            
            Label nameLabel = new Label(character.getName() + " (Lvl " + character.getLevel() + " " + 
                    character.getClass().getSimpleName() + ")");
            
            Button removeButton = new Button("Remove");
            removeButton.setStyle("-fx-background-color: #F44336; -fx-text-fill: white;");
            removeButton.setOnAction(e -> {
                characters.remove(index);
                updateCharacterList();
            });
            
            characterRow.getChildren().addAll(nameLabel, removeButton);
            characterListBox.getChildren().add(characterRow);
        }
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
     * Affiche le dialogue et retourne l'équipe créée ou null si annulé.
     */
    public Team showAndWait() {
        stage.showAndWait();
        return team;
    }
}
