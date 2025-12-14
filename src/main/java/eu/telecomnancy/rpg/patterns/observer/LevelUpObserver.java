package eu.telecomnancy.rpg.patterns.observer;

import eu.telecomnancy.rpg.domain.GameCharacter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Observer simple : enregistre les montées de niveau.
 */
public class LevelUpObserver implements CharacterObserver {

    public record LevelUpEvent(GameCharacter character, int oldLevel, int newLevel) {}

    private final List<LevelUpEvent> events = new ArrayList<>();

    @Override
    public void onDeath(GameCharacter character) {
        // pas utilisé ici
    }

    @Override
    public void onLevelUp(GameCharacter character, int oldLevel, int newLevel) {
        if (character == null) return;
        events.add(new LevelUpEvent(character, oldLevel, newLevel));
    }

    public List<LevelUpEvent> getEvents() {
        return Collections.unmodifiableList(events);
    }

    public int getLevelUpCount() {
        return events.size();
    }

    public void clear() {
        events.clear();
    }
}