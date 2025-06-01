package eu.telecomnancy.rpg.impl;

import eu.telecomnancy.rpg.CombatManager;
import eu.telecomnancy.rpg.GameCharacter;
import eu.telecomnancy.rpg.Team;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;

/**
 * Implémentation simple du gestionnaire de combats.
 */
public class SimpleCombatManager implements CombatManager {
    
    private Team team1;
    private Team team2;
    private boolean combatInProgress;
    private Team winner;
    private Team loser;
    private Random random;
    private List<CombatListener> listeners;
    private List<CombatStateListener> stateListeners;
    
    /**
     * Interface pour écouter les événements de combat.
     */
    public interface CombatListener {
        void onCombatEvent(String message);
    }
    
    public SimpleCombatManager() {
        random = new Random();
        listeners = new ArrayList<>();
        stateListeners = new ArrayList<>();
    }
    
    /**
     * Ajoute un écouteur d'événements de combat.
     * 
     * @param listener l'écouteur à ajouter
     */
    public void addCombatListener(CombatListener listener) {
        listeners.add(listener);
    }
    
    /**
     * Retire un écouteur d'événements de combat.
     * 
     * @param listener l'écouteur à retirer
     */
    public void removeCombatListener(CombatListener listener) {
        listeners.remove(listener);
    }
    
    /**
     * Ajoute un écouteur d'événements d'état du combat.
     * 
     * @param listener l'écouteur à ajouter
     */
    public void addCombatStateListener(CombatStateListener listener) {
        stateListeners.add(listener);
    }
    
    /**
     * Retire un écouteur d'événements d'état du combat.
     * 
     * @param listener l'écouteur à retirer
     */
    public void removeCombatStateListener(CombatStateListener listener) {
        stateListeners.remove(listener);
    }
    
    /**
     * Notifie tous les écouteurs d'un événement de combat.
     * 
     * @param message le message de l'événement
     */
    private void notifyCombatEvent(String message) {
        for (CombatListener listener : listeners) {
            listener.onCombatEvent(message);
        }
    }
    
    /**
     * Notifie tous les écouteurs du début d'un combat.
     * 
     * @param team1 la première équipe
     * @param team2 la deuxième équipe
     */
    private void notifyCombatStarted(Team team1, Team team2) {
        for (CombatStateListener listener : stateListeners) {
            listener.onCombatStarted(team1, team2);
        }
    }
    
    /**
     * Notifie tous les écouteurs de la fin d'un combat.
     * 
     * @param winner l'équipe gagnante
     * @param loser l'équipe perdante
     */
    private void notifyCombatEnded(Team winner, Team loser) {
        for (CombatStateListener listener : stateListeners) {
            listener.onCombatEnded(winner, loser);
        }
    }
    
    /**
     * Notifie tous les écouteurs de la fin d'un tour.
     * 
     * @param activeTeam l'équipe qui vient de jouer
     * @param opposingTeam l'équipe adverse
     */
    private void notifyTurnCompleted(Team activeTeam, Team opposingTeam) {
        for (CombatStateListener listener : stateListeners) {
            listener.onTurnCompleted(activeTeam, opposingTeam);
        }
    }
    
    /**
     * Notifie tous les écouteurs qu'un personnage a subi des dégâts.
     * 
     * @param characterName le nom du personnage
     * @param damage les dégâts infligés
     * @param remainingHealth la vie restante
     */
    private void notifyCharacterDamaged(String characterName, int damage, int remainingHealth) {
        for (CombatStateListener listener : stateListeners) {
            listener.onCharacterDamaged(characterName, damage, remainingHealth);
        }
    }
    
    /**
     * Notifie tous les écouteurs qu'un personnage a été vaincu.
     * 
     * @param characterName le nom du personnage vaincu
     */
    private void notifyCharacterDefeated(String characterName) {
        for (CombatStateListener listener : stateListeners) {
            listener.onCharacterDefeated(characterName);
        }
    }
    
