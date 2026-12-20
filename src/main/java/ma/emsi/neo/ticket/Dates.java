package ma.emsi.neo.ticket;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Dates lisibles dans les pages. JSTL ne sait pas formater un LocalDateTime :
 * les JSP appellent ces méthodes avec <%@ page import="ma.emsi.neo.ticket.Dates" %> et ${Dates.texte(...)}.
 */
public final class Dates {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH'h'mm");

    private Dates() {
    }

    /** Exemple : « 19/12/2026 à 14h30 ». */
    public static String texte(LocalDateTime date) {
        return date == null ? "" : date.format(FORMAT);
    }

    /** Exemple : « il y a 10 min », « il y a 3 h », « il y a 2 j ». */
    public static String depuis(LocalDateTime date) {
        return date == null ? "" : depuis(date, LocalDateTime.now());
    }

    static String depuis(LocalDateTime date, LocalDateTime maintenant) {
        long minutes = Math.max(0, Duration.between(date, maintenant).toMinutes());
        if (minutes < 1) {
            return "à l'instant";
        }
        if (minutes < 60) {
            return "il y a " + minutes + " min";
        }
        if (minutes < 24 * 60) {
            return "il y a " + minutes / 60 + " h";
        }
        return "il y a " + minutes / (24 * 60) + " j";
    }
}
