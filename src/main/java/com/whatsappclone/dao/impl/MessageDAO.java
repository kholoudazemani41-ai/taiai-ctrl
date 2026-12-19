package com.whatsappclone.dao.impl;

import com.whatsappclone.dao.DAO;
import com.whatsappclone.dao.DBConnection;
import com.whatsappclone.model.Message;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MessageDAO implements DAO<Message, Integer> {

    @Override
    public void create(Message message) {
        String sql = "INSERT INTO Message (idConversation, expediteur, contenu, type) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, message.getIdConversation());
            stmt.setString(2, message.getExpediteur());
            stmt.setString(3, message.getContenu());
            stmt.setString(4, message.getType());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Message findById(Integer id) {
        String sql = "SELECT * FROM Message WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Message(
                            rs.getInt("id"),
                            rs.getInt("idConversation"),
                            rs.getString("expediteur"),
                            rs.getString("contenu"),
                            rs.getString("type"),
                            rs.getTimestamp("dateEnvoi")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Message> findAll() {
        List<Message> messages = new ArrayList<>();
        String sql = "SELECT * FROM Message";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                messages.add(new Message(
                        rs.getInt("id"),
                        rs.getInt("idConversation"),
                        rs.getString("expediteur"),
                        rs.getString("contenu"),
                        rs.getString("type"),
                        rs.getTimestamp("dateEnvoi")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return messages;
    }

    @Override
    public void update(Message message) {
        // Souvent pas d'update pour les messages, mais implémenté pour le contrat
        String sql = "UPDATE Message SET contenu = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, message.getContenu());
            stmt.setInt(2, message.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM Message WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
