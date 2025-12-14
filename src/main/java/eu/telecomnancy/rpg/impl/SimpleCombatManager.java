package eu.telecomnancy.rpg.impl;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.team.Team;
import eu.telecomnancy.rpg.facade.CombatManager;
import eu.telecomnancy.rpg.patterns.command.AttackCommand;
import eu.telecomnancy.rpg.patterns.command.BuffTeamCommand;
import eu.telecomnancy.rpg.patterns.command.GameInvoker;
import eu.telecomnancy.rpg.patterns.command.HealTeamCommand;
import eu.telecomnancy.rpg.patterns.observer.CharacterObserver;

import java.util.*;

/**
 * Implémentation simple du gestionnaire de combats.
 * TOUTE la logique métier du combat tour par tour est ici.
 *
 * Règles :
 * - Tour joueur = équipe team1 (héros)
 * - 1 action par personnage vivant pendant le tour joueur (attaque OU heal OU buff)
 * - Quand tous les vivants ont agi, le tour IA est déclenché automatiquement
 * - "Next Turn" force le tour IA (fin de tour joueur)
 */
public class SimpleCombatManager implements CombatManager {

    private Team team1;
    private Team team2;

    private boolean combatInProgress;
    private Team winner;
    private Team loser;

    private final Random random = new Random();
    private final GameInvoker invoker = new GameInvoker();

    private final List<CombatListener> listeners = new ArrayList<>();
    private final List<CombatStateListener> stateListeners = new ArrayList<>();

    // Tour joueur : personnages ayant déjà agi dans ce tour
    private final Set<GameCharacter> actedThisTurn = new HashSet<>();

    // Compteur de tours IA joués (utile pour ton dialogue)
    private int turnCount = 0;

    /**
     * Équipe active (celle dont c'est le tour).
     * Par convention : team1 = joueur, team2 = IA.
     */
    private Team activeTeam;

    /**
     * Observer utilisé uniquement pendant un combat.
     * Il sert à relayer l'événement de mort vers les listeners de combat (GUI/tests).
     */
    private final CharacterObserver combatDeathObserver = new CharacterObserver() {
        @Override
        public void onDeath(GameCharacter character) {
            if (character == null) return;
            if (!combatInProgress) return;

            notifyCombatEvent(character.getName() + " has been defeated!");
            notifyCharacterDefeated(character.getName());
        }

        @Override
        public void onLevelUp(GameCharacter character, int oldLevel, int newLevel) {
            // Pas utile ici pour le combat, on ignore.
        }
    };

    public interface CombatListener {
        void onCombatEvent(String message);
    }

    public void addCombatListener(CombatListener listener) {
        if (listener != null) listeners.add(listener);
    }

    public void removeCombatListener(CombatListener listener) {
        listeners.remove(listener);
    }

    public void addCombatStateListener(CombatStateListener listener) {
        if (listener != null) stateListeners.add(listener);
    }

    public void removeCombatStateListener(CombatStateListener listener) {
        stateListeners.remove(listener);
    }

    private void notifyCombatEvent(String message) {
        for (CombatListener listener : listeners) {
            listener.onCombatEvent(message);
        }
    }

    private void notifyCombatStarted(Team team1, Team team2) {
        for (CombatStateListener listener : stateListeners) {
            listener.onCombatStarted(team1, team2);
        }
    }

    private void notifyCombatEnded(Team winner, Team loser) {
        for (CombatStateListener listener : stateListeners) {
            listener.onCombatEnded(winner, loser);
        }
    }

    private void notifyTurnCompleted(Team activeTeam, Team opposingTeam) {
        for (CombatStateListener listener : stateListeners) {
            listener.onTurnCompleted(activeTeam, opposingTeam);
        }
    }

    private void notifyCharacterDamaged(String characterName, int damage, int remainingHealth) {
        for (CombatStateListener listener : stateListeners) {
            listener.onCharacterDamaged(characterName, damage, remainingHealth);
        }
    }

    private void notifyCharacterDefeated(String characterName) {
        for (CombatStateListener listener : stateListeners) {
            listener.onCharacterDefeated(characterName);
        }
    }