    @Override
    public void startCombat(Team team1, Team team2) {
        this.team1 = team1;
        this.team2 = team2;
        this.combatInProgress = true;
        this.winner = null;
        this.loser = null;
        
        notifyCombatEvent("Combat started between " + team1.getName() + " and " + team2.getName() + "!");
        notifyCombatStarted(team1, team2);
    }
    
    @Override
    public void stopCombat() {
        this.combatInProgress = false;
        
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
    
    @Override
    public void nextTurn() {
        if (!combatInProgress) {
            notifyCombatEvent("No combat in progress!");
            return;
        }
        
        // Exécuter le tour de l'équipe 1 contre l'équipe 2
        executeTurn(team1, team2);
        
        // Vérifier si l'équipe 2 est vaincue après l'attaque de l'équipe 1
        if (!team2.hasLivingCharacters()) {
            // L'équipe 2 est vaincue, l'équipe 1 gagne
            winner = team1;
            loser = team2;
            combatInProgress = false;
            notifyCombatEvent(team1.getName() + " wins the combat!");
            notifyCombatEnded(winner, loser);
            return; // Fin du combat, pas besoin de continuer
        }
        
        // Exécuter le tour de l'équipe 2 contre l'équipe 1
        executeTurn(team2, team1);
        
        // Vérifier si l'équipe 1 est vaincue après l'attaque de l'équipe 2
        if (!team1.hasLivingCharacters()) {
            // L'équipe 1 est vaincue, l'équipe 2 gagne
            winner = team2;
            loser = team1;
            combatInProgress = false;
            notifyCombatEvent(team2.getName() + " wins the combat!");
            notifyCombatEnded(winner, loser);
        } else {
            // Le combat continue, notifier la fin du tour
            notifyCombatEvent("Turn completed. Both teams have played. Next turn starting...");
            notifyTurnCompleted(team1, team2);
            notifyTurnCompleted(team2, team1);
        }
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
    
    @Override
    public void executeTurn(Team attackingTeam, Team defendingTeam) {
        notifyCombatEvent(attackingTeam.getName() + " is attacking!");
        
        // Pour chaque personnage vivant de l'équipe attaquante
        for (GameCharacter attacker : attackingTeam.getPlayers()) {
            if (attacker.isDead()) {
                continue; // Ignorer les personnages morts
            }
            
            // Trouver une cible vivante dans l'équipe défensive
            GameCharacter target = findRandomLivingTarget(defendingTeam);
            if (target == null) {
                break; // Pas de cible vivante, fin du tour
            }
            
            // Appliquer les dégâts à la cible
            int damage = attacker.attack() - target.defense();
            if (damage > 0) {
                target.applyDamage(damage);
                notifyCombatEvent(attacker.getName() + " deals " + damage + " damage to " + target.getName() + "!");
                notifyCharacterDamaged(target.getName(), damage, target.getHealth());
                
                // Vérifier si la cible est vaincue
                if (target.isDead()) {
                    notifyCombatEvent(target.getName() + " has been defeated!");
                    notifyCharacterDefeated(target.getName());
                    // Ne pas supprimer le personnage mort de l'équipe
                    // defendingTeam.removePlayer(target);
                }
            } else {
                notifyCombatEvent(target.getName() + " blocks the attack from " + attacker.getName() + "!");
            }
        }
        
        notifyCombatEvent(attackingTeam.getName() + " finished their turn.");
    }
    
    /**
     * Trouve une cible vivante aléatoire dans l'équipe défensive.
     * 
     * @param team l'équipe dans laquelle chercher
     * @return un personnage vivant aléatoire, ou null si aucun n'est vivant
     */
    private GameCharacter findRandomLivingTarget(Team team) {
        Collection<GameCharacter> livingCharacters = team.getLivingPlayers();
        
        if (livingCharacters.isEmpty()) {
            return null;
        }
        
        // Convertir la collection en liste pour pouvoir accéder par index
        List<GameCharacter> livingCharactersList = new ArrayList<>(livingCharacters);
        int randomIndex = random.nextInt(livingCharactersList.size());
        return livingCharactersList.get(randomIndex);
    }
}
