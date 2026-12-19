CREATE DATABASE IF NOT EXISTS whatsapp_clone;
USE whatsapp_clone;

CREATE TABLE Utilisateur (
    numeroTelephone VARCHAR(20) PRIMARY KEY,
    nomComplet VARCHAR(100) NOT NULL,
    motDePasse VARCHAR(255) NOT NULL,
    statut VARCHAR(255)
);

CREATE TABLE Conversation (
    id INT AUTO_INCREMENT PRIMARY KEY,
    type ENUM('INDIVIDUELLE', 'GROUPE') NOT NULL,
    dateCreation TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE Message (
    id INT AUTO_INCREMENT PRIMARY KEY,
    idConversation INT,
    expediteur VARCHAR(20),
    contenu TEXT,
    type ENUM('TEXTE', 'IMAGE', 'AUDIO', 'VIDEO', 'DOCUMENT'),
    dateEnvoi TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (idConversation) REFERENCES Conversation(id),
    FOREIGN KEY (expediteur) REFERENCES Utilisateur(numeroTelephone)
);

CREATE TABLE MessageFileAttente (
    id INT AUTO_INCREMENT PRIMARY KEY,
    destinataire VARCHAR(20),
    expediteur VARCHAR(20),
    contenu TEXT,
    type ENUM('TEXTE', 'IMAGE', 'AUDIO', 'VIDEO', 'DOCUMENT'),
    dateEnvoi TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (destinataire) REFERENCES Utilisateur(numeroTelephone),
    FOREIGN KEY (expediteur) REFERENCES Utilisateur(numeroTelephone)
);

CREATE TABLE Contact (
    idUtilisateur VARCHAR(20),
    idContact VARCHAR(20),
    statut ENUM('ACTIF', 'BLOQUE') DEFAULT 'ACTIF',
    PRIMARY KEY (idUtilisateur, idContact),
    FOREIGN KEY (idUtilisateur) REFERENCES Utilisateur(numeroTelephone),
    FOREIGN KEY (idContact) REFERENCES Utilisateur(numeroTelephone)
);

CREATE TABLE Appel (
    id INT AUTO_INCREMENT PRIMARY KEY,
    expediteur VARCHAR(20),
    destinataire VARCHAR(20),
    type ENUM('AUDIO', 'VIDEO'),
    statut ENUM('MANQUE', 'ACCEPTE', 'REFUSE'),
    dateAppel TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (expediteur) REFERENCES Utilisateur(numeroTelephone),
    FOREIGN KEY (destinataire) REFERENCES Utilisateur(numeroTelephone)
);
