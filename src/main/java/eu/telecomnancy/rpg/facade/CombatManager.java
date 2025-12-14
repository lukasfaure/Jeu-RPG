package eu.telecomnancy.rpg.facade;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.team.Team;

/**
 * Façade de gestion du combat tour par tour.
 * La logique des tours et la validation des actions sont centralisées ici.
 */
public interface CombatManager {

    void startCombat(Team team1, Team team2);

    void stopCombat();

    boolean isCombatInProgress();

    Team getWinner();
    Team getLoser();

    Team getTeam1();
    Team getTeam2();

    Team getActiveTeam();
    int getTurnCount();

    void executeTurn(Team attackingTeam, Team defendingTeam);
    // ----- Actions du joueur (1 action par personnage par tour) -----
    boolean playerAttack(GameCharacter attacker, GameCharacter target);

    boolean playerBuffTeam(GameCharacter caster);

    boolean playerHealTeam(GameCharacter caster, int amount);

    /**
     * Fin du tour joueur : force le tour IA même si tous les persos n'ont pas joué.
     */
    void endPlayerTurn();
    void nextTurn();
}