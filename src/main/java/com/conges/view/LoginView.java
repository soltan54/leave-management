package com.conges.view;

import java.util.Optional;

import com.conges.dao.UtilisateurDAO;
import com.conges.model.Utilisateur;
import com.conges.service.RememberMeManager;
import com.conges.service.SessionManager;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

public class LoginView {
    private Stage stage;
    private TextField emailField;
    private PasswordField passwordField;
    private Label messageLabel;
    private CheckBox rememberMeCheckBox;
    private boolean isDarkMode = false;
    private HBox mainContainer;
    private VBox leftPane;
    private VBox rightPane;
    private Button darkModeToggle;
    
    public void show(Stage primaryStage) {
        this.stage = primaryStage;

        stage.setTitle("Leave Management System - Login");
        stage.setWidth(1200);
        stage.setHeight(700);
        stage.setMinWidth(1000);
        stage.setMinHeight(650);

        mainContainer = new HBox();
        mainContainer.setStyle("-fx-background-color: #ffffff;");

        // Left side - Branding with gradient background
        leftPane = createBrandingPane();
        HBox.setHgrow(leftPane, Priority.ALWAYS);

        // Right side - Login Form
        rightPane = createFormPane();
        HBox.setHgrow(rightPane, Priority.ALWAYS);

        mainContainer.getChildren().addAll(leftPane, rightPane);

        Scene scene = new Scene(mainContainer);
        stage.setScene(scene);
        stage.show();

        // Charger les identifiants sauvegardés si disponibles
        loadSavedCredentials();

        // Animate components
        animateComponentsEntry(rightPane);
    }

    private VBox createBrandingPane() {
        VBox leftPane = new VBox(15);
        leftPane.setPadding(new Insets(40, 35, 35, 35));
        leftPane.setAlignment(Pos.TOP_CENTER);
        leftPane.setStyle("-fx-background-color: #1a472a;");

        // Welcome Message
        Label welcomeLabel = new Label("Welcome to");
        welcomeLabel.setFont(Font.font("Arial", 12));
        welcomeLabel.setTextFill(Color.web("#a1e5b8"));

        // Company Logo - Text based
        Label logoLabel = new Label("LMS");
        logoLabel.setFont(Font.font("Arial", FontWeight.BOLD, 48));
        logoLabel.setTextFill(Color.web("#4ade80"));
        VBox logoBox = new VBox();
        logoBox.setAlignment(Pos.CENTER);
        logoBox.setPrefHeight(70);
        logoBox.getChildren().add(logoLabel);

        // Company Name - Bold and Professional
        Label companyLabel = new Label("LeaveFlow");
        companyLabel.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        companyLabel.setTextFill(Color.web("#4ade80"));
        companyLabel.setAlignment(Pos.CENTER);

        // Tagline with accent color
        Label taglineLabel = new Label("Professional Leave Management");
        taglineLabel.setFont(Font.font("Arial", 11));
        taglineLabel.setTextFill(Color.web("#86efac"));
        taglineLabel.setAlignment(Pos.CENTER);

        // Separator
        Label separator = new Label("───────────────────");
        separator.setTextFill(Color.web("#22c55e"));
        separator.setFont(Font.font("Arial", 11));
        separator.setAlignment(Pos.CENTER);
        VBox separatorBox = new VBox();
        separatorBox.setAlignment(Pos.CENTER);
        separatorBox.getChildren().add(separator);

        // Features List with Icons - More Compact
        VBox featuresBox = new VBox(8);
        featuresBox.setPadding(new Insets(12, 0, 0, 0));

        String[][] features = {
            {"[+]", "Streamlined Requests"},
            {"[*]", "Real-time Tracking"},
            {"[✓]", "Auto Approvals"},
            {"[!]", "Notifications"}
        };

        for (int i = 0; i < features.length; i++) {
            HBox featureItem = createFeatureItem(features[i][0], features[i][1], i);
            featuresBox.getChildren().add(featureItem);
        }

        // Add all components with proper spacing
        leftPane.getChildren().addAll(
            welcomeLabel, logoBox, companyLabel, taglineLabel,
            separatorBox, featuresBox
        );
        
        VBox.setVgrow(featuresBox, Priority.ALWAYS);

        // Fade-in animation
        FadeTransition fadeIn = new FadeTransition(Duration.millis(800), leftPane);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();

        return leftPane;
    }

