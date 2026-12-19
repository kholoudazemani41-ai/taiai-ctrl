package com.whatsappclone.client;

import com.whatsappclone.model.Utilisateur;
import com.whatsappclone.network.PaquetReseau;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ClientApp extends Application {
    private Stage primaryStage;
    private ClientReseau clientReseau;
    private Utilisateur currentUser;
    private MainChatView mainChatView;
    private FenetreAppelView fenetreAppel;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.clientReseau = new ClientReseau();

        try {
            clientReseau.connecter("localhost", this::gererPaquetRecu);
        } catch (Exception e) {
            System.err.println("Serveur non joignable au démarrage (mode test disponible) : " + e.getMessage());
        }

        ConnexionView connexionView = new ConnexionView(this);
        Scene scene = new Scene(connexionView, 900, 620);
        primaryStage.setTitle("WhatsApp Clone V2");
        primaryStage.setScene(scene);
        primaryStage.setOnCloseRequest(e -> clientReseau.deconnecter());
        primaryStage.show();
    }

    private void gererPaquetRecu(PaquetReseau paquet) {
        if (paquet == null || paquet.getType() == null) return;

        switch (paquet.getType()) {
            case CONNEXION:
            case INSCRIPTION:
                if (paquet.getContenu() instanceof Utilisateur) {
                    this.currentUser = (Utilisateur) paquet.getContenu();
                    afficherChatPrincipal();
                } else {
                    System.err.println("Erreur connexion/inscription : " + paquet.getContenu());
                }
                break;

            case MESSAGE_PRIVE:
                if (mainChatView != null && paquet.getContenu() != null) {
                    String texte = paquet.getExpediteur() + " : " + paquet.getContenu().toString();
                    mainChatView.ajouterBulle(texte, false);
                }
                break;

            default:
                break;
        }
    }

    public void afficherChatPrincipal() {
        this.mainChatView = new MainChatView(this);
        primaryStage.getScene().setRoot(mainChatView);
    }

    public void lancerAppel(String destinataire, boolean video) {
        if (destinataire == null || destinataire.isEmpty()) return;
        fenetreAppel = new FenetreAppelView(this, destinataire, video);
        fenetreAppel.show();
    }

    public void repondreAppel(boolean accepter) {
        if (!accepter && fenetreAppel != null) {
            fenetreAppel.close();
        }
    }

    public void terminerAppel() {
        if (fenetreAppel != null) {
            fenetreAppel.close();
        }
    }

    public ClientReseau getClientReseau() {
        return clientReseau;
    }

    public Utilisateur getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(Utilisateur user) {
        this.currentUser = user;
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}