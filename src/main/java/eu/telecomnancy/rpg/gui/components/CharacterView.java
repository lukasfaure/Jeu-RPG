package eu.telecomnancy.rpg.gui.components;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.Priest;
import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.domain.Wizard;
import eu.telecomnancy.rpg.gui.utils.ImageUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Composant d'affichage pour un personnage du jeu.
 * Affiche les informations et statistiques du personnage.
 */
public class CharacterView extends VBox {
    
    private GameCharacter character;
    private Label nameLabel;
    private Label levelLabel;
    private Label healthLabel;
    private ProgressBar healthBar;
    private Label xpLabel;
    
    /**
     * Crée une nouvelle vue pour un personnage.
     * 
     * @param character le personnage à afficher
     */
    public CharacterView(GameCharacter character) {
        super(5);
        if (character == null) {
            throw new IllegalArgumentException("Character cannot be null");
        }
        this.character = character;
        
        setPadding(new Insets(10));
        
        // Appliquer un style différent selon le type de personnage
        if (character instanceof Warrior) {
            getStyleClass().add("character-view-warrior");
            setStyle("-fx-background-color: #ffe6e6; -fx-border-color: #a83232; -fx-border-radius: 5; -fx-border-width: 2;");
        } else if (character instanceof Wizard) {
            getStyleClass().add("character-view-wizard");
            setStyle("-fx-background-color: #e6e6ff; -fx-border-color: #3232a8; -fx-border-radius: 5; -fx-border-width: 2;");
        } else if (character instanceof Priest) {
            getStyleClass().add("character-view-priest");
            setStyle("-fx-background-color: #e6ffe6; -fx-border-color: #32a832; -fx-border-radius: 5; -fx-border-width: 2;");
        } else {
            getStyleClass().add("character-view-default");
            setStyle("-fx-background-color: #e8e8e8; -fx-border-color: #cccccc; -fx-border-radius: 5;");
        }
        
        initializeUI();
        updateUI();
    }
    
    /**
     * Initialise l'interface utilisateur du composant.
     */
    private void initializeUI() {
        // Créer un conteneur horizontal pour l'image et les infos
        HBox mainContainer = new HBox(15);
        mainContainer.setAlignment(Pos.CENTER_LEFT);
        
        // Charger l'image du personnage
        Image characterImage = ImageUtils.getCharacterImage(character);
        if (characterImage != null) {
            ImageView imageView = new ImageView(characterImage);
            imageView.setFitHeight(80);
            imageView.setFitWidth(80);
            imageView.setPreserveRatio(true);
            
            VBox imageContainer = new VBox(imageView);
            imageContainer.setAlignment(Pos.CENTER);
            imageContainer.setPadding(new Insets(5));
            
            mainContainer.getChildren().add(imageContainer);
        }
        
        // Conteneur pour les informations du personnage
        VBox infoContainer = new VBox(5);
        
        // Nom du personnage
        nameLabel = new Label();
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        // Niveau
        levelLabel = new Label();
        
        // Santé
        GridPane healthPane = new GridPane();
        healthPane.setHgap(5);
        healthPane.setVgap(2);
        
        Label healthTitleLabel = new Label("Health:");
        healthLabel = new Label();
        healthBar = new ProgressBar();
        healthBar.setPrefWidth(150);
        
        healthPane.add(healthTitleLabel, 0, 0);
        healthPane.add(healthLabel, 1, 0);
        healthPane.add(healthBar, 0, 1, 2, 1);
        
        // Expérience
        xpLabel = new Label();
        
        // Type de personnage (classe)
        Label typeLabel = new Label("Type: " + character.getClass().getSimpleName());
        
        // Ajouter des informations spécifiques au type de personnage
        Label specialStatLabel = new Label();
        if (character instanceof Warrior) {
            specialStatLabel.setText("Strength: " + ((Warrior) character).getStrength());
        } else if (character instanceof Wizard) {
            specialStatLabel.setText("Intelligence: " + ((Wizard) character).getIntelligence());
        } else if (character instanceof Priest) {
            specialStatLabel.setText("Wisdom: " + ((Priest) character).getWisdom());
        }
        
        infoContainer.getChildren().addAll(nameLabel, levelLabel, healthPane, xpLabel, typeLabel, specialStatLabel);
        mainContainer.getChildren().add(infoContainer);
        
        // Ajouter le conteneur principal à la vue
        getChildren().add(mainContainer);
    }
    
    /**
     * Met à jour l'interface utilisateur avec les données actuelles du personnage.
     */
    public void updateUI() {
        nameLabel.setText(character.getName());
        levelLabel.setText("Level: " + character.getLevel());
        
        int health = character.getHealth();
        int maxHealth = character.getMaxHealth();; 
        
        healthLabel.setText(health + "/" + maxHealth);
        healthBar.setProgress((double) health / maxHealth);
        
        // Couleur de la barre de santé en fonction du niveau de santé
        if (health < maxHealth * 0.25) {
            healthBar.setStyle("-fx-accent: red;");
        } else if (health < maxHealth * 0.5) {
            healthBar.setStyle("-fx-accent: orange;");
        } else {
            healthBar.setStyle("-fx-accent: green;");
        }
        
        xpLabel.setText("XP: " + character.getExperiencePoints());
    }
    
    /**
     * Retourne le personnage associé à cette vue.
     * 
     * @return le personnage
     */
    public GameCharacter getCharacter() {
        return character;
    }
}
