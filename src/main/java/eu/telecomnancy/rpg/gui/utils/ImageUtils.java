package eu.telecomnancy.rpg.gui.utils;

import eu.telecomnancy.rpg.GameCharacter;
import eu.telecomnancy.rpg.Priest;
import eu.telecomnancy.rpg.Warrior;
import eu.telecomnancy.rpg.Wizard;
import javafx.scene.image.Image;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * Utilitaire pour charger et gérer les images du jeu.
 */
public class ImageUtils {
    
    private static final Map<String, Image> imageCache = new HashMap<>();
    
    /**
     * Charge une image à partir du chemin spécifié.
     * 
     * @param path le chemin de l'image
     * @return l'image chargée ou null si l'image n'a pas pu être chargée
     */
    public static Image loadImage(String path) {
        if (imageCache.containsKey(path)) {
            return imageCache.get(path);
        }
        
        try {
            File file = new File(path);
            if (!file.exists()) {
                System.err.println("Image not found: " + path);
                return null;
            }
            
            Image image = new Image(file.toURI().toString());
            imageCache.put(path, image);
            return image;
        } catch (Exception e) {
            System.err.println("Error loading image: " + path + " - " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Retourne l'image correspondant au type de personnage.
     * 
     * @param character le personnage dont on veut l'image
     * @return l'image correspondante, ou null si le type de personnage n'est pas reconnu ou si l'image ne peut pas être chargée
     */
    public static Image getCharacterImage(GameCharacter character) {
        String basePath = "c:/Users/charo/dev/cours/rpg2526/figures/";
        
        if (character instanceof Warrior) {
            return loadImage(basePath + "warrior.png");
        } else if (character instanceof Wizard) {
            return loadImage(basePath + "magician.png");
        } else if (character instanceof Priest) {
            return loadImage(basePath + "priest.png");
        }
        
        return null;
    }
}
