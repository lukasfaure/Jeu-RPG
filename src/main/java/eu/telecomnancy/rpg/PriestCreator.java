package eu.telecomnancy.rpg;

public class PriestCreator implements CharacterCreator{
    @Override
    public GameCharacter createCharacter(String name){
        return new Priest(name);
    }
}