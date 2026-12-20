<%@ page contentType="text/html; charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ page import="ma.emsi.neo.ticket.Dates" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<c:set var="racine" value="${pageContext.request.contextPath}"/>
<neo:page titre="Tableau de bord" actif="tableau" sousTitre="Activité du support">
    <jsp:attribute name="outils">
        <a class="bouton secondaire" href="${racine}/tableau-de-bord/export"><neo:icone nom="file-down"/>Exporter en CSV</a>
    </jsp:attribute>
    <jsp:body>
        <%-- Les 4 chiffres --%>
        <div class="chiffres">
            <div><span class="pastille rouge"><neo:icone nom="alarm-clock"/></span>
                <span><strong>${enRetard.size()}</strong><span class="doux">tickets en retard</span></span></div>
            <div><span class="pastille beige"><neo:icone nom="inbox"/></span>
                <span><strong>${aAffecter}</strong><span class="doux">à affecter</span></span></div>
            <div><span class="pastille"><neo:icone nom="ticket"/></span>
                <span><strong>${ouverts}</strong><span class="doux">tickets ouverts</span></span></div>
            <div><span class="pastille vert"><neo:icone nom="circle-check"/></span>
                <span><strong>${sansTicket} %</strong><span class="doux">résolus sans ticket</span></span></div>
        </div>

        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin-bottom: 20px">
            <%-- La barre = part des tickets ouverts --%>
            <div class="panneau">
                <h2>Tickets ouverts par catégorie</h2>
                <c:if test="${empty parCategorie}"><p class="doux">Aucun ticket ouvert.</p></c:if>
                <c:forEach var="ligne" items="${parCategorie}">
                    <div class="barre">
                        <neo:icone nom="${ligne.key.icone}"/>
                        <span><c:out value="${ligne.key.libelle}"/></span>
                        <i><b style="width: ${ligne.value * 100 / ouverts}%"></b></i>
                        <strong>${ligne.value}</strong>
                    </div>
                </c:forEach>
            </div>
            <div class="panneau" style="margin: 0">
                <h2>En cours par technicien</h2>
                <c:forEach var="charge" items="${techniciens}">
                    <div class="barre">
                        <neo:icone nom="user-round"/>
                        <span><c:out value="${charge.technicien.nomComplet}"/></span>
                        <i><b style="width: ${ouverts == 0 ? 0 : charge.enCours * 100 / ouverts}%"></b></i>
                        <strong>${charge.enCours}</strong>
                    </div>
                </c:forEach>
            </div>
        </div>

        <ul class="liste">
            <li class="entete"><h2>Tickets en retard</h2></li>
            <c:if test="${empty enRetard}"><li><p class="doux" style="padding: 0 20px">Aucun ticket en retard.</p></li></c:if>
            <c:forEach var="t" items="${enRetard}">
                <li><a href="${racine}/tickets/detail?id=${t.id}">
                    <span class="pastille rouge"><neo:icone nom="${t.categorie.icone}"/></span>
                    <span class="texte">
                        <strong><c:out value="${t.titre}"/></strong>
                        <span class="doux"><c:out value="${t.technicien.nomComplet}"/>, échéance le ${Dates.texte(t.dateEcheance)}</span>
                    </span>
                    <c:if test="${not empty t.priorite}"><span class="etiquette ${t.priorite}"><neo:icone nom="flag"/>${t.priorite.libelle}</span></c:if>
                    <span class="fleche"><neo:icone nom="chevron-right"/></span>
                </a></li>
            </c:forEach>
        </ul>
    </jsp:body>
</neo:page>