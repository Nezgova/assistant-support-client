<%@ page contentType="text/html; charset=UTF-8" isErrorPage="true" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<% response.setStatus(403); %>
<neo:page titre="Accès refusé" sansTitre="true">
    <div class="accueil">
        <span class="pastille beige" style="width: 72px; height: 72px; margin: auto"><neo:icone nom="lock"/></span>
        <h1>Accès refusé</h1>
        <p>Votre rôle ne permet pas d'ouvrir cette page.</p>
        <a class="bouton" href="${pageContext.request.contextPath}/"><neo:icone nom="arrow-left"/>Retour à l'accueil</a>
    </div>
</neo:page>
