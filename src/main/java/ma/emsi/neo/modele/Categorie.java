package ma.emsi.neo.modele;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Type de problème. Il donne l'urgence par défaut du ticket. */
@Entity
@Table(name = "categorie")
public class Categorie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String libelle;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "urgence_defaut")
    private Urgence urgenceDefaut;

    private boolean active = true;

    /** Nom d'une icône de ressources/icones.svg */
    private String icone = "circle-help";

    // Getters et setters

    public Long getId() {
        return id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Urgence getUrgenceDefaut() {
        return urgenceDefaut;
    }

    public void setUrgenceDefaut(Urgence urgenceDefaut) {
        this.urgenceDefaut = urgenceDefaut;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getIcone() {
        return icone;
    }

    public void setIcone(String icone) {
        this.icone = icone;
    }
}
