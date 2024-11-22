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
