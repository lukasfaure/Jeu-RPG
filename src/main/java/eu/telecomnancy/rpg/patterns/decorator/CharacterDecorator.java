package eu.telecomnancy.rpg.patterns.decorator;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.patterns.observer.CharacterObserver;
import eu.telecomnancy.rpg.patterns.strategy.CombatStrategy;
import eu.telecomnancy.rpg.patterns.visitor.CharacterVisitor;

public abstract class CharacterDecorator extends GameCharacter {

    /**
     * IMPORTANT (Prototype + Decorator):
     * Each concrete decorator MUST override {@link #copy()} and re-wrap a deep copy of {@code wrapped}
     * (e.g., {@code return new ArmoredDecorator(wrapped.copy(), factor);}).
     * Otherwise, copying would drop the decoration chain.
     */

    protected final GameCharacter wrapped;

    protected CharacterDecorator(GameCharacter wrapped) {
        super(requireNonNull(wrapped).getName());
        this.wrapped = wrapped;
    }

    private static GameCharacter requireNonNull(GameCharacter wrapped) {
        if (wrapped == null) {
            throw new IllegalArgumentException("wrapped character cannot be null");
        }
        return wrapped;
    }

    /** Permet d’enlever une couche de décoration (utile plus tard dans la Facade). */
    public GameCharacter getWrapped() {
        return wrapped;
    }

    // ----- Délégations "générales" -----

    @Override
    public int attack() {
        return wrapped.attack();
    }

    @Override
    public int defense() {
        return wrapped.defense();
    }

    @Override
    public int damage(int damage) {
        return wrapped.damage(damage);
    }

    @Override
    public void accept(CharacterVisitor visitor) {
        // Simple et compatible : le visitor visite le personnage réel
        wrapped.accept(visitor);
    }

    // ----- Délégations d’état (HP/Level/XP/Strategy/Observer etc.) -----
    // On délègue pour rester cohérent : un décorateur ne duplique pas l’état.

    @Override
    public int getHealth() {
        return wrapped.getHealth();
    }

    @Override
    public void setHealth(int health) {
        wrapped.setHealth(health);
    }

    @Override
    public int getLevel() {
        return wrapped.getLevel();
    }

    @Override
    public void setLevel(int level) {
        wrapped.setLevel(level);
    }

    @Override
    public int getExperiencePoints() {
        return wrapped.getExperiencePoints();
    }

    @Override
    public void setExperiencePoints(int xp) {
        wrapped.setExperiencePoints(xp);
    }

    @Override
    public void setStrategy(CombatStrategy strategy) {
        wrapped.setStrategy(strategy);
    }

    @Override
    public void addObserver(CharacterObserver observer) {
        wrapped.addObserver(observer);
    }

    @Override
    public void removeObserver(CharacterObserver observer) {
        wrapped.removeObserver(observer);
    }

    @Override
    public void heal(int amount) {
        wrapped.heal(amount);
    }

    @Override
    public void reset() {
        wrapped.reset();
    }

    
}