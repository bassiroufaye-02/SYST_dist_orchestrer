package com.miniprojet.ui;

import com.miniprojet.dao.EtudiantDAO;
import com.miniprojet.dao.NoteDAO;
import com.miniprojet.model.Etudiant;
import com.miniprojet.model.Note;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Formulaire d'ajout (JDialog modal).
 *
 * <p>Ce formulaire est utilisé pour deux cas de figure :
 * <ul>
 *   <li>Mode Étudiant (modeNote = false) : champs nom, prénom, email, date de naissance</li>
 *   <li>Mode Note (modeNote = true) : sélection étudiant, matière, note, date d'évaluation</li>
 * </ul>
 * </p>
 *
 * <p>La validation des champs est effectuée avant tout appel DAO.
 * Les erreurs de saisie sont affichées à l'utilisateur via des messages clairs.</p>
 */
public class FormulaireAjout extends JDialog {

    // true si on ajoute une note, false si on ajoute un étudiant
    private boolean modeNote = false;

    // true si l'utilisateur a validé le formulaire avec succès
    private boolean confirme = false;

    // --- Champs communs aux deux modes ---
    private JComboBox<Etudiant> comboEtudiants;
    private JTextField          champMatiere;
    private JTextField          champNote;
    private JTextField          champDateEvaluation;

    // --- Champs du mode Étudiant uniquement ---
    private JTextField champNom;
    private JTextField champPrenom;
    private JTextField champEmail;
    private JTextField champDateNaissance;

    // --- DAOs ---
    private final NoteDAO     noteDAO;
    private final EtudiantDAO etudiantDAO;

    // Format de date attendu dans les champs texte
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public FormulaireAjout(Frame parent, NoteDAO noteDAO, EtudiantDAO etudiantDAO) {
        super(parent, true); // true = modal (bloque la fenêtre parente)
        this.noteDAO     = noteDAO;
        this.etudiantDAO = etudiantDAO;
    }

    /**
     * Définit le mode du formulaire avant l'affichage.
     * Doit être appelé avant {@code setVisible(true)}.
     *
     * @param modeNote true pour le formulaire Note, false pour Étudiant
     */
    public void setModeNote(boolean modeNote) {
        this.modeNote = modeNote;
    }

    /**
     * Retourne true si l'utilisateur a validé et que l'insertion a réussi.
     */
    public boolean isConfirme() { return confirme; }

    @Override
    public void setVisible(boolean visible) {
        if (visible) {
            // On construit l'interface au moment de l'affichage,
            // après que modeNote ait été éventuellement défini
            construireInterface();
        }
        super.setVisible(visible);
    }

    // ============================================================
    // Construction de l'interface graphique
    // ============================================================

    private void construireInterface() {
        setTitle(modeNote ? "Ajouter une note" : "Ajouter un étudiant");
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getRootPane().setBorder(new EmptyBorder(15, 15, 15, 15));

        // Panneau de formulaire (grille label + champ)
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets  = new Insets(6, 6, 6, 6);
        gbc.fill    = GridBagConstraints.HORIZONTAL;
        gbc.anchor  = GridBagConstraints.WEST;

        if (modeNote) {
            construireFormulaireNote(formPanel, gbc);
        } else {
            construireFormulaireEtudiant(formPanel, gbc);
        }

        // Boutons Valider / Annuler
        JPanel boutonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnValider  = new JButton("✔ Valider");
        JButton btnAnnuler  = new JButton("✘ Annuler");

        boutonsPanel.add(btnValider);
        boutonsPanel.add(btnAnnuler);

        btnValider.addActionListener(e -> valider());
        btnAnnuler.addActionListener(e -> dispose());

        add(formPanel,    BorderLayout.CENTER);
        add(boutonsPanel, BorderLayout.SOUTH);

        pack();
        setMinimumSize(new Dimension(420, 0));
        setLocationRelativeTo(getOwner()); // centré sur la fenêtre parente
    }

    // ============================================================
    // Formulaire Mode Étudiant
    // ============================================================

    private void construireFormulaireEtudiant(JPanel panel, GridBagConstraints gbc) {
        champNom            = new JTextField(20);
        champPrenom         = new JTextField(20);
        champEmail          = new JTextField(20);
        champDateNaissance  = new JTextField(20);
        champDateNaissance.setToolTipText("Format : JJ/MM/AAAA (ex : 15/03/2002)");

        ajouterLigne(panel, gbc, 0, "Nom *",             champNom);
        ajouterLigne(panel, gbc, 1, "Prénom *",          champPrenom);
        ajouterLigne(panel, gbc, 2, "Email *",           champEmail);
        ajouterLigne(panel, gbc, 3, "Date de naissance * (JJ/MM/AAAA)", champDateNaissance);
    }

    // ============================================================
    // Formulaire Mode Note
    // ============================================================

