package eu.telecomnancy.rpg;
public final class GameConfiguration {

    // Instance unique de la configuration du jeu
    private static GameConfiguration instance;
    private Difficulty difficulty;
    private int max_size_team;

    
     // Niveaux de difficulté possibles pour le jeu.
    public enum Difficulty {
        EASY,
        NORMAL,
        HARD,
        HARDCORE
    }

   // Constructeur privé 
    private GameConfiguration() {
        // Valeurs par défaut
        this.max_size_team = 4;
        this.niveau_difficulte = Difficulty.MOYEN;
    }

    /**
     * Retourne la seule et unique instance de GameConfiguration.
     * Si elle n'existe pas encore, on la crée ici.
     */
    public static synchronized GameConfiguration getInstance() {
        if (instance == null) {
            instance = new GameConfiguration();
        }
        return instance;
    }

    // Getters / Setters

    public Difficulty getDifficutly() {
        return difficulty;
    }

    public void setDifficulty(Difficulty niveau_difficulte) {
        this.difficulty = niveau_difficulte;
    }

    public int getSize_max_team() {
        return max_size_team;
    }

    public void setSize_max_team(int taille_max_equipe) {
        this.taille_max_equipe = taille_max_equipe;
    }
}