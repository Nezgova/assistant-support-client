<%@ page contentType="text/html; charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<% response.setStatus(403); %>
<neo:page titre="Accès refusé">
    <p>Votre rôle ne permet pas d'ouvrir cette page.</p>
    <a class="bouton" href="${pageContext.request.contextPath}/">Retour à l'accueil</a>
</neo:page>
