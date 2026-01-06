package com.conges;

import com.conges.database.DatabaseConnection;
import com.conges.view.LoginView;

import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        // Initialiser la connexion à la base de données
        DatabaseConnection.getInstance();
        
        LoginView loginView = new LoginView();
        loginView.show(primaryStage);
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
