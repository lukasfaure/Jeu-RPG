package eu.telecomnancy.rpg.patterns.decorator;

import eu.telecomnancy.rpg.domain.GameCharacter;

/**
 * InvincibleDecorator : empêche les HP de descendre à 0 si le personnage était vivant.
 * (HP reste au moins à 1)
 */
public class InvincibleDecorator extends CharacterDecorator {

    public InvincibleDecorator(GameCharacter wrapped) {
        super(wrapped);
    }

    @Override
    public void applyDamage(int damage) {
        int before = wrapped.getHealth();
        wrapped.applyDamage(damage);

        // Si le perso était vivant et tombe à 0, on le remonte à 1
        if (before > 0 && wrapped.getHealth() == 0) {
            wrapped.setHealth(1);
        }
    }

    @Override
    public GameCharacter copy() {
        return new InvincibleDecorator(wrapped.copy());
    }
}