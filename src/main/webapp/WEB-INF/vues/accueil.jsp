<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<c:set var="racine" value="${pageContext.request.contextPath}"/>
<c:choose>
    <c:when test="${not empty sessionScope.utilisateur}">
        <neo:page titre="Bonjour ${sessionScope.utilisateur.prenom}">
            <c:choose>
                <c:when test="${sessionScope.utilisateur.role == 'EMPLOYE'}">
                    <p>Un problème informatique ? Décrivez-le à l'assistant. S'il ne trouve pas la solution, il vous aide à créer un ticket.</p>
                    <a class="bouton" href="${racine}/assistant">Décrire mon problème</a>
                </c:when>
                <c:when test="${sessionScope.utilisateur.role == 'TECHNICIEN'}">
                    <p>Retrouvez les tickets que le manager vous a confiés, avec leur priorité et leur échéance.</p>
                    <a class="bouton" href="${racine}/tickets">Voir mes tickets</a>
                </c:when>
                <c:otherwise>
                    <p>Validez la priorité des nouveaux tickets et confiez-les à un technicien.</p>
                    <div class="actions">
                        <a class="bouton" href="${racine}/tickets">Affecter les tickets</a>
                        <a class="bouton secondaire" href="${racine}/tableau-de-bord">Ouvrir le tableau de bord</a>
                    </div>
                </c:otherwise>
            </c:choose>
        </neo:page>
    </c:when>
    <c:otherwise>
        <!DOCTYPE html>
        <html lang="fr">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <title>Neo</title>
            <link rel="icon" href="${racine}/ressources/drapeau.svg">
            <link rel="stylesheet" href="${racine}/ressources/neo.css">
        </head>
        <body class="entree">
        <div class="couverture">
            <h1>Neo</h1>
            <p>Le support informatique qui répond avant d'ouvrir un ticket.</p>
        </div>
        <main class="formulaire">
            <%-- PROVISOIRE : Soufiane remplace ce formulaire par l'e-mail et le mot de passe. --%>
            <h2>Choisir un compte de démonstration</h2>
            <form action="${racine}/demo" method="post">
                <label class="champ"><span>Compte</span>
                    <select name="id">
                        <c:forEach var="compte" items="${comptes}">
                            <option value="${compte.id}"><c:out value="${compte.nomComplet}"/> (<c:out value="${compte.role}"/>)</option>
                        </c:forEach>
                    </select>
                </label>
                <button class="bouton">Entrer</button>
            </form>
        </main>
        </body>
        </html>
    </c:otherwise>
</c:choose>
