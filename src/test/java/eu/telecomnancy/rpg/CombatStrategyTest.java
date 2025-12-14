package eu.telecomnancy.rpg;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.patterns.strategy.AggressiveStrategy;
import eu.telecomnancy.rpg.patterns.strategy.CombatStrategy;
import eu.telecomnancy.rpg.patterns.strategy.DefensiveStrategy;
import eu.telecomnancy.rpg.patterns.strategy.NeutralStrategy;

public class CombatStrategyTest {

    @Test
    void aggressiveStrategyDealsMoreDamage() {
        CombatStrategy aggressive = new AggressiveStrategy();
        int baseAttack = 10;

        int modified = aggressive.modifyAttack(baseAttack);

        assertTrue(modified > baseAttack);
    }

    @Test
    void defensiveStrategyReducesIncomingDamage() {
        CombatStrategy defensive = new DefensiveStrategy();
        int damage = 20;

        int modified = defensive.modifyIncomingDamage(damage);

        assertTrue(modified < damage);
    }

    @Test
    void changingStrategyAffectsAttackModifier() {
        int baseAttack = 100;

        CombatStrategy neutral = new NeutralStrategy();
        CombatStrategy aggressive = new AggressiveStrategy();

        int neutralAttack = neutral.modifyAttack(baseAttack);
        int aggressiveAttack = aggressive.modifyAttack(baseAttack);

        assertTrue(aggressiveAttack > neutralAttack);
    }

    @Test
    void defensiveStrategyReducesDamageTakenComparedToNeutral() {
        Warrior w = new Warrior("Conan");

        int rawDamage = 20;

        // Neutre
        w.setStrategy(new NeutralStrategy());
        int hp0 = w.getHealth();
        w.applyDamage(rawDamage);
        int takenNeutral = hp0 - w.getHealth();

        // Reset HP
        w.setHealth(w.getMaxHealth());

        // Défensif
        w.setStrategy(new DefensiveStrategy());
        int hp1 = w.getHealth();
        w.applyDamage(rawDamage);
        int takenDefensive = hp1 - w.getHealth();

        assertTrue(takenDefensive < takenNeutral,
                "Defensive should reduce damage taken compared to Neutral");
    }
}