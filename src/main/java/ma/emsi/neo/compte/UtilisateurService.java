package ma.emsi.neo.compte;

import ma.emsi.neo.commun.RegleMetierException;
import ma.emsi.neo.modele.Utilisateur;
import ma.emsi.neo.modele.Role;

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
    // Crée un compte (id == null) ou modifie un compte existant
    public void enregistrer(Long id, String nom, String prenom, String email,
                            Role role, String service, String motDePasse, Utilisateur connecte) {
        if (nom.isBlank() || prenom.isBlank() || email.isBlank()) {
            throw new RegleMetierException("Le nom, le prénom et l'e-mail sont obligatoires");
        }

        // Longueurs maximales des colonnes de la base
        if (nom.length() > 80 || prenom.length() > 80 || service.length() > 80 || email.length() > 150) {
            throw new RegleMetierException("Un champ est trop long : 80 caractères au maximum, 150 pour l'e-mail");
        }

        // Sinon le manager perdrait l'accès à cette page
        if (connecte.getId().equals(id) && role != Role.MANAGER) {
            throw new RegleMetierException("Vous ne pouvez pas retirer votre propre rôle de manager");
        }

        // Deux comptes ne peuvent pas avoir le même e-mail
        Utilisateur autre = dao.trouverParEmail(email);
        if (autre != null && !autre.getId().equals(id)) {
            throw new RegleMetierException("Cet e-mail est déjà utilisé");
        }

        Utilisateur utilisateur;
        if (id == null) {
            // Nouveau compte : le mot de passe est obligatoire
            if (motDePasse.isBlank()) {
                throw new RegleMetierException("Le mot de passe est obligatoire");
            }
            utilisateur = new Utilisateur();
        } else {
            utilisateur = dao.trouver(id);
        }

        utilisateur.setNom(nom);
        utilisateur.setPrenom(prenom);
        utilisateur.setEmail(email);
        utilisateur.setRole(role);
        utilisateur.setService(service);

        // En modification, on change le mot de passe seulement s'il est rempli
        if (!motDePasse.isBlank()) {
            utilisateur.setMotDePasseHash(MotDePasse.hacher(motDePasse));
        }

        dao.enregistrer(utilisateur);
    }
    public void changerEtat(Long id, Utilisateur connecte){
        if(id.equals(connecte.getId())){
            throw new RegleMetierException("Vous ne pouvez pas désactiver votre propre compte");
        }
        Utilisateur utilisateur = dao.trouver(id);
        utilisateur.setActif(!utilisateur.isActif());
        dao.enregistrer(utilisateur);
    }
}
