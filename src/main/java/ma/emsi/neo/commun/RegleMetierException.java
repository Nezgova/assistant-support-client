package ma.emsi.neo.commun;

/** Une règle de gestion n'est pas respectée. Le message est affiché à l'utilisateur. */
public class RegleMetierException extends RuntimeException {

    public RegleMetierException(String message) {
        super(message);
    }
}
