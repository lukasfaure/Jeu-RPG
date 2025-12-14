package eu.telecomnancy.rpg.patterns.state;

import eu.telecomnancy.rpg.domain.GameCharacter;

/**
 * NormalState
 * -----------
 * État par défaut d'un personnage vivant.
 * 
 * Le personnage peut attaquer normalement,
 * recevoir des dégâts et être soigné.
 * Les transitions vers WoundedState ou DeadState
 * sont gérées par AliveState.
 */
public class NormalState extends AliveState {

    @Override
    public String name() {
        return "NORMAL";
    }

    @Override
    public void onEnter(GameCharacter c) {
        // Quand un personnage arrive dans l'état normal
        // on ne fait rien de spécial
    }

    @Override
    public void onExit(GameCharacter c) {
        // Rien à faire en quittant l'état normal
    }

    // Les méthodes onAttack, onReceiveDamage, onHeal
    // utilisent directement le comportement défini dans AliveState
}
