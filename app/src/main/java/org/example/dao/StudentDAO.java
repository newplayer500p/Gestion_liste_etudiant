package org.example.dao;

import org.example.DBUtil;
import org.example.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public List<Student> getAll() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT numero_inscription, nom, prenom, date_naissance, niveau, numero_tel, sexe FROM etudiants";
        try (Connection c = DBUtil.getConnection();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Student s = new Student(
                        rs.getString("numero_inscription"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getDate("date_naissance") != null ? rs.getDate("date_naissance").toLocalDate() : null,
                        rs.getString("niveau"),
                        rs.getString("numero_tel"),
                        rs.getString("sexe"));
                list.add(s);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Student> search(String q) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT numero_inscription, nom, prenom, date_naissance, niveau, numero_tel, sexe FROM etudiants WHERE numero_inscription LIKE ? OR nom LIKE ?";
        try (Connection c = DBUtil.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            String like = "%" + q + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Student(
                            rs.getString("numero_inscription"),
                            rs.getString("nom"),
                            rs.getString("prenom"),
                            rs.getDate("date_naissance") != null ? rs.getDate("date_naissance").toLocalDate() : null,
                            rs.getString("niveau"),
                            rs.getString("numero_tel"),
                            rs.getString("sexe")));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insert(Student s) {
        String sql = "INSERT INTO etudiants(numero_inscription, nom, prenom, date_naissance, niveau, numero_tel, sexe) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBUtil.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getNumeroInscription());
            ps.setString(2, s.getNom());
            ps.setString(3, s.getPrenom());
            if (s.getDateNaissance() != null)
                ps.setDate(4, Date.valueOf(s.getDateNaissance()));
            else
                ps.setNull(4, Types.DATE);
            ps.setString(5, s.getNiveau());
            ps.setString(6, s.getNumeroTel());
            ps.setString(7, s.getSexe());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public boolean update(Student s) {
        String sql = "UPDATE etudiants SET nom=?, prenom=?, date_naissance=?, niveau=?, numero_tel=?, sexe=? WHERE numero_inscription=?";
        try (Connection c = DBUtil.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getNom());
            ps.setString(2, s.getPrenom());
            if (s.getDateNaissance() != null)
                ps.setDate(3, Date.valueOf(s.getDateNaissance()));
            else
                ps.setNull(3, Types.DATE);
            ps.setString(4, s.getNiveau());
            ps.setString(5, s.getNumeroTel());
            ps.setString(6, s.getSexe());
            ps.setString(7, s.getNumeroInscription());
            return ps.executeUpdate() == 1;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // <-- LA METHODE MANQUANTE : delete
    public boolean delete(String numeroInscription) {
        String sql = "DELETE FROM etudiants WHERE numero_inscription = ?";
        try (Connection c = DBUtil.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, numeroInscription);
            return ps.executeUpdate() == 1;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Retourne true si un étudiant existe déjà avec ce numero_inscription
    public boolean existsByNumeroInscription(String numeroInscription) {
        if (numeroInscription == null || numeroInscription.trim().isEmpty())
            return false;
        String sql = "SELECT 1 FROM etudiants WHERE numero_inscription = ? LIMIT 1";
        try (Connection c = DBUtil.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, numeroInscription);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            // En cas d'erreur de connexion, renvoyer true évite d'insérer des doublons
            // involontaires,
            // mais tu peux changer le comportement selon ton besoin.
            return true;
        }
    }

}
