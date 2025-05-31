package eu.telecomnancy.rpg;

import java.util.Random;


public class Wizard extends GameCharacter {

    private int intelligence;

    public Wizard(String name) {
        super(name);
        intelligence = getLevel() * 10 + new Random().nextInt(10);
        // Les magiciens ont moins de points de vie mais plus de puissance d'attaque
        setHealth(70 + (getLevel() * 5));
    }

    public int getIntelligence() {
        return intelligence;
    }

    public void setIntelligence(int intelligence) {
        this.intelligence = intelligence;
    }

    @Override
    public int attack() {
        Random random = new Random();
        // L'attaque d'un magicien est basée sur l'intelligence et peut être très puissante
        return intelligence + (getLevel() * 7) + random.nextInt(15);
    }

    @Override
    public int defense() {
        Random random = new Random();
        // Les magiciens ont une défense faible
        return (intelligence / 3) + (getLevel() * 2) + random.nextInt(5);
    }

    @Override
    public int damage(int damage) {
        // Les magiciens sont vulnérables et subissent plus de dégâts
        return damage + (damage / 5);
    }

    @Override
    public void applyDamage(int damage) {
        // Appliquer les dégâts à la santé
        setHealth(Math.max(0, getHealth() - damage));
    }
    
    
}
