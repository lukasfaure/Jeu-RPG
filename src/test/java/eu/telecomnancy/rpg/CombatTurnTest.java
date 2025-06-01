package eu.telecomnancy.rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import eu.telecomnancy.rpg.impl.SimpleCombatManager;
import eu.telecomnancy.rpg.impl.CombatStateListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests unitaires pour vérifier que les deux équipes attaquent à chaque tour.
 */
public class CombatTurnTest {
    private CombatManager combatManager;
    private Team team1;
    private Team team2;
    private TestCombatStateListener listener;
    
    @BeforeEach
    void setUp() {
        // Initialiser le gestionnaire de combat
        combatManager = new SimpleCombatManager();
        
        // Créer deux équipes pour les tests avec des personnages à points de vie élevés
        // pour s'assurer qu'ils ne meurent pas trop rapidement
        team1 = new Team("TestTeam1");
        team2 = new Team("TestTeam2");
        
        // Ajouter des personnages aux équipes
        GameCharacter warrior1 = new Warrior("Warrior1");
        warrior1.setHealth(200);
        team1.addPlayer(warrior1);
        
        GameCharacter warrior2 = new Warrior("Warrior2");
        warrior2.setHealth(200);
        team2.addPlayer(warrior2);
        
        // Ajouter un écouteur de test pour suivre les événements
        listener = new TestCombatStateListener();
        ((SimpleCombatManager) combatManager).addCombatStateListener(listener);
    }
    
    /**
     * Teste que les deux équipes attaquent à chaque tour.
     */
    @Test
    void testBothTeamsAttack() {
        // Démarrer un combat
        combatManager.startCombat(team1, team2);
        
        // Réinitialiser les événements enregistrés
        listener.reset();
        
        // Exécuter un tour
        combatManager.nextTurn();
        
        // Vérifier que les deux équipes ont attaqué
        List<String> damagedCharacters = listener.getDamagedCharacters();
        
        // Il devrait y avoir au moins un personnage de chaque équipe qui a subi des dégâts
        boolean team1CharacterDamaged = false;
        boolean team2CharacterDamaged = false;
        
        for (String characterName : damagedCharacters) {
            if (characterName.equals("Warrior1")) {
                team1CharacterDamaged = true;
            } else if (characterName.equals("Warrior2")) {
                team2CharacterDamaged = true;
            }
        }
        
        assertTrue(team1CharacterDamaged, "Un personnage de l'équipe 1 devrait avoir subi des dégâts");
        assertTrue(team2CharacterDamaged, "Un personnage de l'équipe 2 devrait avoir subi des dégâts");
        
        // Vérifier que les deux équipes ont reçu une notification de fin de tour
        assertEquals(2, listener.getTurnCompletedCount(), "Les deux équipes devraient avoir reçu une notification de fin de tour");
    }
    
    /**
     * Classe d'écouteur de test pour suivre les événements de combat.
     */
    private static class TestCombatStateListener implements CombatStateListener {
        private List<String> damagedCharacters = new ArrayList<>();
        private int turnCompletedCount = 0;
        
        public void reset() {
            damagedCharacters.clear();
            turnCompletedCount = 0;
        }
        
        public List<String> getDamagedCharacters() {
            return damagedCharacters;
        }
        
        public int getTurnCompletedCount() {
            return turnCompletedCount;
        }
        
        @Override
        public void onCombatStarted(Team team1, Team team2) {
            // Non utilisé dans ce test
        }
        
        @Override
        public void onCombatEnded(Team winner, Team loser) {
            // Non utilisé dans ce test
        }
        
        @Override
        public void onTurnCompleted(Team activeTeam, Team opposingTeam) {
            turnCompletedCount++;
        }
        
        @Override
        public void onCharacterDamaged(String characterName, int damage, int remainingHealth) {
            damagedCharacters.add(characterName);
        }
        
        @Override
        public void onCharacterDefeated(String characterName) {
            // Non utilisé dans ce test
        }
    }
}
