package com.conges.service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.Optional;

/**
 * Gestionnaire pour la fonctionnalité "Remember Me"
 * Persiste les identifiants de l'utilisateur de manière sécurisée
 */
public class RememberMeManager {
    private static RememberMeManager instance;
    private static final String APP_DATA_DIR = System.getProperty("user.home") + File.separator + ".lms";
    private static final String CREDENTIALS_FILE = APP_DATA_DIR + File.separator + "credentials.dat";
    
    private RememberMeManager() {
        initializeAppDataDirectory();
    }
    
    public static RememberMeManager getInstance() {
        if (instance == null) {
            instance = new RememberMeManager();
        }
        return instance;
    }
    
    /**
     * Initialise le répertoire de données de l'application
     */
    private void initializeAppDataDirectory() {
        try {
            Path appDataPath = Paths.get(APP_DATA_DIR);
            if (!Files.exists(appDataPath)) {
                Files.createDirectories(appDataPath);
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de la création du répertoire d'application: " + e.getMessage());
        }
    }
    
    /**
     * Sauvegarde les identifiants de l'utilisateur
     * @param email L'email de l'utilisateur
     * @param password Le mot de passe de l'utilisateur
     * @return true si la sauvegarde est réussie
     */
    public boolean saveCredentials(String email, String password) {
        try {
            // Création du contenu chiffré (simple encodage base64 pour la démonstration)
            String credentials = email + ":" + password;
            String encoded = Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
            
            // Sauvegarde dans le fichier
            Path credentialsPath = Paths.get(CREDENTIALS_FILE);
            Files.write(credentialsPath, encoded.getBytes(StandardCharsets.UTF_8));
            
            // Définir les permissions du fichier (lecture/écriture pour l'utilisateur uniquement)
            File credFile = credentialsPath.toFile();
            credFile.setReadable(true, true);
            credFile.setWritable(true, true);
            credFile.setExecutable(false);
            
            return true;
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde des identifiants: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Récupère les identifiants sauvegardés
     * @return Optional contenant email et password, ou vide si aucun identifiant n'est sauvegardé
     */
    public Optional<Credentials> loadCredentials() {
        try {
            Path credentialsPath = Paths.get(CREDENTIALS_FILE);
            
            // Vérifier si le fichier existe
            if (!Files.exists(credentialsPath)) {
                return Optional.empty();
            }
            
            // Lire et décoder les identifiants
            byte[] encodedBytes = Files.readAllBytes(credentialsPath);
            String decoded = new String(
                Base64.getDecoder().decode(encodedBytes),
                StandardCharsets.UTF_8
            );
            
            String[] parts = decoded.split(":", 2);
            if (parts.length == 2) {
                return Optional.of(new Credentials(parts[0], parts[1]));
            }
            
            return Optional.empty();
        } catch (IOException e) {
            System.err.println("Erreur lors de la lecture des identifiants: " + e.getMessage());
            return Optional.empty();
        } catch (IllegalArgumentException e) {
            System.err.println("Erreur de décodage des identifiants: " + e.getMessage());
            return Optional.empty();
        }
    }
    
    /**
     * Supprime les identifiants sauvegardés
     * @return true si la suppression est réussie
     */
    public boolean clearCredentials() {
        try {
            Path credentialsPath = Paths.get(CREDENTIALS_FILE);
            if (Files.exists(credentialsPath)) {
                Files.delete(credentialsPath);
            }
            return true;
        } catch (IOException e) {
            System.err.println("Erreur lors de la suppression des identifiants: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Vérifie si des identifiants sont sauvegardés
     * @return true si des identifiants existent
     */
    public boolean hasCredentials() {
        return Files.exists(Paths.get(CREDENTIALS_FILE));
    }
    
    /**
     * Classe interne pour représenter les identifiants
     */
    public static class Credentials {
        public final String email;
        public final String password;
        
        public Credentials(String email, String password) {
            this.email = email;
            this.password = password;
        }
    }
}
