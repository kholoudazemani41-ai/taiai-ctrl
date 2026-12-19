package com.whatsappclone.client;

import com.whatsappclone.network.PaquetReseau;
import com.whatsappclone.network.TypeCommande;
import com.whatsappclone.model.Utilisateur;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class ConnexionView extends VBox {
    private ClientApp app;
    
    private TextField phoneField = new TextField();
    private PasswordField passField = new PasswordField();
    private TextField nameField = new TextField();
    private Button actionButton = new Button("Se connecter");
    private Button bypassBtn = new Button("Entrer directement dans WhatsApp V2 (Test)");
    private Hyperlink toggleLink = new Hyperlink("Pas de compte ? S'inscrire");
    private Label feedbackLabel = new Label("");
    
    private boolean isLoginMode = true;

    public ConnexionView(ClientApp app) {
        this.app = app;
        
        setSpacing(12);
        setPadding(new Insets(40));
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: #EFEAE2;");

        Label title = new Label("WhatsApp Clone V2");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        title.setStyle("-fx-text-fill: #008069;");

        phoneField.setPromptText("Numéro de téléphone (ex: 0600000000)");
        passField.setPromptText("Mot de passe");
        nameField.setPromptText("Nom complet");
        nameField.setVisible(false);
        nameField.setManaged(false);

        actionButton.setStyle("-fx-background-color: #008069; -fx-text-fill: white; -fx-font-weight: bold;");
        actionButton.setPrefWidth(250);

        bypassBtn.setStyle("-fx-background-color: #54656f; -fx-text-fill: white;");
        bypassBtn.setPrefWidth(250);

        feedbackLabel.setStyle("-fx-text-fill: #d93025; -fx-font-size: 12px;");

        actionButton.setOnAction(e -> handleAction());
        toggleLink.setOnAction(e -> toggleMode());
        bypassBtn.setOnAction(e -> entrerModeTest());

        getChildren().addAll(title, phoneField, nameField, passField, actionButton, bypassBtn, feedbackLabel, toggleLink);
    }

    private void toggleMode() {
        isLoginMode = !isLoginMode;
        feedbackLabel.setText("");
        if (isLoginMode) {
            actionButton.setText("Se connecter");
            toggleLink.setText("Pas de compte ? S'inscrire");
            nameField.setVisible(false);
            nameField.setManaged(false);
        } else {
            actionButton.setText("S'inscrire");
            toggleLink.setText("Déjà un compte ? Se connecter");
            nameField.setVisible(true);
            nameField.setManaged(true);
        }
    }

    private void handleAction() {
        String tel = phoneField.getText().trim();
        String mdp = passField.getText().trim();
        
        if (tel.isEmpty() || mdp.isEmpty()) {
            feedbackLabel.setText("Veuillez remplir le numéro et le mot de passe.");
            return;
        }

        if (isLoginMode) {
            feedbackLabel.setText("Connexion au serveur...");
            app.getClientReseau().envoyerPaquet(new PaquetReseau(TypeCommande.CONNEXION, tel, "SERVEUR", mdp, null));
        } else {
            String nom = nameField.getText().trim().isEmpty() ? "Utilisateur" : nameField.getText().trim();
            Utilisateur user = new Utilisateur(tel, nom, mdp, "Disponible");
            app.getClientReseau().envoyerPaquet(new PaquetReseau(TypeCommande.INSCRIPTION, tel, "SERVEUR", user, null));
            feedbackLabel.setStyle("-fx-text-fill: #008069; -fx-font-size: 12px;");
            feedbackLabel.setText("Demande envoyée ! Cliquez sur 'Entrer directement' si le serveur ne répond pas.");
        }
    }

    private void entrerModeTest() {
        String tel = phoneField.getText().trim().isEmpty() ? "0600000000" : phoneField.getText().trim();
        String nom = nameField.getText().trim().isEmpty() ? "Moi (V2)" : nameField.getText().trim();
        Utilisateur testUser = new Utilisateur(tel, nom, "1234", "Disponible");
        app.setCurrentUser(testUser);
        getScene().setRoot(new MainChatView(app));
    }
}