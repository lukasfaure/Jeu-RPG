package eu.telecomnancy.rpg.gui.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.File;

import eu.telecomnancy.rpg.domain.team.Team;

/**
 * Dialogue pour afficher le résultat d'un combat.
 */
public class CombatResultDialog {
    
    private Stage stage;
    private boolean restartCombat = false;
    
    /**
     * Crée un nouveau dialogue de résultat de combat.
     * 
     * @param winnerTeam l'équipe gagnante
     * @param turns le nombre de tours effectués
     */
    public CombatResultDialog(Team winnerTeam, int turns) {
        stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Combat Result");
        stage.initStyle(StageStyle.UNDECORATED);
        stage.setMinWidth(500);
        stage.setMinHeight(400);
        
        VBox mainLayout = new VBox(20);
        mainLayout.setPadding(new Insets(30));
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #303f9f, #1a237e); -fx-border-color: #ffd700; -fx-border-width: 3;");
        
        // Effet d'ombre pour le conteneur principal
        DropShadow dropShadow = new DropShadow();
        dropShadow.setColor(Color.BLACK);
        dropShadow.setRadius(10);
        mainLayout.setEffect(dropShadow);
        
        // Titre
        Label titleLabel = new Label("COMBAT FINISHED!");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);
        titleLabel.setTextAlignment(TextAlignment.CENTER);
        
        // Image de victoire
        try {
            // Charger l'image depuis les ressources
            java.net.URL imgUrl = getClass().getResource("/images/quokkavsdragon.png");
            if (imgUrl != null) {
                ImageView victoryImage = new ImageView(new Image(imgUrl.toExternalForm()));
                victoryImage.setFitHeight(150);
                victoryImage.setFitWidth(150);
                victoryImage.setPreserveRatio(true);
                mainLayout.getChildren().add(victoryImage);
            }
        } catch (Exception e) {
            System.err.println("Erreur lors du chargement de l'image de victoire: " + e.getMessage());
        }
        
        // Résultat
        Label resultLabel = new Label("VICTORY: " + winnerTeam.getName());
        resultLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        resultLabel.setTextFill(Color.YELLOW);
        resultLabel.setTextAlignment(TextAlignment.CENTER);
        
        // Statistiques
        Label statsLabel = new Label("Battle completed in " + turns + " turns");
        statsLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
        statsLabel.setTextFill(Color.WHITE);
        statsLabel.setTextAlignment(TextAlignment.CENTER);
        
        // Survivants
        Label survivorsLabel = new Label("Survivors: " + winnerTeam.getPlayers().size() + " characters");
        survivorsLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
        survivorsLabel.setTextFill(Color.WHITE);
        survivorsLabel.setTextAlignment(TextAlignment.CENTER);
        
        // Boutons
        HBox buttonsBox = new HBox(20);
        buttonsBox.setAlignment(Pos.CENTER);
        buttonsBox.setPadding(new Insets(20, 0, 0, 0));
        
        Button restartButton = new Button("New Combat");
        restartButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 20;");
        
        Button closeButton = new Button("Return to Game");
        closeButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 20;");
        
        buttonsBox.getChildren().addAll(restartButton, closeButton);
        
        // Ajouter tous les éléments au layout principal
        mainLayout.getChildren().addAll(titleLabel, resultLabel, statsLabel, survivorsLabel, buttonsBox);
        
        // Événements
        restartButton.setOnAction(e -> {
            restartCombat = true;
            stage.close();
        });
        
        closeButton.setOnAction(e -> {
            restartCombat = false;
            stage.close();
        });
        
        Scene scene = new Scene(mainLayout);
        stage.setScene(scene);
    }
    
    /**
     * Affiche le dialogue et retourne true si l'utilisateur souhaite redémarrer un combat.
     */
    public boolean showAndWait() {
        stage.showAndWait();
        return restartCombat;
    }
}
