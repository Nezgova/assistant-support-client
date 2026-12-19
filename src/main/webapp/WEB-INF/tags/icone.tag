<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="nom" required="true" %>
<%-- Affiche une icône de ressources/icones.svg. Exemple : <neo:icone nom="ticket"/> --%>
<svg class="icone" aria-hidden="true"><use href="${pageContext.request.contextPath}/ressources/icones.svg#${nom}"/></svg>
