package ma.emsi.neo.pilotage;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.emsi.neo.modele.Ticket;
import ma.emsi.neo.ticket.Dates;

import java.io.IOException;
import java.io.PrintWriter;

// Le filtre protège aussi cette adresse : elle commence par /tableau-de-bord
@WebServlet("/tableau-de-bord/export")
public class ExportCsvServlet extends HttpServlet {

    private final TableauDeBordService service = new TableauDeBordService();

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse) throws IOException {
        // Le navigateur télécharge un fichier au lieu d'afficher une page.
        // UTF-16 avec des tabulations : Excel sépare les colonnes quel que soit le réglage du PC.
        // (Avec des « ; », un Excel réglé en anglais mettait toute la ligne dans la première colonne.)
        reponse.setContentType("text/csv; charset=UTF-16LE");
        reponse.setHeader("Content-Disposition", "attachment; filename=\"tickets.csv\"");

        PrintWriter sortie = reponse.getWriter();
        sortie.print('\uFEFF'); // BOM : Excel reconnaît l'UTF-16 et garde les accents
        ligne(sortie, "Numéro", "Titre", "Statut", "Priorité", "Catégorie", "Demandeur", "Technicien",
                "Création", "Échéance", "En retard");

        for (Ticket t : service.tousLesTickets()) {
            String priorite = t.getPriorite() == null ? "" : t.getPriorite().getLibelle();
            String technicien = t.getTechnicien() == null ? "" : t.getTechnicien().getNomComplet();
            String retard = t.isEnRetard() ? "Oui" : "Non";

            ligne(sortie, String.valueOf(t.getId()), t.getTitre(), t.getStatut().getLibelle(), priorite,
                    t.getCategorie().getLibelle(), t.getDemandeur().getNomComplet(), technicien,
                    Dates.texte(t.getDateCreation()), Dates.texte(t.getDateEcheance()), retard);
        }
    }

    // Une ligne du fichier : les champs séparés par une tabulation, terminée comme sous Windows.
    private void ligne(PrintWriter sortie, String... champs) {
        StringBuilder texte = new StringBuilder();
        for (String valeur : champs) {
            if (texte.length() > 0) {
                texte.append('\t');
            }
            texte.append(champ(valeur));
        }
        sortie.print(texte.append("\r\n"));
    }

    // Met le texte entre guillemets : une tabulation ou un retour à la ligne dans un titre ne coupe plus la colonne.
    // Un guillemet dans le texte est doublé, c'est la règle du format CSV.
    private String champ(String texte) {
        if (texte == null) {
            return "\"\"";
        }
        return "\"" + texte.replace("\"", "\"\"") + "\"";
    }
}