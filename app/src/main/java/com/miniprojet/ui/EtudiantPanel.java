package com.miniprojet.ui;

import com.miniprojet.dao.EtudiantDAO;
import com.miniprojet.dao.NoteDAO;
import com.miniprojet.model.Etudiant;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Panneau d'affichage et de gestion des étudiants.
 *
 * <p>Contient :
 * <ul>
 *   <li>Une barre de recherche pour filtrer par mot-clé</li>
 *   <li>Un {@link JTable} affichant les étudiants</li>
 *   <li>Des boutons Ajouter / Supprimer</li>
 * </ul>
 * </p>
 *
 * <p>La logique métier (appels DAO) est séparée de l'affichage Swing.
 * Ce panneau ne contient que la logique d'affichage et de déclenchement.</p>
 */
public class EtudiantPanel extends JPanel {

    // --- Composants principaux ---
    private final JTable           table;
    private final DefaultTableModel tableModel;
    private final JTextField       searchField;
    private final JLabel           statusLabel;

    // --- Couches d'accès aux données ---
    private final EtudiantDAO etudiantDAO = new EtudiantDAO();
    private final NoteDAO     noteDAO     = new NoteDAO();

    // Colonnes affichées dans le tableau (ordre identique au mappage dans chargerDonnees)
    private static final String[] COLONNES = {
        "ID", "Nom", "Prénom", "Email", "Date de naissance"
    };

    public EtudiantPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // -------------------------------------------------------
        // 1. Barre du haut : recherche
        // -------------------------------------------------------
        JPanel barreRecherche = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barreRecherche.setOpaque(false);

        searchField = new JTextField(25);
        searchField.setToolTipText("Rechercher par nom, prénom ou email");

        JButton btnRechercher = new JButton("🔍 Rechercher");
        JButton btnReinitialiser = new JButton("↩ Réinitialiser");

        barreRecherche.add(new JLabel("Recherche :"));
        barreRecherche.add(searchField);
        barreRecherche.add(btnRechercher);
        barreRecherche.add(btnReinitialiser);

        // -------------------------------------------------------
        // 2. Tableau central
        // -------------------------------------------------------
        // DefaultTableModel avec cellules non-editables
        tableModel = new DefaultTableModel(COLONNES, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false; // le tableau est en lecture seule
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        // Colonne ID masquée pour l'utilisateur mais conservée pour les opérations
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);

        JScrollPane scrollPane = new JScrollPane(table);

        // -------------------------------------------------------
        // 3. Barre du bas : boutons d'action + statut
        // -------------------------------------------------------
        JPanel barreActions = new JPanel(new BorderLayout(8, 0));
        barreActions.setOpaque(false);

        JPanel boutonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        boutonsPanel.setOpaque(false);

        JButton btnAjouter   = new JButton("➕ Ajouter");
        JButton btnSupprimer = new JButton("🗑 Supprimer");

        boutonsPanel.add(btnAjouter);
        boutonsPanel.add(btnSupprimer);

        statusLabel = new JLabel(" ");
        statusLabel.setForeground(new Color(0, 128, 0)); // vert par défaut

        barreActions.add(boutonsPanel, BorderLayout.WEST);
        barreActions.add(statusLabel, BorderLayout.EAST);

        // -------------------------------------------------------
        // 4. Assemblage du panneau
        // -------------------------------------------------------
        add(barreRecherche, BorderLayout.NORTH);
        add(scrollPane,     BorderLayout.CENTER);
        add(barreActions,   BorderLayout.SOUTH);

        // -------------------------------------------------------
        // 5. Écouteurs d'événements
        // -------------------------------------------------------

        // Recherche par mot-clé
        btnRechercher.addActionListener(e -> rechercherEtudiants());
        // Permet d'appuyer sur Entrée dans le champ de recherche
        searchField.addActionListener(e -> rechercherEtudiants());

        // Réinitialiser : vide le champ et recharge tout
        btnReinitialiser.addActionListener(e -> {
            searchField.setText("");
            chargerDonnees(null);
        });

