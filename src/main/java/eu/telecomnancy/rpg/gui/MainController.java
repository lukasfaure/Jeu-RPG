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
import eu.telecomnancy.rpg.impl.CombatStateListener;
import eu.telecomnancy.rpg.impl.SimpleCombatManager;
import eu.telecomnancy.rpg.impl.SimpleTeamManager;
import javafx.animation.FadeTransition;
import javafx.animation.RotateTransition;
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

/**
 * Contrôleur principal de l'interface graphique.
 * Gère l'affichage des équipes, des personnages et des actions de combat.
 * Implémente CombatStateListener pour réagir aux événements du modèle.
 */
public class MainController implements CombatStateListener {
    
    private BorderPane mainPane;
    private TeamManager teamManager;
    private CombatManager combatManager;
    
    private VBox team1Box;
    private VBox team2Box;
    private VBox combatLogBox;
    private Label combatStatusLabel;
    private ImageView combatImageView;
    
    private Team currentTeam1;
    private Team currentTeam2;
    private boolean combatStarted = false;
    private int turnCount = 0;
    private boolean combatEnded = false;
    
    // Boutons de l'interface
    private Button startCombatButton;
    private Button nextTurnButton;
    private Button stopCombatButton;
    private ScrollPane combatLogScrollPane;
    
