package eu.telecomnancy.rpg;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.patterns.state.DeadState;
import eu.telecomnancy.rpg.patterns.state.NormalState;
import eu.telecomnancy.rpg.patterns.state.ScaredState;
import eu.telecomnancy.rpg.patterns.state.WoundedState;
import eu.telecomnancy.rpg.patterns.visitor.CharacterVisitor;

public class StateTest {

    // Petit perso "fake" juste pour tester les States
    // Ça évite de dépendre des classes Warrior/Wizard/etc.
    private static class DummyCharacter extends GameCharacter {

        private final int baseAttack;

        public DummyCharacter(String name, int baseAttack) {
            super(name);
            this.baseAttack = baseAttack;
            // On démarre en pleine vie
            setHealth(getMaxHealth());
        }

        @Override
        public GameCharacter copy() {
            DummyCharacter c = new DummyCharacter(getName(), baseAttack);
            c.setExperiencePoints(getExperiencePoints());
            c.setLevel(getLevel());
            c.setHealth(getHealth());
            c.setState(getState());
            return c;
        }

        @Override
        public void accept(CharacterVisitor visitor) {
            // pas utile pour ces tests
        }

        @Override
        public int attack() {
            // Valeur d'attaque simple et déterministe
            return baseAttack;
        }

        @Override
        public int defense() {
            return 0;
        }

        @Override
        public int damage(int damage) {
            return damage;
        }

        @Override
        public void applyDamage(int damage) {
            // IMPORTANT : on passe par receiveDamage pour que le State gère
            // les transitions (Normal -> Wounded -> Dead)
            receiveDamage(damage);
        }
    }

    @Test
    void normalToWoundedWhenBelowHalfHp() {
        DummyCharacter c = new DummyCharacter("c", 10);
        c.setState(new NormalState());

        int max = c.getMaxHealth();
        c.setHealth(max);

        // On fait descendre sous 50% (<= max/2)
        c.receiveDamage((max / 2) + 1);

        assertTrue(c.getHealth() <= max / 2);
        assertEquals("WOUNDED", c.getState().name());
    }

    @Test
    void woundedToNormalWhenHealedAboveHalfHp() {
        DummyCharacter c = new DummyCharacter("c", 10);
        c.setState(new WoundedState());

        int max = c.getMaxHealth();
        c.setHealth(max / 2); // pile au seuil

        // On soigne juste assez pour repasser au-dessus
        c.heal(1);

        assertTrue(c.getHealth() > max / 2);
        assertEquals("NORMAL", c.getState().name());
    }

    @Test
    void normalToDeadWhenHpReachesZero() {
        DummyCharacter c = new DummyCharacter("c", 10);
        c.setState(new NormalState());

        c.setHealth(5);
        c.receiveDamage(100);

        assertEquals(0, c.getHealth());
        assertTrue(c.isDead());
        assertEquals("DEAD", c.getState().name());
    }

    @Test
    void deadCannotAttackOrHeal() {
        DummyCharacter attacker = new DummyCharacter("att", 20);
        DummyCharacter target = new DummyCharacter("tgt", 20);

        attacker.setState(new DeadState());
        attacker.setHealth(0);

        int before = target.getHealth();
        attacker.attack(target);
        assertEquals(before, target.getHealth());

        attacker.heal(999);
        assertEquals(0, attacker.getHealth());
        assertTrue(attacker.isDead());
        assertEquals("DEAD", attacker.getState().name());
    }

    @Test
    void scaredStateExpiresAfterTurns() {
        DummyCharacter c = new DummyCharacter("c", 10);

        // Peur pendant 2 tours
        c.setState(new ScaredState(2));
        assertEquals("SCARED", c.getState().name());

        c.update();
        assertEquals("SCARED", c.getState().name());

        c.update();
        assertEquals("NORMAL", c.getState().name());
    }
}
