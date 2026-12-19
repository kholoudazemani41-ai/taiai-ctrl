package com.whatsappclone.network;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaquetReseau implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private TypeCommande type;
    private String expediteur;
    private String destinataire;
    private Object contenu; // Peut contenir String, Message, List, etc.
    private String statutReponse; // "SUCCESS", "ERROR", etc.
}
