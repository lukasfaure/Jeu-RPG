package eu.telecomnancy.rpg.patterns.observer;

import eu.telecomnancy.rpg.domain.GameCharacter;

import java.util.ArrayList;
import java.util.List;

/**
 * Observer composite : délègue les événements à plusieurs observers.
 */
public class CompositeObserver implements CharacterObserver {

    private final List<CharacterObserver> observers = new ArrayList<>();

    public CompositeObserver add(CharacterObserver observer) {
        if (observer == null) throw new IllegalArgumentException("observer cannot be null");
        if (!observers.contains(observer)) observers.add(observer);
        return this;
    }

    public CompositeObserver remove(CharacterObserver observer) {
        observers.remove(observer);
        return this;
    }

    @Override
    public void onDeath(GameCharacter character) {
        for (CharacterObserver o : observers) {
            o.onDeath(character);
        }
    }

    @Override
    public void onLevelUp(GameCharacter character, int oldLevel, int newLevel) {
        for (CharacterObserver o : observers) {
            o.onLevelUp(character, oldLevel, newLevel);
        }
    }
}