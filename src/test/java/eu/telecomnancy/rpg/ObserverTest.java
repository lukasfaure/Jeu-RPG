package eu.telecomnancy.rpg;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.patterns.observer.CharacterObserver;
import eu.telecomnancy.rpg.patterns.observer.DeathObserver;
import eu.telecomnancy.rpg.patterns.observer.LevelUpObserver;
import eu.telecomnancy.rpg.patterns.observer.CompositeObserver;
import eu.telecomnancy.rpg.impl.SimpleTeamManager;
import eu.telecomnancy.rpg.domain.team.Team;
/**
 * Tests pour vérifier le bon fonctionnement du pattern Observer
 * notamment les notifications de mort et de montée de niveau.
 */
public class ObserverTest {

    // Classe interne servant d'observateur factice pour les tests
    // Elle enregistre les appels pour vérifier les notifications reçues
    private static class RecordingObserver implements CharacterObserver {
        int deathCalls = 0;
        int levelUpCalls = 0;
        GameCharacter lastDeath = null;
        int oldLevel = -1;
        int newLevel = -1;

        @Override
        public void onDeath(GameCharacter character) {
            deathCalls++;
            lastDeath = character;
        }

        @Override
        public void onLevelUp(GameCharacter character, int oldLevel, int newLevel) {
            levelUpCalls++;
            this.oldLevel = oldLevel;
            this.newLevel = newLevel;
        }
    }

    @Test
    // Vérifie que l'observateur est notifié une seule fois à la mort du personnage
    void deathObserver_isNotifiedOnce() {
        Warrior w = new Warrior("Conan");
        RecordingObserver obs = new RecordingObserver();
        w.addObserver(obs);

        w.setHealth(1);
        w.applyDamage(999); // garantit la mort

        assertEquals(1, obs.deathCalls);
        assertSame(w, obs.lastDeath);

        // Refrapper un mort ne doit pas renotifier
        w.applyDamage(999);
        assertEquals(1, obs.deathCalls);
    }

    @Test
    // Vérifie que la suppression d'un observateur empêche les notifications
    void removingObserver_stopsNotifications() {
        Warrior w = new Warrior("Conan");
        RecordingObserver obs = new RecordingObserver();
        w.addObserver(obs);
        w.removeObserver(obs);

        w.setHealth(1);
        w.applyDamage(999);

        assertEquals(0, obs.deathCalls);
    }

    @Test
    // Vérifie que réinitialiser la santé permet de recevoir à nouveau la notification de mort
    void resetHealth_rearmsDeathNotification() {
        Warrior w = new Warrior("Conan");
        RecordingObserver obs = new RecordingObserver();
        w.addObserver(obs);

        w.setHealth(1);
        w.applyDamage(999);
        assertEquals(1, obs.deathCalls);

        // "Revive" via reset
        w.setHealth(w.getMaxHealth());

        // Mourir à nouveau => doit renotifier
        w.setHealth(1);
        w.applyDamage(999);
        assertEquals(2, obs.deathCalls);
    }

    @Test
    // Vérifie que l'observateur est notifié lors d'un changement de niveau
    void levelUpObserver_isNotifiedOnLevelChange() {
        Warrior w = new Warrior("Conan");
        RecordingObserver obs = new RecordingObserver();
        w.addObserver(obs);

        int old = w.getLevel();
        w.setLevel(old + 1);

        assertEquals(1, obs.levelUpCalls);
        assertEquals(old, obs.oldLevel);
        assertEquals(old + 1, obs.newLevel);
    }

    @Test
    // Vérifie que DeathObserver enregistre bien une mort
    void deathObserver_recordsDeath() {
        Warrior w = new Warrior("Conan");
        DeathObserver death = new DeathObserver();

        w.addObserver(death);
        w.setHealth(1);
        w.applyDamage(999);

        assertEquals(1, death.getDeathCount());
        assertEquals(w, death.getDeadCharacters().get(0));
    }

    @Test
    // Vérifie que LevelUpObserver enregistre bien une montée de niveau
    void levelUpObserver_recordsLevelUpEvent() {
        Warrior w = new Warrior("Conan");
        LevelUpObserver lvl = new LevelUpObserver();

        w.addObserver(lvl);
        int old = w.getLevel();
        w.setLevel(old + 1);

        assertEquals(1, lvl.getLevelUpCount());
        LevelUpObserver.LevelUpEvent e = lvl.getEvents().get(0);
        assertSame(w, e.character());
        assertEquals(old, e.oldLevel());
        assertEquals(old + 1, e.newLevel());
    }

    @Test
    // Vérifie qu'un CompositeObserver relaye bien les événements vers plusieurs observers
    void compositeObserver_forwardsEventsToChildren() {
        Warrior w = new Warrior("Conan");
        DeathObserver death = new DeathObserver();
        LevelUpObserver lvl = new LevelUpObserver();

        CompositeObserver composite = new CompositeObserver()
                .add(death)
                .add(lvl);

        w.addObserver(composite);

        // level up
        int old = w.getLevel();
        w.setLevel(old + 1);
        assertEquals(1, lvl.getLevelUpCount());

        // death
        w.setHealth(1);
        w.applyDamage(999);
        assertEquals(1, death.getDeathCount());
    }
    @Test
    // Vérifie que removeGlobalObserver détache bien l'observer des persos déjà abonnés
    void removeGlobalObserver_detachesFromExistingCharacters() {
        SimpleTeamManager tm = new SimpleTeamManager();

        Team team = tm.addTeam("Team1");
        Warrior w = new Warrior("Conan");
        tm.addCharacterToTeam(w, team);

        RecordingObserver obs = new RecordingObserver();

        // On ajoute puis on retire l'observer global
        tm.addGlobalObserver(obs);
        tm.removeGlobalObserver(obs);

        // Si le detach est correct, on ne doit plus recevoir la mort
        w.setHealth(1);
        w.applyDamage(999);

        assertEquals(0, obs.deathCalls, "Après removeGlobalObserver, l'observer ne doit plus être notifié");
    }
}