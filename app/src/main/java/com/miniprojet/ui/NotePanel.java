package com.miniprojet.ui;

import com.miniprojet.dao.EtudiantDAO;
import com.miniprojet.dao.NoteDAO;
import com.miniprojet.model.Etudiant;
import com.miniprojet.model.Note;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Panneau de gestion des notes.
 *
 * <p>Affiche l'ensemble des notes avec le nom de l'étudiant associé,
 * permet la recherche par matière ou par nom d'étudiant,
 * et offre l'ajout / la suppression de notes.</p>
 */
public class NotePanel extends JPanel {

    // --- Composants ---
    private final JTable            table;
    private final DefaultTableModel tableModel;
    private final JTextField        searchField;
    private final JLabel            statusLabel;

    // --- DAO ---
    private final NoteDAO     noteDAO     = new NoteDAO();
    private final EtudiantDAO etudiantDAO = new EtudiantDAO();

    private static final String[] COLONNES = {
        "ID", "Étudiant", "Matière", "Note /20", "Date d'évaluation"
    };

    public NotePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // -------------------------------------------------------
        // 1. Barre de recherche
        // -------------------------------------------------------
        JPanel barreRecherche = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barreRecherche.setOpaque(false);

        searchField = new JTextField(25);
        searchField.setToolTipText("Rechercher par matière ou nom d'étudiant");

        JButton btnRechercher    = new JButton("🔍 Rechercher");
        JButton btnReinitialiser = new JButton("↩ Réinitialiser");

        barreRecherche.add(new JLabel("Recherche :"));
        barreRecherche.add(searchField);
        barreRecherche.add(btnRechercher);
        barreRecherche.add(btnReinitialiser);

        // -------------------------------------------------------
        // 2. Tableau
        // -------------------------------------------------------
        tableModel = new DefaultTableModel(COLONNES, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        // Masquer la colonne ID
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);

        JScrollPane scrollPane = new JScrollPane(table);

        // -------------------------------------------------------
        // 3. Barre d'actions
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
        statusLabel.setForeground(new Color(60, 60, 60));

        barreActions.add(boutonsPanel, BorderLayout.WEST);
        barreActions.add(statusLabel,  BorderLayout.EAST);

        // -------------------------------------------------------
        // 4. Assemblage
        // -------------------------------------------------------
        add(barreRecherche, BorderLayout.NORTH);
        add(scrollPane,     BorderLayout.CENTER);
        add(barreActions,   BorderLayout.SOUTH);

        // -------------------------------------------------------
        // 5. Écouteurs
        // -------------------------------------------------------
        btnRechercher.addActionListener(e -> rechercherNotes());
        searchField.addActionListener(e -> rechercherNotes());

        btnReinitialiser.addActionListener(e -> {
            searchField.setText("");
            chargerDonnees(null);
        });

        btnAjouter.addActionListener(e -> {
            Window fenetre = SwingUtilities.getWindowAncestor(this);
            FormulaireAjout formulaire = new FormulaireAjout(
                (Frame) fenetre, noteDAO, etudiantDAO
            );
            // On demande l'ajout d'une note (pas d'un étudiant)
            formulaire.setModeNote(true);
            formulaire.setVisible(true);
            if (formulaire.isConfirme()) {
                chargerDonnees(null);
                afficherSucces("Note ajoutée avec succès !");
            }
        });

        btnSupprimer.addActionListener(e -> supprimerNote());

        // -------------------------------------------------------
        // 6. Chargement initial
        // -------------------------------------------------------
        chargerDonnees(null);
    }

    // ============================================================
    // Chargement des données
    // ============================================================

    public void chargerDonnees(String keyword) {
        tableModel.setRowCount(0);
        statusLabel.setText(" ");

        try {
            List<Note> liste = (keyword == null || keyword.isBlank())
                ? noteDAO.findAll()
                : noteDAO.searchByKeyword(keyword);

            for (Note n : liste) {
                tableModel.addRow(new Object[]{
                    n.getId(),
                    n.getNomEtudiant(),
                    n.getMatiere(),
                    n.getNote().toPlainString(),
                    n.getDateEvaluation().toString()
                });
            }

            statusLabel.setForeground(new Color(60, 60, 60));
            statusLabel.setText(liste.size() + " note(s) trouvée(s)");

        } catch (SQLException ex) {
            afficherErreur("Erreur lors du chargement des notes : " + ex.getMessage());
        }
    }

    // ============================================================
    // Recherche
    // ============================================================

    private void rechercherNotes() {
        String keyword = searchField.getText().trim();
        chargerDonnees(keyword.isEmpty() ? null : keyword);
    }

    // ============================================================
    // Suppression
    // ============================================================

    private void supprimerNote() {
        int ligne = table.getSelectedRow();
        if (ligne == -1) {
            JOptionPane.showMessageDialog(this,
                "Veuillez sélectionner une note à supprimer.",
                "Aucune sélection",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int    id      = (int)    tableModel.getValueAt(ligne, 0);
        String etud    = (String) tableModel.getValueAt(ligne, 1);
        String matiere = (String) tableModel.getValueAt(ligne, 2);

        int choix = JOptionPane.showConfirmDialog(
            this,
            "Supprimer la note de « " + etud + " » en " + matiere + " ?",
            "Confirmer la suppression",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (choix == JOptionPane.YES_OPTION) {
            try {
                noteDAO.deleteById(id);
                chargerDonnees(null);
                afficherSucces("Note supprimée avec succès !");
            } catch (SQLException ex) {
                afficherErreur("Erreur lors de la suppression : " + ex.getMessage());
            }
        }
    }

    // ============================================================
    // Utilitaires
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
