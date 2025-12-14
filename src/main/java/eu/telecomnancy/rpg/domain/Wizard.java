package eu.telecomnancy.rpg.domain;

import java.util.Random;

import eu.telecomnancy.rpg.patterns.visitor.CharacterVisitor;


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
        // Calcul de l'attaque de base du magicien (sans stratégie)
        int baseDamage = intelligence + (getLevel() * 7) + RANDOM.nextInt(15);
        // Application de la stratégie de combat
        return getStrategy().modifyAttack(baseDamage);
    }

@Override
public GameCharacter copy() {
    Wizard w = new Wizard(this.getName());
    w.setHealth(this.getHealth());
    w.setIntelligence(this.getIntelligence());
    w.setExperiencePoints(this.getExperiencePoints());
    w.setLevel(this.getLevel());
    return w;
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
        // Calcul des dégâts de base subis par le magicien (vulnérabilité naturelle)
        int baseDamage = damage + (damage / 5);
        // Application de la stratégie de combat sur les dégâts entrants
        int finalDamage = getStrategy().modifyIncomingDamage(baseDamage);
        // Application des dégâts finaux à la santé
        setHealth(Math.max(0, getHealth() - finalDamage));
    }
    
    /**
     * Les magiciens n'ont pas de bonus de santé supplémentaire
     */
    @Override
    protected int getClassHealthBonus() {
        return 0; // Pas de bonus pour les magiciens
    }
@Override
    public void accept(CharacterVisitor visitor) {
        visitor.visitWizard(this);
    }
}
