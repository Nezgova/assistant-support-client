<%@ page contentType="text/html; charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ page import="ma.emsi.neo.ticket.Dates" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<%-- Employé : ses demandes. Technicien : les tickets qui lui sont affectés. Avec recherche et filtres (tâche 13). --%>
<c:set var="racine" value="${pageContext.request.contextPath}"/>
<c:set var="employe" value="${sessionScope.utilisateur.role == 'EMPLOYE'}"/>
<neo:page titre="Mes tickets" actif="tickets"
          sousTitre="${empty tickets ? '' : fn:length(tickets) += (fn:length(tickets) > 1 ? ' tickets' : ' ticket') += (filtre.vide ? '' : (fn:length(tickets) > 1 ? ' trouvés' : ' trouvé'))}">
    <jsp:attribute name="outils">
        <c:if test="${employe}">
            <a class="bouton" href="${racine}/assistant"><neo:icone nom="plus"/>Signaler un problème</a>
        </c:if>
    </jsp:attribute>
    <jsp:body>
        <c:if test="${not empty message}"><p class="message"><neo:icone nom="circle-check"/><c:out value="${message}"/></p></c:if>
        <c:if test="${not empty erreur}"><p class="message erreur"><neo:icone nom="circle-alert"/><c:out value="${erreur}"/></p></c:if>
        <c:if test="${not empty tickets or not filtre.vide}">
            <%@ include file="tickets-filtres.jspf" %>
        </c:if>
        <c:choose>
            <c:when test="${empty tickets and not filtre.vide}">
                <div class="panneau">
                    <p class="doux" style="margin: 0">Aucun ticket ne correspond à ces filtres. <a href="${racine}/tickets">Voir tous mes tickets</a></p>
                </div>
            </c:when>
            <c:when test="${empty tickets}">
                <div class="panneau">
                    <p class="doux" style="margin: 0">
                        ${employe ? "Vous n'avez pas encore de ticket. Décrivez d'abord votre problème à l'assistant."
                                  : "Aucun ticket ne vous est affecté pour le moment."}
                    </p>
                </div>
            </c:when>
            <c:otherwise>
                <ul class="liste">
                    <c:forEach var="t" items="${tickets}">
                        <li><a href="${racine}/tickets/detail?id=${t.id}">
                            <span class="pastille"><neo:icone nom="${t.categorie.icone}"/></span>
                            <span class="texte">
                                <strong><c:out value="${t.titre}"/></strong>
                                <span class="doux">N° ${t.id} · <c:out value="${t.categorie.libelle}"/> ·
                                    <c:choose>
                                        <c:when test="${employe}">${Dates.depuis(t.dateCreation)}</c:when>
                                        <c:otherwise><c:out value="${t.demandeur.nomComplet}"/>, ${Dates.depuis(t.dateCreation)}</c:otherwise>
                                    </c:choose>
                                </span>
                            </span>
                            <c:if test="${t.enRetard}"><span class="etiquette retard"><neo:icone nom="alarm-clock"/>En retard</span></c:if>
                            <c:if test="${not empty t.priorite}"><span class="etiquette ${t.priorite}"><neo:icone nom="flag"/>${t.priorite.libelle}</span></c:if>
                            <span class="etiquette ${t.statut}">${t.statut.libelle}</span>
                            <span class="fleche"><neo:icone nom="chevron-right"/></span>
                        </a></li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </jsp:body>
</neo:page>
