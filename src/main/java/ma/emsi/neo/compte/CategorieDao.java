package ma.emsi.neo.compte;

import ma.emsi.neo.commun.GenericDao;
import ma.emsi.neo.modele.Categorie;

public class CategorieDao extends GenericDao<Categorie> {

    public CategorieDao() {
        super(Categorie.class);
    }
}