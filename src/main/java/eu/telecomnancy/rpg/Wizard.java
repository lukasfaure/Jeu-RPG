package eu.telecomnancy.rpg;

import java.util.Random;


public class Wizard extends GameCharacter {

    private int intelligence;

    public Wizard(String name) {
        super(name);
        intelligence = getLevel() * 10 + new Random().nextInt(10);
        // Initialiser les points de vie du magicien en utilisant getMaxHealth()
        setHealth(getMaxHealth());
    }

    public int getIntelligence() {
        return intelligence;
    }

    public void setIntelligence(int intelligence) {
        this.intelligence = intelligence;
    }

    private static final Random RANDOM = new Random();
    
     @Override
     public int attack() {
         // L'attaque d'un magicien est basée sur l'intelligence et peut être très puissante
        return intelligence + (getLevel() * 7) + RANDOM.nextInt(15);
     }

@Override
     public int defense() {
         // Les magiciens ont une défense faible
        return (intelligence / 3) + (getLevel() * 2) + RANDOM.nextInt(5);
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
    
    /**
     * Les magiciens n'ont pas de bonus de santé supplémentaire
     */
    @Override
    protected int getClassHealthBonus() {
        return 0; // Pas de bonus pour les magiciens
    }
    
}
