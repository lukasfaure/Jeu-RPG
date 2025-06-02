package eu.telecomnancy.rpg;

/**
 * Configuration globale du jeu utilisant le pattern Singleton.
 * Cette classe gère les paramètres globaux comme le niveau de difficulté
 * et la taille maximale d'une équipe.
 */
public class GameConfiguration {
    
    // Instance unique de la classe (pattern Singleton)
    private static GameConfiguration instance;
    
    // Paramètres de configuration
    private DifficultyLevel difficultyLevel;
    private int maxTeamSize;
    private int baseEnemyHealth;
    private int baseEnemyStrength;
    
    /**
     * Niveaux de difficulté disponibles dans le jeu
     */
    public enum DifficultyLevel {
        EASY(0.8),
        NORMAL(1.0),
        HARD(1.2),
        NIGHTMARE(1.5);
        
        private final double multiplier;
        
        DifficultyLevel(double multiplier) {
            this.multiplier = multiplier;
        }
        
        public double getMultiplier() {
            return multiplier;
        }
    }
    
    /**
     * Constructeur privé pour empêcher l'instanciation directe (pattern Singleton)
     */
    private GameConfiguration() {
        // Valeurs par défaut
        this.difficultyLevel = DifficultyLevel.NORMAL;
        this.maxTeamSize = 5;
        this.baseEnemyHealth = 100;
        this.baseEnemyStrength = 10;
    }
    
    /**
     * Obtient l'instance unique de la configuration du jeu.
     * Si l'instance n'existe pas encore, elle est créée.
     * 
     * @return L'instance unique de GameConfiguration
     */
    public static synchronized GameConfiguration getInstance() {
        if (instance == null) {
            instance = new GameConfiguration();
        }
        return instance;
    }
    
    /**
     * Réinitialise l'instance (utile pour les tests)
     */
    public static void reset() {
        instance = null;
    }
    
    /**
     * Définit le niveau de difficulté du jeu
     * 
     * @param level Le niveau de difficulté à définir
     */
    public void setDifficultyLevel(DifficultyLevel level) {
        this.difficultyLevel = level;
    }
    
    /**
     * Obtient le niveau de difficulté actuel
     * 
     * @return Le niveau de difficulté actuel
     */
    public DifficultyLevel getDifficultyLevel() {
        return difficultyLevel;
    }
    
    /**
     * Définit la taille maximale d'une équipe
     * 
     * @param size La taille maximale à définir
     */
    public void setMaxTeamSize(int size) {
        if (size > 0) {
            this.maxTeamSize = size;
        }
    }
    
    /**
     * Obtient la taille maximale d'une équipe
     * 
     * @return La taille maximale d'une équipe
     */
    public int getMaxTeamSize() {
        return maxTeamSize;
    }
    
    /**
     * Définit la santé de base des ennemis
     * 
     * @param health La santé de base à définir
     */
    public void setBaseEnemyHealth(int health) {
        if (health > 0) {
            this.baseEnemyHealth = health;
        }
    }
    
    /**
     * Obtient la santé de base des ennemis, ajustée selon le niveau de difficulté
     * 
     * @return La santé de base des ennemis ajustée
     */
    public int getAdjustedEnemyHealth() {
        return (int) (baseEnemyHealth * difficultyLevel.getMultiplier());
    }
    
    /**
     * Définit la force de base des ennemis
     * 
     * @param strength La force de base à définir
     */
    public void setBaseEnemyStrength(int strength) {
        if (strength > 0) {
            this.baseEnemyStrength = strength;
        }
    }
    
    /**
     * Obtient la force de base des ennemis, ajustée selon le niveau de difficulté
     * 
     * @return La force de base des ennemis ajustée
     */
    public int getAdjustedEnemyStrength() {
        return (int) (baseEnemyStrength * difficultyLevel.getMultiplier());
    }
    
    /**
     * Calcule le nombre d'ennemis à générer en fonction du niveau de difficulté
     * 
     * @param baseCount Le nombre de base d'ennemis
     * @return Le nombre ajusté d'ennemis
     */
    public int getAdjustedEnemyCount(int baseCount) {
        double multiplier = difficultyLevel.getMultiplier();
        
        // Ajuster le nombre d'ennemis en fonction de la difficulté
        switch (difficultyLevel) {
            case EASY:
                return Math.max(1, (int) (baseCount * 0.7));
            case NORMAL:
                return baseCount;
            case HARD:
                return (int) (baseCount * 1.3);
            case NIGHTMARE:
                return (int) (baseCount * 1.5);
            default:
                return baseCount;
        }
    }
}
