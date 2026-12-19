package ma.emsi.neo.assistant;

/**
 * L'IA n'a pas répondu.
 * Exception vérifiée : le compilateur oblige à prévoir une réponse de secours.
 */
public class IAException extends Exception {

    public IAException(String message, Throwable cause) {
        super(message, cause);
    }
}
