package com.conges.controller;

import java.util.List;
import java.util.Optional;

import com.conges.dao.UtilisateurDAO;
import com.conges.model.Role;
import com.conges.model.Utilisateur;
import com.conges.service.SessionManager;

public class UtilisateurController {
    private UtilisateurDAO utilisateurDAO;
    private SessionManager sessionManager;
    
    public UtilisateurController() {
        this.utilisateurDAO = UtilisateurDAO.getInstance();
        this.sessionManager = SessionManager.getInstance();
    }
    
    /**
     * Récupère l'utilisateur actuellement connecté
     * @return L'utilisateur actuel
     */
    public Utilisateur getUtilisateurActuel() {
        return sessionManager.getUtilisateurConnecte();
    }
    
    /**
     * Récupère un utilisateur par son identifiant
     * @param id L'identifiant de l'utilisateur
     * @return L'utilisateur si trouvé
     */
    public Optional<Utilisateur> getUtilisateur(int id) {
        return utilisateurDAO.getParId(id);
    }
    
    /**
     * Récupère tous les utilisateurs (admin uniquement)
     * @return Une liste de tous les utilisateurs
     * @throws Exception Si l'utilisateur n'est pas admin
     */
    public List<Utilisateur> getTousUtilisateurs() throws Exception {
        Utilisateur utilisateur = sessionManager.getUtilisateurConnecte();
        
        if (utilisateur == null || utilisateur.getRole() != Role.ADMIN) {
            throw new Exception("Accès refusé: seuls les administrateurs peuvent accéder à cette fonction");
        }
        
        return utilisateurDAO.getTous();
    }
    
    /**
     * Crée un nouvel utilisateur (admin uniquement)
     * @param nom Le nom de l'utilisateur
     * @param prenom Le prénom de l'utilisateur
     * @param email L'email de l'utilisateur
     * @param motDePasse Le mot de passe de l'utilisateur
     * @param role Le rôle de l'utilisateur
     * @param departement Le département de l'utilisateur
     * @param idManager L'identifiant du manager
     * @return L'utilisateur créé
     * @throws Exception Si l'utilisateur n'est pas admin ou si l'email existe déjà
     */
    public Utilisateur creerUtilisateur(String nom, String prenom, String email, 
                                       String motDePasse, Role role, String departement, 
                                       Integer idManager) throws Exception {
        Utilisateur utilisateur = sessionManager.getUtilisateurConnecte();
        
        if (utilisateur == null || utilisateur.getRole() != Role.ADMIN) {
            throw new Exception("Accès refusé: seuls les administrateurs peuvent créer des utilisateurs");
        }
        
        // Vérifier si l'email existe déjà
        Optional<Utilisateur> existing = utilisateurDAO.getParEmail(email);
        if (existing.isPresent()) {
            throw new Exception("Cet email est déjà utilisé");
        }
        
        Utilisateur newUser = new Utilisateur(0, nom, prenom, email, motDePasse, 
                                             role, departement, java.time.LocalDate.now(), idManager);
        
        return utilisateurDAO.ajouter(newUser);
    }
    
    /**
     * Modifie les informations d'un utilisateur
     * @param idUtilisateur L'identifiant de l'utilisateur à modifier
     * @param nom Le nouveau nom
     * @param prenom Le nouveau prénom
     * @param departement Le nouveau département
     * @throws Exception Si l'utilisateur n'existe pas ou s'il n'a pas les permissions
     */
    public void modifierUtilisateur(int idUtilisateur, String nom, String prenom, 
                                   String departement) throws Exception {
        Utilisateur utilisateur = sessionManager.getUtilisateurConnecte();
        
        if (utilisateur == null) {
            throw new Exception("Aucun utilisateur connecté");
        }
        
        // Un utilisateur peut modifier ses propres infos, l'admin peut modifier tous
        if (utilisateur.getId() != idUtilisateur && utilisateur.getRole() != Role.ADMIN) {
            throw new Exception("Vous n'avez pas la permission de modifier cet utilisateur");
        }
        
        Optional<Utilisateur> userOpt = utilisateurDAO.getParId(idUtilisateur);
        if (!userOpt.isPresent()) {
            throw new Exception("Utilisateur introuvable");
        }
        
        Utilisateur user = userOpt.get();
        user.setNom(nom);
        user.setPrenom(prenom);
        user.setDepartement(departement);
        
        utilisateurDAO.modifier(user);
    }
    
    /**
     * Désactive un utilisateur (admin uniquement)
     * @param idUtilisateur L'identifiant de l'utilisateur
     * @throws Exception Si l'utilisateur n'est pas admin
     */
    public void desactiverUtilisateur(int idUtilisateur) throws Exception {
        Utilisateur utilisateur = sessionManager.getUtilisateurConnecte();
        
        if (utilisateur == null || utilisateur.getRole() != Role.ADMIN) {
            throw new Exception("Accès refusé: seuls les administrateurs peuvent désactiver des utilisateurs");
        }
        
        Optional<Utilisateur> userOpt = utilisateurDAO.getParId(idUtilisateur);
        if (!userOpt.isPresent()) {
            throw new Exception("Utilisateur introuvable");
        }
        
        Utilisateur user = userOpt.get();
        user.setActif(false);
        utilisateurDAO.modifier(user);
    }
    
    /**
     * Récupère les employés qui rapportent à un manager
     * @param idManager L'identifiant du manager
     * @return Une liste des employés
     */
    public List<Utilisateur> getEmployesParManager(int idManager) {
        return utilisateurDAO.getEmployesParManager(idManager);
    }
}
