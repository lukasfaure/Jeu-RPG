package eu.telecomnancy.rpg.domain;

import java.util.Random;

import eu.telecomnancy.rpg.patterns.visitor.CharacterVisitor;

public class Warrior extends GameCharacter implements Cloneable {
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
public GameCharacter copy() {
    Warrior w = new Warrior(this.getName());
    w.setHealth(this.getHealth());
    w.setStrength(this.getStrength());
    w.setExperiencePoints(this.getExperiencePoints());
    w.setLevel(this.getLevel());
    return w;
}

@Override
     public int attack() {
         // L'attaque est basée sur la force et le niveau, avec un facteur aléatoire
         int base_damage = strength + (getLevel() * 5) + RANDOM.nextInt(10);
         int final_damage = getStrategy().modifyAttack(base_damage);
        return final_damage;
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
    // Calcul des dégâts de base (résistance naturelle du guerrier)
    int baseDamage = Math.max(1, damage - (getLevel() * 2));
    // Application de la stratégie de combat sur les dégâts entrants
    int finalDamage = getStrategy().modifyIncomingDamage(baseDamage);
    // Application des dégâts finaux à la santé
    setHealth(Math.max(0, getHealth() - finalDamage));
}
    
    /**
     * Les guerriers ont un bonus de santé élevé (50 points)
     */
@Override
    protected int getClassHealthBonus() {
        return 50; // Bonus de santé pour les guerriers
    }
@Override
    public void accept(CharacterVisitor visitor) {
        visitor.visitWarrior(this);
    }
}
