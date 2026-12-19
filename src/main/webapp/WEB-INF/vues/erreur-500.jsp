<%@ page contentType="text/html; charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<neo:page titre="Erreur du serveur">
    <p>L'action n'a pas abouti. Réessayez, puis regardez la console si l'erreur continue.</p>
    <a class="bouton" href="${pageContext.request.contextPath}/">Retour à l'accueil</a>
</neo:page>
