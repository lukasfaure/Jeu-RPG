package eu.telecomnancy.rpg.gui;

import eu.telecomnancy.rpg.CombatManager;
import eu.telecomnancy.rpg.GameCharacter;
import eu.telecomnancy.rpg.Priest;
import eu.telecomnancy.rpg.Team;
import eu.telecomnancy.rpg.TeamManager;
import eu.telecomnancy.rpg.Warrior;
import eu.telecomnancy.rpg.Wizard;
import eu.telecomnancy.rpg.gui.components.CombatResultDialog;
import eu.telecomnancy.rpg.gui.components.TeamCreationDialog;
import eu.telecomnancy.rpg.gui.components.TeamSelectionDialog;
import eu.telecomnancy.rpg.gui.components.TeamView;
import eu.telecomnancy.rpg.gui.controllers.CombatController;
import eu.telecomnancy.rpg.gui.controllers.LogController;
import eu.telecomnancy.rpg.gui.controllers.TeamController;
import eu.telecomnancy.rpg.gui.controllers.UIController;
import eu.telecomnancy.rpg.impl.CombatStateListener;
import eu.telecomnancy.rpg.impl.SimpleCombatManager;
import eu.telecomnancy.rpg.impl.SimpleTeamManager;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.io.File;
import java.util.Collection;

import java.net.URL;

/**
 * Contrôleur principal de l'interface graphique après refactorisation.
 * Coordonne les différents contrôleurs spécialisés.
 */
public class MainController implements CombatStateListener {
    
    private BorderPane mainPane;
    
    // Sous-contrôleurs
    private UIController uiController;
    private LogController logController;
    private TeamController teamController;
    private CombatController combatController;
    
    // Composants UI
    private VBox team1Box;
    private VBox team2Box;
    private VBox combatLogBox;
    private Label combatStatusLabel;
    private ImageView combatImageView;
    
    // Boutons de l'interface
    private Button startCombatButton;
    private Button nextTurnButton;
    private Button stopCombatButton;
    private ScrollPane combatLogScrollPane;
    
    public MainController() {
        initializeUI();
        initializeControllers();
        
        // Mettre à jour l'interface avec les équipes chargées
        Team team1 = teamController.getDefaultTeam1();
        Team team2 = teamController.getDefaultTeam2();
        if (team1 != null && team2 != null) {
            uiController.updateTeamViews(team1, team2);
            combatController.setTeams(team1, team2);
        }
    }
    
    /**
     * Initialise l'interface utilisateur principale.
     */
    private void initializeUI() {
        mainPane = new BorderPane();
        mainPane.setPadding(new Insets(15));
        
        // Titre en haut avec un style amélioré
        VBox headerBox = new VBox(10);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(15));
        headerBox.setBackground(new Background(new BackgroundFill(Color.rgb(70, 130, 180, 0.2), CornerRadii.EMPTY, Insets.EMPTY)));
        
