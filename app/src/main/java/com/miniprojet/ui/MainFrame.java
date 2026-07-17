package com.miniprojet.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Fenêtre principale de l'application.
 *
 * <p>Utilise un {@link JTabbedPane} pour naviguer entre
 * le panneau "Étudiants" et le panneau "Notes".</p>
 *
 * <p>La barre de menu offre les raccourcis clavier standards
 * et un menu À propos pour les informations de l'application.</p>
 */
public class MainFrame extends JFrame {

    private final EtudiantPanel etudiantPanel;
    private final NotePanel     notePanel;

    public MainFrame() {
        super("📚 Gestion Étudiants et Notes");

        // --- Configuration de la fenêtre ---
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setMinimumSize(new Dimension(700, 450));
        setLocationRelativeTo(null); // Centré sur l'écran au démarrage

        // --- Barre de menu ---
        setJMenuBar(construireMenuBar());

        // --- Contenu principal : onglets ---
        etudiantPanel = new EtudiantPanel();
        notePanel     = new NotePanel();

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("👤 Étudiants", etudiantPanel);
        onglets.addTab("📝 Notes",     notePanel);
        onglets.setBorder(new EmptyBorder(5, 5, 5, 5));

        // Rafraîchit le panneau de notes quand on clique sur l'onglet
        // (utile si des étudiants ont été ajoutés/supprimés entre-temps)
        onglets.addChangeListener(e -> {
            if (onglets.getSelectedComponent() == notePanel) {
                notePanel.chargerDonnees(null);
            }
        });

        add(onglets, BorderLayout.CENTER);

        // --- Barre de statut en bas ---
        JLabel statusBar = new JLabel("  Application prête. Base de données MySQL connectée.");
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        statusBar.setFont(statusBar.getFont().deriveFont(Font.ITALIC, 11f));
        add(statusBar, BorderLayout.SOUTH);
    }

    // ============================================================
    // Construction de la barre de menu
    // ============================================================

    private JMenuBar construireMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // --- Menu Fichier ---
        JMenu menuFichier = new JMenu("Fichier");
        menuFichier.setMnemonic('F');

        JMenuItem itemQuitter = new JMenuItem("Quitter");
        itemQuitter.setAccelerator(KeyStroke.getKeyStroke("ctrl Q"));
        itemQuitter.addActionListener(e -> System.exit(0));

        menuFichier.add(itemQuitter);

        // --- Menu À propos ---
        JMenu menuAide = new JMenu("Aide");
        menuAide.setMnemonic('A');

        JMenuItem itemAPropos = new JMenuItem("À propos");
        itemAPropos.addActionListener(e -> JOptionPane.showMessageDialog(
            this,
            "Gestion Étudiants et Notes\n"
            + "Version 1.0\n\n"
            + "Stack : Java 17 + JDBC + MySQL 8 + Swing\n"
            + "Déploiement : Docker Compose\n\n"
            + "Mini-projet — Module Systèmes Distribués",
            "À propos",
            JOptionPane.INFORMATION_MESSAGE
        ));

        menuAide.add(itemAPropos);

        menuBar.add(menuFichier);
        menuBar.add(menuAide);

        return menuBar;
    }
}
