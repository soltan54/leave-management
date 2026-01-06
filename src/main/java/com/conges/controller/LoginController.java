package com.conges.controller;

import java.util.Optional;

import com.conges.dao.UtilisateurDAO;
import com.conges.model.Utilisateur;
import com.conges.service.SessionManager;

public class LoginController {
    private UtilisateurDAO utilisateurDAO;
    private SessionManager sessionManager;
    
    public LoginController() {
        this.utilisateurDAO = UtilisateurDAO.getInstance();
        this.sessionManager = SessionManager.getInstance();
    }
    
    /**
     * Authentifie un utilisateur avec email et mot de passe
     * @param email L'email de l'utilisateur
     * @param motDePasse Le mot de passe de l'utilisateur
     * @return true si l'authentification est réussie, false sinon
     */
    public boolean authentifier(String email, String motDePasse) {
        if (email == null || email.trim().isEmpty() || motDePasse == null || motDePasse.isEmpty()) {
            return false;
        }
        
        Optional<Utilisateur> utilisateur = utilisateurDAO.getParEmail(email);
        
        if (!utilisateur.isPresent()) {
            return false;
        }
        
        Utilisateur user = utilisateur.get();
        
        if (!user.isActif()) {
            return false;
        }
        
        // Vérification du mot de passe
        if (!verifierMotDePasse(motDePasse, user.getMotDePasse())) {
            return false;
        }
        
        // Créer une session
        sessionManager.setUtilisateurConnecte(user);
        return true;
    }
    
    /**
     * Vérifie le mot de passe (à améliorer avec hachage)
     * @param motDePasseSaisi Le mot de passe saisi
     * @param motDePasseStocke Le mot de passe stocké
     * @return true si les mots de passe correspondent
     */
    private boolean verifierMotDePasse(String motDePasseSaisi, String motDePasseStocke) {
        // TODO: Implémenter le hachage des mots de passe (BCrypt, etc.)
        return motDePasseSaisi.equals(motDePasseStocke);
    }
    
    /**
     * Déconnecte l'utilisateur actuel
     */
    public void deconnecter() {
        sessionManager.deconnecter();
    }
    
    /**
     * Récupère l'utilisateur actuellement connecté
     * @return L'utilisateur actuel ou null si aucun utilisateur n'est connecté
     */
    public Utilisateur getUtilisateurConnecte() {
        return sessionManager.getUtilisateurConnecte();
    }
}