    private HBox createFeatureItem(String icon, String text, int index) {
        HBox featureItem = new HBox(8);
        featureItem.setAlignment(Pos.CENTER_LEFT);
        featureItem.setPadding(new Insets(6, 10, 6, 10));
        featureItem.setStyle(
            "-fx-background-radius: 6;" +
            "-fx-background-color: rgba(74, 222, 128, 0.05);"
        );

        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        iconLabel.setTextFill(Color.web("#4ade80"));
        iconLabel.setPrefWidth(20);

        Label textLabel = new Label(text);
        textLabel.setFont(Font.font("Arial", 11));
        textLabel.setTextFill(Color.web("#d1fae5"));
        textLabel.setWrapText(true);

        featureItem.getChildren().addAll(iconLabel, textLabel);

        // Hover effect
        featureItem.setOnMouseEntered(e -> {
            featureItem.setStyle(
                "-fx-background-color: rgba(74, 222, 128, 0.12);" +
                "-fx-background-radius: 6;" +
                "-fx-cursor: hand;"
            );
        });

        featureItem.setOnMouseExited(e -> {
            featureItem.setStyle(
                "-fx-background-color: rgba(74, 222, 128, 0.05);" +
                "-fx-background-radius: 6;"
            );
        });

        // Staggered fade-in animation
        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), featureItem);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.setDelay(Duration.millis(index * 80));
        fadeIn.play();

        return featureItem;
    }

    private VBox createFormPane() {
        VBox rightPane = new VBox();
        rightPane.setAlignment(Pos.CENTER);
        rightPane.setPadding(new Insets(40));
        rightPane.setStyle(isDarkMode ?
            "-fx-background-color: #0f0f1e;" :
            "-fx-background-color: #ffffff;");

        VBox formBox = new VBox(20);
        formBox.setMaxWidth(350);
        formBox.setPadding(new Insets(40));
        formBox.setStyle(isDarkMode ?
            "-fx-background-color: #1a1a2e;" +
            "-fx-background-radius: 15;" +
            "-fx-border-color: #2d2d44;" +
            "-fx-border-radius: 15;" +
            "-fx-border-width: 1;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 20, 0, 0, 10);" :
            "-fx-background-color: white;" +
            "-fx-background-radius: 15;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 20, 0, 0, 10);");

        // Title
        Label titleLabel = new Label("Welcome Back");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        titleLabel.setTextFill(isDarkMode ? Color.WHITE : Color.web("#1a472a"));

        Label subtitleLabel = new Label("Sign in to your account");
        subtitleLabel.setFont(Font.font("Arial", 12));
        subtitleLabel.setTextFill(isDarkMode ? Color.web("#aaaaaa") : Color.web("#6b7280"));

        // Email field
        VBox emailContainer = createInputContainer("📧 Email", "name@company.com", false);
        emailField = (TextField) emailContainer.lookup(".email-field");

        // Password field
        VBox passwordContainer = createInputContainer("🔒 Password", "••••••••", true);
        passwordField = (PasswordField) passwordContainer.lookup(".password-field");

        // Remember Me Checkbox
        HBox rememberBox = new HBox(10);
        rememberBox.setAlignment(Pos.CENTER_LEFT);
        rememberMeCheckBox = new CheckBox("Remember me");
        rememberMeCheckBox.setFont(Font.font("Arial", 12));
        rememberMeCheckBox.setTextFill(isDarkMode ? Color.web("#aaaaaa") : Color.web("#374151"));
        rememberMeCheckBox.setStyle(isDarkMode ?
            "-fx-text-fill: #aaaaaa;" :
            "-fx-text-fill: #374151;");
        rememberBox.getChildren().add(rememberMeCheckBox);

        // Login Button
        Button loginButton = new Button("Sign In");
        loginButton.setPrefWidth(Double.MAX_VALUE);
        loginButton.setPrefHeight(45);
        loginButton.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 14));
        loginButton.setStyle(
            "-fx-background-color: linear-gradient(to right, #16a34a 0%, #22c55e 100%);" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;" +
            "-fx-padding: 10;" +
            "-fx-effect: dropshadow(gaussian, rgba(34, 197, 94, 0.3), 10, 0, 0, 0);"
        );
        loginButton.setOnAction(e -> handleLogin());

        // Button hover effects
        loginButton.setOnMouseEntered(e -> {
            loginButton.setStyle(
                "-fx-background-color: linear-gradient(to right, #15803d 0%, #1ea853 100%);" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;" +
                "-fx-padding: 10;" +
                "-fx-effect: dropshadow(gaussian, rgba(34, 197, 94, 0.5), 15, 0, 0, 5);"
            );
        });
        loginButton.setOnMouseExited(e -> {
            loginButton.setStyle(
                "-fx-background-color: linear-gradient(to right, #16a34a 0%, #22c55e 100%);" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;" +
                "-fx-padding: 10;" +
                "-fx-effect: dropshadow(gaussian, rgba(34, 197, 94, 0.3), 10, 0, 0, 0);"
            );
        });

        // Message Label
        messageLabel = new Label();
        messageLabel.setFont(Font.font("Arial", 12));
        messageLabel.setWrapText(true);
        messageLabel.setAlignment(Pos.CENTER);
        messageLabel.setMaxWidth(Double.MAX_VALUE);

        // Dark mode toggle

        formBox.getChildren().addAll(
            titleLabel, subtitleLabel,
            emailContainer,
            passwordContainer,
            rememberBox,
            loginButton,
            messageLabel
        );

        // Dark mode toggle - positioned at top right of form
        darkModeToggle = new Button(isDarkMode ? "☉" : "☽");
        darkModeToggle.setPrefWidth(45);
        darkModeToggle.setPrefHeight(45);
        darkModeToggle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        darkModeToggle.setStyle(
            "-fx-background-color: " + (isDarkMode ? "#2d2d44" : "#f3f4f6") + ";" +
            "-fx-border-color: " + (isDarkMode ? "#3d3d54" : "#e5e7eb") + ";" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;" +
            "-fx-padding: 0;" +
            "-fx-text-fill: " + (isDarkMode ? "#fbbf24" : "#374151") + ";" +
            "-fx-font-family: 'Arial';" +
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;"
        );
        darkModeToggle.setOnAction(e -> toggleDarkMode());

        HBox headerBox = new HBox();
        headerBox.setAlignment(Pos.TOP_RIGHT);
        headerBox.setPadding(new Insets(0, 0, 15, 0));
        headerBox.getChildren().add(darkModeToggle);

        HBox footerBox = new HBox();
        footerBox.setAlignment(Pos.CENTER);
        footerBox.setSpacing(20);
        footerBox.setPadding(new Insets(20, 0, 0, 0));

        VBox innerFormBox = new VBox();
        innerFormBox.getChildren().addAll(headerBox, formBox);

        VBox.setVgrow(formBox, Priority.ALWAYS);
        rightPane.getChildren().addAll(innerFormBox, footerBox);

        return rightPane;
    }

    private VBox createInputContainer(String labelText, String promptText, boolean isPassword) {
        VBox container = new VBox(8);

        Label label = new Label(labelText);
        label.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 12));
        label.setTextFill(isDarkMode ? Color.web("#e5e5e5") : Color.web("#1f2937"));

        TextField inputField;
        if (isPassword) {
            inputField = new PasswordField();
            inputField.getStyleClass().add("password-field");
        } else {
            inputField = new TextField();
            inputField.getStyleClass().add("email-field");
        }

        inputField.setPromptText(promptText);
        inputField.setPrefHeight(42);
        inputField.setStyle(
            "-fx-background-radius: 8;" +
            "-fx-border-color: " + (isDarkMode ? "#3d3d54" : "#d1d5db") + ";" +
            "-fx-border-radius: 8;" +
            "-fx-border-width: 1.5;" +
            "-fx-padding: 10 15;" +
            "-fx-font-size: 13px;" +
            "-fx-text-fill: " + (isDarkMode ? "#ffffff" : "#000000") + ";" +
            "-fx-control-inner-background: " + (isDarkMode ? "#262635" : "#ffffff") + ";"
        );

        inputField.focusedProperty().addListener(new ChangeListener<Boolean>() {
            @Override
            public void changed(ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) {
                if (newValue) {
                    inputField.setStyle(
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: #16a34a;" +
                        "-fx-border-radius: 8;" +
                        "-fx-border-width: 1.5;" +
                        "-fx-padding: 10 15;" +
                        "-fx-font-size: 13px;" +
                        "-fx-text-fill: " + (isDarkMode ? "#ffffff" : "#000000") + ";" +
                        "-fx-control-inner-background: " + (isDarkMode ? "#262635" : "#ffffff") + ";" +
                        "-fx-effect: dropshadow(gaussian, rgba(22, 163, 74, 0.3), 10, 0, 0, 0);"
                    );
                } else {
                    inputField.setStyle(
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: " + (isDarkMode ? "#3d3d54" : "#d1d5db") + ";" +
                        "-fx-border-radius: 8;" +
                        "-fx-border-width: 1.5;" +
                        "-fx-padding: 10 15;" +
                        "-fx-font-size: 13px;" +
                        "-fx-text-fill: " + (isDarkMode ? "#ffffff" : "#000000") + ";" +
                        "-fx-control-inner-background: " + (isDarkMode ? "#262635" : "#ffffff") + ";"
                    );
                }
            }
        });

        // Hover effect
        inputField.setOnMouseEntered(e -> {
            if (!inputField.isFocused()) {
                inputField.setStyle(
                    "-fx-background-radius: 8;" +
                    "-fx-border-color: " + (isDarkMode ? "#4d4d64" : "#d5d8dc") + ";" +
                    "-fx-border-radius: 8;" +
                    "-fx-border-width: 1.5;" +
                    "-fx-padding: 10 15;" +
                    "-fx-font-size: 13px;" +
                    "-fx-text-fill: " + (isDarkMode ? "#ffffff" : "#000000") + ";" +
                    "-fx-control-inner-background: " + (isDarkMode ? "#262635" : "#ffffff") + ";"
                );
            }
        });

        inputField.setOnMouseExited(e -> {
            if (!inputField.isFocused()) {
                inputField.setStyle(
                    "-fx-background-radius: 8;" +
                    "-fx-border-color: " + (isDarkMode ? "#3d3d54" : "#d1d5db") + ";" +
                    "-fx-border-radius: 8;" +
                    "-fx-border-width: 1.5;" +
                    "-fx-padding: 10 15;" +
                    "-fx-font-size: 13px;" +
                    "-fx-text-fill: " + (isDarkMode ? "#ffffff" : "#000000") + ";" +
                    "-fx-control-inner-background: " + (isDarkMode ? "#262635" : "#ffffff") + ";"
                );
            }
        });

        container.getChildren().addAll(label, inputField);
        return container;
    }

    private void toggleDarkMode() {
        isDarkMode = !isDarkMode;
        
        // Update button text and style
        darkModeToggle.setText(isDarkMode ? "☉" : "☽");
        darkModeToggle.setStyle(
            "-fx-background-color: " + (isDarkMode ? "#2d2d44" : "#f3f4f6") + ";" +
            "-fx-border-color: " + (isDarkMode ? "#3d3d54" : "#e5e7eb") + ";" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;" +
            "-fx-padding: 0;" +
            "-fx-text-fill: " + (isDarkMode ? "#fbbf24" : "#374151") + ";" +
            "-fx-font-family: 'Arial';" +
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;"
        );
        
        // Update left pane
        leftPane.setStyle("-fx-background-color: " + (isDarkMode ? "#0f0f1e" : "#1a472a") + ";");
        
        // Update right pane
        rightPane.setStyle("-fx-background-color: " + (isDarkMode ? "#1a1a2e" : "#ffffff") + ";");
        
        // Update all child elements recursively
        updateThemeRecursive(rightPane);
        updateThemeRecursive(leftPane);
    }
    
    private void updateThemeRecursive(javafx.scene.Node node) {
        if (node instanceof javafx.scene.control.Label) {
            javafx.scene.control.Label label = (javafx.scene.control.Label) node;
            // Don't change label colors that are specifically set
        } else if (node instanceof javafx.scene.control.TextField || node instanceof javafx.scene.control.PasswordField) {
            javafx.scene.control.TextInputControl textInput = (javafx.scene.control.TextInputControl) node;
            updateInputFieldStyle(textInput);
        } else if (node instanceof javafx.scene.layout.VBox || node instanceof javafx.scene.layout.HBox) {
            javafx.scene.layout.Pane pane = (javafx.scene.layout.Pane) node;
            for (javafx.scene.Node child : pane.getChildren()) {
                updateThemeRecursive(child);
            }
        }
    }
    
    private void updateInputFieldStyle(javafx.scene.control.TextInputControl field) {
        field.setStyle(
            "-fx-background-radius: 8;" +
            "-fx-border-color: " + (isDarkMode ? "#3d3d54" : "#d1d5db") + ";" +
            "-fx-border-radius: 8;" +
            "-fx-border-width: 1.5;" +
            "-fx-padding: 10 15;" +
            "-fx-font-size: 13px;" +
            "-fx-text-fill: " + (isDarkMode ? "#ffffff" : "#000000") + ";" +
            "-fx-control-inner-background: " + (isDarkMode ? "#262635" : "#ffffff") + ";"
        );
    }

    private void animateComponentsEntry(VBox formPane) {
        FadeTransition fadeIn = new FadeTransition(Duration.millis(600), formPane);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(600), formPane);
        scaleIn.setFromX(0.95);
        scaleIn.setFromY(0.95);
        scaleIn.setToX(1);
        scaleIn.setToY(1);

        fadeIn.play();
        scaleIn.play();
    }
    
    /**
     * Charge les identifiants sauvegardés et les remplit dans le formulaire
     */
    private void loadSavedCredentials() {
        RememberMeManager rememberMeManager = RememberMeManager.getInstance();
        Optional<RememberMeManager.Credentials> savedCredentials = rememberMeManager.loadCredentials();
        
        if (savedCredentials.isPresent()) {
            RememberMeManager.Credentials creds = savedCredentials.get();
            if (emailField != null) {
                emailField.setText(creds.email);
            }
            if (passwordField != null) {
                passwordField.setText(creds.password);
            }
            if (rememberMeCheckBox != null) {
                rememberMeCheckBox.setSelected(true);
            }
            System.out.println("Identifiants sauvegardés chargés pour: " + creds.email);
        }
    }
    
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        
        if (email.isEmpty() || password.isEmpty()) {
            showMessage("Please fill in all fields", "error");
            return;
        }
        
        UtilisateurDAO utilisateurDAO = UtilisateurDAO.getInstance();
        Optional<Utilisateur> userOpt = utilisateurDAO.authentifier(email, password);
        
        if (userOpt.isPresent()) {
            Utilisateur user = userOpt.get();
            SessionManager.getInstance().setUtilisateurConnecte(user);
            
            // Gérer la sauvegarde des identifiants
            RememberMeManager rememberMeManager = RememberMeManager.getInstance();
            if (rememberMeCheckBox.isSelected()) {
                // Sauvegarder les identifiants
                boolean saved = rememberMeManager.saveCredentials(email, password);
                if (saved) {
                    System.out.println("Identifiants sauvegardés pour: " + email);
                } else {
                    System.err.println("Erreur lors de la sauvegarde des identifiants");
                }
            } else {
                // Supprimer les identifiants sauvegardés si la case est décochée
                rememberMeManager.clearCredentials();
            }
            
            showMessage("Login successful! Welcome back, " + user.getPrenom() + "!", "success");
            ouvrirTableauDeBord(user);
        } else {
            showMessage("Invalid email or password", "error");
            passwordField.clear();
        }
    }

    private void ouvrirTableauDeBord(Utilisateur user) {
        switch (user.getRole()) {
            case EMPLOYE:
                EmployeView employeView = new EmployeView();
                employeView.show(stage);
                break;
            case MANAGER:
                ManagerView managerView = new ManagerView();
                managerView.show(stage);
                break;
            case ADMIN:
                AdminView adminView = new AdminView();
                adminView.show(stage);
                break;
        }
    }
    
    private void showMessage(String message, String type) {
        messageLabel.setText(message);
        if (type.equals("error")) {
            messageLabel.setTextFill(Color.web("#dc2626"));
        } else {
            messageLabel.setTextFill(Color.web("#16a34a"));
        }
    }
}