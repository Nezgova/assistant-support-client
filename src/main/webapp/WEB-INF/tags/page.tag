<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="titre" required="true" %>
<%@ attribute name="sousTitre" %>
<%@ attribute name="actif" %>
<%@ attribute name="sansTitre" type="java.lang.Boolean" %>
<%@ attribute name="outils" fragment="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<%-- Mise en page commune : menu, titre et contenu.
     Utilisation : <neo:page titre="Mes tickets" actif="tickets"> ... </neo:page>
     Facultatif : sousTitre, et <jsp:attribute name="outils"> pour un bouton à droite du titre. --%>
<c:set var="racine" value="${pageContext.request.contextPath}"/>
<c:set var="utilisateur" value="${sessionScope.utilisateur}"/>
<c:set var="role" value="${utilisateur.role}"/>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${titre}"/> - Neo</title>
    <link rel="icon" href="${racine}/ressources/icone.png">
    <link rel="stylesheet" href="${racine}/ressources/neo.css">
</head>
<body>
<div class="cadre">
    <header class="menu">
        <a class="marque" href="${racine}/"><img src="${racine}/ressources/logo.png" alt="Neo, accueil" width="720" height="245"></a>
        <%-- Le menu dépend du rôle. Cacher un lien ne suffit pas : le service vérifie aussi les droits. --%>
        <nav>
            <c:if test="${not empty role}">
                <a href="${racine}/" class="${actif == 'accueil' ? 'actif' : ''}"><neo:icone nom="house"/>Accueil</a>
            </c:if>
            <c:if test="${role == 'EMPLOYE'}">
                <a href="${racine}/assistant" class="${actif == 'assistant' ? 'actif' : ''}"><neo:icone nom="message-circle"/>Assistant</a>
            </c:if>
            <c:if test="${not empty role}">
                <a href="${racine}/tickets" class="${actif == 'tickets' ? 'actif' : ''}"><neo:icone nom="ticket"/>${role == 'MANAGER' ? 'Tickets' : 'Mes tickets'}</a>
                <a href="${racine}/articles" class="${actif == 'articles' ? 'actif' : ''}"><neo:icone nom="book-open"/>Articles</a>
            </c:if>
            <c:if test="${role == 'MANAGER'}">
                <a href="${racine}/tableau-de-bord" class="${actif == 'tableau' ? 'actif' : ''}"><neo:icone nom="layout-dashboard"/>Tableau de bord</a>
                <a href="${racine}/comptes" class="${actif == 'comptes' ? 'actif' : ''}"><neo:icone nom="users"/>Comptes</a>
                <a href="${racine}/categories" class="${actif == 'categories' ? 'actif' : ''}"><neo:icone nom="tags"/>Catégories</a>
            </c:if>
        </nav>
        <c:if test="${not empty role}">
            <form class="compte" action="${racine}/deconnexion" method="post">
                <span class="avatar"><c:out value="${utilisateur.initiales}"/></span>
                <span class="nom">
                    <strong><c:out value="${utilisateur.nomComplet}"/></strong>
                    <span class="doux"><c:out value="${utilisateur.service}"/></span>
                </span>
                <button class="bouton-icone" title="Se déconnecter" aria-label="Se déconnecter"><neo:icone nom="log-out"/></button>
            </form>
        </c:if>
    </header>
    <main>
        <c:if test="${not sansTitre}">
            <div class="titre">
                <div>
                    <h1><c:out value="${titre}"/></h1>
                    <c:if test="${not empty sousTitre}"><p><c:out value="${sousTitre}"/></p></c:if>
                </div>
                <div class="actions"><jsp:invoke fragment="outils"/></div>
            </div>
        </c:if>
        <div class="contenu"><jsp:doBody/></div>
    </main>
</div>
</body>
</html>
