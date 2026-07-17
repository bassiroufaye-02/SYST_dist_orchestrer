package com.miniprojet.dao;

import com.miniprojet.db.DatabaseConnection;
import com.miniprojet.model.Note;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la table {@code notes}.
 *
 * <p>Les requêtes utilisent des JOIN pour récupérer le nom de l'étudiant
 * en une seule requête, évitant le problème du N+1 query.</p>
 */
public class NoteDAO {

    // ============================================================
    // REQUÊTE : Récupérer toutes les notes
    // ============================================================

    /**
     * Retourne toutes les notes avec le nom de l'étudiant associé,
     * triées par nom d'étudiant puis par matière.
     *
     * @return liste de {@link Note} (jamais null)
     * @throws SQLException en cas d'erreur BDD
     */
    public List<Note> findAll() throws SQLException {
        // JOIN pour récupérer nom + prénom de l'étudiant en une seule requête
        String sql = "SELECT n.id, n.etudiant_id, "
                   + "       CONCAT(e.nom, ' ', e.prenom) AS nom_etudiant, "
                   + "       n.matiere, n.note, n.date_evaluation "
                   + "FROM notes n "
                   + "INNER JOIN etudiants e ON n.etudiant_id = e.id "
                   + "ORDER BY e.nom, e.prenom, n.matiere";

        List<Note> liste = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(mapRow(rs));
            }
        }
        return liste;
    }

    // ============================================================
    // REQUÊTE : Recherche par mot-clé (nom étudiant ou matière)
    // ============================================================

    /**
     * Recherche les notes dont la matière ou le nom de l'étudiant
     * contient le mot-clé donné.
     *
     * @param keyword mot-clé de recherche
     * @return liste filtrée de notes
     * @throws SQLException en cas d'erreur BDD
     */
    public List<Note> searchByKeyword(String keyword) throws SQLException {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }

        String sql = "SELECT n.id, n.etudiant_id, "
                   + "       CONCAT(e.nom, ' ', e.prenom) AS nom_etudiant, "
                   + "       n.matiere, n.note, n.date_evaluation "
                   + "FROM notes n "
                   + "INNER JOIN etudiants e ON n.etudiant_id = e.id "
                   + "WHERE n.matiere LIKE ? "
                   + "   OR e.nom     LIKE ? "
                   + "   OR e.prenom  LIKE ? "
                   + "ORDER BY e.nom, e.prenom, n.matiere";

        String pattern = "%" + keyword.trim() + "%";
        List<Note> liste = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(mapRow(rs));
                }
            }
        }
        return liste;
    }

    // ============================================================
    // REQUÊTE : Insérer une note
    // ============================================================

    /**
     * Insère une nouvelle note dans la table {@code notes}.
     *
     * @param n la note à insérer
     * @throws SQLException si la contrainte CHECK (0-20) est violée
     *                      ou si l'etudiant_id n'existe pas
     */
    public void insert(Note n) throws SQLException {
        String sql = "INSERT INTO notes (etudiant_id, matiere, note, date_evaluation) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1,    n.getEtudiantId());
            ps.setString(2, n.getMatiere());
            ps.setBigDecimal(3, n.getNote());
            ps.setDate(4,   Date.valueOf(n.getDateEvaluation()));

            ps.executeUpdate();
        }
    }

    // ============================================================
    // REQUÊTE : Supprimer une note par son id
    // ============================================================

    /**
     * Supprime la note identifiée par {@code id}.
     *
     * @param id identifiant de la note à supprimer
     * @throws SQLException en cas d'erreur BDD
     */
    public void deleteById(int id) throws SQLException {
        String sql = "DELETE FROM notes WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ============================================================
    // MÉTHODE PRIVÉE : Mapping ResultSet → Note
    // ============================================================

    /**
     * Convertit la ligne courante du {@link ResultSet} en objet {@link Note}.
     */
    private Note mapRow(ResultSet rs) throws SQLException {
        return new Note(
            rs.getInt("id"),
            rs.getInt("etudiant_id"),
            rs.getString("matiere"),
            rs.getBigDecimal("note"),
            rs.getDate("date_evaluation").toLocalDate(),
            rs.getString("nom_etudiant")
        );
    }
}
