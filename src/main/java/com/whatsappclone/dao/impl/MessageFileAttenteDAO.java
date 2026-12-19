package com.whatsappclone.dao.impl;

import com.whatsappclone.dao.DAO;
import com.whatsappclone.dao.DBConnection;
import com.whatsappclone.model.MessageFileAttente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MessageFileAttenteDAO implements DAO<MessageFileAttente, Integer> {

    @Override
    public void create(MessageFileAttente message) {
        String sql = "INSERT INTO MessageFileAttente (destinataire, expediteur, contenu, type) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, message.getDestinataire());
            stmt.setString(2, message.getExpediteur());
            stmt.setString(3, message.getContenu());
            stmt.setString(4, message.getType());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<MessageFileAttente> findByDestinataire(String destinataire) {
        List<MessageFileAttente> messages = new ArrayList<>();
        String sql = "SELECT * FROM MessageFileAttente WHERE destinataire = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, destinataire);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    messages.add(new MessageFileAttente(
                            rs.getInt("id"),
                            rs.getString("destinataire"),
                            rs.getString("expediteur"),
                            rs.getString("contenu"),
                            rs.getString("type"),
                            rs.getTimestamp("dateEnvoi")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return messages;
    }

    public void deleteByDestinataire(String destinataire) {
        String sql = "DELETE FROM MessageFileAttente WHERE destinataire = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, destinataire);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public MessageFileAttente findById(Integer id) { return null; }

    @Override
    public List<MessageFileAttente> findAll() { return null; }

    @Override
    public void update(MessageFileAttente messageFileAttente) {}

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM MessageFileAttente WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
