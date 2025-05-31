package eu.telecomnancy.rpg.impl;

import eu.telecomnancy.rpg.CombatManager;
import eu.telecomnancy.rpg.GameCharacter;
import eu.telecomnancy.rpg.Team;

import java.util.ArrayList;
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
    
    /**
     * Interface pour écouter les événements de combat.
     */
    public interface CombatListener {
        void onCombatEvent(String message);
    }
    
    public SimpleCombatManager() {
        random = new Random();
        listeners = new ArrayList<>();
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
     * Notifie tous les écouteurs d'un événement de combat.
     * 
     * @param message le message de l'événement
     */
    private void notifyCombatEvent(String message) {
        for (CombatListener listener : listeners) {
            listener.onCombatEvent(message);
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
    }
    
    @Override
    public void stopCombat() {
        this.combatInProgress = false;
        
        if (winner != null) {
            notifyCombatEvent("Combat ended. " + winner.getName() + " wins!");
        } else {
            notifyCombatEvent("Combat stopped without a winner.");
        }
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
        
        // Vérifier si l'équipe 2 a encore des personnages vivants
        if (!hasLivingCharacters(team2)) {
            winner = team1;
            loser = team2;
            stopCombat();
            return;
        }
        
        // Exécuter le tour de l'équipe 2 contre l'équipe 1
        executeTurn(team2, team1);
        
        // Vérifier si l'équipe 1 a encore des personnages vivants
        if (!hasLivingCharacters(team1)) {
            winner = team2;
            loser = team1;
            stopCombat();
        }
    }
    
    /**
     * Vérifie si une équipe a encore des personnages vivants.
     * 
     * @param team l'équipe à vérifier
     * @return true si l'équipe a des personnages vivants, false sinon
     */
    private boolean hasLivingCharacters(Team team) {
        for (GameCharacter character : team.getPlayers()) {
            if (character.getHealth() > 0) {
                return true;
            }
        }
        return false;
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
            if (attacker.getHealth() <= 0) {
                continue; // Ignorer les personnages morts
            }
            
            // Trouver une cible vivante dans l'équipe défensive
            GameCharacter target = findRandomLivingTarget(defendingTeam);
            if (target == null) {
                break; // Pas de cible vivante, fin du tour
            }
            
            // Calculer l'attaque et la défense
            int attackValue = attacker.attack();
            int defenseValue = target.defense();
            
            // Calculer les dégâts
            int damageValue = Math.max(0, attackValue - defenseValue);
            
            // Appliquer les dégâts
            target.applyDamage(damageValue);
            
            notifyCombatEvent(attacker.getName() + " attacks " + target.getName() + 
                    " for " + damageValue + " damage! " + target.getName() + 
                    " has " + target.getHealth() + " HP left.");
            
            // Vérifier si la cible est morte
            if (target.getHealth() <= 0) {
                notifyCombatEvent(target.getName() + " has been defeated!");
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
        List<GameCharacter> livingCharacters = new ArrayList<>();
        
        for (GameCharacter character : team.getPlayers()) {
            if (character.getHealth() > 0) {
                livingCharacters.add(character);
            }
        }
        
        if (livingCharacters.isEmpty()) {
            return null;
        }
        
        return livingCharacters.get(random.nextInt(livingCharacters.size()));
    }
}
