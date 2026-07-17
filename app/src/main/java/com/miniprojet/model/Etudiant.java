package com.miniprojet.model;

import java.time.LocalDate;

/**
 * Modèle représentant un étudiant.
 *
 * <p>Correspond directement à une ligne de la table {@code etudiants}
 * dans la base de données. Aucune logique métier ici — seulement
 * les données et leurs accesseurs.</p>
 */
public class Etudiant {

    private int       id;
    private String    nom;
    private String    prenom;
    private String    email;
    private LocalDate dateNaissance;

    // --- Constructeur complet (utilisé lors de la lecture en BDD) ---
    public Etudiant(int id, String nom, String prenom, String email, LocalDate dateNaissance) {
        this.id            = id;
        this.nom           = nom;
        this.prenom        = prenom;
        this.email         = email;
        this.dateNaissance = dateNaissance;
    }

    // --- Constructeur sans id (utilisé lors de l'insertion) ---
    public Etudiant(String nom, String prenom, String email, LocalDate dateNaissance) {
        this(0, nom, prenom, email, dateNaissance);
    }

    // --- Accesseurs (getters) ---

    public int getId()                 { return id;            }
    public String getNom()             { return nom;           }
    public String getPrenom()          { return prenom;        }
    public String getEmail()           { return email;         }
    public LocalDate getDateNaissance(){ return dateNaissance; }

    // --- Mutateurs (setters) ---

    public void setId(int id)                          { this.id            = id;            }
    public void setNom(String nom)                     { this.nom           = nom;           }
    public void setPrenom(String prenom)               { this.prenom        = prenom;        }
    public void setEmail(String email)                 { this.email         = email;         }
    public void setDateNaissance(LocalDate dateNaissance) { this.dateNaissance = dateNaissance; }

    /**
     * Représentation textuelle utile pour le débogage.
     */
    @Override
    public String toString() {
        return String.format("Etudiant{id=%d, nom='%s', prenom='%s', email='%s'}",
                             id, nom, prenom, email);
    }
}
