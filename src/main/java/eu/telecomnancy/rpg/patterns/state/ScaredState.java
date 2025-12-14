package eu.telecomnancy.rpg.patterns.state;

import eu.telecomnancy.rpg.domain.GameCharacter;

/**
 * ScaredState
 * -----------
 * État où le personnage a peur.
 * 
 * Un personnage effrayé attaque moins bien
 * (ou peut ne pas attaquer du tout).
 * Cet état est temporaire et disparaît après quelques tours.
 */
public class ScaredState extends AliveState {

    // Nombre de tours restants en état de peur
    private int remainingTurns;

    public ScaredState(int turns) {
        this.remainingTurns = turns;
    }

    @Override
    public String name() {
        return "SCARED";
    }

    @Override
    public void onEnter(GameCharacter c) {
        // Quand le personnage devient effrayé
        // on ne fait rien de spécial ici
    }

    @Override
    public void onExit(GameCharacter c) {
        // Quand la peur disparaît
        // rien de spécial à faire
    }

    @Override
    public void onAttack(GameCharacter attacker, GameCharacter target) {
        // Quand le personnage a peur :
        // - soit il n'attaque pas
        // - soit il attaque moins fort
        
        if (attacker == null || target == null) {
            return;
        }

        // Exemple simple : 50% de chance de ne rien faire
        if (Math.random() < 0.5) {
            return;
        }

        // Sinon, attaque normale mais via AliveState
        super.onAttack(attacker, target);
    }

    @Override
    public void onUpdate(GameCharacter self) {
        // À chaque tour, la peur diminue
        remainingTurns--;

        // Quand il n'y a plus de tours de peur,
        // le personnage redevient normal
        if (remainingTurns <= 0) {
            self.setState(new NormalState());
        }
    }
}
