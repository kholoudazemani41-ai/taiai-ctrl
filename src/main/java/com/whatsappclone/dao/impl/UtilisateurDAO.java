package com.whatsappclone.dao.impl;

import com.whatsappclone.dao.DAO;
import com.whatsappclone.dao.DBConnection;
import com.whatsappclone.model.Utilisateur;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAO implements DAO<Utilisateur, String> {

    @Override
    public void create(Utilisateur utilisateur) {
        String sql = "INSERT INTO Utilisateur (numeroTelephone, nomComplet, motDePasse, statut) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, utilisateur.getNumeroTelephone());
            stmt.setString(2, utilisateur.getNomComplet());
            stmt.setString(3, utilisateur.getMotDePasse());
            stmt.setString(4, utilisateur.getStatut());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Utilisateur findById(String id) {
        String sql = "SELECT * FROM Utilisateur WHERE numeroTelephone = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Utilisateur(
                            rs.getString("numeroTelephone"),
                            rs.getString("nomComplet"),
                            rs.getString("motDePasse"),
                            rs.getString("statut")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Utilisateur> findAll() {
        List<Utilisateur> utilisateurs = new ArrayList<>();
        String sql = "SELECT * FROM Utilisateur";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                utilisateurs.add(new Utilisateur(
                        rs.getString("numeroTelephone"),
                        rs.getString("nomComplet"),
                        rs.getString("motDePasse"),
                        rs.getString("statut")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return utilisateurs;
    }

    @Override
    public void update(Utilisateur utilisateur) {
        String sql = "UPDATE Utilisateur SET nomComplet = ?, motDePasse = ?, statut = ? WHERE numeroTelephone = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, utilisateur.getNomComplet());
            stmt.setString(2, utilisateur.getMotDePasse());
            stmt.setString(3, utilisateur.getStatut());
            stmt.setString(4, utilisateur.getNumeroTelephone());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(String id) {
        String sql = "DELETE FROM Utilisateur WHERE numeroTelephone = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
