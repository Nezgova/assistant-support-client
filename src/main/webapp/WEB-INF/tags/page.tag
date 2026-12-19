<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="titre" required="true" %>
<%@ attribute name="actif" %>
<%@ attribute name="outils" fragment="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Mise en page commune : menu, titre et contenu.
     Utilisation : <neo:page titre="Mes tickets" actif="tickets"> ... </neo:page>
     Facultatif : <jsp:attribute name="outils"> place un bouton ou des étiquettes à droite du titre. --%>
<c:set var="racine" value="${pageContext.request.contextPath}"/>
<c:set var="role" value="${sessionScope.utilisateur.role}"/>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${titre}"/> - Neo</title>
    <link rel="icon" href="${racine}/ressources/drapeau.svg">
    <link rel="stylesheet" href="${racine}/ressources/neo.css">
</head>
<body>
<div class="cadre">
    <header class="menu">
        <a class="marque" href="${racine}/"><img src="${racine}/ressources/drapeau.svg" alt="">Neo</a>
        <%-- Le menu dépend du rôle. Cacher un lien ne suffit pas : le service vérifie aussi les droits. --%>
        <nav>
            <c:if test="${role == 'EMPLOYE'}">
                <a href="${racine}/assistant" class="${actif == 'assistant' ? 'actif' : ''}">Assistant</a>
            </c:if>
            <c:if test="${not empty role}">
                <a href="${racine}/tickets" class="${actif == 'tickets' ? 'actif' : ''}">${role == 'MANAGER' ? 'Tickets' : 'Mes tickets'}</a>
                <a href="${racine}/articles" class="${actif == 'articles' ? 'actif' : ''}">Articles</a>
            </c:if>
            <c:if test="${role == 'MANAGER'}">
                <a href="${racine}/tableau-de-bord" class="${actif == 'tableau' ? 'actif' : ''}">Tableau de bord</a>
                <a href="${racine}/comptes" class="${actif == 'comptes' ? 'actif' : ''}">Comptes</a>
                <a href="${racine}/categories" class="${actif == 'categories' ? 'actif' : ''}">Catégories</a>
            </c:if>
        </nav>
        <c:if test="${not empty role}">
            <form class="compte" action="${racine}/deconnexion" method="post">
                <strong><c:out value="${sessionScope.utilisateur.nomComplet}"/></strong>
                <c:out value="${sessionScope.utilisateur.service}"/><br>
                <button>Se déconnecter</button>
            </form>
        </c:if>
    </header>
    <main>
        <div class="titre"><h1><c:out value="${titre}"/></h1><jsp:invoke fragment="outils"/></div>
        <div class="contenu"><jsp:doBody/></div>
    </main>
</div>
</body>
</html>
