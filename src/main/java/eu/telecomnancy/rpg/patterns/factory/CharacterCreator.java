package eu.telecomnancy.rpg.patterns.factory;

import eu.telecomnancy.rpg.domain.GameCharacter;

public interface CharacterCreator {
    GameCharacter createCharacter(String name);
}