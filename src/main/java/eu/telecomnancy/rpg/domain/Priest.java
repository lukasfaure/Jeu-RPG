package eu.telecomnancy.rpg.domain;

import java.util.Random;

import eu.telecomnancy.rpg.patterns.visitor.CharacterVisitor;

/**
 * Classe représentant un Prêtre, un personnage spécialisé dans les soins.
 */
public class Priest extends GameCharacter {

    private int wisdom;
    
    public Priest(String name) {
        super(name);
        wisdom = getLevel() * 10 + new Random().nextInt(10);
        // Initialiser les points de vie du prêtre en utilisant getMaxHealth()
        setHealth(getMaxHealth());
    }
    
    public int getWisdom() {
        return wisdom;
    }
    
    public void setWisdom(int wisdom) {
        this.wisdom = wisdom;
    }
    
    /**
     * Capacité spéciale du prêtre : soigner un personnage.
     * 
     * @param target le personnage à soigner
     * @return la quantité de points de vie restaurés
     */
    public int heal(GameCharacter target) {
        Random random = new Random();
        int healAmount = wisdom + (getLevel() * 5) + random.nextInt(10);
        
        // Obtenir la santé actuelle et maximale de la cible
        int currentHealth = target.getHealth();
        int maxHealth = target.getMaxHealth(); // Utiliser la méthode centralisée
        
        // Calculer la nouvelle santé (ne pas dépasser le maximum)
        int newHealth = Math.min(currentHealth + healAmount, maxHealth);
        int actualHealAmount = newHealth - currentHealth;
        
        // Appliquer les soins
        target.setHealth(newHealth);
        
        return actualHealAmount;
    }

    @Override
    public GameCharacter copy() {
        Priest w = new Priest(this.getName());
        w.setHealth(this.getHealth());
        w.setWisdom(this.getWisdom());
        w.setExperiencePoints(this.getExperiencePoints());
        w.setLevel(this.getLevel());
        return w;
    }

    @Override
    public int attack() {
        Random random = new Random();
        // Calcul de l'attaque de base du prêtre (sans stratégie)
        int baseDamage = (wisdom / 2) + (getLevel() * 3) + random.nextInt(8);
        // Application de la stratégie de combat
        return getStrategy().modifyAttack(baseDamage);
    }
    
    @Override
    public int defense() {
        Random random = new Random();
        // Défense moyenne
        return (wisdom / 3) + (getLevel() * 3) + random.nextInt(5);
    }
    
    @Override
    public int damage(int damage) {
        // Dégâts normaux
        return damage;
    }
    
    @Override
    public void applyDamage(int damage) {
        // Calcul des dégâts de base subis par le prêtre (résilience moyenne)
        int baseDamage = Math.max(1, damage - (getLevel()));
        // Application de la stratégie de combat sur les dégâts entrants
        int finalDamage = getStrategy().modifyIncomingDamage(baseDamage);
        // Application des dégâts finaux à la santé
        setHealth(Math.max(0, getHealth() - finalDamage));
    }
    
    /**
     * Les prêtres ont un bonus de santé moyen (20 points)
     */
    @Override
    protected int getClassHealthBonus() {
        return 20; // Bonus de santé pour les prêtres
    }
@Override
    public void accept(CharacterVisitor visitor) {
        visitor.visitPriest(this);
    }
}
