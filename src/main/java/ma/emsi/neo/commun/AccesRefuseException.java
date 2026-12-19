package ma.emsi.neo.commun;

/** L'utilisateur n'a pas le droit de faire cette action. Affiche la page 403 (voir web.xml). */
public class AccesRefuseException extends RuntimeException {

    public AccesRefuseException() {
        super("Vous n'avez pas accès à cette page.");
    }
}
