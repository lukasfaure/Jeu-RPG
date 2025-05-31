package eu.telecomnancy.rpg.gui.components;

import eu.telecomnancy.rpg.GameCharacter;
import eu.telecomnancy.rpg.Team;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Composant d'affichage pour une équipe du jeu.
 * Affiche le nom de l'équipe et la liste des personnages qui la composent.
 */
public class TeamView extends VBox {
    
    private Team team;
    private Label nameLabel;
    private VBox charactersContainer;
    
    /**
     * Crée une nouvelle vue pour une équipe.
     * 
     * @param team l'équipe à afficher
     */
    public TeamView(Team team) {
        super(10);
        this.team = team;
        
        setPadding(new Insets(10));
        setStyle("-fx-background-color: #f8f8f8; -fx-border-color: #cccccc; -fx-border-radius: 5;");
        
        initializeUI();
        updateUI();
    }
    
    /**
     * Initialise l'interface utilisateur du composant.
     */
    private void initializeUI() {
        // Nom de l'équipe
        nameLabel = new Label();
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        
        // Conteneur pour les personnages
        charactersContainer = new VBox(5);
        
        getChildren().addAll(nameLabel, charactersContainer);
    }
    
    /**
     * Met à jour l'interface utilisateur avec les données actuelles de l'équipe.
     */
    public void updateUI() {
        nameLabel.setText(team.getName() + " (" + team.size() + " members)");
        
        // Effacer les personnages existants
        charactersContainer.getChildren().clear();
        
        // Ajouter chaque personnage
        for (GameCharacter character : team.getPlayers()) {
            CharacterView characterView = new CharacterView(character);
            charactersContainer.getChildren().add(characterView);
        }
    }
    
    /**
     * Retourne l'équipe associée à cette vue.
     * 
     * @return l'équipe
     */
    public Team getTeam() {
        return team;
    }
}
