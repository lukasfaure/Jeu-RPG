package eu.telecomnancy.rpg.gui.controllers;

import eu.telecomnancy.rpg.CombatManager;
import eu.telecomnancy.rpg.Team;
import eu.telecomnancy.rpg.gui.components.CombatResultDialog;
import eu.telecomnancy.rpg.impl.CombatStateListener;
import eu.telecomnancy.rpg.impl.SimpleCombatManager;
import javafx.application.Platform;
import javafx.scene.paint.Color;

/**
 * Contrôleur dédié à la gestion des combats.
 * Responsable de la logique de combat et des interactions avec le CombatManager.
 */
public class CombatController implements CombatStateListener {
    
    private final CombatManager combatManager;
    private final UIController uiController;
    private final LogController logController;
    
    private Team currentTeam1;
    private Team currentTeam2;
    private boolean combatStarted = false;
    private boolean combatEnded = false;
    private int turnCount = 0;
    
    public CombatController(CombatManager combatManager, UIController uiController, LogController logController) {
        this.uiController = uiController;
        this.logController = logController;
        this.combatManager = combatManager;
        
        // Configurer l'écouteur d'événements de combat
        ((SimpleCombatManager) combatManager).addCombatListener(message -> {
            logController.addLogMessage(message);
            if (message.contains("wins the combat") || message.contains("Combat ended in a draw")) {
                Platform.runLater(() -> handleCombatEnd(message));
            }
        });
        
        // Enregistrer ce contrôleur comme écouteur des changements d'état du combat
        ((SimpleCombatManager) combatManager).addCombatStateListener(this);
    }
    
    /**
     * Définit les équipes pour le combat.
     */
    public void setTeams(Team team1, Team team2) {
        this.currentTeam1 = team1;
        this.currentTeam2 = team2;
        uiController.updateTeamViews(team1, team2);
        logController.addLogMessage("Teams selected: " + team1.getName() + " vs " + team2.getName());
    }
    
    /**
     * Vérifie si un combat est en cours.
     */
    public boolean isCombatInProgress() {
        return combatManager.isCombatInProgress();
    }
    
    /**
     * Démarre un nouveau combat entre les équipes sélectionnées.
     */
    public void startCombat() {
        // Vérifier d'abord l'état du combat dans le modèle
        if (combatManager.isCombatInProgress()) {
            logController.addLogMessage("Combat already in progress!");
            return;
        }
        
        // Vérifier que les équipes sont sélectionnées
        if (currentTeam1 == null || currentTeam2 == null) {
            logController.addLogMessage("Please select teams for combat first!");
            return;
        }
        
        // Réinitialiser le compteur de tours
        turnCount = 0;
        
        // Démarrer le combat - les notifications seront envoyées via CombatStateListener
        combatManager.startCombat(currentTeam1, currentTeam2);
        
        // Demander une animation pour le début du combat
        uiController.playCombatStartAnimation();
    }
    
    /**
     * Arrête le combat en cours.
     */
    public void stopCombat() {
        // Vérifier si un combat est en cours
        if (!combatManager.isCombatInProgress()) {
            logController.addLogMessage("No combat in progress!");
            return;
        }
        
        // Arrêter le combat - cela déclenchera onCombatEnded via le CombatStateListener
        combatManager.stopCombat();
        
        logController.addLogMessage("Combat stopped manually.");
    }
    
    /**
     * Passe au tour suivant du combat.
     */
    public void nextTurn() {
        // Vérifier l'état du combat dans le modèle
        if (!combatManager.isCombatInProgress()) {
            // Si le combat est déjà terminé selon le modèle
            if (combatEnded) {
                logController.addLogMessage("Combat has ended. Please start a new combat.");
            } else {
                logController.addLogMessage("No combat in progress! Click 'Start Combat' first.");
            }
            return;
        }
        
        // Incrémenter le compteur de tours
        turnCount++;
        
        // Passer au tour suivant - les notifications seront envoyées via CombatStateListener
        combatManager.nextTurn();
        
        // Demander une animation pour le tour
        uiController.playTurnAnimation();
    }
    
    /**
     * Gère la fin d'un combat en affichant un dialogue de résultat.
     */
    private void handleCombatEnd(String message) {
        // Trouver l'équipe gagnante
        Team winnerTeam = null;
        if (message.contains("wins the combat")) {
            String winnerName = message.substring(0, message.indexOf(" wins"));
            if (currentTeam1 != null && currentTeam1.getName().equals(winnerName)) {
                winnerTeam = currentTeam1;
            } else if (currentTeam2 != null && currentTeam2.getName().equals(winnerName)) {
                winnerTeam = currentTeam2;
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
                    
                    // Réinitialiser les équipes pour un nouveau combat
                    resetTeams();
                    
                    // Mettre à jour l'affichage des équipes
                    uiController.updateTeamViews(currentTeam1, currentTeam2);
                    
                    // Redémarrer le combat avec les mêmes équipes
                    startCombat();
                }
            });
        }
    }
    
    /**
     * Réinitialise les équipes actuelles.
     */
    public void resetTeams() {
        if (currentTeam1 != null) {
            currentTeam1.reset();
        }
        
        if (currentTeam2 != null) {
            currentTeam2.reset();
        }
    }
    
    /**
     * Retourne le nombre de tours effectués.
     */
    public int getTurnCount() {
        return turnCount;
    }
    
    /**
     * Retourne l'équipe 1 actuelle.
     */
    public Team getCurrentTeam1() {
        return currentTeam1;
    }
    
    /**
     * Retourne l'équipe 2 actuelle.
     */
    public Team getCurrentTeam2() {
        return currentTeam2;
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
            uiController.updateCombatStatus("Combat in Progress!", Color.ORANGE);
            uiController.updateButtonStates(true);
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
                uiController.updateCombatStatus(winner.getName() + " wins the combat!", Color.GREEN);
            } else {
                uiController.updateCombatStatus("Combat ended without a winner.", Color.BLACK);
            }
            
            // Mettre à jour les états des boutons
            uiController.updateButtonStates(false);
            
            // Mettre à jour l'affichage des équipes pour refléter l'état actuel
            uiController.updateTeamViews(currentTeam1, currentTeam2);
        });
    }
    
    @Override
    public void onTurnCompleted(Team activeTeam, Team opposingTeam) {
        Platform.runLater(() -> {
            // Mettre à jour l'interface pour refléter la fin d'un tour
            logController.addLogMessage(activeTeam.getName() + " has completed their turn.");
            
            // Mettre à jour l'affichage des équipes pour refléter les changements de santé
            uiController.updateTeamViews(currentTeam1, currentTeam2);
        });
    }
    
    @Override
    public void onCharacterDamaged(String characterName, int damage, int remainingHealth) {
        Platform.runLater(() -> {
            // Ajouter un message au log de combat
            logController.addLogMessage(characterName + " takes " + damage + " damage! " + 
                                      remainingHealth + " HP remaining.");
        });
    }
    
    @Override
    public void onCharacterDefeated(String characterName) {
        Platform.runLater(() -> {
            // Ajouter un message au log de combat
            logController.addLogMessage(characterName + " has been defeated!");
        });
    }
}