    @Override
    public void startCombat(Team team1, Team team2) {
        if (team1 == null || team2 == null) {
            throw new IllegalArgumentException("teams cannot be null");
        }

        this.team1 = team1;
        this.team2 = team2;

        this.combatInProgress = true;
        this.winner = null;
        this.loser = null;

        this.turnCount = 0;
        this.actedThisTurn.clear();

        // Le joueur commence
        this.activeTeam = team1;

        attachCombatObservers();

        // Début du combat = début du premier tour joueur
        tickStates();

        notifyCombatEvent("Combat started between " + team1.getName() + " and " + team2.getName() + "!");
        notifyCombatStarted(team1, team2);
    }

    @Override
    public void stopCombat() {
        combatInProgress = false;
        detachCombatObservers();

        if (winner != null) {
            notifyCombatEvent("Combat ended. " + winner.getName() + " wins!");
        } else {
            notifyCombatEvent("Combat stopped without a winner.");
        }

        notifyCombatEnded(winner, loser);
    }

    @Override
    public boolean isCombatInProgress() {
        return combatInProgress;
    }

    /**
     * API historique : dans ton modèle, "Next Turn" = fin du tour joueur -> tour IA.
     */
    @Override
    public void nextTurn() {
        endPlayerTurn();
    }

    @Override
    public Team getWinner() {
        return winner;
    }

    @Override
    public Team getLoser() {
        return loser;
    }

    @Override
    public Team getTeam1() {
        return team1;
    }

    @Override
    public Team getTeam2() {
        return team2;
    }

    /**
     * Retourne l'équipe dont c'est le tour.
     * (Méthode attendue si ton interface CombatManager la déclare.)
     */
    @Override
    public Team getActiveTeam() {
        return activeTeam;
    }

    // ---------------------------------------------------------------------
    // Actions joueur (VALIDATION ICI, pas GUI)
    // ---------------------------------------------------------------------

    @Override
    public boolean playerAttack(GameCharacter attacker, GameCharacter target) {
        if (!combatInProgress) return false;
        if (activeTeam != team1) {
            notifyCombatEvent("Not player's turn.");
            return false;
        }
        if (!isValidPlayerActor(attacker)) return false;
        if (target == null || target.isDead()) return false;

        if (actedThisTurn.contains(attacker)) {
            notifyCombatEvent(attacker.getName() + " has already acted this turn.");
            return false;
        }

        int damage = attacker.attack() - target.defense();
        if (damage > 0) {
            invoker.add(new AttackCommand(attacker, target, damage));
            invoker.executeAll();
            notifyCombatEvent(attacker.getName() + " deals " + damage + " damage to " + target.getName() + "!");
            notifyCharacterDamaged(target.getName(), damage, target.getHealth());
        } else {
            notifyCombatEvent(target.getName() + " blocks the attack from " + attacker.getName() + "!");
        }

        actedThisTurn.add(attacker);
        checkCombatEnd();
        checkAutoEndPlayerTurn();
        return true;
    }

    @Override
    public boolean playerBuffTeam(GameCharacter caster) {
        if (!combatInProgress) return false;
        if (activeTeam != team1) {
            notifyCombatEvent("Not player's turn.");
            return false;
        }
        if (!isValidPlayerActor(caster)) return false;

        if (actedThisTurn.contains(caster)) {
            notifyCombatEvent(caster.getName() + " has already acted this turn.");
            return false;
        }

        invoker.add(new BuffTeamCommand(team1));
        invoker.executeAll();

        notifyCombatEvent(caster.getName() + " buffs " + team1.getName() + "!");
        actedThisTurn.add(caster);

        checkAutoEndPlayerTurn();
        return true;
    }

    @Override
    public boolean playerHealTeam(GameCharacter caster, int amount) {
        if (!combatInProgress) return false;
        if (activeTeam != team1) {
            notifyCombatEvent("Not player's turn.");
            return false;
        }
        if (amount <= 0) return false;
        if (!isValidPlayerActor(caster)) return false;

        if (actedThisTurn.contains(caster)) {
            notifyCombatEvent(caster.getName() + " has already acted this turn.");
            return false;
        }

        invoker.add(new HealTeamCommand(team1, amount));
        invoker.executeAll();

        notifyCombatEvent(caster.getName() + " heals " + team1.getName() + " for " + amount + "!");
        actedThisTurn.add(caster);

        checkAutoEndPlayerTurn();
        return true;
    }

    @Override
    public void endPlayerTurn() {
        if (!combatInProgress) return;

        // On force uniquement si c'est bien le tour du joueur
        if (activeTeam != team1) {
            notifyCombatEvent("Not player's turn.");
            return;
        }

        // Passage au tour IA
        activeTeam = team2;

        // Début du tour IA
        tickStates();

        // Tour IA
        turnCount++;
        executeTurn(team2, team1);

        // Début du nouveau tour joueur
        tickStates();

        // Nouveau tour joueur
        actedThisTurn.clear();
        activeTeam = team1;

        checkCombatEnd();
    }

