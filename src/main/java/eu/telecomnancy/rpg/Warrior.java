package eu.telecomnancy.rpg;

import java.util.Random;

public class Warrior extends GameCharacter {
    private int strength;

    public Warrior(String name) {
        super(name);
        strength = getLevel() * 10 + new Random().nextInt(10);
        // Initialiser les points de vie du guerrier (plus élevés que les autres classes)
        setHealth(100 + (getLevel() * 10));
    }

    public int getStrength() {
        return strength;
    }
    
    public void setStrength(int strength) {
        this.strength = strength;
    }

    @Override
    public int attack() {
        Random random = new Random();
        // L'attaque est basée sur la force et le niveau, avec un facteur aléatoire
        return strength + (getLevel() * 5) + random.nextInt(10);
    }

    @Override
    public int defense() {
        Random random = new Random();
        // La défense est basée sur la force (mais moins que l'attaque) et le niveau
        return (strength / 2) + (getLevel() * 3) + random.nextInt(5);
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
    
    
}
