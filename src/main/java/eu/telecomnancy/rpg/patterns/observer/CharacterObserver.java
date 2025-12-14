package eu.telecomnancy.rpg.patterns.observer;

import eu.telecomnancy.rpg.domain.GameCharacter;

public interface CharacterObserver {
    void onDeath(GameCharacter character);

    void onLevelUp(GameCharacter character, int oldLevel, int newLevel);
}