package ma.emsi.neo.compte;

import ma.emsi.neo.commun.RegleMetierException;
import ma.emsi.neo.modele.Utilisateur;

public class UtilisateurService {
    private UtilisateurDao dao = new UtilisateurDao();

    public Utilisateur connecter(String email, String motDePasse){
        Utilisateur utilisateur = dao.trouverParEmail(email);

        if (utilisateur == null){
            throw new RegleMetierException("E-mail ou mot de passe incorrect");
        }
        if (!utilisateur.isActif()){
            throw new RegleMetierException("E-mail ou mot de passe incorrect");
        }
        if(!MotDePasse.verifier(motDePasse, utilisateur.getMotDePasseHash())){
            throw new RegleMetierException("E-mail ou mot de passe incorrect");
        }
        return utilisateur;
    }
}
