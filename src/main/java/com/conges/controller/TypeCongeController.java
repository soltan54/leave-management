package com.conges.controller;

import java.util.List;
import java.util.Optional;

import com.conges.dao.TypeCongeDAO;
import com.conges.model.Role;
import com.conges.model.TypeConge;
import com.conges.model.Utilisateur;
import com.conges.service.SessionManager;

public class TypeCongeController {
    private TypeCongeDAO typeCongeDAO;
    private SessionManager sessionManager;
    
    public TypeCongeController() {
        this.typeCongeDAO = TypeCongeDAO.getInstance();
        this.sessionManager = SessionManager.getInstance();
    }
    
    /**
     * Récupère tous les types de congé disponibles
     * @return Une liste de tous les types de congé
     */
    public List<TypeConge> getTousLesTypes() {
        return typeCongeDAO.getTous();
    }
    
    /**
     * Récupère un type de congé par son identifiant
     * @param id L'identifiant du type de congé
     * @return Le type de congé si trouvé
     */
    public Optional<TypeConge> getType(int id) {
        return typeCongeDAO.getParId(id);
    }
    
    /**
     * Crée un nouveau type de congé (admin uniquement)
     * @param nom Le nom du type de congé
     * @param joursMaxParAn Le nombre maximum de jours par année
     * @param description La description du type de congé
     * @return Le type de congé créé
     * @throws Exception Si l'utilisateur n'est pas admin
     */
    public TypeConge creerType(String nom, int joursMaxParAn, String description) throws Exception {
        Utilisateur utilisateur = sessionManager.getUtilisateurConnecte();
        
        if (utilisateur == null || utilisateur.getRole() != Role.ADMIN) {
            throw new Exception("Accès refusé: seuls les administrateurs peuvent créer des types de congé");
        }
        
        TypeConge typeConge = new TypeConge(0, nom, description, joursMaxParAn, false);
        return typeCongeDAO.ajouter(typeConge);
    }
    
    /**
     * Modifie un type de congé existant (admin uniquement)
     * @param id L'identifiant du type de congé
     * @param nom Le nouveau nom
     * @param joursMaxParAn Le nouveau nombre de jours max par année
     * @param description La nouvelle description
     * @throws Exception Si l'utilisateur n'est pas admin ou le type n'existe pas
     */
    public void modifierType(int id, String nom, int joursMaxParAn, String description) throws Exception {
        Utilisateur utilisateur = sessionManager.getUtilisateurConnecte();
        
        if (utilisateur == null || utilisateur.getRole() != Role.ADMIN) {
            throw new Exception("Accès refusé: seuls les administrateurs peuvent modifier les types de congé");
        }
        
        Optional<TypeConge> typeOpt = typeCongeDAO.getParId(id);
        if (!typeOpt.isPresent()) {
            throw new Exception("Type de congé introuvable");
        }
        
        TypeConge typeConge = typeOpt.get();
        typeConge.setNom(nom);
        typeConge.setJoursMaxParAn(joursMaxParAn);
        typeConge.setDescription(description);
        
        typeCongeDAO.modifier(typeConge);
    }
    
    /**
     * Supprime un type de congé (admin uniquement)
     * @param id L'identifiant du type de congé
     * @throws Exception Si l'utilisateur n'est pas admin
     */
    public void supprimerType(int id) throws Exception {
        Utilisateur utilisateur = sessionManager.getUtilisateurConnecte();
        
        if (utilisateur == null || utilisateur.getRole() != Role.ADMIN) {
            throw new Exception("Accès refusé: seuls les administrateurs peuvent supprimer les types de congé");
        }
        
        typeCongeDAO.supprimer(id);
    }
}
