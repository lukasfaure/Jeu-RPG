package eu.telecomnancy.rpg.domain;
import java.util.ArrayList;
import java.util.List;

import eu.telecomnancy.rpg.patterns.state.State;
import eu.telecomnancy.rpg.patterns.state.NormalState;

import eu.telecomnancy.rpg.patterns.observer.CharacterObserver;
import eu.telecomnancy.rpg.patterns.strategy.CombatStrategy;
import eu.telecomnancy.rpg.patterns.strategy.NeutralStrategy;
import eu.telecomnancy.rpg.patterns.visitor.CharacterVisitor;


// Classe de base pour tous les personnages du jeu
// Elle gère la vie, les états, la stratégie et les observers
public abstract class GameCharacter {

    // État normal par défaut du personnage
    private static final State DEFAULT_STATE = new NormalState();

    private final String name;
    private int health;
    private int experiencePoints;
    private int level;
    // Stratégie de combat courante (pattern Strategy)
    // Par défaut : comportement neutre
    private CombatStrategy strategy = new NeutralStrategy();
    // Observers (pattern Observer)
    private final List<CharacterObserver> observers = new ArrayList<>();

    // Pour éviter de notifier plusieurs fois la mort
    private boolean deathNotified = false;

    // État actuel du personnage (vivant, blessé, mort, etc.)
    private State state = DEFAULT_STATE;
    
    public GameCharacter(String name) {
        this.name = name;
        this.experiencePoints = 0;
        this.level = 1;
    }

    // -------- Gestion des états --------

    public State getState() {
        return state;
    }

    public void setState(State newState) {
        if (newState == null) {
            throw new IllegalArgumentException("State cannot be null");
        }
        if (this.state == newState) {
            return;
        }
        // On change d'état
        this.state.onExit(this);
        this.state = newState;
        this.state.onEnter(this);
    }

    // Appelée à chaque tour du combat
    // Permet à l'état de faire évoluer le personnage
    public void update() {
        if (this.state != null) {
            this.state.onUpdate(this);
        }
    }

    // Attaque gérée par l'état courant
    // L'état décide si le personnage peut attaquer ou non
    public void attack(GameCharacter target) {
        if (this.state != null) {
            this.state.onAttack(this, target);
        }
    }

    // Réception de dégâts gérée par l'état courant
    public void receiveDamage(int amount) {
        if (this.state != null) {
            this.state.onReceiveDamage(this, amount);
        }
    }

    // Soin géré par l'état courant
    public void healWithState(int amount) {
        if (this.state != null) {
            this.state.onHeal(this, amount);
        }
    }

    // Attaque simple utilisée par les états
    // Elle applique directement les dégâts à la cible
    public void basicAttack(GameCharacter target) {
        if (target == null) {
            throw new IllegalArgumentException("target cannot be null");
        }
        if (this.isDead()) {
            return;
        }
        int rawDamage = this.attack();
        target.applyDamage(rawDamage);
    }

    // Modifie les points de vie en respectant les bornes (0 / vie max)
    public void addHealth(int delta) {
        int maxHealth = getMaxHealth();
        int newHealth = Math.max(0, Math.min(maxHealth, this.health + delta));
        setHealth(newHealth);
    }

    public void heal(int amount) {
        // heal reste la méthode publique, mais passe par l'état
        healWithState(amount);
    }
    public abstract GameCharacter copy();
    
    public abstract void accept(CharacterVisitor visitor);
    // Calcule la valeur d'attaque du personnage
    // Elle dépend de la stratégie de combat
    public abstract int attack();

    // defense is a function of the level, the special capacity
    // (intelligence points, strength points, ..), a random value
    // and some modifiers (decorators, strategy, etc )
    public abstract int defense();

    // damage is a function of the level, the special capacity,
    // and the difference between attack and defense (damage) plus a random value
    public abstract int damage(int damage);

    // Applique les dégâts après prise en compte de la stratégie
    public abstract void applyDamage(int damage);

    public String getName() {
        return name;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
        if (this.health <= 0) {
            this.health = 0;
            if (!deathNotified) {
                deathNotified = true;
                notifyDeath();
            }
        } 
        else {
            // si on repasse au-dessus de 0 (reset/soin), on réarme l'event de mort
            deathNotified = false;
            // si on sort de la mort, on revient à l'état normal par défaut
            // (les States peuvent raffiner/adapter les transitions)
            if (this.state != null && this.state.isDead()) {
                setState(DEFAULT_STATE);
            }
        }
    }
    
    // Remet le personnage dans un état propre (vie max)
    public void reset() {
        // Réinitialiser la santé à sa valeur maximale
        setHealth(getMaxHealth());
        
        // Les sous-classes peuvent surcharger cette méthode pour réinitialiser
        // d'autres attributs spécifiques
    }
    
    
    // Calcule la vie maximale du personnage
    public final int getMaxHealth() {
        // Valeur de base pour tous les personnages
        int baseHealth = 50;
        
        // Bonus en fonction du niveau (commun à tous les personnages)
        int levelBonus = getLevel() * 10;
        
        // Appel à la méthode spécifique à chaque sous-classe
        int classBonus = getClassHealthBonus();
        
        return baseHealth + levelBonus + classBonus;
    }
    
    // Bonus de vie spécifique à la classe du personnage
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
        int old = this.level;
        this.level = level;

        if (level >old ) {
            notifyLevelUp(old, level);
        }
    }

    public String toString() {
        return name + " (Level " + level + ") with " + health + " HP and " + experiencePoints + " XP";
    }
    
    // Indique si le personnage est mort
    public boolean isDead() {
        return health <= 0 || (state != null && state.isDead());
    }

    public void setStrategy(CombatStrategy strategy) {
    if (strategy == null) {
        throw new IllegalArgumentException("Strategy cannot be null");
    }
    this.strategy = strategy;
}

    protected CombatStrategy getStrategy() {
        return strategy;
    }

    public void addObserver(CharacterObserver observer) {
    if (observer == null) {
        throw new IllegalArgumentException("observer cannot be null");
    }
    observers.add(observer);
}

    public void removeObserver(CharacterObserver observer) {
        observers.remove(observer);
    }

    protected void notifyDeath() {
        for (CharacterObserver o : observers) {
            o.onDeath(this);
        }
    }

    protected void notifyLevelUp(int oldLevel, int newLevel) {
        for (CharacterObserver o : observers) {
            o.onLevelUp(this, oldLevel, newLevel);
        }
    }
}
