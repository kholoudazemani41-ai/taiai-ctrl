package com.whatsappclone.dao.impl;

import com.whatsappclone.dao.DAO;
import com.whatsappclone.dao.DBConnection;
import com.whatsappclone.model.Contact;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ContactDAO implements DAO<Contact, String[]> {

    @Override
    public void create(Contact contact) {
        String sql = "INSERT INTO Contact (idUtilisateur, idContact, statut) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, contact.getIdUtilisateur());
            stmt.setString(2, contact.getIdContact());
            stmt.setString(3, contact.getStatut());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Contact findById(String[] id) {
        String sql = "SELECT * FROM Contact WHERE idUtilisateur = ? AND idContact = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id[0]);
            stmt.setString(2, id[1]);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Contact(rs.getString("idUtilisateur"), rs.getString("idContact"), rs.getString("statut"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Contact> findByUtilisateur(String idUtilisateur) {
        List<Contact> contacts = new ArrayList<>();
        String sql = "SELECT * FROM Contact WHERE idUtilisateur = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, idUtilisateur);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    contacts.add(new Contact(rs.getString("idUtilisateur"), rs.getString("idContact"), rs.getString("statut")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return contacts;
    }

    @Override
    public List<Contact> findAll() {
        List<Contact> contacts = new ArrayList<>();
        String sql = "SELECT * FROM Contact";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                contacts.add(new Contact(rs.getString("idUtilisateur"), rs.getString("idContact"), rs.getString("statut")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return contacts;
    }

    @Override
    public void update(Contact contact) {
        String sql = "UPDATE Contact SET statut = ? WHERE idUtilisateur = ? AND idContact = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, contact.getStatut());
            stmt.setString(2, contact.getIdUtilisateur());
            stmt.setString(3, contact.getIdContact());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(String[] id) {
        String sql = "DELETE FROM Contact WHERE idUtilisateur = ? AND idContact = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id[0]);
            stmt.setString(2, id[1]);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
