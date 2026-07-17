package com.miniprojet.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Gestionnaire de connexion à la base de données MySQL.
 *
 * <p>Lit la configuration depuis des variables d'environnement
 * pour éviter tout identifiant en dur dans le code.</p>
 *
 * <p>Implémente un mécanisme de retry : si MySQL n'est pas encore
 * disponible (le conteneur démarre souvent après l'application),
 * on réessaie jusqu'à MAX_RETRIES fois avec un délai entre chaque.</p>
 */
public class DatabaseConnection {

    // --- Paramètres lus depuis les variables d'environnement ---
    // DB_HOST      : adresse du serveur MySQL  (défaut : localhost)
    // DB_PORT      : port MySQL                (défaut : 3306)
    // DB_NAME      : nom de la base            (défaut : gestion_etudiants)
    // DB_USER      : utilisateur MySQL         (défaut : root)
    // DB_PASSWORD  : mot de passe MySQL        (défaut : rootpassword)

    private static final String DB_HOST     = getEnv("DB_HOST",     "localhost");
    private static final String DB_PORT     = getEnv("DB_PORT",     "3306");
    private static final String DB_NAME     = getEnv("DB_NAME",     "gestion_etudiants");
    private static final String DB_USER     = getEnv("DB_USER",     "root");
    private static final String DB_PASSWORD = getEnv("DB_PASSWORD", "rootpassword");

    // Nombre maximum de tentatives de connexion
    private static final int MAX_RETRIES    = 5;
    // Délai entre deux tentatives (en millisecondes)
    private static final int RETRY_DELAY_MS = 3000;

    /**
     * Construit l'URL JDBC à partir des variables d'environnement.
     * serverTimezone=UTC évite les problèmes de fuseau horaire avec MySQL 8.
     */
    private static String buildUrl() {
        return String.format(
            "jdbc:mysql://%s:%s/%s?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true",
            DB_HOST, DB_PORT, DB_NAME
        );
    }

    /**
     * Retourne une connexion active à la base de données.
     * Tente de se connecter jusqu'à MAX_RETRIES fois avant d'abandonner.
     *
     * @return une {@link Connection} valide
     * @throws SQLException si la connexion échoue après tous les essais
     */
    public static Connection getConnection() throws SQLException {
        String url = buildUrl();
        SQLException lastException = null;

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                System.out.printf("[DB] Tentative de connexion %d/%d vers %s%n",
                                  attempt, MAX_RETRIES, url);
                Connection conn = DriverManager.getConnection(url, DB_USER, DB_PASSWORD);
                System.out.println("[DB] Connexion établie avec succès.");
                return conn;

            } catch (SQLException e) {
                lastException = e;
                System.err.printf("[DB] Échec tentative %d : %s%n", attempt, e.getMessage());

                if (attempt < MAX_RETRIES) {
                    System.out.printf("[DB] Nouvelle tentative dans %d secondes...%n",
                                      RETRY_DELAY_MS / 1000);
                    try {
                        Thread.sleep(RETRY_DELAY_MS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new SQLException("Connexion interrompue", ie);
                    }
                }
            }
        }

        // Toutes les tentatives ont échoué
        throw new SQLException(
            "[DB] Impossible de se connecter après " + MAX_RETRIES + " tentatives.", lastException
        );
    }

    /**
     * Utilitaire : lit une variable d'environnement ou retourne la valeur par défaut.
     *
     * @param key          nom de la variable d'environnement
     * @param defaultValue valeur utilisée si la variable n'est pas définie
     * @return la valeur de la variable ou defaultValue
     */
    private static String getEnv(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value != null && !value.isBlank()) ? value : defaultValue;
    }
}
