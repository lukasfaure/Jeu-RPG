package eu.telecomnancy.rpg.gui;

import eu.telecomnancy.rpg.domain.team.Team;
import eu.telecomnancy.rpg.facade.CombatManager;
import eu.telecomnancy.rpg.facade.TeamManager;
import eu.telecomnancy.rpg.gui.controllers.CombatController;
import eu.telecomnancy.rpg.gui.controllers.LogController;
import eu.telecomnancy.rpg.gui.controllers.TeamController;
import eu.telecomnancy.rpg.gui.controllers.UIController;
import eu.telecomnancy.rpg.impl.SimpleCombatManager;
import eu.telecomnancy.rpg.impl.SimpleTeamManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.net.URL;

/**
 * Contrôleur principal de l'interface graphique.
 * Coordonne les différents contrôleurs spécialisés.
 *
 * Note : ce contrôleur ne reçoit pas directement les événements de combat.
 * C'est CombatController qui écoute le CombatManager et met à jour l'UI.
 */
public class MainController {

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
    private Button attackButton;

    // Actions "manuelles" pendant un combat (option A)
    private Button buffTeam1Button;
    private Button healTeam1Button;
    private Button buffTeam2Button;
    private Button healTeam2Button;
    private ComboBox<String> strategyComboBox;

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

        // Image de combat + statut au centre
        VBox centerImageContainer = new VBox(10);
        centerImageContainer.setAlignment(Pos.CENTER);

        try {
            URL imgUrl = getClass().getResource("/images/quokkavsdragon.png");
            if (imgUrl != null) {
                combatImageView = new ImageView(new Image(imgUrl.toExternalForm()));
                combatImageView.setFitHeight(200);
                combatImageView.setFitWidth(200);
                combatImageView.setPreserveRatio(true);
                centerImageContainer.getChildren().add(combatImageView);
            }
        } catch (Exception e) {
            System.err.println("Image non chargée: " + e.getMessage());
        }

        combatStatusLabel = new Label("Combat not started");
        combatStatusLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        combatStatusLabel.setTextFill(Color.GRAY);
        centerImageContainer.getChildren().add(combatStatusLabel);

        teamsContainer.getChildren().addAll(team1Container, centerImageContainer, team2Container);
        mainPane.setCenter(teamsContainer);

        // Logs en bas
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

        // Colonne d'actions à droite
        VBox actionsContainer = new VBox(15);
        actionsContainer.setPadding(new Insets(10));
        actionsContainer.setAlignment(Pos.TOP_CENTER);
        actionsContainer.setBackground(new Background(new BackgroundFill(Color.rgb(240, 240, 250), new CornerRadii(10), Insets.EMPTY)));

        Label actionsLabel = new Label("Actions");
        actionsLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        String buttonStyle = "-fx-background-color: #7070c0; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 10 20;";
        String buttonHoverStyle = buttonStyle + "-fx-background-color: #8080d0;";

        Button selectTeamsButton = createStyledButton("Select Teams", buttonStyle, buttonHoverStyle);
        selectTeamsButton.setOnAction(e -> teamController.selectTeamsForCombat());

        startCombatButton = createStyledButton("Start Combat", buttonStyle, buttonHoverStyle);
        startCombatButton.setOnAction(e -> combatController.startCombat());

        nextTurnButton = createStyledButton("Next Turn", buttonStyle, buttonHoverStyle);
        nextTurnButton.setOnAction(e -> combatController.nextTurn());

        stopCombatButton = createStyledButton("Stop Combat", buttonStyle, buttonHoverStyle);
        stopCombatButton.setOnAction(e -> combatController.stopCombat());

        attackButton = createStyledButton("Attack", buttonStyle, buttonHoverStyle);
        attackButton.setOnAction(e -> combatController.playerAttack());

        buffTeam1Button = createStyledButton("Buff Heroes", buttonStyle, buttonHoverStyle);
        buffTeam1Button.setOnAction(e -> combatController.buffTeam1());

        healTeam1Button = createStyledButton("Heal Heroes", buttonStyle, buttonHoverStyle);
        healTeam1Button.setOnAction(e -> combatController.healTeam1(25));

        buffTeam2Button = createStyledButton("Buff Monsters", buttonStyle, buttonHoverStyle);
        buffTeam2Button.setOnAction(e -> combatController.buffTeam2());

        healTeam2Button = createStyledButton("Heal Monsters", buttonStyle, buttonHoverStyle);
        healTeam2Button.setOnAction(e -> combatController.healTeam2(25));

