package com.whatsappclone.client;

import com.whatsappclone.network.PaquetReseau;
import com.whatsappclone.network.TypeCommande;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;

import java.io.File;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class MainChatView extends BorderPane {
    private final ClientApp app;
    private final ListView<String> contactsList = new ListView<>();
    private final VBox chatArea = new VBox(10);
    private final TextField messageInput = new TextField();
    private final Label chatTitle = new Label("Sélectionnez une discussion");
    private final Label statusLabel = new Label("");
    private String selectedDiscussion = null;

    // Suivi V2 : groupes créés et historique local par discussion
    private final Map<String, List<String>> groupesMembres = new HashMap<>();
    private final Map<String, List<HBox>> historiques = new HashMap<>();

    public MainChatView(ClientApp app) {
        this.app = app;
        setStyle("-fx-background-color: #EFEAE2;");

        // --- SIDEBAR GAUCHE ---
        VBox sidebar = new VBox();
        sidebar.setPrefWidth(270);
        sidebar.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-border-width: 0 1 0 0;");

        HBox topBar = new HBox(8);
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #f0f2f5;");

        Circle avatar = new Circle(18, Color.web("#00A884"));
        Label titreApp = new Label("WhatsApp V2");
        titreApp.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        Button newGroupBtn = new Button("👥 Groupe");
        newGroupBtn.setTooltip(new Tooltip("Créer une discussion de groupe"));
        newGroupBtn.setStyle("-fx-background-color: #00A884; -fx-text-fill: white; -fx-cursor: hand;");

        Button addBtn = new Button("+");
        addBtn.setTooltip(new Tooltip("Ajouter un contact"));

        Region spacerTop = new Region();
        HBox.setHgrow(spacerTop, Priority.ALWAYS);
        topBar.getChildren().addAll(avatar, titreApp, spacerTop, newGroupBtn, addBtn);

        TextField searchField = new TextField();
        searchField.setPromptText("Rechercher un contact ou groupe...");
        VBox.setMargin(searchField, new Insets(5));

        contactsList.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedDiscussion = newVal;
                chatTitle.setText(newVal);
                if (newVal.startsWith("[Groupe]")) {
                    List<String> membres = groupesMembres.getOrDefault(newVal, List.of());
                    statusLabel.setText("Membres : " + String.join(", ", membres));
                } else {
                    statusLabel.setText("🟢 En ligne");
                }
                chatArea.getChildren().setAll(historiques.computeIfAbsent(newVal, k -> new ArrayList<>()));
            }
        });

        VBox.setVgrow(contactsList, Priority.ALWAYS);
        sidebar.getChildren().addAll(topBar, searchField, contactsList);
        setLeft(sidebar);

        // --- ZONE DE CHAT CENTRALE ---
        VBox center = new VBox();

        // Header Chat
        HBox chatHeader = new HBox(12);
        chatHeader.setPadding(new Insets(10, 15, 10, 15));
        chatHeader.setAlignment(Pos.CENTER_LEFT);
        chatHeader.setStyle("-fx-background-color: #f0f2f5; -fx-border-color: #ddd; -fx-border-width: 0 0 1 0;");

        chatTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        statusLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #54656f;");
        VBox titleBox = new VBox(2, chatTitle, statusLabel);

        Button callBtn = new Button("📞");
        Button videoBtn = new Button("📹");
        Region spacerHeader = new Region();
        HBox.setHgrow(spacerHeader, Priority.ALWAYS);
        chatHeader.getChildren().addAll(titleBox, spacerHeader, callBtn, videoBtn);

        ScrollPane scroll = new ScrollPane(chatArea);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #EFEAE2; -fx-background-color: #EFEAE2;");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        chatArea.setPadding(new Insets(15));

        // Zone de saisie + Fichiers (V2)
        HBox inputArea = new HBox(8);
        inputArea.setPadding(new Insets(10));
        inputArea.setAlignment(Pos.CENTER);
        inputArea.setStyle("-fx-background-color: #f0f2f5;");

        Button fileBtn = new Button("📎");
        fileBtn.setTooltip(new Tooltip("Envoyer un fichier ou une image"));
        fileBtn.setStyle("-fx-font-size: 14px; -fx-cursor: hand;");

        messageInput.setPromptText("Tapez un message...");
        messageInput.setOnAction(e -> sendMessage());

        Button sendBtn = new Button("➤");
        sendBtn.setStyle("-fx-background-color: #00A884; -fx-text-fill: white; -fx-cursor: hand;");

        HBox.setHgrow(messageInput, Priority.ALWAYS);
        inputArea.getChildren().addAll(fileBtn, messageInput, sendBtn);

        center.getChildren().addAll(chatHeader, scroll, inputArea);
        setCenter(center);

        // --- ACTIONS ---
        sendBtn.setOnAction(e -> sendMessage());
        fileBtn.setOnAction(e -> envoyerFichier());
        newGroupBtn.setOnAction(e -> ouvrirDialogCreationGroupe());
        addBtn.setOnAction(e -> ajouterContactDialog());
        callBtn.setOnAction(e -> {
            if (selectedDiscussion != null && !selectedDiscussion.startsWith("[Groupe]")) {
                app.lancerAppel(selectedDiscussion, false);
            }
        });
        videoBtn.setOnAction(e -> {
            if (selectedDiscussion != null && !selectedDiscussion.startsWith("[Groupe]")) {
                app.lancerAppel(selectedDiscussion, true);
            }
        });

        // Contacts initiaux
        contactsList.getItems().addAll("0101010101", "0202020202", "0303030303");
    }

    private void ouvrirDialogCreationGroupe() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Nouveau groupe WhatsApp V2");
        dialog.setHeaderText("Créer une discussion de groupe");

        TextField nomGroupeField = new TextField();
        nomGroupeField.setPromptText("Nom du groupe (ex: Projet ENSA)");

        VBox membresBox = new VBox(6);
        List<CheckBox> checkBoxes = new ArrayList<>();
        for (String item : contactsList.getItems()) {
            if (!item.startsWith("[Groupe]")) {
                CheckBox cb = new CheckBox(item);
                checkBoxes.add(cb);
                membresBox.getChildren().add(cb);
            }
        }

        VBox content = new VBox(10, new Label("Nom du groupe :"), nomGroupeField, new Label("Sélectionner les membres :"), membresBox);
        content.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK && !nomGroupeField.getText().trim().isEmpty()) {
                List<String> membres = new ArrayList<>();
                for (CheckBox cb : checkBoxes) {
                    if (cb.isSelected()) membres.add(cb.getText());
                }
                if (!membres.isEmpty()) {
                    String nomGroupe = "[Groupe] " + nomGroupeField.getText().trim();
                    groupesMembres.put(nomGroupe, membres);
                    contactsList.getItems().add(0, nomGroupe);
                    contactsList.getSelectionModel().select(nomGroupe);
                    ajouterBulle("Groupe créé avec : " + String.join(", ", membres), true, "✓✓");
                }
            }
        });
    }

    private void ajouterContactDialog() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Nouveau contact");
        dialog.setHeaderText("Ajouter un numéro de téléphone");
        dialog.setContentText("Numéro :");
        dialog.showAndWait().ifPresent(num -> {
            String clean = num.trim();
            if (!clean.isEmpty() && !contactsList.getItems().contains(clean)) {
                contactsList.getItems().add(clean);
            }
        });
    }

    private void sendMessage() {
        if (selectedDiscussion != null && !messageInput.getText().trim().isEmpty()) {
            String text = messageInput.getText().trim();
            String expediteur = app.getCurrentUser().getNumeroTelephone();

            if (selectedDiscussion.startsWith("[Groupe]")) {
                for (String membre : groupesMembres.getOrDefault(selectedDiscussion, List.of())) {
                    if (!membre.equals(expediteur)) {
                        app.getClientReseau().envoyerPaquet(
                            new PaquetReseau(TypeCommande.MESSAGE_PRIVE, expediteur, membre, selectedDiscussion + " : " + text, null)
                        );
                    }
                }
            } else {
                app.getClientReseau().envoyerPaquet(
                    new PaquetReseau(TypeCommande.MESSAGE_PRIVE, expediteur, selectedDiscussion, text, null)
                );
            }

            ajouterBulle(text, true, "✓✓");
            messageInput.clear();
        }
    }

    private void envoyerFichier() {
        if (selectedDiscussion == null) return;
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choisir un fichier ou une image à envoyer");
        File file = chooser.showOpenDialog(getScene().getWindow());
        if (file != null) {
            String expediteur = app.getCurrentUser().getNumeroTelephone();
            String infoFichier = "[FICHIER] " + file.getName() + " (" + (file.length() / 1024 + 1) + " Ko)";

            if (selectedDiscussion.startsWith("[Groupe]")) {
                for (String membre : groupesMembres.getOrDefault(selectedDiscussion, List.of())) {
                    if (!membre.equals(expediteur)) {
                        app.getClientReseau().envoyerPaquet(
                            new PaquetReseau(TypeCommande.MESSAGE_PRIVE, expediteur, membre, selectedDiscussion + " : " + infoFichier, null)
                        );
                    }
                }
            } else {
                app.getClientReseau().envoyerPaquet(
                    new PaquetReseau(TypeCommande.MESSAGE_PRIVE, expediteur, selectedDiscussion, infoFichier, null)
                );
            }

            ajouterBulle("📄 " + file.getName() + " (" + (file.length() / 1024 + 1) + " Ko)", true, "✓✓");
        }
    }

    public void ajouterBulle(String msg, boolean isMe) {
        ajouterBulle(msg, isMe, isMe ? "✓✓" : "");
    }

    public void ajouterBulle(String msg, boolean isMe, String statut) {
        String heure = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        Label textLabel = new Label(msg);
        textLabel.setWrapText(true);
        textLabel.setMaxWidth(320);

        Label metaLabel = new Label(heure + (isMe ? " " + statut : ""));
        metaLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #667781;");

        VBox bulle = new VBox(3, textLabel, metaLabel);
        bulle.setPadding(new Insets(8, 12, 6, 12));
        bulle.setStyle(isMe
            ? "-fx-background-color: #dcf8c6; -fx-background-radius: 10;"
            : "-fx-background-color: white; -fx-background-radius: 10;");

        HBox box = new HBox(bulle);
        box.setPadding(new Insets(3));
        box.setAlignment(isMe ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        if (selectedDiscussion != null) {
            historiques.computeIfAbsent(selectedDiscussion, k -> new ArrayList<>()).add(box);
        }
        chatArea.getChildren().add(box);
    }
}