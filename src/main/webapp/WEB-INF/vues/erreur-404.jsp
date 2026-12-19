<%@ page contentType="text/html; charset=UTF-8" isErrorPage="true" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<neo:page titre="Page introuvable" sansTitre="true">
    <div class="accueil">
        <span class="pastille beige" style="width: 72px; height: 72px; margin: auto"><neo:icone nom="search"/></span>
        <h1>Page introuvable</h1>
        <p>Cette page n'existe pas, ou n'est pas encore développée.</p>
        <a class="bouton" href="${pageContext.request.contextPath}/"><neo:icone nom="arrow-left"/>Retour à l'accueil</a>
    </div>
</neo:page>
