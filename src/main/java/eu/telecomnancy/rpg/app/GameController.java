package eu.telecomnancy.rpg.app;

import java.util.Objects;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.team.Team;
import eu.telecomnancy.rpg.facade.CombatManager;
import eu.telecomnancy.rpg.facade.TeamManager;
import eu.telecomnancy.rpg.impl.SimpleCombatManager;
import eu.telecomnancy.rpg.impl.SimpleTeamManager;

/**
 * Façade applicative : orchestration haut niveau (GUI -> services).
 */
public class GameController {

    private final TeamManager teamManager;
    private final CombatManager combatManager;

    public GameController() {
        this(new SimpleTeamManager(), new SimpleCombatManager());
    }

    public GameController(TeamManager teamManager, CombatManager combatManager) {
        this.teamManager = Objects.requireNonNull(teamManager);
        this.combatManager = Objects.requireNonNull(combatManager);
    }

    public TeamManager getTeamManager() {
        return teamManager;
    }

    public CombatManager getCombatManager() {
        return combatManager;
    }

    public void startCombat(Team team1, Team team2) {
        combatManager.startCombat(team1, team2);
    }

    public void stopCombat() {
        combatManager.stopCombat();
    }

    public boolean isCombatInProgress() {
        return combatManager.isCombatInProgress();
    }

    // Helpers pour la GUI (délégation)
    public boolean playerAttack(GameCharacter attacker, GameCharacter target) {
        return combatManager.playerAttack(attacker, target);
    }

    public boolean playerBuffTeam(GameCharacter caster) {
        return combatManager.playerBuffTeam(caster);
    }

    public boolean playerHealTeam(GameCharacter caster, int amount) {
        return combatManager.playerHealTeam(caster, amount);
    }

    public void endPlayerTurn() {
        combatManager.endPlayerTurn();
    }
}