package ma.emsi.neo.compte;

import ma.emsi.neo.commun.GenericDao;
import ma.emsi.neo.commun.JpaUtil;
import ma.emsi.neo.modele.Utilisateur;

import java.util.List;

public class UtilisateurDao extends GenericDao<Utilisateur>{

    public UtilisateurDao(){
        super(Utilisateur.class);
    }

    public Utilisateur trouverParEmail(String email){
        List<Utilisateur> resultats = JpaUtil.lire(em ->
                em.createQuery("select u from Utilisateur u where u.email = :email", Utilisateur.class)
                        .setParameter("email", email)
                        .getResultList());
        if(resultats.isEmpty()){
            return null;
        }
        return resultats.get(0);
    }
}
