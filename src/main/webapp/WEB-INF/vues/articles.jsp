<%@ page contentType="text/html; charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ page import="ma.emsi.neo.ticket.Dates" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<%-- Liste des articles. Employé : les articles publiés. Technicien et manager : aussi les brouillons, en premier. --%>
<c:set var="racine" value="${pageContext.request.contextPath}"/>
<neo:page titre="Articles" actif="articles"
          sousTitre="${fn:length(articles)} ${fn:length(articles) > 1 ? 'articles' : 'article'}${empty recherche ? '' : ' trouvés'}">
    <jsp:attribute name="outils">
        <c:if test="${redacteur}">
            <a class="bouton" href="${racine}/articles/edition"><neo:icone nom="pencil"/>Écrire un article</a>
        </c:if>
    </jsp:attribute>
    <jsp:body>
        <c:if test="${not empty message}"><p class="message"><neo:icone nom="circle-check"/><c:out value="${message}"/></p></c:if>
        <c:if test="${not empty erreur}"><p class="message erreur"><neo:icone nom="circle-alert"/><c:out value="${erreur}"/></p></c:if>

        <form class="saisie" action="${racine}/articles" method="get" role="search" style="margin-bottom: 20px">
            <input name="q" value="<c:out value="${recherche}"/>" placeholder="Rechercher : imprimante, VPN, mot de passe..." aria-label="Rechercher un article">
            <button class="bouton-icone plein" aria-label="Rechercher"><neo:icone nom="search"/></button>
        </form>

        <c:choose>
            <c:when test="${empty articles}">
                <div class="panneau">
                    <p class="doux" style="margin: 0">
                        ${empty recherche ? "Aucun article pour le moment." : "Aucun article ne correspond à cette recherche."}
                        <c:if test="${not redacteur}"> Décrivez votre problème à <a href="${racine}/assistant">l'assistant</a>.</c:if>
                    </p>
                </div>
            </c:when>
            <c:otherwise>
                <ul class="liste">
                    <c:forEach var="a" items="${articles}">
                        <li><a href="${racine}/articles?id=${a.id}">
                            <span class="pastille ${a.statut == 'BROUILLON' ? 'beige' : ''}"><neo:icone nom="${a.categorie.icone}"/></span>
                            <span class="texte">
                                <strong><c:out value="${a.titre}"/></strong>
                                <span class="doux"><c:out value="${a.categorie.libelle}"/> ·
                                    ${empty a.dateModification ? 'écrit ' += Dates.depuis(a.dateCreation) : 'modifié ' += Dates.depuis(a.dateModification)}
                                </span>
                            </span>
                            <c:if test="${a.statut == 'BROUILLON'}"><span class="etiquette EN_ATTENTE"><neo:icone nom="pencil"/>Brouillon</span></c:if>
                            <span class="fleche"><neo:icone nom="chevron-right"/></span>
                        </a></li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </jsp:body>
</neo:page>
