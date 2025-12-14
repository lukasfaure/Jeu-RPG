package eu.telecomnancy.rpg;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.patterns.decorator.ArmoredDecorator;
import eu.telecomnancy.rpg.patterns.decorator.InvincibleDecorator;
import eu.telecomnancy.rpg.patterns.visitor.DamageVisitor;

public class DecoratorTest {

    @Test
    void armoredDecorator_reducesDamageTakenComparedToBase() {
        int rawDamage = 40;

        // Même personnage : on mesure d'abord sans décorateur, puis avec décorateur
        Warrior w = new Warrior("Conan");
        w.setHealth(w.getMaxHealth());

        int hp0 = w.getHealth();
        w.applyDamage(rawDamage);
        int takenBase = hp0 - w.getHealth();

        // Reset HP, puis on applique le même damage via un décorateur d'armure
        w.setHealth(w.getMaxHealth());
        GameCharacter armored = new ArmoredDecorator(w, 0.30);

        int hp1 = armored.getHealth();
        armored.applyDamage(rawDamage);
        int takenArmored = hp1 - armored.getHealth();

        assertTrue(takenArmored < takenBase, "Armored should reduce damage taken");
    }

    @Test
    void invincibleDecorator_neverDropsBelowOneHpWhenAlive() {
        Warrior w = new Warrior("Conan");
        w.setHealth(5);

        GameCharacter inv = new InvincibleDecorator(w);
        inv.applyDamage(999);

        assertEquals(1, inv.getHealth(), "Invincible should keep HP >= 1 if character was alive");
    }

    @Test
    void decorators_canBeStacked() {
        Warrior w = new Warrior("Conan");
        w.setHealth(10);

        GameCharacter stacked = new InvincibleDecorator(new ArmoredDecorator(w, 0.50));
        stacked.applyDamage(999);

        assertEquals(1, stacked.getHealth(), "Stacked decorators should still keep HP >= 1");
    }

    @Test
    void visitor_stillWorksThroughDecorator() {
        Warrior w = new Warrior("Conan");
        w.setHealth(w.getMaxHealth());

        GameCharacter armored = new ArmoredDecorator(w);

        int hp0 = armored.getHealth();
        armored.accept(new DamageVisitor(10));

        // Le visitor doit toujours pouvoir déclencher des effets via le décorateur
        assertTrue(armored.getHealth() < hp0, "DamageVisitor should reduce health through decorator");
    }
}