        Label titleLabel = new Label("RPG Game - Battle Arena");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.rgb(50, 50, 120));
        
        Label subtitleLabel = new Label("Heroes vs Monsters");
        subtitleLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
        subtitleLabel.setTextFill(Color.rgb(80, 80, 120));
        
        headerBox.getChildren().addAll(titleLabel, subtitleLabel);
        BorderPane.setAlignment(headerBox, Pos.CENTER);
        mainPane.setTop(headerBox);
        
        // Panneau central avec les équipes et l'image de combat
        HBox teamsContainer = new HBox(20);
        teamsContainer.setAlignment(Pos.CENTER);
        teamsContainer.setPadding(new Insets(15));
        
        // Équipe 1 (Héros)
        VBox team1Container = new VBox(10);
        team1Container.setPadding(new Insets(10));
        team1Container.setBackground(new Background(new BackgroundFill(Color.rgb(230, 240, 255), new CornerRadii(10), Insets.EMPTY)));
        
        Label team1Label = new Label("Heroes");
        team1Label.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        team1Label.setTextFill(Color.rgb(50, 50, 150));
        
        team1Box = new VBox(10);
        team1Box.setPadding(new Insets(10));
        team1Box.setStyle("-fx-background-color: rgba(255, 255, 255, 0.7); -fx-border-color: #5555aa; -fx-border-radius: 5;");
        
        ScrollPane team1ScrollPane = new ScrollPane(team1Box);
        team1ScrollPane.setFitToWidth(true);
        team1ScrollPane.setPrefHeight(400);
        team1ScrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        
        team1Container.getChildren().addAll(team1Label, team1ScrollPane);
        
        // Équipe 2 (Monstres)
        VBox team2Container = new VBox(10);
        team2Container.setPadding(new Insets(10));
        team2Container.setBackground(new Background(new BackgroundFill(Color.rgb(255, 230, 230), new CornerRadii(10), Insets.EMPTY)));
        
        Label team2Label = new Label("Monsters");
        team2Label.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        team2Label.setTextFill(Color.rgb(150, 50, 50));
        
        team2Box = new VBox(10);
        team2Box.setPadding(new Insets(10));
        team2Box.setStyle("-fx-background-color: rgba(255, 255, 255, 0.7); -fx-border-color: #aa5555; -fx-border-radius: 5;");
        
        ScrollPane team2ScrollPane = new ScrollPane(team2Box);
        team2ScrollPane.setFitToWidth(true);
        team2ScrollPane.setPrefHeight(400);
        team2ScrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        
        team2Container.getChildren().addAll(team2Label, team2ScrollPane);
        
        // Ajouter une image de combat au centre
        VBox centerImageContainer = new VBox(10);
        centerImageContainer.setAlignment(Pos.CENTER);
        
        // Charger l'image de combat
        try {
            // Essayer d'abord de charger depuis les ressources
            URL imgUrl = getClass().getResource("/images/quokkavsdragon.png");
            if (imgUrl != null) {
                combatImageView = new ImageView(new Image(imgUrl.toExternalForm()));
            } else {
                System.err.println("Image de combat non trouvée");
            }
            
            // Configurer l'image si elle a été chargée
            if (combatImageView != null) {
                combatImageView.setFitHeight(200);
                combatImageView.setFitWidth(200);
                combatImageView.setPreserveRatio(true);
                centerImageContainer.getChildren().add(combatImageView);
            }
        } catch (Exception e) {
            System.err.println("Erreur lors du chargement de l'image de combat: " + e.getMessage());
        }
        
        // Ajouter un label de statut de combat
        combatStatusLabel = new Label("Combat not started");
        combatStatusLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        combatStatusLabel.setTextFill(Color.GRAY);
        centerImageContainer.getChildren().add(combatStatusLabel);
        
        teamsContainer.getChildren().addAll(team1Container, centerImageContainer, team2Container);
        mainPane.setCenter(teamsContainer);
        
        // Panneau de journal de combat en bas
        VBox logContainer = new VBox(10);
        logContainer.setPadding(new Insets(10));
        logContainer.setBackground(new Background(new BackgroundFill(Color.rgb(240, 240, 240), new CornerRadii(10), Insets.EMPTY)));
        
        Label logLabel = new Label("Combat Log");
        logLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        
        combatLogBox = new VBox(5);
        combatLogBox.setPadding(new Insets(10));
        combatLogBox.setStyle("-fx-background-color: white; -fx-border-color: #aaaaaa; -fx-border-radius: 5;");
        
        combatLogScrollPane = new ScrollPane(combatLogBox);
        combatLogScrollPane.setFitToWidth(true);
        combatLogScrollPane.setPrefHeight(150);
        combatLogScrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        
        logContainer.getChildren().addAll(logLabel, combatLogScrollPane);
        mainPane.setBottom(logContainer);
        
        // Panneau de boutons d'action à droite
        VBox actionsContainer = new VBox(15);
        actionsContainer.setPadding(new Insets(10));
        actionsContainer.setAlignment(Pos.TOP_CENTER);
        actionsContainer.setBackground(new Background(new BackgroundFill(Color.rgb(240, 240, 250), new CornerRadii(10), Insets.EMPTY)));
        
        Label actionsLabel = new Label("Actions");
        actionsLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        
        // Boutons d'action avec style amélioré
        String buttonStyle = "-fx-background-color: #7070c0; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 10 20;";
        String buttonHoverStyle = buttonStyle + "-fx-background-color: #8080d0;";
        
        Button selectTeamsButton = new Button("Select Teams");
        selectTeamsButton.setStyle(buttonStyle);
        selectTeamsButton.setOnMouseEntered(e -> selectTeamsButton.setStyle(buttonHoverStyle));
        selectTeamsButton.setOnMouseExited(e -> selectTeamsButton.setStyle(buttonStyle));
        selectTeamsButton.setMaxWidth(Double.MAX_VALUE);
        selectTeamsButton.setOnAction(e -> teamController.selectTeamsForCombat());
        
        startCombatButton = new Button("Start Combat");
        startCombatButton.setStyle(buttonStyle);
        startCombatButton.setOnMouseEntered(e -> startCombatButton.setStyle(buttonHoverStyle));
        startCombatButton.setOnMouseExited(e -> startCombatButton.setStyle(buttonStyle));
        startCombatButton.setMaxWidth(Double.MAX_VALUE);
        startCombatButton.setOnAction(e -> combatController.startCombat());
        
        nextTurnButton = new Button("Next Turn");
        nextTurnButton.setStyle(buttonStyle);
        nextTurnButton.setOnMouseEntered(e -> nextTurnButton.setStyle(buttonHoverStyle));
        nextTurnButton.setOnMouseExited(e -> nextTurnButton.setStyle(buttonStyle));
        nextTurnButton.setMaxWidth(Double.MAX_VALUE);
        nextTurnButton.setOnAction(e -> combatController.nextTurn());
        
        stopCombatButton = new Button("Stop Combat");
        stopCombatButton.setStyle(buttonStyle);
        stopCombatButton.setOnMouseEntered(e -> stopCombatButton.setStyle(buttonHoverStyle));
        stopCombatButton.setOnMouseExited(e -> stopCombatButton.setStyle(buttonStyle));
        stopCombatButton.setMaxWidth(Double.MAX_VALUE);
        stopCombatButton.setOnAction(e -> combatController.stopCombat());
        
        Button resetButton = new Button("Reset Game");
        resetButton.setStyle(buttonStyle);
        resetButton.setOnMouseEntered(e -> resetButton.setStyle(buttonHoverStyle));
        resetButton.setOnMouseExited(e -> resetButton.setStyle(buttonStyle));
        resetButton.setMaxWidth(Double.MAX_VALUE);
        resetButton.setOnAction(e -> resetGame());
        
        Button createTeamButton = new Button("Create Team");
        createTeamButton.setStyle(buttonStyle);
        createTeamButton.setOnMouseEntered(e -> createTeamButton.setStyle(buttonHoverStyle));
        createTeamButton.setOnMouseExited(e -> createTeamButton.setStyle(buttonStyle));
        createTeamButton.setMaxWidth(Double.MAX_VALUE);
        createTeamButton.setOnAction(e -> teamController.createTeam());
        
        actionsContainer.getChildren().addAll(actionsLabel, createTeamButton, selectTeamsButton, startCombatButton, nextTurnButton, stopCombatButton, resetButton);
        mainPane.setRight(actionsContainer);
        
        // Configurer le redimensionnement des panneaux d'équipe
        team1ScrollPane.prefHeightProperty().bind(teamsContainer.heightProperty().multiply(0.9));
        team2ScrollPane.prefHeightProperty().bind(teamsContainer.heightProperty().multiply(0.9));
    }
    
    /**
     * Initialise les contrôleurs spécialisés.
     */
    private void initializeControllers() {
        // Initialiser les gestionnaires
        TeamManager teamManager = new SimpleTeamManager();
        CombatManager combatManager = new SimpleCombatManager();
        
        // Enregistrer ce contrôleur comme écouteur des changements d'état du combat
        ((SimpleCombatManager) combatManager).addCombatStateListener(this);
        
        // Créer les contrôleurs dans le bon ordre pour éviter les dépendances circulaires
        logController = new LogController(combatLogBox, combatLogScrollPane);
        uiController = new UIController(team1Box, team2Box, combatStatusLabel, combatImageView, 
                                       startCombatButton, nextTurnButton, stopCombatButton);
        teamController = new TeamController(teamManager, logController);
        combatController = new CombatController(combatManager, uiController, logController);
        
        // Configurer les références croisées
        teamController.setCombatController(combatController);
        
        // Charger des données de test
        teamController.loadTestData();
    }
    
    /**
     * Réinitialise le jeu.
     */
    private void resetGame() {
        // Sauvegarder les équipes sélectionnées avant de réinitialiser
        Team savedTeam1 = combatController.getCurrentTeam1();
        Team savedTeam2 = combatController.getCurrentTeam2();
        
        // Arrêter le combat si un combat est en cours
        if (combatController.isCombatInProgress()) {
            combatController.stopCombat();
        }
        
        // Effacer les logs
        logController.clearLog();
        
        // Réinitialiser les équipes existantes
        teamController.resetAllTeams();
        
        // Restaurer les équipes sélectionnées
        if (savedTeam1 != null && savedTeam2 != null) {
            combatController.setTeams(savedTeam1, savedTeam2);
        }
        
        // Mettre à jour l'interface
        uiController.updateCombatStatus("Ready for Battle!", Color.BLACK);
        
        logController.addLogMessage("Game reset! Teams have been restored to full health.");
    }
    
    /**
     * Retourne le panneau principal de l'interface.
     * 
     * @return le panneau principal
     */
    public BorderPane getMainPane() {
        return mainPane;
    }
    
    /**
     * Implémentation de CombatStateListener.onCombatStarted
     * Délègue au CombatController
     */
    @Override
    public void onCombatStarted(Team team1, Team team2) {
        combatController.onCombatStarted(team1, team2);
    }
    
    /**
     * Implémentation de CombatStateListener.onCombatEnded
     * Délègue au CombatController
     */
    @Override
    public void onCombatEnded(Team winner, Team loser) {
        combatController.onCombatEnded(winner, loser);
    }
    
    /**
     * Implémentation de CombatStateListener.onTurnCompleted
     * Délègue au CombatController
     */
    @Override
    public void onTurnCompleted(Team activeTeam, Team opposingTeam) {
        combatController.onTurnCompleted(activeTeam, opposingTeam);
    }
    
    /**
     * Implémentation de CombatStateListener.onCharacterDamaged
     * Délègue au CombatController
     */
    @Override
    public void onCharacterDamaged(String characterName, int damage, int remainingHealth) {
        combatController.onCharacterDamaged(characterName, damage, remainingHealth);
    }
    
    /**
     * Implémentation de CombatStateListener.onCharacterDefeated
     * Délègue au CombatController
     */
    @Override
    public void onCharacterDefeated(String characterName) {
        combatController.onCharacterDefeated(characterName);
    }
}
