package com.whatsappclone.client;

import com.whatsappclone.network.PaquetReseau;
import javafx.application.Platform;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.function.Consumer;

public class ClientReseau {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String hote = "localhost";
    private int port = 5000;
    private Consumer<PaquetReseau> onMessageReceived;
    private boolean connected = false;

    public void connecter(String hote, Consumer<PaquetReseau> callback) throws IOException {
        this.hote = hote;
        try {
            this.socket = new Socket(hote, port);
            this.out = new ObjectOutputStream(socket.getOutputStream());
            this.out.flush();
            this.in = new ObjectInputStream(socket.getInputStream());
            
            this.onMessageReceived = callback;
            this.connected = true;
            
            Thread listenerThread = new Thread(this::ecouterServeur);
            listenerThread.setDaemon(true);
            listenerThread.start();
        } catch (IOException e) {
            System.err.println("Erreur de connexion au serveur: " + e.getMessage());
            throw e;
        }
    }

    private void ecouterServeur() {
        try {
            while (connected) {
                Object obj = in.readObject();
                if (obj instanceof PaquetReseau) {
                    PaquetReseau paquet = (PaquetReseau) obj;
                    Platform.runLater(() -> onMessageReceived.accept(paquet));
                }
            }
        } catch (Exception e) {
            if (connected) {
                System.err.println("Exception dans le thread d'écoute client: " + e.getMessage());
                e.printStackTrace();
                connected = false;
            }
        }
    }

    public void envoyerPaquet(PaquetReseau paquet) {
        try {
            if (out != null) {
                out.writeObject(paquet);
                out.flush();
                out.reset(); // Important pour éviter les problèmes de cache sur les objets modifiés
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de l'envoi du paquet: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void deconnecter() {
        connected = false;
        try {
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
