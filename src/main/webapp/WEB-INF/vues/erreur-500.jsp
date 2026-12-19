<%@ page contentType="text/html; charset=UTF-8" isErrorPage="true" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<neo:page titre="Erreur du serveur" sansTitre="true">
    <div class="accueil">
        <span class="pastille beige" style="width: 72px; height: 72px; margin: auto"><neo:icone nom="circle-alert"/></span>
        <h1>Erreur du serveur</h1>
        <p>L'action n'a pas abouti. Réessayez, puis regardez la console si l'erreur continue.</p>
        <a class="bouton" href="${pageContext.request.contextPath}/"><neo:icone nom="arrow-left"/>Retour à l'accueil</a>
    </div>
</neo:page>