        strategyComboBox = new ComboBox<>();
        strategyComboBox.getItems().addAll("Neutral", "Aggressive", "Defensive");
        strategyComboBox.setValue("Neutral");
        strategyComboBox.setOnAction(e -> combatController.applySelectedCharacterStrategy(strategyComboBox.getValue()));

        Button resetButton = createStyledButton("Reset Game", buttonStyle, buttonHoverStyle);
        resetButton.setOnAction(e -> resetGame());

        Button createTeamButton = createStyledButton("Create Team", buttonStyle, buttonHoverStyle);
        createTeamButton.setOnAction(e -> teamController.createTeam());

        Separator separator = new Separator();

        actionsContainer.getChildren().addAll(
                actionsLabel,
                createTeamButton,
                selectTeamsButton,
                startCombatButton,
                nextTurnButton,
                stopCombatButton,
                separator,
                buffTeam1Button,
                healTeam1Button,
                buffTeam2Button,
                healTeam2Button,
                attackButton,
                strategyComboBox,
                resetButton
        );

        actionsContainer.setMaxWidth(Double.MAX_VALUE);
        ScrollPane actionsScrollPane = new ScrollPane(actionsContainer);
        actionsScrollPane.setFitToWidth(true);
        actionsScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        actionsScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        actionsScrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        actionsScrollPane.setPrefViewportWidth(240);
        actionsScrollPane.setPrefWidth(240);
        actionsScrollPane.setMinWidth(200);

        if (mainPane.getCenter() instanceof HBox) {
            HBox teams = (HBox) mainPane.getCenter();
            if (teams.getChildren().size() >= 3) {
                HBox.setHgrow(teams.getChildren().get(0), Priority.ALWAYS);
                HBox.setHgrow(teams.getChildren().get(1), Priority.NEVER);
                HBox.setHgrow(teams.getChildren().get(2), Priority.ALWAYS);
            }
        }

        mainPane.setRight(actionsScrollPane);

        team1ScrollPane.prefHeightProperty().bind(teamsContainer.heightProperty().multiply(0.9));
        team2ScrollPane.prefHeightProperty().bind(teamsContainer.heightProperty().multiply(0.9));
    }

    private Button createStyledButton(String text, String style, String hoverStyle) {
        Button btn = new Button(text);
        btn.setStyle(style);
        btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(style));
        btn.setMaxWidth(Double.MAX_VALUE);
        return btn;
    }

    /**
     * Initialise les contrôleurs spécialisés.
     */
    private void initializeControllers() {
        // Initialiser les gestionnaires
        TeamManager teamManager = new SimpleTeamManager();
        CombatManager combatManager = new SimpleCombatManager();

        // Créer les contrôleurs dans le bon ordre
        logController = new LogController(combatLogBox, combatLogScrollPane);

        uiController = new UIController(
                team1Box, team2Box, combatStatusLabel, combatImageView,
                startCombatButton, nextTurnButton, stopCombatButton,
                buffTeam1Button, healTeam1Button, buffTeam2Button, healTeam2Button
        );

        teamController = new TeamController(teamManager, logController);
        combatController = new CombatController(combatManager, uiController, logController);

        // Références croisées
        teamController.setCombatController(combatController);

        // Handler de clic sur les personnages (sélection attaquant/cible)
        uiController.setOnCharacterClicked(character -> {
            Team t1 = combatController.getCurrentTeam1();
            Team t2 = combatController.getCurrentTeam2();
            if (t1 != null && t1.getPlayers().contains(character)) {
                combatController.selectAttacker(character);
            } else if (t2 != null && t2.getPlayers().contains(character)) {
                combatController.selectTarget(character);
            } else {
                combatController.selectAttacker(character);
            }
        });

        // Charger des données de test
        teamController.loadTestData();

        // Initialiser l'état des boutons
        uiController.updateButtonStates(false);
    }

    /**
     * Réinitialise le jeu.
     */
    private void resetGame() {
        Team savedTeam1 = combatController.getCurrentTeam1();
        Team savedTeam2 = combatController.getCurrentTeam2();

        if (combatController.isCombatInProgress()) {
            combatController.stopCombat();
        }

        logController.clearLog();
        teamController.resetAllTeams();

        if (savedTeam1 != null && savedTeam2 != null) {
            combatController.setTeams(savedTeam1, savedTeam2);
        }

        uiController.updateCombatStatus("Ready for Battle!", Color.BLACK);
        logController.addLogMessage("Game reset! Teams have been restored to full health.");
    }

    public BorderPane getMainPane() {
        return mainPane;
    }
}