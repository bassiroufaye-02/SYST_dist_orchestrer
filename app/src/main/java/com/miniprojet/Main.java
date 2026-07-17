package com.miniprojet;

import com.miniprojet.ui.MainFrame;

import javax.swing.*;

/**
 * Point d'entrée de l'application.
 *
 * <p>Lance l'interface graphique Swing sur l'EDT (Event Dispatch Thread),
 * conformément aux bonnes pratiques Swing pour la sécurité des threads.</p>
 */
public class Main {

    public static void main(String[] args) {
        // Utilise le look-and-feel du système (Windows/macOS/Linux)
        // pour une apparence native plus agréable
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Si indisponible, on continue avec le look-and-feel par défaut
            System.err.println("[UI] Look-and-feel système non disponible : " + e.getMessage());
        }

        // Démarrage de l'interface sur l'EDT (obligatoire en Swing)
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
