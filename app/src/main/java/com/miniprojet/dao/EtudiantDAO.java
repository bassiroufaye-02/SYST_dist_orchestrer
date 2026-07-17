package com.miniprojet.dao;

import com.miniprojet.db.DatabaseConnection;
import com.miniprojet.model.Etudiant;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) pour la table {@code etudiants}.
 *
 * <p>Toutes les requêtes SQL utilisent des {@link PreparedStatement}
 * pour éviter les injections SQL. Le try-with-resources assure la
 * fermeture automatique des connexions et statements.</p>
 */
public class EtudiantDAO {

    // ============================================================
    // REQUÊTE : Récupérer tous les étudiants
    // ============================================================

    /**
     * Retourne la liste complète des étudiants, triés par nom puis prénom.
     *
     * @return liste de {@link Etudiant} (jamais null, peut être vide)
     * @throws SQLException en cas d'erreur de communication avec la BDD
     */
    public List<Etudiant> findAll() throws SQLException {
        String sql = "SELECT id, nom, prenom, email, date_naissance "
                   + "FROM etudiants ORDER BY nom, prenom";

        List<Etudiant> liste = new ArrayList<>();

        // try-with-resources : connexion et statement fermés automatiquement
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
    // REQUÊTE : Recherche par mot-clé (nom, prénom ou email)
    // ============================================================

    /**
     * Recherche les étudiants dont le nom, prénom ou email contient le mot-clé.
     * La recherche est insensible à la casse grâce à LIKE '%...%'.
     *
     * @param keyword mot-clé de recherche (peut être vide → retourne tout)
     * @return liste filtrée d'étudiants
     * @throws SQLException en cas d'erreur BDD
     */
    public List<Etudiant> searchByKeyword(String keyword) throws SQLException {
        // Si le mot-clé est vide, on retourne tous les étudiants
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }

        String sql = "SELECT id, nom, prenom, email, date_naissance "
                   + "FROM etudiants "
                   + "WHERE nom    LIKE ? "
                   + "   OR prenom LIKE ? "
                   + "   OR email  LIKE ? "
                   + "ORDER BY nom, prenom";

        String pattern = "%" + keyword.trim() + "%";
        List<Etudiant> liste = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // On bind le même pattern sur les 3 colonnes cherchées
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
    // REQUÊTE : Insérer un étudiant
    // ============================================================

    /**
     * Insère un nouvel étudiant dans la base de données.
     *
     * @param e l'étudiant à insérer (id ignoré, généré par MySQL)
     * @throws SQLException en cas d'erreur (email dupliqué, champ null…)
     */
    public void insert(Etudiant e) throws SQLException {
        String sql = "INSERT INTO etudiants (nom, prenom, email, date_naissance) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, e.getNom());
            ps.setString(2, e.getPrenom());
            ps.setString(3, e.getEmail());
            ps.setDate(4, Date.valueOf(e.getDateNaissance()));

            ps.executeUpdate();
        }
    }

    // ============================================================
    // REQUÊTE : Supprimer un étudiant par son id
    // ============================================================

    /**
     * Supprime l'étudiant identifié par {@code id}.
     * Grâce à ON DELETE CASCADE, toutes ses notes sont également supprimées.
     *
     * @param id identifiant de l'étudiant à supprimer
     * @throws SQLException en cas d'erreur BDD
     */
    public void deleteById(int id) throws SQLException {
        String sql = "DELETE FROM etudiants WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ============================================================
    // MÉTHODE PRIVÉE : Mapping ResultSet → Etudiant
    // ============================================================

    /**
     * Convertit la ligne courante d'un {@link ResultSet} en objet {@link Etudiant}.
     * Centralise le mapping pour éviter la duplication dans chaque méthode.
     */
    private Etudiant mapRow(ResultSet rs) throws SQLException {
        return new Etudiant(
            rs.getInt("id"),
            rs.getString("nom"),
            rs.getString("prenom"),
            rs.getString("email"),
            rs.getDate("date_naissance").toLocalDate()
        );
    }
}
