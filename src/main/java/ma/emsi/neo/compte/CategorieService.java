package ma.emsi.neo.compte;

import ma.emsi.neo.commun.RegleMetierException;
import ma.emsi.neo.modele.Categorie;
import ma.emsi.neo.modele.Urgence;

public class CategorieService {

    private CategorieDao dao = new CategorieDao();

    // Crée une catégorie (id == null) ou modifie une catégorie existante
    public void enregistrer(Long id, String libelle, String description, Urgence urgence, String icone) {
        if (libelle.isBlank()) {
            throw new RegleMetierException("Le nom de la catégorie est obligatoire");
        }

        // Longueurs maximales des colonnes de la base
        if (libelle.length() > 80 || description.length() > 255) {
            throw new RegleMetierException("Le nom ne doit pas dépasser 80 caractères, et la description 255");
        }
        // Deux catégories ne peuvent pas avoir le même nom
        for (Categorie autre : dao.trouverTous()) {
            if (autre.getLibelle().equalsIgnoreCase(libelle.trim()) && !autre.getId().equals(id)) {
                throw new RegleMetierException("Cette catégorie existe déjà");
            }
        }

        Categorie categorie;
        if (id == null) {
            categorie = new Categorie();
        } else {
            categorie = dao.trouver(id);
        }

        categorie.setLibelle(libelle.trim());
        categorie.setDescription(description);
        categorie.setUrgenceDefaut(urgence);
        categorie.setIcone(icone);
        dao.enregistrer(categorie);
    }

    // Active ou désactive une catégorie (on ne supprime jamais : RG-16)
    public void changerEtat(Long id) {
        Categorie categorie = dao.trouver(id);
        categorie.setActive(!categorie.isActive());
        dao.enregistrer(categorie);
    }
}