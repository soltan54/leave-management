package com.conges.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.conges.dao.DemandeCongeDAO;
import com.conges.model.DemandeConge;
import com.conges.model.StatutDemande;
import com.conges.model.Utilisateur;
import com.conges.service.CongeService;
import com.conges.service.SessionManager;

public class DemandeCongeController {
    private DemandeCongeDAO demandeDAO;
    private CongeService congeService;
    private SessionManager sessionManager;
    
    public DemandeCongeController() {
        this.demandeDAO = DemandeCongeDAO.getInstance();
        this.congeService = CongeService.getInstance();
        this.sessionManager = SessionManager.getInstance();
    }
    
    /**
     * Soumet une nouvelle demande de congé
     * @param idTypeConge L'identifiant du type de congé
     * @param dateDebut La date de début du congé
     * @param dateFin La date de fin du congé
     * @param motif Le motif de la demande
     * @return La demande de congé créée
     * @throws Exception Si la demande est invalide ou le solde insuffisant
     */
    public DemandeConge soumettreDemande(int idTypeConge, LocalDate dateDebut, 
                                        LocalDate dateFin, String motif) throws Exception {
        Utilisateur utilisateur = sessionManager.getUtilisateurConnecte();
        
        if (utilisateur == null) {
            throw new Exception("Aucun utilisateur connecté");
        }
        
        return congeService.soumettreDemande(utilisateur.getId(), idTypeConge, 
                                            dateDebut, dateFin, motif);
    }
    
    /**
     * Récupère toutes les demandes de congé de l'utilisateur connecté
     * @return Une liste des demandes de congé de l'utilisateur
     */
    public List<DemandeConge> getMesDemandes() {
        Utilisateur utilisateur = sessionManager.getUtilisateurConnecte();
        
        if (utilisateur == null) {
            return List.of();
        }
        
        return demandeDAO.getParUtilisateur(utilisateur.getId());
    }
    
    /**
     * Récupère les demandes en attente de validation
     * @return Une liste des demandes en attente
     */
    public List<DemandeConge> getDemandesEnAttente() {
        return demandeDAO.getParStatut(StatutDemande.EN_ATTENTE);
    }
    
    /**
     * Récupère une demande de congé par son identifiant
     * @param idDemande L'identifiant de la demande
     * @return La demande de congé si elle existe
     */
    public Optional<DemandeConge> getDemande(int idDemande) {
        return demandeDAO.getParId(idDemande);
    }
    
    /**
     * Approuve une demande de congé
     * @param idDemande L'identifiant de la demande
     * @param commentaire Un commentaire optionnel
     * @throws Exception Si la demande ne peut pas être approuvée
     */
    public void approuverDemande(int idDemande, String commentaire) throws Exception {
        Utilisateur validateur = sessionManager.getUtilisateurConnecte();
        
        if (validateur == null) {
            throw new Exception("Aucun validateur connecté");
        }
        
        congeService.approuverDemande(idDemande, validateur.getId(), commentaire);
    }
    
    /**
     * Rejette une demande de congé
     * @param idDemande L'identifiant de la demande
     * @param motifRejet Le motif du rejet
     * @throws Exception Si la demande ne peut pas être rejetée
     */
    public void rejeterDemande(int idDemande, String motifRejet) throws Exception {
        Utilisateur validateur = sessionManager.getUtilisateurConnecte();
        
        if (validateur == null) {
            throw new Exception("Aucun validateur connecté");
        }
        
        congeService.refuserDemande(idDemande, validateur.getId(), motifRejet);
    }
    
    /**
     * Annule une demande de congé
     * @param idDemande L'identifiant de la demande
     * @throws Exception Si la demande ne peut pas être annulée
     */
    public void annulerDemande(int idDemande) throws Exception {
        Optional<DemandeConge> demandeOpt = demandeDAO.getParId(idDemande);
        
        if (!demandeOpt.isPresent()) {
            throw new Exception("Demande introuvable");
        }
        
        DemandeConge demande = demandeOpt.get();
        Utilisateur utilisateur = sessionManager.getUtilisateurConnecte();
        
        if (utilisateur == null || demande.getIdUtilisateur() != utilisateur.getId()) {
            throw new Exception("Vous n'avez pas la permission d'annuler cette demande");
        }
        
        // Annuler en changeant le statut
        demande.setStatut(StatutDemande.ANNULEE);
        demandeDAO.modifier(demande);
    }
}
