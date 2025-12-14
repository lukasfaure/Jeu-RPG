package eu.telecomnancy.rpg;

import static org.junit.jupiter.api.Assertions.assertTrue;

import eu.telecomnancy.rpg.impl.SimpleCombatManager;
import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.domain.team.Team;
import eu.telecomnancy.rpg.facade.CombatManager;
import eu.telecomnancy.rpg.impl.CombatStateListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests unitaires pour vérifier le déroulement d'un "round" :
 * - le joueur (team1) effectue une action
 * - puis le CombatManager exécute le tour IA quand on termine le tour joueur (nextTurn/endPlayerTurn)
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
     * Teste le déroulement d'un round : action joueur puis tour IA.
     */
    @Test
    void testBothTeamsAttack() {
        // Démarrer un combat
        combatManager.startCombat(team1, team2);

        // Réinitialiser les événements enregistrés
        listener.reset();

        // 1) Action du joueur : Warrior1 attaque Warrior2
        GameCharacter p1 = team1.getPlayers().iterator().next();
        GameCharacter p2 = team2.getPlayers().iterator().next();

        boolean ok = combatManager.playerAttack(p1, p2);
        assertTrue(ok, "L'action joueur devrait être acceptée");

        // 2) Fin du tour joueur -> déclenche le tour IA
        combatManager.nextTurn();

        // Vérifier que les deux équipes ont subi des dégâts sur ce round
        List<String> damagedCharacters = listener.getDamagedCharacters();

        boolean team1CharacterDamaged = damagedCharacters.contains("Warrior1");
        boolean team2CharacterDamaged = damagedCharacters.contains("Warrior2");

        assertTrue(team2CharacterDamaged, "Un personnage de l'équipe 2 devrait avoir subi des dégâts (attaque du joueur)");
        assertTrue(team1CharacterDamaged, "Un personnage de l'équipe 1 devrait avoir subi des dégâts (tour IA)");

        // Selon l'implémentation, on peut notifier 1 ou 2 fins de tour.
        // Ici, on vérifie au minimum qu'il y a eu une notification de fin de tour (celle de l'IA).
        assertTrue(listener.getTurnCompletedCount() >= 1, "Au moins une notification de fin de tour est attendue");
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
