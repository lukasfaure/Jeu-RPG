package eu.telecomnancy.rpg.patterns.observer;

import eu.telecomnancy.rpg.domain.GameCharacter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Observer simple : enregistre les personnages morts.
 */
public class DeathObserver implements CharacterObserver {

    private final List<GameCharacter> deadCharacters = new ArrayList<>();

    @Override
    public void onDeath(GameCharacter character) {
        if (character == null) return;
        deadCharacters.add(character);
    }

    @Override
    public void onLevelUp(GameCharacter character, int oldLevel, int newLevel) {
        // pas utilisé ici
    }

    public List<GameCharacter> getDeadCharacters() {
        return Collections.unmodifiableList(deadCharacters);
    }

    public int getDeathCount() {
        return deadCharacters.size();
    }

    public void clear() {
        deadCharacters.clear();
    }
}