package eu.telecomnancy.rpg.gui.controllers;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.team.Team;
import eu.telecomnancy.rpg.facade.TeamManager;
import eu.telecomnancy.rpg.gui.components.TeamCreationDialog;
import eu.telecomnancy.rpg.gui.components.TeamSelectionDialog;

import java.util.Collection;

/**
 * Contrôleur responsable de la gestion des équipes.
 * Gère la création, la sélection et la manipulation des équipes.
 */
public class TeamController {
    
    private final TeamManager teamManager;
    private final LogController logController;
    private CombatController combatController; // Non final car défini après construction
    
    public TeamController(TeamManager teamManager, LogController logController) {
        this.teamManager = teamManager;
        this.logController = logController;
        this.combatController = null; // Sera défini plus tard via setCombatController
    }
    
    /**
     * Définit le contrôleur de combat associé.
     * Nécessaire pour éviter les dépendances circulaires.
     */
    public void setCombatController(CombatController combatController) {
        this.combatController = combatController;
    }
    
    // Variables pour stocker les équipes par défaut
    private Team defaultTeam1;
    private Team defaultTeam2;
    
    /**
     * Charge des données de test pour démonstration.
     */
public void loadTestData() {
    if (defaultTeam1 != null || defaultTeam2 != null) {
        // Les données de test sont déjà présentes ; éviter les doublons
        return;
    }

    // Créer deux équipes de test
    defaultTeam1 = teamManager.addTeam("Heroes");
    defaultTeam2 = teamManager.addTeam("Monsters");
 
        // Ajouter des personnages à l'équipe des héros
        teamManager.addCharacterToTeam(new eu.telecomnancy.rpg.domain.Warrior("Aragorn"), defaultTeam1);
        teamManager.addCharacterToTeam(new eu.telecomnancy.rpg.domain.Wizard("Gandalf"), defaultTeam1);
        teamManager.addCharacterToTeam(new eu.telecomnancy.rpg.domain.Priest("Radagast"), defaultTeam1);
        
        // Ajouter des personnages à l'équipe des monstres
        teamManager.addCharacterToTeam(new eu.telecomnancy.rpg.domain.Warrior("Troll"), defaultTeam2);
        teamManager.addCharacterToTeam(new eu.telecomnancy.rpg.domain.Warrior("Goblin"), defaultTeam2);
        teamManager.addCharacterToTeam(new eu.telecomnancy.rpg.domain.Wizard("Dark Mage"), defaultTeam2);
        
        // Définir les équipes par défaut pour le combat
        if (combatController != null) {
            combatController.setTeams(defaultTeam1, defaultTeam2);
        }
    }
    
    /**
     * Retourne la première équipe par défaut (héros).
     */
    public Team getDefaultTeam1() {
        if (defaultTeam1 == null && !teamManager.getTeams().isEmpty()) {
            // Si pas encore définie mais des équipes existent, prendre la première
            return teamManager.getTeams().iterator().next();
        }
        return defaultTeam1;
    }
    
    /**
     * Retourne la deuxième équipe par défaut (monstres).
     */
    public Team getDefaultTeam2() {
        if (defaultTeam2 == null && teamManager.getTeams().size() > 1) {
            // Si pas encore définie mais au moins deux équipes existent, prendre la deuxième
            java.util.Iterator<Team> it = teamManager.getTeams().iterator();
            it.next(); // Sauter la première
            return it.next();
        }
        return defaultTeam2;
    }
    
    /**
     * Permet de sélectionner les équipes pour le combat.
     */
    public void selectTeamsForCombat() {
        // Vérifier l'état du combat
        if (combatController != null && combatController.isCombatInProgress()) {
            logController.addLogMessage("Combat already in progress! Please finish or reset the current combat.");
            return;
        }
        
        // Vérifier qu'il y a au moins deux équipes
        if (teamManager.getTeams().size() < 2) {
            logController.addLogMessage("Need at least two teams for combat! Please create more teams.");
            return;
        }
        
        // Ouvrir le dialogue de sélection d'équipes
        TeamSelectionDialog dialog = new TeamSelectionDialog(teamManager);
        Team[] selectedTeams = dialog.showAndWait();
        
        if (selectedTeams != null && combatController != null) {
            combatController.setTeams(selectedTeams[0], selectedTeams[1]);
        }
    }
    
    /**
     * Crée une nouvelle équipe via un dialogue.
     */
    public void createTeam() {
        TeamCreationDialog dialog = new TeamCreationDialog();
Team newTeam = dialog.showAndWait();
 
 if (newTeam != null) {
    // Ajouter l'équipe au gestionnaire
    Team team = teamManager.addTeam(newTeam.getName());

    // Vérifier la présence de personnages
    if (newTeam.getPlayers() != null && !newTeam.getPlayers().isEmpty()) {
        for (GameCharacter character : newTeam.getPlayers()) {
            teamManager.addCharacterToTeam(character, team);
        }
    } else {
        logController.addLogMessage("Team \"" + newTeam.getName() + "\" has no characters and was created empty.");
    }
     
     logController.addLogMessage("New team created: " + newTeam.getName() + " with " + newTeam.getPlayers().size() + " characters.");
 }
    }
    
    /**
     * Réinitialise toutes les équipes existantes.
     */
    public void resetAllTeams() {
        // Parcourir toutes les équipes
        for (Team team : teamManager.getTeams()) {
            team.reset();
        }
        
        logController.addLogMessage("All teams have been reset to full health.");
    }
    
    /**
     * Retourne le gestionnaire d'équipes.
     */
    public TeamManager getTeamManager() {
        return teamManager;
    }
    
    /**
     * Retourne toutes les équipes.
     */
    public Collection<Team> getAllTeams() {
        return teamManager.getTeams();
    }
}
