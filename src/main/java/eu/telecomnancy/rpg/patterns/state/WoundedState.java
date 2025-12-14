package eu.telecomnancy.rpg.patterns.state;

import eu.telecomnancy.rpg.domain.GameCharacter;

/**
 * WoundedState
 * -----------
 * État quand un personnage est blessé.
 * 
 * Le personnage est encore vivant mais affaibli :
 * - il attaque moins fort
 * - il peut mourir s'il prend trop de dégâts
 * - il peut redevenir Normal s'il est suffisamment soigné
 */
public class WoundedState extends AliveState {

    @Override
    public String name() {
        return "WOUNDED";
    }

    @Override
    public void onEnter(GameCharacter c) {
        // Quand le personnage devient blessé
        // on ne fait rien de spécial ici
    }

    @Override
    public void onExit(GameCharacter c) {
        // Quand le personnage quitte l'état blessé
        // rien de spécial à faire
    }

    @Override
    public void onAttack(GameCharacter attacker, GameCharacter target) {
        // Un personnage blessé attaque moins fort
        // On laisse une chance d'attaque, mais affaiblie

        if (attacker == null || target == null) {
            return;
        }

        if (attacker.isDead() || target.isDead()) {
            return;
        }

        // Attaque affaiblie : on fait l'attaque normale
        // mais avec une chance de rater
        if (Math.random() < 0.3) {
            // 30% de chance de rater l'attaque
            return;
        }

        // Sinon on attaque normalement
        attacker.basicAttack(target);
    }

    // Les méthodes onReceiveDamage et onHeal
    // sont héritées de AliveState :
    // - dégâts -> possible transition vers Dead
    // - soin -> possible retour à Normal
}
