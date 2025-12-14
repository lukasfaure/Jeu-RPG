package eu.telecomnancy.rpg.patterns.state;

import eu.telecomnancy.rpg.domain.GameCharacter;

/**
 * AliveState
 * ----------
 * État abstrait pour tous les personnages qui sont encore en vie.
 * 
 * Cette classe regroupe tout le comportement commun aux états vivants
 * (attaque, dégâts, soin).
 * Les états concrets (Normal, Wounded, etc.) héritent de cette classe
 * et modifient seulement ce qui change.
 */
public abstract class AliveState implements State {

    // Attaque par défaut d'un personnage vivant
    // Si l'attaquant ou la cible est mort, on ne fait rien
    // Sinon on utilise l'attaque de base
    @Override
    public void onAttack(GameCharacter attacker, GameCharacter target) {
        if (attacker == null || target == null) {
            return;
        }
        if (attacker.isDead() || target.isDead()) {
            return;
        }
        attacker.basicAttack(target);
    }

    // Quand un personnage vivant reçoit des dégâts
    // - on enlève les points de vie
    // - si les PV tombent à 0 -> état Dead
    // - si les PV passent sous 50% -> état Wounded
    @Override
    public void onReceiveDamage(GameCharacter self, int amount) {
        if (self == null || amount <= 0) {
            return;
        }

        self.addHealth(-amount);

        // Transition vers DeadState
        if (self.getHealth() <= 0) {
            self.setState(new DeadState());
            return;
        }

        // Transition vers WoundedState si on passe sous 50% des PV max
        if (self.getHealth() <= self.getMaxHealth() / 2
                && !(this instanceof WoundedState)) {
            self.setState(new WoundedState());
        }
    }

    // Soin pour un personnage vivant
    // - on ajoute des points de vie
    // - si un personnage blessé repasse au-dessus de 50% de PV
    //   il redevient Normal
    @Override
    public void onHeal(GameCharacter self, int amount) {
        if (self == null || amount <= 0) {
            return;
        }

        self.addHealth(amount);

        // Si on est blessé et qu'on repasse au-dessus du seuil → Normal
        if (this instanceof WoundedState
                && self.getHealth() > self.getMaxHealth() / 2) {
            self.setState(new NormalState());
        }
    }

    // Méthode appelée à chaque tour
    // Par défaut, rien ne se passe
    // Certains états peuvent l'utiliser pour des effets spéciaux
    @Override
    public void onUpdate(GameCharacter self) {
        // comportement par défaut : aucun effet par tour
    }
}
