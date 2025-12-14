package eu.telecomnancy.rpg.domain.team;

import eu.telecomnancy.rpg.domain.GameCharacter;

/**
 * Pattern Builder pour construire une équipe étape par étape.
 * Le builder peut être réutilisé pour construire plusieurs équipes.
 */
public class TeamBuilder {

    private Team team;

    /**
     * Crée un builder pour une nouvelle équipe.
     */
    public TeamBuilder(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Team name cannot be null or empty");
        }
        this.team = new Team(name);
    }

    /**
     * Ajoute un personnage à l'équipe en construction.
     */
    public TeamBuilder addPlayer(GameCharacter character) {
        if (character == null) {
            throw new IllegalArgumentException("Character cannot be null");
        }
        this.team.addPlayer(character);
        return this;
    }

    /**
     * Retire un personnage de l'équipe en construction.
     */
    public TeamBuilder removePlayer(GameCharacter character) {
        if (character == null) {
            throw new IllegalArgumentException("Character cannot be null");
        }
        this.team.removePlayer(character);
        return this;
    }

    /**
     * Construit l'équipe finale et réinitialise le builder
     * pour permettre la création d'une nouvelle équipe.
     */
    public Team build() {
        Team product = this.team;

        // Réinitialisation pour rendre le builder réutilisable
        this.team = new Team(product.getName());

        return product;
    }
}