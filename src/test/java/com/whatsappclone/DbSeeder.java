package com.whatsappclone;

import com.whatsappclone.dao.impl.UtilisateurDAO;
import com.whatsappclone.model.Utilisateur;
import org.mindrot.jbcrypt.BCrypt;

public class DbSeeder {
    public static void main(String[] args) {
        UtilisateurDAO dao = new UtilisateurDAO();
        
        String[][] users = {
            {"0101010101", "Alice Liddell", "password123", "Disponible"},
            {"0202020202", "Bob Smith", "secret456", "Occupé"},
            {"0303030303", "Charlie Brown", "charlie789", "À l'école"}
        };

        for (String[] u : users) {
            String hashedPwd = BCrypt.hashpw(u[2], BCrypt.gensalt());
            Utilisateur user = new Utilisateur(u[0], u[1], hashedPwd, u[3]);
            dao.create(user);
            System.out.println("Utilisateur inséré : " + u[1]);
        }
    }
}
