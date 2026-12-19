package com.whatsappclone.client;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.ByteArrayInputStream;

public class FenetreAppelView extends Stage {
    private ClientApp app;
    private ImageView videoDistante = new ImageView();
    private ImageView videoLocale = new ImageView();
    private Label infoLabel = new Label("Appel en cours...");

    public FenetreAppelView(ClientApp app, String correspondant, boolean isIncoming) {
        this.app = app;
        setTitle("WhatsApp Appel - " + correspondant);

        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #2c3e50;");

        videoDistante.setFitWidth(640);
        videoDistante.setPreserveRatio(true);
        
        videoLocale.setFitWidth(160);
        videoLocale.setPreserveRatio(true);
        StackPane.setAlignment(videoLocale, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(videoLocale, new Insets(20));

        VBox controls = new VBox(20);
        controls.setAlignment(Pos.BOTTOM_CENTER);
        controls.setPadding(new Insets(30));

        HBox buttons = new HBox(20);
        buttons.setAlignment(Pos.CENTER);
        
        if (isIncoming) {
            Button acceptBtn = new Button("Accepter");
            acceptBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
            acceptBtn.setOnAction(e -> app.repondreAppel(true));
            
            Button refuseBtn = new Button("Refuser");
            refuseBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
            refuseBtn.setOnAction(e -> app.repondreAppel(false));
            
            buttons.getChildren().addAll(acceptBtn, refuseBtn);
        } else {
            Button hangupBtn = new Button("Raccrocher");
            hangupBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
            hangupBtn.setOnAction(e -> app.terminerAppel());
            buttons.getChildren().add(hangupBtn);
        }

        infoLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18;");
        controls.getChildren().addAll(infoLabel, buttons);

        root.getChildren().addAll(videoDistante, videoLocale, controls);
        
        Scene scene = new Scene(root, 800, 600);
        setScene(scene);
    }

    public void updateVideoDistante(byte[] data) {
        Platform.runLater(() -> {
            videoDistante.setImage(new Image(new ByteArrayInputStream(data)));
        });
    }

    public void setInfo(String info) {
        Platform.runLater(() -> infoLabel.setText(info));
    }
}
