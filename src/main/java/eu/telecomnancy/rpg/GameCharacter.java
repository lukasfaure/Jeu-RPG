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
     * Réinitialise les caractéristiques du personnage à leur état initial.
     * Cette méthode restaure la santé à sa valeur maximale et peut être étendue
     * dans les sous-classes pour réinitialiser d'autres attributs spécifiques.
     */
    public void reset() {
        // Réinitialiser la santé à sa valeur maximale
        this.health = getMaxHealth();
        
        // Les sous-classes peuvent surcharger cette méthode pour réinitialiser
        // d'autres attributs spécifiques
    }
    
    /**
     * Calcule les points de vie maximaux en fonction du niveau et du type de personnage.
     * Cette méthode est utilisée pour initialiser et réinitialiser les points de vie.
     * 
     * @return le nombre maximal de points de vie
     */
    /**
     * Calcule les points de vie maximaux en fonction du niveau et du type de personnage.
     * Cette méthode est un exemple du pattern Template Method.
     * 
     * @return le nombre maximal de points de vie
     */
    public final int getMaxHealth() {
        // Valeur de base pour tous les personnages
        int baseHealth = 50;
        
        // Bonus en fonction du niveau (commun à tous les personnages)
        int levelBonus = getLevel() * 10;
        
        // Appel à la méthode spécifique à chaque sous-classe
        int classBonus = getClassHealthBonus();
        
        return baseHealth + levelBonus + classBonus;
    }
    
    /**
     * Retourne le bonus de points de vie spécifique à la classe du personnage.
     * Chaque sous-classe peut surcharger cette méthode pour définir son propre bonus.
     * 
     * @return le bonus de points de vie spécifique à la classe
     */
    protected int getClassHealthBonus() {
        // Valeur par défaut pour les classes non spécifiées
        return 0;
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
    
    /**
     * Vérifie si le personnage est mort (santé inférieure ou égale à 0).
     * 
     * @return true si le personnage est mort, false sinon
     */
    public boolean isDead() {
        return health <= 0;
    }
}
