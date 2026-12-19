package com.whatsappclone.dao.impl;

import com.whatsappclone.dao.DAO;
import com.whatsappclone.dao.DBConnection;
import com.whatsappclone.model.Conversation;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ConversationDAO implements DAO<Conversation, Integer> {

    @Override
    public void create(Conversation conversation) {
        String sql = "INSERT INTO Conversation (type) VALUES (?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, conversation.getType());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    conversation.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Conversation findById(Integer id) {
        String sql = "SELECT * FROM Conversation WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Conversation(rs.getInt("id"), rs.getString("type"), rs.getTimestamp("dateCreation"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Conversation> findAll() {
        List<Conversation> conversations = new ArrayList<>();
        String sql = "SELECT * FROM Conversation";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                conversations.add(new Conversation(rs.getInt("id"), rs.getString("type"), rs.getTimestamp("dateCreation")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return conversations;
    }

    @Override
    public void update(Conversation conversation) {}

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM Conversation WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
