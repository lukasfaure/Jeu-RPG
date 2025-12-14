package eu.telecomnancy.rpg.patterns.state;

import eu.telecomnancy.rpg.domain.GameCharacter;

/**
 * DeadState
 * ---------
 * État quand un personnage est mort.
 * 
 * Idée : un perso mort ne peut plus agir (pas d'attaque, pas d'effet).
 * On garde aussi les PV à 0.
 */
public class DeadState implements State {

    @Override
    public String name() {
        return "DEAD";
    }

    @Override
    public boolean isDead() {
        return true;
    }

    @Override
    public void onEnter(GameCharacter c) {
        // Quand on arrive dans l'état mort, on force les PV à 0
        // (comme ça on évite les valeurs négatives)
        if (c != null) {
            c.setHealth(0);
        }
    }

    @Override
    public void onExit(GameCharacter c) {
        // Normalement on ne sort pas de l'état mort dans ce TP.
        // (Si vous faites une résurrection, vous pouvez gérer ça ailleurs.)
    }

    @Override
    public void onAttack(GameCharacter attacker, GameCharacter target) {
        // Mort = aucune action possible
        // On ne fait rien
    }

    @Override
    public void onReceiveDamage(GameCharacter self, int amount) {
        // Déjà mort : on ignore les dégâts
        // (et on garde les PV à 0)
        if (self != null) {
            self.setHealth(0);
        }
    }

    @Override
    public void onHeal(GameCharacter self, int amount) {
        // Choix simple (souvent attendu au TP) :
        // un perso mort ne peut pas être soigné.
        // 
        // Option alternative si vous voulez un "revive" :
        // - si amount > 0 alors passer à NormalState + remettre des PV
        // Ici on reste strict : pas de résurrection.
    }

    @Override
    public void onUpdate(GameCharacter self) {
        // À chaque tour, rien ne se passe pour un perso mort
    }
}