    private void construireFormulaireNote(JPanel panel, GridBagConstraints gbc) {
        // Liste déroulante des étudiants existants
        comboEtudiants = new JComboBox<>();
        chargerEtudiants();

        champMatiere        = new JTextField(20);
        champNote           = new JTextField(20);
        champNote.setToolTipText("Valeur entre 0 et 20 (ex : 14.5)");
        champDateEvaluation = new JTextField(20);
        champDateEvaluation.setToolTipText("Format : JJ/MM/AAAA");

        ajouterLigne(panel, gbc, 0, "Étudiant *",                     comboEtudiants);
        ajouterLigne(panel, gbc, 1, "Matière *",                       champMatiere);
        ajouterLigne(panel, gbc, 2, "Note * (0-20)",                   champNote);
        ajouterLigne(panel, gbc, 3, "Date d'évaluation * (JJ/MM/AAAA)", champDateEvaluation);
    }

    /**
     * Charge la liste des étudiants dans le JComboBox.
     * En cas d'erreur, affiche un message et laisse le combo vide.
     */
    private void chargerEtudiants() {
        try {
            List<Etudiant> etudiants = etudiantDAO.findAll();
            for (Etudiant e : etudiants) {
                comboEtudiants.addItem(e);
            }
            // Affichage personnalisé dans le combo : "Nom Prénom"
            comboEtudiants.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
                JLabel label = new JLabel(value == null ? "" :
                    value.getPrenom() + " " + value.getNom());
                if (isSelected) {
                    label.setOpaque(true);
                    label.setBackground(list.getSelectionBackground());
                    label.setForeground(list.getSelectionForeground());
                }
                return label;
            });
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Impossible de charger la liste des étudiants : " + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ============================================================
    // Validation et insertion
    // ============================================================

    private void valider() {
        try {
            if (modeNote) {
                validerEtInsererNote();
            } else {
                validerEtInsererEtudiant();
            }
            confirme = true;
            dispose();
        } catch (IllegalArgumentException ex) {
            // Erreur de validation des champs
            JOptionPane.showMessageDialog(this,
                ex.getMessage(), "Saisie invalide", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            // Erreur BDD (email dupliqué, contrainte CHECK, etc.)
            JOptionPane.showMessageDialog(this,
                "Erreur lors de l'enregistrement : " + ex.getMessage(),
                "Erreur base de données", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Valide et insère un étudiant.
     * Lance {@link IllegalArgumentException} si un champ est invalide.
     */
    private void validerEtInsererEtudiant() throws SQLException {
        String nom    = champNom.getText().trim();
        String prenom = champPrenom.getText().trim();
        String email  = champEmail.getText().trim();
        String dateTxt = champDateNaissance.getText().trim();

        // Validation des champs obligatoires
        if (nom.isEmpty())    throw new IllegalArgumentException("Le champ « Nom » est obligatoire.");
        if (prenom.isEmpty()) throw new IllegalArgumentException("Le champ « Prénom » est obligatoire.");
        if (email.isEmpty())  throw new IllegalArgumentException("Le champ « Email » est obligatoire.");
        if (dateTxt.isEmpty()) throw new IllegalArgumentException("Le champ « Date de naissance » est obligatoire.");

        // Validation du format email (simple)
        if (!email.contains("@") || !email.contains(".")) {
            throw new IllegalArgumentException("L'adresse email semble invalide.");
        }

        // Validation du format de date
        LocalDate dateNaissance;
        try {
            dateNaissance = LocalDate.parse(dateTxt, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format de date invalide. Utilisez JJ/MM/AAAA (ex : 15/03/2002).");
        }

        // Insertion en BDD
        etudiantDAO.insert(new Etudiant(nom, prenom, email, dateNaissance));
    }

    /**
     * Valide et insère une note.
     * Lance {@link IllegalArgumentException} si un champ est invalide.
     */
    private void validerEtInsererNote() throws SQLException {
        Etudiant etudiant = (Etudiant) comboEtudiants.getSelectedItem();
        if (etudiant == null) {
            throw new IllegalArgumentException("Veuillez sélectionner un étudiant.");
        }

        String matiere  = champMatiere.getText().trim();
        String noteTxt  = champNote.getText().trim();
        String dateTxt  = champDateEvaluation.getText().trim();

        if (matiere.isEmpty())  throw new IllegalArgumentException("Le champ « Matière » est obligatoire.");
        if (noteTxt.isEmpty())  throw new IllegalArgumentException("Le champ « Note » est obligatoire.");
        if (dateTxt.isEmpty())  throw new IllegalArgumentException("Le champ « Date d'évaluation » est obligatoire.");

        // Validation de la valeur numérique de la note
        BigDecimal noteVal;
        try {
            noteVal = new BigDecimal(noteTxt.replace(",", "."));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("La note doit être un nombre (ex : 14.5).");
        }
        if (noteVal.compareTo(BigDecimal.ZERO) < 0 || noteVal.compareTo(new BigDecimal("20")) > 0) {
            throw new IllegalArgumentException("La note doit être comprise entre 0 et 20.");
        }

        // Validation de la date
        LocalDate dateEval;
        try {
            dateEval = LocalDate.parse(dateTxt, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format de date invalide. Utilisez JJ/MM/AAAA.");
        }

        // Insertion
        noteDAO.insert(new Note(etudiant.getId(), matiere, noteVal, dateEval));
    }

    // ============================================================
    // Utilitaire : ajouter une ligne label + champ dans la grille
    // ============================================================

    private void ajouterLigne(JPanel panel, GridBagConstraints gbc,
                               int row, String labelText, JComponent champ) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        panel.add(new JLabel(labelText), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        panel.add(champ, gbc);
    }
}