    public MainController() {
        initializeUI();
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
            java.net.URL imgUrl = getClass().getResource("/images/quokkavsdragon.png");
            if (imgUrl != null) {
                combatImageView = new ImageView(new Image(imgUrl.toExternalForm()));
            }  else {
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
        selectTeamsButton.setOnAction(e -> selectTeamsForCombat());
        
        startCombatButton = new Button("Start Combat");
        startCombatButton.setStyle(buttonStyle);
        startCombatButton.setOnMouseEntered(e -> startCombatButton.setStyle(buttonHoverStyle));
        startCombatButton.setOnMouseExited(e -> startCombatButton.setStyle(buttonStyle));
        startCombatButton.setMaxWidth(Double.MAX_VALUE);
        startCombatButton.setOnAction(e -> startCombat());
        
        nextTurnButton = new Button("Next Turn");
        nextTurnButton.setStyle(buttonStyle);
        nextTurnButton.setOnMouseEntered(e -> nextTurnButton.setStyle(buttonHoverStyle));
        nextTurnButton.setOnMouseExited(e -> nextTurnButton.setStyle(buttonStyle));
        nextTurnButton.setMaxWidth(Double.MAX_VALUE);
        nextTurnButton.setOnAction(e -> nextTurn());
        
        stopCombatButton = new Button("Stop Combat");
        stopCombatButton.setStyle(buttonStyle);
        stopCombatButton.setOnMouseEntered(e -> stopCombatButton.setStyle(buttonHoverStyle));
        stopCombatButton.setOnMouseExited(e -> stopCombatButton.setStyle(buttonStyle));
        stopCombatButton.setMaxWidth(Double.MAX_VALUE);
        stopCombatButton.setOnAction(e -> stopCombat());
        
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
        createTeamButton.setOnAction(e -> createTeam());
        
        actionsContainer.getChildren().addAll(actionsLabel, createTeamButton, selectTeamsButton, startCombatButton, nextTurnButton, stopCombatButton, resetButton);
        mainPane.setRight(actionsContainer);
        
        // Initialiser les gestionnaires
        teamManager = new SimpleTeamManager();
        combatManager = new SimpleCombatManager();
        
        // Charger des données de test
        loadTestData();
        
        // Configurer l'écouteur d'événements de combat
        ((SimpleCombatManager) combatManager).addCombatListener(new SimpleCombatManager.CombatListener() {
            @Override
            public void onCombatEvent(String message) {
                addCombatLogMessage(message);
                if (message.contains("wins the combat") || message.contains("Combat ended in a draw")) {
                    Platform.runLater(() -> handleCombatEnd(message));
                }
            }
        });
        
        // Enregistrer ce contrôleur comme écouteur des changements d'état du combat
        ((SimpleCombatManager) combatManager).addCombatStateListener(this);
        
        // Configurer le redimensionnement des panneaux d'équipe
        team1ScrollPane.prefHeightProperty().bind(teamsContainer.heightProperty().multiply(0.9));
        team2ScrollPane.prefHeightProperty().bind(teamsContainer.heightProperty().multiply(0.9));
    }
    
    /**
     * Charge des données de test pour démonstration.
     * À remplacer par une implémentation réelle.
     */
    private void loadTestData() {
        // Créer deux équipes de test
        Team heroes   = teamManager.addTeam("Heroes");
        Team monsters = teamManager.addTeam("Monsters");
        Warrior warrior1 = new Warrior("Aragorn");
        Wizard wizard1 = new Wizard("Gandalf");
        Priest priest1 = new Priest("Radagast");
        teamManager.addCharacterToTeam(warrior1, heroes);
        teamManager.addCharacterToTeam(wizard1, heroes);
        teamManager.addCharacterToTeam(priest1, heroes);
        
        // Ajouter des personnages à l'équipe des monstres
        Warrior warrior2 = new Warrior("Troll");
        Warrior warrior3 = new Warrior("Goblin");
        Wizard wizard2 = new Wizard("Dark Mage");
        teamManager.addCharacterToTeam(warrior2, monsters);
        teamManager.addCharacterToTeam(warrior3, monsters);
        teamManager.addCharacterToTeam(wizard2, monsters);
        
        // Mettre à jour l'affichage
        currentTeam1 = heroes;
        currentTeam2 = monsters;
        updateTeamViews();
    }
    
    /**
     * Permet de sélectionner les équipes pour le combat.
     */
    private void selectTeamsForCombat() {
        // Vérifier l'état du combat dans le modèle
        if (combatManager.isCombatInProgress()) {
            // Synchroniser l'état avec le modèle
            combatStarted = true;
            addCombatLogMessage("Combat already in progress! Please finish or reset the current combat.");
            return;
        } else {
            // Synchroniser l'état avec le modèle
            combatStarted = false;
        }
        
        // Vérifier qu'il y a au moins deux équipes
        if (teamManager.getTeams().size() < 2) {
            addCombatLogMessage("Need at least two teams for combat! Please create more teams.");
            return;
        }
        
        // Ouvrir le dialogue de sélection d'équipes
        TeamSelectionDialog dialog = new TeamSelectionDialog(teamManager);
        Team[] selectedTeams = dialog.showAndWait();
        
        if (selectedTeams != null) {
            currentTeam1 = selectedTeams[0];
            currentTeam2 = selectedTeams[1];
            updateTeamViews();
            addCombatLogMessage("Teams selected: " + currentTeam1.getName() + " vs " + currentTeam2.getName());
        }
    }
    
    /**
     * Démarre un nouveau combat entre les équipes sélectionnées.
     */
    private void startCombat() {
        // Vérifier d'abord l'état du combat dans le modèle
        if (combatManager.isCombatInProgress()) {
            addCombatLogMessage("Combat already in progress!");
            return;
        }
        
        // Vérifier que les équipes sont sélectionnées
        if (currentTeam1 == null || currentTeam2 == null) {
            addCombatLogMessage("Please select teams for combat first!");
            return;
        }
        
        // Réinitialiser le compteur de tours
        turnCount = 0;
        
        // Démarrer le combat - les notifications seront envoyées via CombatStateListener
        combatManager.startCombat(currentTeam1, currentTeam2);
        
        // Ajouter une animation pour le début du combat
        if (combatImageView != null) {
            RotateTransition rotateTransition = new RotateTransition(Duration.millis(500), combatImageView);
            rotateTransition.setByAngle(360);
            rotateTransition.setCycleCount(1);
            rotateTransition.play();
        }
    }
    
    /**
     * Arrête le combat en cours.
     */
    private void stopCombat() {
        // Vérifier si un combat est en cours
        if (!combatManager.isCombatInProgress()) {
            addCombatLogMessage("No combat in progress!");
            return;
        }
        
        // Arrêter le combat - cela déclenchera onCombatEnded via le CombatStateListener
        combatManager.stopCombat();
        
        addCombatLogMessage("Combat stopped manually.");
    }
    
    /**
     * Passe au tour suivant du combat.
     */
    private void nextTurn() {
        // Vérifier l'état du combat dans le modèle
        if (!combatManager.isCombatInProgress()) {
            // Si le combat est déjà terminé selon le modèle
            if (combatEnded) {
                addCombatLogMessage("Combat has ended. Please start a new combat.");
            } else {
                addCombatLogMessage("No combat in progress! Click 'Start Combat' first.");
            }
            return;
        }
        
        // Incrémenter le compteur de tours
        turnCount++;
        
        // Passer au tour suivant - les notifications seront envoyées via CombatStateListener
        combatManager.nextTurn();
        
        // Animation de l'image de combat
        if (combatImageView != null) {
            RotateTransition rotateTransition = new RotateTransition(Duration.millis(300), combatImageView);
            rotateTransition.setByAngle(15);
            rotateTransition.setAutoReverse(true);
            rotateTransition.setCycleCount(2);
            rotateTransition.play();
        }
    }
    
    /**
     * Réinitialise le jeu.
     */
    private void resetGame() {
        // Sauvegarder les équipes sélectionnées avant de réinitialiser
        Team savedTeam1 = currentTeam1;
        Team savedTeam2 = currentTeam2;
        
        // Arrêter le combat dans le modèle si un combat est en cours
        // Cela déclenchera onCombatEnded via le CombatStateListener
        if (combatManager.isCombatInProgress()) {
            combatManager.stopCombat();
        } else {
            // Si aucun combat n'est en cours, réinitialiser manuellement l'état
            turnCount = 0;
            combatEnded = false;
        }
        
        // Effacer les affichages
        team1Box.getChildren().clear();
        team2Box.getChildren().clear();
        combatLogBox.getChildren().clear();
        
        // Réinitialiser les équipes existantes (restaurer les points de vie, etc.)
        resetTeams();
        
        // Restaurer les équipes sélectionnées
        currentTeam1 = savedTeam1;
        currentTeam2 = savedTeam2;
        
        // Mettre à jour l'affichage
        updateTeamViews();
        
        // Mettre à jour l'interface
        combatStatusLabel.setText("Ready for Battle!");
        combatStatusLabel.setTextFill(Color.BLACK);
        
        addCombatLogMessage("Game reset! Teams have been restored to full health.");
    }
    
    /**
     * Réinitialise toutes les équipes existantes.
     */
    private void resetTeams() {
        // Parcourir toutes les équipes
        for (Team team : teamManager.getTeams()) {
            // Réinitialiser chaque personnage de l'équipe
            for (GameCharacter character : team.getPlayers()) {
                // Restaurer les points de vie au maximum en fonction du type et du niveau
                character.setHealth(character.getMaxHealth());
            }
        }
    }
    
    /**
     * Ajoute un message au journal de combat.
     * 
     * @param message le message à ajouter
     */
    public void addCombatLogMessage(String message) {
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
     * Met à jour l'affichage des équipes.
     */
    private void updateTeamViews() {
        team1Box.getChildren().clear();
        team2Box.getChildren().clear();
        
        // Afficher les équipes sélectionnées si elles existent
        Collection<Team> teams = teamManager.getTeams();
        
        // Si aucune équipe n'est sélectionnée ou si les équipes sélectionnées n'existent plus
        if (currentTeam1 == null || currentTeam2 == null || !teams.contains(currentTeam1) || !teams.contains(currentTeam2)) {
            // Sélectionner les deux premières équipes disponibles par défaut
            if (teams.size() > 0) {
                // Première équipe
                Team firstTeam = teams.iterator().next();
                currentTeam1 = firstTeam;
                
                // Deuxième équipe (si disponible)
                if (teams.size() > 1) {
                    for (Team team : teams) {
                        if (!team.equals(firstTeam)) {
                            currentTeam2 = team;
                            break;
                        }
                    }
                } else {
                    currentTeam2 = null; // Pas de deuxième équipe disponible
                }
            } else {
                currentTeam1 = null;
                currentTeam2 = null;
            }
        }
        
        // Afficher l'équipe 1 si elle existe
        if (currentTeam1 != null) {
            TeamView teamView1 = new TeamView(currentTeam1);
            team1Box.getChildren().add(teamView1);
        }
        
        // Afficher l'équipe 2 si elle existe
        if (currentTeam2 != null) {
            TeamView teamView2 = new TeamView(currentTeam2);
            team2Box.getChildren().add(teamView2);
        }
    }
    
    /**
     * Crée une nouvelle équipe via un dialogue.
     */
    private void createTeam() {
        TeamCreationDialog dialog = new TeamCreationDialog();
        Team newTeam = dialog.showAndWait();
        
        if (newTeam != null) {
            // Ajouter l'équipe au gestionnaire
            Team team = teamManager.addTeam(newTeam.getName());
            
            // Ajouter les personnages à l'équipe
            for (GameCharacter character : newTeam.getPlayers()) {
                teamManager.addCharacterToTeam(character, team);
            }
            
            // Mettre à jour l'affichage
            updateTeamViews();
            addCombatLogMessage("New team created: " + newTeam.getName() + " with " + newTeam.getPlayers().size() + " characters.");
        }
    }
    
    /**
     * Gère la fin d'un combat en affichant un dialogue de résultat.
     * Cette méthode est appelée par l'ancien système de notification via CombatListener.
     */
    private void handleCombatEnd(String message) {
        // Trouver l'équipe gagnante
        Team winnerTeam = null;
        if (message.contains("wins the combat")) {
            String winnerName = message.substring(0, message.indexOf(" wins"));
            // Trouver l'équipe gagnante parmi toutes les équipes
            for (Team team : teamManager.getTeams()) {
                if (team.getName().equals(winnerName)) {
                    winnerTeam = team;
                    break;
                }
            }
        }
        
        // Afficher le dialogue de résultat uniquement si une équipe a gagné
        if (winnerTeam != null) {
            Team finalWinnerTeam = winnerTeam; // Variable finale pour lambda
            Platform.runLater(() -> {
                CombatResultDialog resultDialog = new CombatResultDialog(finalWinnerTeam, turnCount);
                boolean restart = resultDialog.showAndWait();
                
                if (restart) {
                    // Réinitialiser l'état du combat
                    turnCount = 0;
                    
                    // Réinitialiser les équipes pour un nouveau combat (sans changer les équipes sélectionnées)
                    resetTeams();
                    
                    // Mettre à jour l'affichage des équipes
                    updateTeamViews();
                    
                    // Redémarrer le combat avec les mêmes équipes
                    startCombat();
                }
            });
        }
    }
    
    /**
     * Retourne le panneau principal de l'interface.
     * 
     * @return le panneau principal
     */
    public BorderPane getMainPane() {
        return mainPane;
    }
    
    //----------------------------------------------------------------------
    // Implémentation de l'interface CombatStateListener
    //----------------------------------------------------------------------
    
    @Override
    public void onCombatStarted(Team team1, Team team2) {
        Platform.runLater(() -> {
            // Mettre à jour l'état du combat dans le contrôleur
            combatStarted = true;
            combatEnded = false;
            
            // Mettre à jour l'interface utilisateur
            combatStatusLabel.setText("Combat in Progress!");
            combatStatusLabel.setTextFill(Color.ORANGE);
            
            // Animer le label de statut
            FadeTransition fadeTransition = new FadeTransition(Duration.millis(500), combatStatusLabel);
            fadeTransition.setFromValue(0.5);
            fadeTransition.setToValue(1.0);
            fadeTransition.setCycleCount(2);
            fadeTransition.setAutoReverse(true);
            fadeTransition.play();
            
            // Activer/désactiver les boutons appropriés
            startCombatButton.setDisable(true);
            nextTurnButton.setDisable(false);
            stopCombatButton.setDisable(false);
        });
    }
    
    @Override
    public void onCombatEnded(Team winner, Team loser) {
        Platform.runLater(() -> {
            // Mettre à jour l'état du combat dans le contrôleur
            combatStarted = false;
            combatEnded = true;
            
            // Mettre à jour l'interface utilisateur avec le résultat du combat
            if (winner != null) {
                combatStatusLabel.setText(winner.getName() + " wins the combat!");
                combatStatusLabel.setTextFill(Color.GREEN);
            } else {
                combatStatusLabel.setText("Combat ended without a winner.");
                combatStatusLabel.setTextFill(Color.BLACK);
            }
            
            
            // Activer/désactiver les boutons appropriés
            startCombatButton.setDisable(false);
            nextTurnButton.setDisable(true);
            stopCombatButton.setDisable(true);
            
            // Mettre à jour l'affichage des équipes pour refléter l'état actuel
            updateTeamViews();
        });
    }
    
    @Override
public void onTurnCompleted(Team activeTeam, Team opposingTeam) {
    Platform.runLater(() -> {
        // Mettre à jour l'interface pour refléter la fin d'un tour
        addCombatLogMessage(activeTeam.getName() + " has completed their turn.");
        
        // Mettre à jour l'affichage des équipes pour refléter les changements de santé
        updateTeamViews();
    });
}
    
@Override
public void onCharacterDamaged(String characterName, int damage, int remainingHealth) {
    Platform.runLater(() -> {
        // Ajouter un message au log de combat
        addCombatLogMessage(characterName + " takes " + damage + " damage! " + 
                           remainingHealth + " HP remaining.");
    });
}
    
@Override
public void onCharacterDefeated(String characterName) {
    Platform.runLater(() -> {
        // Ajouter un message au log de combat
        addCombatLogMessage(characterName + " has been defeated!");
    });
}
}
