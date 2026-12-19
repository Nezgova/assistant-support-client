<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="lien" required="true" %>
<%@ attribute name="icone" required="true" %>
<%@ attribute name="titre" required="true" %>
<%@ attribute name="texte" required="true" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<%-- Lien avec icône, à placer dans <div class="raccourcis"> --%>
<a href="${pageContext.request.contextPath}${lien}">
    <span class="pastille beige"><neo:icone nom="${icone}"/></span>
    <span><strong>${titre}</strong><span class="doux">${texte}</span></span>
</a>
