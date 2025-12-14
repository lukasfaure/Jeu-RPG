package eu.telecomnancy.rpg.patterns.decorator;

import eu.telecomnancy.rpg.domain.GameCharacter;

/**
 * ArmoredDecorator : réduit les dégâts entrants.
 * Ici on applique une réduction en pourcentage sur les dégâts bruts,
 * puis on délègue au personnage (qui appliquera ensuite ses règles + Strategy).
 */
public class ArmoredDecorator extends CharacterDecorator {

    private final double reductionFactor; // ex: 0.30 = -30%

    public ArmoredDecorator(GameCharacter wrapped) {
        this(wrapped, 0.30);
    }

    public ArmoredDecorator(GameCharacter wrapped, double reductionFactor) {
        super(wrapped);
        if (reductionFactor < 0.0 || reductionFactor > 0.95) {
            throw new IllegalArgumentException("reductionFactor must be between 0 and 0.95");
        }
        this.reductionFactor = reductionFactor;
    }

    @Override
    public void applyDamage(int damage) {
        int reduced = (int) Math.ceil(damage * (1.0 - reductionFactor));
        reduced = Math.max(1, reduced); // au moins 1 dégât si on reçoit une attaque
        wrapped.applyDamage(reduced);
    }

    @Override
    public GameCharacter copy() {
        return new ArmoredDecorator(wrapped.copy(), reductionFactor);
    }
}