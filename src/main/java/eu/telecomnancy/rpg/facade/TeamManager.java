package eu.telecomnancy.rpg.facade;

import java.util.Collection;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.team.Team;

// The following interface describes the functions of a team manager facade
// The team manager helps to manage collection of teams, to create
// teams, to add or remove characters from a team, to get the list of
// characters in a team, to get the list of teams, and so on.
public interface TeamManager {
    Team addTeam(String name);
    void removeTeam(Team team);
    void addCharacterToTeam(GameCharacter character, Team team);
    void removeCharacterFromTeam(GameCharacter character, Team team);
    GameCharacter getCharacter(Team team, String name);
    Collection<GameCharacter> getCharactersInTeam(Team team);
    Collection<Team> getTeams();
    void clear();
    boolean containsTeam(Team team);
    Team copyTeam(String name, Team team);
    // TeamBuilder getTeamBuilder();
    
    /**
     * Réinitialise toutes les équipes gérées par ce gestionnaire.
     * Cela restaure notamment les points de vie de tous les personnages à leur valeur maximale.
     */
    void resetTeams();

    
}
