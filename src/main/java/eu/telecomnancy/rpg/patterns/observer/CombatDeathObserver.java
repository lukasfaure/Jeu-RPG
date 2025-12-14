package eu.telecomnancy.rpg.patterns.observer;

import eu.telecomnancy.rpg.domain.GameCharacter;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Observer dédié au combat : quand un personnage meurt, on déclenche un callback.
 */
public class CombatDeathObserver implements CharacterObserver {

    private final Consumer<GameCharacter> onDeathCallback;

    public CombatDeathObserver(Consumer<GameCharacter> onDeathCallback) {
        this.onDeathCallback = Objects.requireNonNull(onDeathCallback, "onDeathCallback cannot be null");
    }

    @Override
    public void onDeath(GameCharacter character) {
        if (character == null) return;
        onDeathCallback.accept(character);
    }

    @Override
    public void onLevelUp(GameCharacter character, int oldLevel, int newLevel) {
        // pas utile ici
    }
}