package com.conges.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.conges.dao.DemandeCongeDAO;
import com.conges.dao.SoldeCongeDAO;
import com.conges.dao.TypeCongeDAO;
import com.conges.dao.UtilisateurDAO;
import com.conges.model.DemandeConge;
import com.conges.model.SoldeConge;
import com.conges.model.StatutDemande;
import com.conges.model.TypeConge;
import com.conges.model.Utilisateur;


public class CongeService {
    private static CongeService instance;
    private DemandeCongeDAO demandeDAO;
    private SoldeCongeDAO soldeDAO;
    private TypeCongeDAO typeCongeDAO;
    private UtilisateurDAO utilisateurDAO;
    
    private CongeService() {
        this.demandeDAO = DemandeCongeDAO.getInstance();
        this.soldeDAO = SoldeCongeDAO.getInstance();
        this.typeCongeDAO = TypeCongeDAO.getInstance();
        this.utilisateurDAO = UtilisateurDAO.getInstance();
    }
    
    public static CongeService getInstance() {
        if (instance == null) {
            instance = new CongeService();
        }
        return instance;
    }
    

    public DemandeConge soumettreDemande(int idUtilisateur, int idTypeConge, 
                                         LocalDate dateDebut, LocalDate dateFin, String motif) 
            throws Exception {

        if (dateDebut.isAfter(dateFin)) {
            throw new Exception("La date de début doit être avant la date de fin");
        }

        if (dateDebut.isBefore(LocalDate.now())) {
            throw new Exception("La date de début ne peut pas être dans le passé");
        }

        int annee = LocalDate.now().getYear();
        
        DemandeConge demande = new DemandeConge(0, idUtilisateur, idTypeConge, 
            dateDebut, dateFin, motif);
        
        Optional<SoldeConge> soldeOpt = soldeDAO.getParUtilisateurEtType(
            idUtilisateur, idTypeConge, annee);
        
        SoldeConge solde;
        if (soldeOpt.isPresent()) {
            solde = soldeOpt.get();
        } else {
            Optional<TypeConge> typeCongeOpt = typeCongeDAO.getParId(idTypeConge);
            if (!typeCongeOpt.isPresent()) {
                throw new Exception("Type de congé introuvable");
            }
            
            TypeConge typeConge = typeCongeOpt.get();
            solde = new SoldeConge(0, idUtilisateur, idTypeConge, 
                annee, typeConge.getJoursMaxParAn(), 0, 0);
            solde = soldeDAO.ajouter(solde);
            
            System.out.println("Solde créé automatiquement pour l'utilisateur #" + idUtilisateur + 
                " - Type: " + typeConge.getNom() + " - Année: " + annee);
        }
        
        
        if (solde.getSoldeDisponible() < demande.getNombreJours()) {
            throw new Exception("Solde insuffisant pour ce type de congé");
        }
        
        
        solde.setJoursEnAttente(solde.getJoursEnAttente() + demande.getNombreJours());
        soldeDAO.modifier(solde);
        
        return demandeDAO.ajouter(demande);
    }
    

    public void approuverDemande(int idDemande, int idValidateur, String commentaire) 
            throws Exception {
        
        Optional<DemandeConge> demandeOpt = demandeDAO.getParId(idDemande);
        if (!demandeOpt.isPresent()) {
            throw new Exception("Demande introuvable");
        }
        
        DemandeConge demande = demandeOpt.get();
        if (demande.getStatut() != StatutDemande.EN_ATTENTE) {
            throw new Exception("Seules les demandes en attente peuvent être approuvées");
        }
        
       
        demande.setStatut(StatutDemande.APPROUVEE);
        demande.setIdValidateur(idValidateur);
        demande.setDateValidation(LocalDate.now());
        demande.setCommentaireValidation(commentaire);
        demandeDAO.modifier(demande);

        int annee = demande.getDateDebut().getYear();
        Optional<SoldeConge> soldeOpt = soldeDAO.getParUtilisateurEtType(
            demande.getIdUtilisateur(), demande.getIdTypeConge(), annee);
        
        if (soldeOpt.isPresent()) {
            SoldeConge solde = soldeOpt.get();
            solde.setJoursEnAttente(solde.getJoursEnAttente() - demande.getNombreJours());
            solde.setJoursUtilises(solde.getJoursUtilises() + demande.getNombreJours());
            soldeDAO.modifier(solde);
        }
    }
    

    public void refuserDemande(int idDemande, int idValidateur, String commentaire) 
            throws Exception {
        
        Optional<DemandeConge> demandeOpt = demandeDAO.getParId(idDemande);
        if (!demandeOpt.isPresent()) {
            throw new Exception("Demande introuvable");
        }
        
        DemandeConge demande = demandeOpt.get();
        if (demande.getStatut() != StatutDemande.EN_ATTENTE) {
            throw new Exception("Seules les demandes en attente peuvent être refusées");
        }

        demande.setStatut(StatutDemande.REFUSEE);
        demande.setIdValidateur(idValidateur);
        demande.setCommentaireValidation(commentaire);
        demandeDAO.modifier(demande);
        
        
        int annee = demande.getDateDebut().getYear();
        Optional<SoldeConge> soldeOpt = soldeDAO.getParUtilisateurEtType(
            demande.getIdUtilisateur(), demande.getIdTypeConge(), annee);

        if (soldeOpt.isPresent()) {
            SoldeConge solde = soldeOpt.get();
            solde.setJoursEnAttente(solde.getJoursEnAttente() - demande.getNombreJours());
            soldeDAO.modifier(solde);
        }
    }
    

    public List<DemandeConge> getDemandesEmploye(int idEmploye) {
        return demandeDAO.getParUtilisateur(idEmploye);
    }
    

    public List<DemandeConge> getDemandesEquipe(int idManager) {
        List<Utilisateur> employes = utilisateurDAO.getEmployesParManager(idManager);
        List<Integer> idsEmployes = employes.stream()
            .map(Utilisateur::getId)
            .toList();
        return demandeDAO.getDemandesEquipe(idsEmployes);
    }
    

    public List<SoldeConge> getSoldesEmploye(int idEmploye) {
        int anneeActuelle = LocalDate.now().getYear();
        return soldeDAO.getParUtilisateur(idEmploye, anneeActuelle);
    }
    

    public List<TypeConge> getTypesConge() {
        return typeCongeDAO.getTous();
    }
}
