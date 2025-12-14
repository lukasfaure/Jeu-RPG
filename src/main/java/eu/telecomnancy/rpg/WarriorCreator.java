package eu.telecomnancy.rpg;

public class WarriorCreator implements CharacterCreator {
    @Override
    public GameCharacter createCharacter(String name) {
        return new Warrior(name);
    }
}
