<%@ page contentType="text/html; charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ page import="ma.emsi.neo.ticket.Dates" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<%-- Manager : tickets à affecter (maquette 4), puis tous les tickets déjà pris en charge, avec recherche et filtres (tâche 13). --%>
<c:set var="racine" value="${pageContext.request.contextPath}"/>
<c:set var="nombre" value="${fn:length(aAffecter)}"/>
<c:choose>
    <c:when test="${nombre == 0}"><c:set var="resume">Aucun ticket n'attend de technicien.</c:set></c:when>
    <c:when test="${nombre == 1}"><c:set var="resume">1 ticket attend un technicien.</c:set></c:when>
    <c:otherwise><c:set var="resume">${nombre} tickets attendent un technicien.</c:set></c:otherwise>
</c:choose>
<neo:page titre="Tickets à affecter" actif="tickets" sousTitre="${resume}">
    <c:if test="${not empty message}"><p class="message"><neo:icone nom="circle-check"/><c:out value="${message}"/></p></c:if>
    <c:if test="${not empty erreur}"><p class="message erreur"><neo:icone nom="circle-alert"/><c:out value="${erreur}"/></p></c:if>

    <c:if test="${not empty choisi}">
        <div class="deux-colonnes">
            <ul class="liste">
                <c:forEach var="t" items="${aAffecter}">
                    <li><a href="${racine}/tickets?id=${t.id}" class="${t.id == choisi.id ? 'choisi' : ''}">
                        <span class="pastille"><neo:icone nom="${t.categorie.icone}"/></span>
                        <span class="texte">
                            <strong><c:out value="${t.titre}"/></strong>
                            <span class="doux">${t.impact.libelle}, ${Dates.depuis(t.dateCreation)}</span>
                        </span>
                        <span class="etiquette ${t.prioriteProposee}"><neo:icone nom="flag"/>${t.prioriteProposee.libelle}</span>
                        <span class="fleche"><neo:icone nom="chevron-right"/></span>
                    </a></li>
                </c:forEach>
            </ul>
            <aside class="panneau">
                <h2><c:out value="${choisi.titre}"/></h2>
                <p style="margin-bottom: 18px; white-space: pre-line"><c:out value="${choisi.description}"/></p>
                <dl class="details" style="margin-bottom: 22px">
                    <div><neo:icone nom="user-round"/><dt>Demandeur</dt><dd><c:out value="${choisi.demandeur.nomComplet}"/></dd></div>
                    <div><neo:icone nom="${choisi.categorie.icone}"/><dt>Catégorie</dt><dd><c:out value="${choisi.categorie.libelle}"/></dd></div>
                    <div><neo:icone nom="message-circle"/><dt>Échange</dt><dd><a href="${racine}/tickets/detail?id=${choisi.id}#echange">Lire la conversation</a></dd></div>
                </dl>
                <c:set var="aAffecterTicket" value="${choisi}"/>
                <c:set var="retourListe" value="${true}"/>
                <%@ include file="ticket-affectation.jspf" %>
                <form action="${racine}/tickets/action" method="post" style="margin-top: 10px">
                    <input type="hidden" name="id" value="${choisi.id}">
                    <input type="hidden" name="retour" value="liste">
                    <button class="bouton secondaire large" name="action" value="annuler"><neo:icone nom="x"/>Annuler le ticket</button>
                </form>
            </aside>
        </div>
    </c:if>

    <h2 style="margin: 32px 0 14px">Tickets pris en charge<c:if test="${not filtre.vide}"><span class="doux" style="font-size: 15px; font-weight: 500"> · ${fn:length(tickets)} trouvé${fn:length(tickets) > 1 ? 's' : ''}</span></c:if></h2>
    <c:if test="${not empty tickets or not filtre.vide}">
        <%@ include file="tickets-filtres.jspf" %>
    </c:if>
    <c:choose>
        <c:when test="${empty tickets and not filtre.vide}">
            <div class="panneau"><p class="doux" style="margin: 0">Aucun ticket ne correspond à ces filtres. <a href="${racine}/tickets${empty choisi ? '' : '?id='}${choisi.id}">Voir tous les tickets</a></p></div>
        </c:when>
        <c:when test="${empty tickets}">
            <div class="panneau"><p class="doux" style="margin: 0">Aucun ticket n'a encore été affecté.</p></div>
        </c:when>
        <c:otherwise>
            <ul class="liste">
                <c:forEach var="t" items="${tickets}">
                    <li><a href="${racine}/tickets/detail?id=${t.id}">
                        <span class="pastille"><neo:icone nom="${t.categorie.icone}"/></span>
                        <span class="texte">
                            <strong><c:out value="${t.titre}"/></strong>
                            <span class="doux">N° ${t.id} · <c:out value="${t.demandeur.nomComplet}"/>
                                <c:if test="${not empty t.technicien}"> · confié à <c:out value="${t.technicien.nomComplet}"/></c:if></span>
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
</neo:page>
