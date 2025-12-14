package eu.telecomnancy.rpg.impl;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.team.Team;
import eu.telecomnancy.rpg.facade.TeamManager;
import eu.telecomnancy.rpg.patterns.observer.CharacterObserver;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implémentation simple de la façade TeamManager.
 *
 * Rôle :
 * - gérer les équipes (création/suppression)
 * - gérer l'ajout/retrait de personnages
 * - appliquer automatiquement des observers "globaux" sur les personnages gérés
 */
public class SimpleTeamManager implements TeamManager {

    /** Observers globaux appliqués à tous les personnages gérés par ce manager. */
    private final List<CharacterObserver> globalObservers = new ArrayList<>();

    /** Équipes gérées, indexées par leur nom. */
    private final Map<String, Team> teams = new HashMap<>();

    public SimpleTeamManager() {
        // constructeur par défaut
    }

    /**
     * Ajoute un observer global.
     * - il sera appliqué aux futurs personnages ajoutés
     * - et on l'attache aussi à tous les personnages déjà présents
     */
    public void addGlobalObserver(CharacterObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("observer cannot be null");
        }
        if (globalObservers.contains(observer)) {
            return;
        }

        globalObservers.add(observer);

        // On l'applique aussi aux persos déjà gérés
        for (Team team : teams.values()) {
            for (GameCharacter character : team.getPlayers()) {
                character.addObserver(observer);
            }
        }
    }

    /**
     * Retire un observer global.
     * Important : on le détache aussi de tous les personnages déjà abonnés.
     */
    public void removeGlobalObserver(CharacterObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("observer cannot be null");
        }
        if (!globalObservers.contains(observer)) {
            return;
        }

        // Détache de tous les persos gérés
        for (Team team : teams.values()) {
            for (GameCharacter character : team.getPlayers()) {
                character.removeObserver(observer);
            }
        }

        globalObservers.remove(observer);
    }

    /** Liste lecture seule des observers globaux. */
    public Collection<CharacterObserver> getGlobalObservers() {
        return Collections.unmodifiableList(globalObservers);
    }

    @Override
    public Team addTeam(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Team name cannot be null or blank");
        }
        if (teams.containsKey(name)) {
            throw new IllegalArgumentException("Team with name '" + name + "' already exists");
        }

        Team team = new Team(name);
        teams.put(name, team);
        return team;
    }

    @Override
    public void removeTeam(Team team) {
        if (team == null) {
            throw new IllegalArgumentException("team cannot be null");
        }

        Team managed = teams.get(team.getName());
        if (managed == null) {
            throw new IllegalArgumentException("Team is not managed by this TeamManager");
        }

        // On détache les observers globaux des persos de la team gérée
        for (GameCharacter player : managed.getPlayers()) {
            detachGlobalObservers(player);
        }

        teams.remove(managed.getName());
    }

    @Override
    public void addCharacterToTeam(GameCharacter character, Team team) {
        if (character == null || team == null) {
            throw new IllegalArgumentException("character and team cannot be null");
        }

        Team managed = ensureManagedAndGet(team);
        managed.addPlayer(character);

        // Abonnement auto aux observers globaux
        attachGlobalObservers(character);
    }

    @Override
    public void removeCharacterFromTeam(GameCharacter character, Team team) {
        if (character == null || team == null) {
            throw new IllegalArgumentException("character and team cannot be null");
        }

        Team managed = ensureManagedAndGet(team);

        // Désabonnement avant retrait
        detachGlobalObservers(character);
        managed.removePlayer(character);
    }

    @Override
    public GameCharacter getCharacter(Team team, String name) {
        if (team == null || name == null) {
            return null;
        }
        Team managed = ensureManagedAndGet(team);
        return managed.getPlayer(name);
    }

    @Override
    public Collection<GameCharacter> getCharactersInTeam(Team team) {
        if (team == null) {
            throw new IllegalArgumentException("team cannot be null");
        }
        Team managed = ensureManagedAndGet(team);
        return managed.getPlayers();
    }

    @Override
    public Collection<Team> getTeams() {
        return Collections.unmodifiableCollection(teams.values());
    }

    @Override
    public void clear() {
        // On détache avant de vider (propre côté références/observers)
        for (Team team : teams.values()) {
            for (GameCharacter player : team.getPlayers()) {
                detachGlobalObservers(player);
            }
        }
        teams.clear();
    }

    @Override
    public boolean containsTeam(Team team) {
        if (team == null) {
            return false;
        }
        return teams.containsKey(team.getName());
    }

    /**
     * Prototype : copie profonde d'une équipe.
     * Chaque personnage est dupliqué (copy) puis réabonné aux observers globaux.
     */
    @Override
    public Team copyTeam(String name, Team team) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Team name cannot be null or blank");
        }
        if (team == null) {
            throw new IllegalArgumentException("team cannot be null");
        }
        if (teams.containsKey(name)) {
            throw new IllegalArgumentException("Team with name '" + name + "' already exists");
        }

        Team copy = new Team(name);

        for (GameCharacter character : team.getPlayers()) {
            GameCharacter cloned = character.copy();
            copy.addPlayer(cloned);
            attachGlobalObservers(cloned);
        }

        teams.put(name, copy);
        return copy;
    }

    @Override
    public void resetTeams() {
        for (Team team : teams.values()) {
            team.reset();
        }
    }

    /** Abonne un personnage à tous les observers globaux. */
    private void attachGlobalObservers(GameCharacter character) {
        for (CharacterObserver observer : globalObservers) {
            character.addObserver(observer);
        }
    }

    /** Retire tous les observers globaux d'un personnage. */
    private void detachGlobalObservers(GameCharacter character) {
        for (CharacterObserver observer : globalObservers) {
            character.removeObserver(observer);
        }
    }

    /**
     * Récupère l'équipe réellement gérée par le manager (évite les mauvaises instances).
     */
    private Team ensureManagedAndGet(Team team) {
        Team managed = teams.get(team.getName());
        if (managed == null) {
            throw new IllegalArgumentException("Team is not managed by this TeamManager");
        }
        return managed;
    }
}