    /**
     * Tour IA : chaque monstre vivant attaque une cible vivante au hasard.
     * (Tu peux remplacer par une stratégie d'IA plus tard.)
     */
    @Override
    public void executeTurn(Team attackingTeam, Team defendingTeam) {
        if (!combatInProgress) return;

        notifyCombatEvent(attackingTeam.getName() + " is attacking!");

        for (GameCharacter attacker : attackingTeam.getPlayers()) {
            if (attacker == null || attacker.isDead()) continue;

            GameCharacter target = findRandomLivingTarget(defendingTeam);
            if (target == null) break;

            int damage = attacker.attack() - target.defense();
            if (damage > 0) {
                invoker.add(new AttackCommand(attacker, target, damage));
                invoker.executeAll();
                notifyCombatEvent(attacker.getName() + " deals " + damage + " damage to " + target.getName() + "!");
                notifyCharacterDamaged(target.getName(), damage, target.getHealth());
            } else {
                notifyCombatEvent(target.getName() + " blocks the attack from " + attacker.getName() + "!");
            }

            if (!defendingTeam.hasLivingCharacters()) break;
        }

        notifyCombatEvent(attackingTeam.getName() + " finished their turn.");
        notifyTurnCompleted(attackingTeam, defendingTeam);
    }

    // ---------------------------------------------------------------------
    // Helpers internes
    // ---------------------------------------------------------------------

    // On fait avancer les états (Scared, etc.) au début du tour
    // Ici on le fait seulement pour l'équipe qui joue (activeTeam)
    private void tickStates() {
        if (activeTeam == null) return;

        for (GameCharacter c : activeTeam.getPlayers()) {
            if (c != null && !c.isDead()) {
                c.update();
            }
        }
    }

    private boolean isValidPlayerActor(GameCharacter c) {
        if (c == null || c.isDead()) return false;
        if (team1 == null) return false;
        return team1.getPlayers().contains(c);
    }

    private void checkAutoEndPlayerTurn() {
        if (!combatInProgress) return;
        if (activeTeam != team1) return;

        Collection<GameCharacter> living = team1.getLivingPlayers();
        for (GameCharacter c : living) {
            if (!actedThisTurn.contains(c)) {
                return;
            }
        }

        notifyCombatEvent("All heroes acted — proceeding to enemy turn.");
        endPlayerTurn();
    }

    private void checkCombatEnd() {
        if (!combatInProgress) return;

        boolean team1Alive = team1 != null && team1.hasLivingCharacters();
        boolean team2Alive = team2 != null && team2.hasLivingCharacters();

        if (team1Alive && team2Alive) return;

        winner = team1Alive ? team1 : (team2Alive ? team2 : null);
        loser = (winner == team1) ? team2 : team1;

        combatInProgress = false;
        detachCombatObservers();

        // On "nettoie" l'équipe active
        activeTeam = null;

        if (winner != null) {
            notifyCombatEvent("Combat ended. " + winner.getName() + " wins!");
        } else {
            notifyCombatEvent("Combat ended without a winner.");
        }
        notifyCombatEnded(winner, loser);
    }

    private void attachCombatObservers() {
        for (GameCharacter c : team1.getPlayers()) c.addObserver(combatDeathObserver);
        for (GameCharacter c : team2.getPlayers()) c.addObserver(combatDeathObserver);
    }

    private void detachCombatObservers() {
        if (team1 != null) {
            for (GameCharacter c : team1.getPlayers()) c.removeObserver(combatDeathObserver);
        }
        if (team2 != null) {
            for (GameCharacter c : team2.getPlayers()) c.removeObserver(combatDeathObserver);
        }
    }

    private GameCharacter findRandomLivingTarget(Team team) {
        Collection<GameCharacter> livingCharacters = team.getLivingPlayers();
        if (livingCharacters.isEmpty()) return null;

        List<GameCharacter> livingCharactersList = new ArrayList<>(livingCharacters);
        int randomIndex = random.nextInt(livingCharactersList.size());
        return livingCharactersList.get(randomIndex);
    }

    // Optionnel : expose turnCount si tu l'utilises dans le dialogue
    public int getTurnCount() {
        return turnCount;
    }
}