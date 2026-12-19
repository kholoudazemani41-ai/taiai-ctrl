package com.whatsappclone.server;

import com.whatsappclone.dao.impl.*;
import com.whatsappclone.model.*;
import com.whatsappclone.network.PaquetReseau;
import com.whatsappclone.network.TypeCommande;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class ClientHandler implements Runnable {
    private Socket socket;
    private ConcurrentHashMap<String, ClientHandler> clientsConnectes;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String numeroTelephone;

    private UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private MessageDAO messageDAO = new MessageDAO();
    private MessageFileAttenteDAO fileAttenteDAO = new MessageFileAttenteDAO();
    private ContactDAO contactDAO = new ContactDAO();

    public ClientHandler(Socket socket, ConcurrentHashMap<String, ClientHandler> clientsConnectes) {
        this.socket = socket;
        this.clientsConnectes = clientsConnectes;
        try {
            this.out = new ObjectOutputStream(socket.getOutputStream());
            this.out.flush();
            this.in = new ObjectInputStream(socket.getInputStream());
        } catch (IOException e) {
            System.err.println("Erreur initialisation flux ClientHandler: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        try {
            while (true) {
                Object obj = in.readObject();
                if (obj == null) break;
                if (obj instanceof PaquetReseau) {
                    gererPaquet((PaquetReseau) obj);
                }
            }
        } catch (Exception e) {
            System.err.println("Exception dans la boucle ClientHandler (" + (numeroTelephone != null ? numeroTelephone : "Inconnu") + "): " + e.getMessage());
            e.printStackTrace();
        } finally {
            deconnexion();
        }
    }

    private void gererPaquet(PaquetReseau paquet) throws IOException {
        if (paquet.getType() == null) return;
        System.out.println("Paquet reçu: " + paquet.getType() + " de " + paquet.getExpediteur());
        
        try {
            switch (paquet.getType()) {
                case INSCRIPTION:
                    gererInscription(paquet);
                    break;
                case CONNEXION:
                    gererConnexion(paquet);
                    break;
                case MESSAGE_PRIVE:
                    gererMessagePrive(paquet);
                    break;
                case DEMANDE_APPEL:
                case REPONSE_APPEL:
                case FIN_APPEL:
                    relayerPaquet(paquet);
                    break;
                case DECONNEXION:
                    deconnexion();
                    break;
                default:
                    break;
            }
        } catch (Exception e) {
            System.err.println("Erreur lors du traitement du paquet " + paquet.getType() + ": " + e.getMessage());
            e.printStackTrace();
            envoyerReponse(paquet.getType(), "ERROR", "Erreur interne serveur: " + e.getMessage());
        }
    }

    private void gererInscription(PaquetReseau paquet) throws IOException {
        if (paquet.getContenu() instanceof Utilisateur) {
            Utilisateur user = (Utilisateur) paquet.getContenu();
            user.setMotDePasse(BCrypt.hashpw(user.getMotDePasse(), BCrypt.gensalt()));
            utilisateurDAO.create(user);
            envoyerReponse(TypeCommande.INSCRIPTION, "SUCCESS", "Inscription réussie");
        }
    }

    private void gererConnexion(PaquetReseau paquet) throws IOException {
        String tel = paquet.getExpediteur();
        String mdp = (String) paquet.getContenu();
        
        System.out.println("Tentative de connexion pour: " + tel);
        Utilisateur user = utilisateurDAO.findById(tel);

        if (user != null && BCrypt.checkpw(mdp, user.getMotDePasse())) {
            this.numeroTelephone = tel;
            clientsConnectes.put(tel, this);
            envoyerReponse(TypeCommande.CONNEXION, "SUCCESS", user);
            envoyerMessagesEnAttente(tel);
            System.out.println("Connexion réussie pour: " + tel);
        } else {
            envoyerReponse(TypeCommande.CONNEXION, "ERROR", "Identifiants invalides");
            System.out.println("Échec de connexion pour: " + tel);
        }
    }

    private void envoyerMessagesEnAttente(String tel) throws IOException {
        List<MessageFileAttente> messages = fileAttenteDAO.findByDestinataire(tel);
        for (MessageFileAttente m : messages) {
            out.writeObject(new PaquetReseau(TypeCommande.MESSAGE_PRIVE, m.getExpediteur(), m.getDestinataire(), m.getContenu(), "SUCCESS"));
        }
        out.flush();
        fileAttenteDAO.deleteByDestinataire(tel);
    }

    private void gererMessagePrive(PaquetReseau paquet) throws IOException {
        String expediteur = paquet.getExpediteur();
        String destinataire = paquet.getDestinataire();

        Contact contact = contactDAO.findById(new String[]{destinataire, expediteur});
        if (contact != null && "BLOQUE".equals(contact.getStatut())) {
            envoyerReponse(TypeCommande.MESSAGE_PRIVE, "ERROR", "Vous êtes bloqué par ce destinataire");
            return;
        }

        Message msg = new Message(0, 1, expediteur, (String) paquet.getContenu(), "TEXTE", null);
        messageDAO.create(msg);

        ClientHandler destHandler = clientsConnectes.get(destinataire);
        if (destHandler != null) {
            destHandler.envoyer(paquet);
        } else {
            fileAttenteDAO.create(new MessageFileAttente(0, destinataire, expediteur, (String) paquet.getContenu(), "TEXTE", null));
        }
    }

    private void relayerPaquet(PaquetReseau paquet) throws IOException {
        ClientHandler destHandler = clientsConnectes.get(paquet.getDestinataire());
        if (destHandler != null) {
            destHandler.envoyer(paquet);
        }
    }

    private void deconnexion() {
        if (numeroTelephone != null) {
            System.out.println("Fermeture connexion pour: " + numeroTelephone);
            clientsConnectes.remove(numeroTelephone);
        }
        try { socket.close(); } catch (IOException e) {}
    }

    public void envoyer(PaquetReseau paquet) throws IOException {
        out.writeObject(paquet);
        out.flush();
    }

    private void envoyerReponse(TypeCommande type, String statut, Object contenu) throws IOException {
        out.writeObject(new PaquetReseau(type, "SERVEUR", numeroTelephone, contenu, statut));
        out.flush();
    }
}
