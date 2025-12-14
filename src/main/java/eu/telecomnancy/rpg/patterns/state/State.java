package eu.telecomnancy.rpg.patterns.state;

import eu.telecomnancy.rpg.domain.GameCharacter;

/**
 * State
 * -----
 * Interface du pattern State.
 * Un GameCharacter délègue ses actions à l'état courant.
 */
public interface State {

    // Juste un nom pour debug / tests
    String name();

    // Appelé quand on entre / sort d'un état
    default void onEnter(GameCharacter c) {}
    default void onExit(GameCharacter c) {}

    // Actions principales qui peuvent changer selon l'état
    void onAttack(GameCharacter attacker, GameCharacter target);
    void onReceiveDamage(GameCharacter self, int amount);
    void onHeal(GameCharacter self, int amount);

    // Appelé à chaque tour si on veut gérer des effets temporaires
    default void onUpdate(GameCharacter self) {}

    // Permet de savoir si l'état correspond à "mort" sans utiliser de String
    default boolean isDead() {
        return false;
    }
}