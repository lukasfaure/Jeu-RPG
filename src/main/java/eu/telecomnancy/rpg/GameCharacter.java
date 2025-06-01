package eu.telecomnancy.rpg;



public abstract class GameCharacter {

    private final String name;
    private int health;
    private int experiencePoints;
    private int level;


    public GameCharacter(String name) {
        this.name = name;
        this.experiencePoints = 0;
        this.level = 1;
    }

    // attack is a function of the level, the special capacity 
    // (intelligence points, strength points, ..), a random value
    // and some modifiers (decorators, strategy, etc )
    public abstract int attack();

    // defense is a function of the level, the special capacity
    // (intelligence points, strength points, ..), a random value
    // and some modifiers (decorators, strategy, etc )
    public abstract int defense();

    // damage is a function of the level, the special capacity,
    // and the difference between attack and defense (damage) plus a random value
    public abstract int damage(int damage);

    // applyDamage is a function the remove the amount of damages 
    // from the health points. Some modifiers may be applied also at this
    // stage (decorators, state )
    public abstract void applyDamage(int damage);

    public String getName() {
        return name;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
    }
    
    /**
     * Calcule les points de vie maximaux en fonction du niveau et du type de personnage.
     * Cette méthode est utilisée pour initialiser et réinitialiser les points de vie.
     * 
     * @return le nombre maximal de points de vie
     */
    public int getMaxHealth() {
        // Valeur de base pour tous les personnages
        int baseHealth = 50;
        
        // Bonus en fonction du niveau
        int levelBonus = getLevel() * 10;
        
        // Les guerriers ont plus de points de vie
        if (this instanceof Warrior) {
            return baseHealth + levelBonus + 50; // 100 + (level * 10)
        }
        // Les prêtres ont une santé moyenne
        else if (this instanceof Priest) {
            return baseHealth + levelBonus + 20; // 70 + (level * 10)
        }
        // Les magiciens ont moins de points de vie
        else if (this instanceof Wizard) {
            return baseHealth + levelBonus; // 50 + (level * 10)
        }
        
        // Valeur par défaut
        return baseHealth + levelBonus;
    }

    public int getExperiencePoints() {
        return experiencePoints;
    }

    public void setExperiencePoints(int experiencePoints) {
        this.experiencePoints = experiencePoints;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public String toString() {
        return name + " (Level " + level + ") with " + health + " HP and " + experiencePoints + " XP";
    }
    
}
