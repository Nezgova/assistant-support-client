package ma.emsi.neo.assistant;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import ma.emsi.neo.commun.Config;
import ma.emsi.neo.modele.Emetteur;
import ma.emsi.neo.modele.MessageChat;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

/** Vraie IA : envoie la conversation à l'API Gemini. */
public class ClientIAGemini implements ClientIA {

    private static final String ADRESSE =
            "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";
    private static final Duration DELAI = Duration.ofSeconds(20);

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(DELAI).build();
    private final ObjectMapper json = new ObjectMapper();

    @Override
    public String generer(String consigne, List<MessageChat> messages) throws IAException {
        try {
            HttpRequest requete = HttpRequest.newBuilder()
                    .uri(URI.create(ADRESSE.formatted(Config.get("ia.modele"))))
                    .timeout(DELAI)
                    .header("Content-Type", "application/json")
                    // Dans un en-tête et non dans l'adresse : une adresse se retrouve souvent dans les journaux.
                    .header("x-goog-api-key", Config.get("ia.cle"))
                    .POST(HttpRequest.BodyPublishers.ofString(creerCorps(consigne, messages)))
                    .build();
            HttpResponse<String> reponse = http.send(requete, HttpResponse.BodyHandlers.ofString());
            if (reponse.statusCode() != 200) {
                throw new IAException("Gemini a répondu " + reponse.statusCode() + " : " + reponse.body(), null);
            }
            return lireTexte(reponse.body());
        } catch (IOException e) {
            throw new IAException("Gemini est injoignable", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // signale l'interruption au serveur
            throw new IAException("Appel à Gemini interrompu", e);
        }
    }

    private String creerCorps(String consigne, List<MessageChat> messages) throws IOException {
        ObjectNode corps = json.createObjectNode();
        corps.putObject("systemInstruction").putArray("parts").addObject().put("text", consigne);
        ArrayNode contenus = corps.putArray("contents");
        // Gemini ne connaît que deux rôles : "user" et "model".
        String role = "";
        for (MessageChat message : messages) {
            role = message.getEmetteur() == Emetteur.EMPLOYE ? "user" : "model";
            ajouterContenu(contenus, role, message.getContenu());
        }
        if (!role.equals("user")) {
            // Gemini refuse (erreur 400) une conversation qui finit par sa propre réponse,
            // ce qui est le cas quand on prépare un ticket.
            ajouterContenu(contenus, "user", "Réponds maintenant en suivant ta consigne.");
        }
        // Peu de hasard : la même question doit donner à peu près la même réponse.
        corps.putObject("generationConfig").put("temperature", 0.2);
        return json.writeValueAsString(corps);
    }

    private void ajouterContenu(ArrayNode contenus, String role, String texte) {
        ObjectNode contenu = contenus.addObject().put("role", role);
        contenu.putArray("parts").addObject().put("text", texte);
    }

    private String lireTexte(String reponse) throws IOException, IAException {
        StringBuilder texte = new StringBuilder();
        // La réponse peut être découpée en plusieurs morceaux.
        for (JsonNode morceau : json.readTree(reponse).at("/candidates/0/content/parts")) {
            texte.append(morceau.path("text").asText());
        }
        if (texte.isEmpty()) {
            throw new IAException("Gemini a renvoyé une réponse vide", null);
        }
        return texte.toString().trim();
    }
}
