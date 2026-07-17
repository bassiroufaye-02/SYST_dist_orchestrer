package com.miniprojet.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Modèle représentant une note.
 *
 * <p>Correspond directement à une ligne de la table {@code notes}.
 * La note est stockée en {@link BigDecimal} pour conserver la précision
 * décimale (ex : 16.50) sans erreur d'arrondi flottant.</p>
 */
public class Note {

    private int        id;
    private int        etudiantId;     // Clé étrangère vers etudiants(id)
    private String     matiere;
    private BigDecimal note;           // Valeur entre 0.00 et 20.00
    private LocalDate  dateEvaluation;

    // Champ de commodité : nom complet de l'étudiant (rempli par JOIN en SQL)
    private String nomEtudiant;

    // --- Constructeur complet (lecture en BDD) ---
    public Note(int id, int etudiantId, String matiere, BigDecimal note,
                LocalDate dateEvaluation, String nomEtudiant) {
        this.id             = id;
        this.etudiantId     = etudiantId;
        this.matiere        = matiere;
        this.note           = note;
        this.dateEvaluation = dateEvaluation;
        this.nomEtudiant    = nomEtudiant;
    }

    // --- Constructeur sans id ni nomEtudiant (insertion) ---
    public Note(int etudiantId, String matiere, BigDecimal note, LocalDate dateEvaluation) {
        this(0, etudiantId, matiere, note, dateEvaluation, "");
    }

    // --- Accesseurs ---

    public int        getId()             { return id;             }
    public int        getEtudiantId()     { return etudiantId;     }
    public String     getMatiere()        { return matiere;        }
    public BigDecimal getNote()           { return note;           }
    public LocalDate  getDateEvaluation() { return dateEvaluation; }
    public String     getNomEtudiant()    { return nomEtudiant;    }

    // --- Mutateurs ---

    public void setId(int id)                              { this.id             = id;             }
    public void setEtudiantId(int etudiantId)              { this.etudiantId     = etudiantId;     }
    public void setMatiere(String matiere)                 { this.matiere        = matiere;        }
    public void setNote(BigDecimal note)                   { this.note           = note;           }
    public void setDateEvaluation(LocalDate dateEvaluation){ this.dateEvaluation = dateEvaluation; }
    public void setNomEtudiant(String nomEtudiant)         { this.nomEtudiant    = nomEtudiant;    }

    @Override
    public String toString() {
        return String.format("Note{id=%d, etudiantId=%d, matiere='%s', note=%s}",
                             id, etudiantId, matiere, note);
    }
}
