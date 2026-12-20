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
        // Le navigateur télécharge un fichier au lieu d'afficher une page
        reponse.setContentType("text/csv; charset=UTF-8");
        reponse.setHeader("Content-Disposition", "attachment; filename=\"tickets.csv\"");

        PrintWriter sortie = reponse.getWriter();
        sortie.print('\uFEFF'); // BOM : Excel comprend que c'est de l'UTF-8 (accents)
        sortie.println("Numéro;Titre;Statut;Priorité;Catégorie;Demandeur;Technicien;Création;Échéance;En retard");

        for (Ticket t : service.tousLesTickets()) {
            String priorite = t.getPriorite() == null ? "" : t.getPriorite().getLibelle();
            String technicien = t.getTechnicien() == null ? "" : t.getTechnicien().getNomComplet();
            String retard = t.isEnRetard() ? "Oui" : "Non";

            sortie.println(t.getId() + ";"
                    + champ(t.getTitre()) + ";"
                    + champ(t.getStatut().getLibelle()) + ";"
                    + champ(priorite) + ";"
                    + champ(t.getCategorie().getLibelle()) + ";"
                    + champ(t.getDemandeur().getNomComplet()) + ";"
                    + champ(technicien) + ";"
                    + Dates.texte(t.getDateCreation()) + ";"
                    + Dates.texte(t.getDateEcheance()) + ";"
                    + retard);
        }
    }

    // Met le texte entre guillemets : un ";" dans un titre ne coupe plus la colonne.
    // Un guillemet dans le texte est doublé, c'est la règle du format CSV.
    private String champ(String texte) {
        if (texte == null) {
            return "\"\"";
        }
        return "\"" + texte.replace("\"", "\"\"") + "\"";
    }
}