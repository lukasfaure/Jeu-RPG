package eu.telecomnancy.rpg;

import java.util.Random;

public class Warrior extends GameCharacter {
    private int strength;

    private static final Random RANDOM = new Random();
    
     public Warrior(String name) {
         super(name);
        strength = getLevel() * 10 + RANDOM.nextInt(10);
        // Initialiser les points de vie du guerrier en utilisant getMaxHealth()
        setHealth(getMaxHealth());
    }

    public int getStrength() {
        return strength;
    }
    
    public void setStrength(int strength) {
        this.strength = strength;
    }

@Override
     public int attack() {
         // L'attaque est basée sur la force et le niveau, avec un facteur aléatoire
        return strength + (getLevel() * 5) + RANDOM.nextInt(10);
     }

@Override
     public int defense() {
         // La défense est basée sur la force (mais moins que l'attaque) et le niveau
        return (strength / 2) + (getLevel() * 3) + RANDOM.nextInt(5);
     }

    @Override
    public int damage(int damage) {
        // Les guerriers sont résistants et subissent moins de dégâts
        return Math.max(1, damage - (getLevel() * 2));
    }

    @Override
    public void applyDamage(int damage) {
        // Appliquer les dégâts à la santé
        setHealth(Math.max(0, getHealth() - damage));
    }
    
    /**
     * Les guerriers ont un bonus de santé élevé (50 points)
     */
    @Override
    protected int getClassHealthBonus() {
        return 50; // Bonus de santé pour les guerriers
    }
}
