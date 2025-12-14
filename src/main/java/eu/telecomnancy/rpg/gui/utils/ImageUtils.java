package eu.telecomnancy.rpg.gui.utils;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.Priest;
import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.domain.Wizard;
import javafx.scene.image.Image;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Utilitaire pour charger et gérer les images du jeu.
 */
public class ImageUtils {
    
    private static final Map<String, Image> imageCache = new HashMap<>();
    
    /**
     * Charge une image à partir du chemin de ressource spécifié.
     * 
     * @param resourcePath le chemin de la ressource image (relatif au dossier resources)
     * @return l'image chargée ou null si l'image n'a pas pu être chargée
     */
    public static Image loadImage(String resourcePath) {
        if (imageCache.containsKey(resourcePath)) {
            return imageCache.get(resourcePath);
        }
        
        try {
            InputStream inputStream = ImageUtils.class.getResourceAsStream(resourcePath);
            if (inputStream == null) {
                System.err.println("Image resource not found: " + resourcePath);
                return null;
            }
            
            Image image = new Image(inputStream);
            imageCache.put(resourcePath, image);
            return image;
        } catch (Exception e) {
            System.err.println("Error loading image: " + resourcePath + " - " + e.getMessage());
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
        if (character instanceof Warrior) {
            return loadImage("/images/warrior.png");
        } else if (character instanceof Wizard) {
            return loadImage("/images/magician.png");
        } else if (character instanceof Priest) {
            return loadImage("/images/priest.png");
        }
        
        return null;
    }
}
