package eu.telecomnancy.rpg.patterns.factory;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.Priest;

public class PriestCreator implements CharacterCreator{
    @Override
    public GameCharacter createCharacter(String name){
        return new Priest(name);
    }
}