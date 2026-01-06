package com.conges.controller;

import java.util.List;
import java.util.Optional;

import com.conges.dao.SoldeCongeDAO;
import com.conges.model.Role;
import com.conges.model.SoldeConge;
import com.conges.model.Utilisateur;
import com.conges.service.SessionManager;

public class SoldeCongeController {
    private SoldeCongeDAO soldeDAO;
    private SessionManager sessionManager;
    
    public SoldeCongeController() {
        this.soldeDAO = SoldeCongeDAO.getInstance();
        this.sessionManager = SessionManager.getInstance();
    }
    
    /**
     * Récupère le solde de congé pour l'utilisateur connecté
     * @param annee L'année pour laquelle récupérer le solde
     * @return Une liste des soldes de congé pour l'année
     */
    public List<SoldeConge> getMesSoldes(int annee) {
        Utilisateur utilisateur = sessionManager.getUtilisateurConnecte();
        
        if (utilisateur == null) {
            return List.of();
        }
        
        return soldeDAO.getParUtilisateur(utilisateur.getId(), annee);
    }
    
    /**
     * Récupère un solde de congé spécifique
     * @param idSolde L'identifiant du solde
     * @return Le solde si trouvé
     */
    public Optional<SoldeConge> getSolde(int idSolde) {
        return soldeDAO.getParId(idSolde);
    }
    
    /**
     * Récupère le solde d'un utilisateur pour un type de congé et une année donnés
     * @param idUtilisateur L'identifiant de l'utilisateur
     * @param idTypeConge L'identifiant du type de congé
     * @param annee L'année
     * @return Le solde si trouvé
     */
    public Optional<SoldeConge> getSoldeUtilisateur(int idUtilisateur, int idTypeConge, int annee) {
        return soldeDAO.getParUtilisateurEtType(idUtilisateur, idTypeConge, annee);
    }
    
    /**
     * Récupère les soldes de congé d'un utilisateur (admin ou manager)
     * @param idUtilisateur L'identifiant de l'utilisateur
     * @param annee L'année
     * @return Une liste des soldes
     * @throws Exception Si l'utilisateur n'a pas les permissions
     */
    public List<SoldeConge> getSoldesUtilisateur(int idUtilisateur, int annee) throws Exception {
        Utilisateur utilisateur = sessionManager.getUtilisateurConnecte();
        
        if (utilisateur == null) {
            throw new Exception("Aucun utilisateur connecté");
        }
        
        // Un utilisateur peut voir ses propres soldes, les managers peuvent voir les soldes de leurs employés
        if (utilisateur.getId() != idUtilisateur && utilisateur.getRole() != Role.ADMIN 
            && utilisateur.getRole() != Role.MANAGER) {
            throw new Exception("Vous n'avez pas la permission de consulter ces soldes");
        }
        
        return soldeDAO.getParUtilisateur(idUtilisateur, annee);
    }
    
    /**
     * Ajuste le solde de congé (admin uniquement)
     * @param idSolde L'identifiant du solde
     * @param jours Le nombre de jours à ajouter (négatif pour retrancher)
     * @param motif Le motif de l'ajustement
     * @throws Exception Si l'utilisateur n'est pas admin
     */
    public void ajusterSolde(int idSolde, double jours, String motif) throws Exception {
        Utilisateur utilisateur = sessionManager.getUtilisateurConnecte();
        
        if (utilisateur == null || utilisateur.getRole() != Role.ADMIN) {
            throw new Exception("Accès refusé: seuls les administrateurs peuvent ajuster les soldes");
        }
        
        Optional<SoldeConge> soldeOpt = soldeDAO.getParId(idSolde);
        if (!soldeOpt.isPresent()) {
            throw new Exception("Solde introuvable");
        }
        
        SoldeConge solde = soldeOpt.get();
        solde.setJoursAlloues(solde.getJoursAlloues() + jours);
        
        soldeDAO.modifier(solde);
    }
    
    /**
     * Récupère le solde disponible pour l'utilisateur et un type de congé
     * @param idTypeConge L'identifiant du type de congé
     * @param annee L'année
     * @return Le nombre de jours disponibles
     */
    public double getSoldeDisponible(int idTypeConge, int annee) {
        Utilisateur utilisateur = sessionManager.getUtilisateurConnecte();
        
        if (utilisateur == null) {
            return 0;
        }
        
        Optional<SoldeConge> soldeOpt = soldeDAO.getParUtilisateurEtType(
            utilisateur.getId(), idTypeConge, annee);
        
        if (!soldeOpt.isPresent()) {
            return 0;
        }
        
        return soldeOpt.get().getSoldeDisponible();
    }
}
