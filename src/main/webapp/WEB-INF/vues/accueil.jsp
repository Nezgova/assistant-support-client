<%@ page contentType="text/html; charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<c:set var="racine" value="${pageContext.request.contextPath}"/>
<c:set var="utilisateur" value="${sessionScope.utilisateur}"/>
<c:choose>
    <%-- Employé : la question d'abord --%>
    <c:when test="${utilisateur.role == 'EMPLOYE'}">
        <neo:page titre="Accueil" actif="accueil" sansTitre="true">
            <div class="accueil">
                <img class="embleme" src="${racine}/ressources/icone.png" alt="">
                <h1>Bonjour <c:out value="${utilisateur.prenom}"/>, quel est votre problème ?</h1>
                <p>L'assistant cherche une solution. S'il n'en trouve pas, il vous aide à créer un ticket.</p>
                <form class="saisie" action="${racine}/assistant" method="post">
                    <input name="message" placeholder="Par exemple : mon écran reste noir" aria-label="Votre problème" required>
                    <button class="bouton-icone plein" aria-label="Envoyer"><neo:icone nom="send"/></button>
                </form>
                <form class="sources" action="${racine}/assistant" method="post">
                    <button class="puce" name="message" value="Mon imprimante ne marche pas"><neo:icone nom="printer"/>Imprimante en panne</button>
                    <button class="puce" name="message" value="Je n'ai plus Internet"><neo:icone nom="wifi"/>Plus d'Internet</button>
                    <button class="puce" name="message" value="J'ai oublié mon mot de passe"><neo:icone nom="key-round"/>Mot de passe oublié</button>
                    <button class="puce" name="message" value="J'ai reçu un e-mail suspect"><neo:icone nom="shield-alert"/>E-mail suspect</button>
                </form>
                <div class="raccourcis">
                    <neo:raccourci lien="/tickets" icone="ticket" titre="Suivre mes tickets" texte="Voir leur avancement et répondre"/>
                    <neo:raccourci lien="/articles" icone="book-open" titre="Lire les articles" texte="Solutions aux problèmes connus"/>
                </div>
            </div>
        </neo:page>
    </c:when>
    <c:when test="${utilisateur.role == 'TECHNICIEN'}">
        <neo:page titre="Bonjour ${utilisateur.prenom}" sousTitre="Que voulez-vous faire ?" actif="accueil">
            <div class="raccourcis">
                <neo:raccourci lien="/tickets" icone="wrench" titre="Traiter mes tickets" texte="Ceux que le manager vous a confiés"/>
                <neo:raccourci lien="/articles/edition" icone="pencil" titre="Écrire un article" texte="Partager une solution avec tous"/>
                <neo:raccourci lien="/articles" icone="book-open" titre="Lire les articles" texte="Solutions aux problèmes connus"/>
            </div>
        </neo:page>
    </c:when>
    <c:when test="${utilisateur.role == 'MANAGER'}">
        <neo:page titre="Bonjour ${utilisateur.prenom}" sousTitre="Que voulez-vous faire ?" actif="accueil">
            <div class="raccourcis">
                <neo:raccourci lien="/tickets" icone="inbox" titre="Affecter les tickets" texte="Priorité et choix du technicien"/>
                <neo:raccourci lien="/tableau-de-bord" icone="layout-dashboard" titre="Suivre l'activité" texte="Tickets ouverts, en retard, résolus"/>
                <neo:raccourci lien="/comptes" icone="users" titre="Gérer les comptes" texte="Employés, techniciens, managers"/>
                <neo:raccourci lien="/categories" icone="tags" titre="Gérer les catégories" texte="Types de problèmes et urgence"/>
            </div>
        </neo:page>
    </c:when>
</c:choose>
