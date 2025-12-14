package eu.telecomnancy.rpg.gui.controllers;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.team.Team;
import eu.telecomnancy.rpg.facade.CombatManager;
import eu.telecomnancy.rpg.gui.components.CombatResultDialog;
import eu.telecomnancy.rpg.impl.CombatStateListener;
import eu.telecomnancy.rpg.impl.SimpleCombatManager;
import javafx.application.Platform;
import javafx.scene.paint.Color;

/**
 * Contrôleur GUI du combat.
 * Aucune logique de combat ici : on délègue tout au CombatManager.
 */
public class CombatController implements CombatStateListener {

    private final CombatManager combatManager;
    private final UIController uiController;
    private final LogController logController;

    private Team currentTeam1;
    private Team currentTeam2;

    private boolean combatStarted = false;
    private boolean combatEnded = false;

    private GameCharacter selectedAttacker;
    private GameCharacter selectedTarget;

    public CombatController(CombatManager combatManager, UIController uiController, LogController logController) {
        this.uiController = uiController;
        this.logController = logController;
        this.combatManager = combatManager;

        if (combatManager instanceof SimpleCombatManager simple) {
            simple.addCombatListener(message -> Platform.runLater(() -> logController.addLogMessage(message)));
            simple.addCombatStateListener(this);
        }
    }

    public void setTeams(Team team1, Team team2) {
        this.currentTeam1 = team1;
        this.currentTeam2 = team2;
        uiController.updateTeamViews(team1, team2);
        selectedAttacker = null;
        selectedTarget = null;
    }

    public Team getCurrentTeam1() { return currentTeam1; }
    public Team getCurrentTeam2() { return currentTeam2; }

    public boolean isCombatInProgress() {
        return combatManager.isCombatInProgress();
    }

    public void startCombat() {
        if (combatManager.isCombatInProgress()) {
            logController.addLogMessage("Combat already in progress!");
            return;
        }
        if (currentTeam1 == null || currentTeam2 == null) {
            logController.addLogMessage("Please select teams for combat first!");
            return;
        }
        combatManager.startCombat(currentTeam1, currentTeam2);
        uiController.playCombatStartAnimation();
    }

    public void stopCombat() {
        combatManager.stopCombat();
    }

    /**
     * Next Turn = forcer la fin du tour joueur (le manager déclenche l'IA).
     */
    public void nextTurn() {
        if (!combatManager.isCombatInProgress()) {
            logController.addLogMessage("No combat in progress!");
            return;
        }
        combatManager.endPlayerTurn();
        uiController.playTurnAnimation();
        uiController.updateTeamViews(currentTeam1, currentTeam2);
    }

    // Sélections UI
    public void selectAttacker(GameCharacter attacker) {
        selectedAttacker = attacker;
        if (attacker != null) logController.addLogMessage("Attaquant sélectionné : " + attacker.getName());
    }

    public void selectTarget(GameCharacter target) {
        selectedTarget = target;
        if (target != null) logController.addLogMessage("Cible sélectionnée : " + target.getName());
    }

    // Méthodes appelées par les boutons (compat MainController)
    public void playerAttack() {
        if (selectedAttacker == null || selectedTarget == null) {
            logController.addLogMessage("Sélectionnez un attaquant et une cible.");
            return;
        }
        combatManager.playerAttack(selectedAttacker, selectedTarget);
        uiController.updateTeamViews(currentTeam1, currentTeam2);
    }

    public void buffTeam1() {
        if (selectedAttacker == null) {
            logController.addLogMessage("Sélectionnez un héros pour lancer le buff.");
            return;
        }
        combatManager.playerBuffTeam(selectedAttacker);
        uiController.updateTeamViews(currentTeam1, currentTeam2);
    }

    public void healTeam1(int amount) {
        if (selectedAttacker == null) {
            logController.addLogMessage("Sélectionnez un héros pour lancer le heal.");
            return;
        }
        combatManager.playerHealTeam(selectedAttacker, amount);
        uiController.updateTeamViews(currentTeam1, currentTeam2);
    }

    // Boutons monsters : si tu veux les garder, soit tu les rends inutiles, soit tu les interdis.
    // Ici je les laisse en "message" pour éviter toute logique côté GUI.
    public void buffTeam2() {
        logController.addLogMessage("Buff Monsters: non disponible côté joueur (géré par l'IA).");
    }

    public void healTeam2(int amount) {
        logController.addLogMessage("Heal Monsters: non disponible côté joueur (géré par l'IA).");
    }

    public void applySelectedCharacterStrategy(String strategyName) {
        if (selectedAttacker == null) {
            logController.addLogMessage("No attacker selected. Select a character first.");
            return;
        }
        // La stratégie reste une action "UI->domaine" directe (pas une règle de combat)
        // On garde ton comportement.
        // (Ton code de mapping stratégie doit rester identique à ton impl actuelle)
        // Ici, je laisse le CombatController déléguer au domaine.
        switch (strategyName == null ? "" : strategyName.toLowerCase()) {
            case "aggressive" -> selectedAttacker.setStrategy(new eu.telecomnancy.rpg.patterns.strategy.AggressiveStrategy());
            case "defensive" -> selectedAttacker.setStrategy(new eu.telecomnancy.rpg.patterns.strategy.DefensiveStrategy());
            default -> selectedAttacker.setStrategy(new eu.telecomnancy.rpg.patterns.strategy.NeutralStrategy());
        }
        uiController.updateTeamViews(currentTeam1, currentTeam2);
        logController.addLogMessage("Strategy " + strategyName + " applied to " + selectedAttacker.getName());
    }

    // CombatStateListener : UI updates
    @Override
    public void onCombatStarted(Team team1, Team team2) {
        Platform.runLater(() -> {
            combatStarted = true;
            combatEnded = false;
            uiController.updateCombatStatus("Combat in Progress!", Color.ORANGE);
            uiController.updateButtonStates(true);
        });
    }

    @Override
    public void onCombatEnded(Team winner, Team loser) {
        Platform.runLater(() -> {
            combatStarted = false;
            combatEnded = true;

            if (winner != null) {
                uiController.updateCombatStatus(winner.getName() + " wins the combat!", Color.GREEN);
            } else {
                uiController.updateCombatStatus("Combat ended without a winner.", Color.BLACK);
            }

            uiController.updateButtonStates(false);
            uiController.updateTeamViews(currentTeam1, currentTeam2);

            int turnCount = (combatManager instanceof SimpleCombatManager scm) ? scm.getTurnCount() : 0;
            CombatResultDialog resultDialog = new CombatResultDialog(winner, turnCount);
            resultDialog.showAndWait();
        });
    }

    @Override
    public void onTurnCompleted(Team activeTeam, Team opposingTeam) {
        Platform.runLater(() -> uiController.updateTeamViews(currentTeam1, currentTeam2));
    }

    @Override
    public void onCharacterDamaged(String characterName, int damage, int remainingHealth) {
        Platform.runLater(() -> logController.addLogMessage(
                characterName + " takes " + damage + " damage! " + remainingHealth + " HP remaining."
        ));
    }

    @Override
    public void onCharacterDefeated(String characterName) {
        Platform.runLater(() -> logController.addLogMessage(characterName + " has been defeated!"));
    }
}