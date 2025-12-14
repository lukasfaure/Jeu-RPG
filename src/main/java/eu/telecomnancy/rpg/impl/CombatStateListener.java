package eu.telecomnancy.rpg.impl;

import eu.telecomnancy.rpg.domain.team.Team;

/**
 * Interface pour écouter les changements d'état du combat.
 * Cette interface permet aux vues d'être notifiées automatiquement
 * lorsque l'état du combat change dans le modèle.
 */
public interface CombatStateListener {
    
    /**
     * Appelé lorsqu'un combat commence.
     * 
     * @param team1 la première équipe
     * @param team2 la deuxième équipe
     */
    void onCombatStarted(Team team1, Team team2);
    
    /**
     * Appelé lorsqu'un combat se termine.
     * 
     * @param winner l'équipe gagnante (peut être null si match nul)
     * @param loser l'équipe perdante (peut être null si match nul)
     */
    void onCombatEnded(Team winner, Team loser);
    
    /**
     * Appelé lorsqu'un tour de combat est terminé.
     * 
     * @param activeTeam l'équipe qui vient de jouer
     * @param opposingTeam l'équipe adverse
     */
    void onTurnCompleted(Team activeTeam, Team opposingTeam);
    
    /**
     * Appelé lorsqu'un personnage subit des dégâts.
     * 
     * @param character le personnage qui a subi des dégâts
     * @param damage la quantité de dégâts infligés
     * @param remainingHealth la vie restante du personnage
     */
    void onCharacterDamaged(String characterName, int damage, int remainingHealth);
    
    /**
     * Appelé lorsqu'un personnage est vaincu.
     * 
     * @param character le personnage vaincu
     */
    void onCharacterDefeated(String characterName);
}
