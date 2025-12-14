package eu.telecomnancy.rpg.patterns.strategy;

public class AggressiveStrategy implements CombatStrategy {

    @Override
    public int modifyAttack(int attackValue) {
        return (int) (attackValue * 1.3);
    }

    @Override
    public int modifyIncomingDamage(int incomingDamage) {
        return (int) (incomingDamage * 1.2);
    }
}