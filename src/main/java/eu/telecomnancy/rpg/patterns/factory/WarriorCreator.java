package eu.telecomnancy.rpg.patterns.factory;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.Warrior;

public class WarriorCreator implements CharacterCreator {

    @Override
    public GameCharacter createCharacter(String name) {
        return new Warrior(name);
    }
}