        // Ajouter un étudiant : ouvre le formulaire
        btnAjouter.addActionListener(e -> {
            Window fenetre = SwingUtilities.getWindowAncestor(this);
            FormulaireAjout formulaire = new FormulaireAjout(
                (Frame) fenetre, noteDAO, etudiantDAO
            );
            formulaire.setVisible(true);
            // Après fermeture du formulaire, on rafraîchit le tableau
            if (formulaire.isConfirme()) {
                chargerDonnees(null);
                afficherSucces("Étudiant ajouté avec succès !");
            }
        });

        // Supprimer l'étudiant sélectionné
        btnSupprimer.addActionListener(e -> supprimerEtudiant());

        // -------------------------------------------------------
        // 6. Chargement initial des données
        // -------------------------------------------------------
        chargerDonnees(null);
    }

    // ============================================================
    // Méthode : charger/rafraîchir les données dans le tableau
    // ============================================================

    /**
     * Charge les étudiants depuis la BDD et les affiche dans le tableau.
     *
     * @param keyword mot-clé de filtrage, ou null pour tout afficher
     */
    public void chargerDonnees(String keyword) {
        // On vide d'abord le modèle
        tableModel.setRowCount(0);
        statusLabel.setText(" ");

        try {
            List<Etudiant> liste = (keyword == null || keyword.isBlank())
                ? etudiantDAO.findAll()
                : etudiantDAO.searchByKeyword(keyword);

            for (Etudiant e : liste) {
                tableModel.addRow(new Object[]{
                    e.getId(),
                    e.getNom(),
                    e.getPrenom(),
                    e.getEmail(),
                    e.getDateNaissance().toString()
                });
            }

            // Affiche le nombre de résultats
            statusLabel.setForeground(new Color(60, 60, 60));
            statusLabel.setText(liste.size() + " étudiant(s) trouvé(s)");

        } catch (SQLException ex) {
            afficherErreur("Erreur lors du chargement des étudiants : " + ex.getMessage());
        }
    }

    // ============================================================
    // Méthode privée : rechercher
    // ============================================================

    private void rechercherEtudiants() {
        String keyword = searchField.getText().trim();
        chargerDonnees(keyword.isEmpty() ? null : keyword);
    }

    // ============================================================
    // Méthode privée : supprimer l'étudiant sélectionné
    // ============================================================

    private void supprimerEtudiant() {
        int ligneSelectionnee = table.getSelectedRow();
        if (ligneSelectionnee == -1) {
            JOptionPane.showMessageDialog(this,
                "Veuillez sélectionner un étudiant à supprimer.",
                "Aucune sélection",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Récupère l'ID (colonne 0, cachée) et le nom affiché
        int    id          = (int) tableModel.getValueAt(ligneSelectionnee, 0);
        String nom         = (String) tableModel.getValueAt(ligneSelectionnee, 1);
        String prenom      = (String) tableModel.getValueAt(ligneSelectionnee, 2);

        // Demande une confirmation avant suppression
        int choix = JOptionPane.showConfirmDialog(
            this,
            "Supprimer l'étudiant « " + prenom + " " + nom + " » ?\n"
            + "⚠ Toutes ses notes seront également supprimées (CASCADE).",
            "Confirmer la suppression",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (choix == JOptionPane.YES_OPTION) {
            try {
                etudiantDAO.deleteById(id);
                chargerDonnees(null);
                afficherSucces("Étudiant supprimé avec succès !");
            } catch (SQLException ex) {
                afficherErreur("Erreur lors de la suppression : " + ex.getMessage());
            }
        }
    }

    // ============================================================
    // Utilitaires d'affichage des messages
    // ============================================================

    private void afficherSucces(String message) {
        statusLabel.setForeground(new Color(0, 128, 0));
        statusLabel.setText("✓ " + message);
    }

    private void afficherErreur(String message) {
        statusLabel.setForeground(Color.RED);
        statusLabel.setText("✗ " + message);
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
