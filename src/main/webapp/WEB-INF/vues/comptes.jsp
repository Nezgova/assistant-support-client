<%@ page contentType="text/html; charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<c:set var="racine" value="${pageContext.request.contextPath}"/>
<neo:page titre="Comptes" actif="comptes" sousTitre="Employés, techniciens et managers">
    <jsp:attribute name="outils">
        <a class="bouton" href="${racine}/comptes/edition"><neo:icone nom="plus"/>Ajouter un compte</a>
    </jsp:attribute>
    <jsp:body>
        <c:if test="${not empty erreur}">
            <p class="message erreur"><c:out value="${erreur}"/></p>
        </c:if>
        <div class="panneau defile">
            <table class="tableau">
                <tr>
                    <th>Nom</th>
                    <th>E-mail</th>
                    <th>Rôle</th>
                    <th>Service</th>
                    <th>État</th>
                    <th></th>
                </tr>
                <c:forEach var="u" items="${comptes}">
                    <tr>
                        <td><c:out value="${u.nomComplet}"/></td>
                        <td><c:out value="${u.email}"/></td>
                        <td>${u.role.libelle}</td>
                        <td><c:out value="${u.service}"/></td>
                        <td><span class="etiquette ${u.actif ? 'RESOLU' : ''}">${u.actif ? 'Actif' : 'Désactivé'}</span></td>
                        <td>
                           <div class="actions">
                                <a class="bouton secondaire" href="${racine}/comptes/edition?id=${u.id}"><neo:icone nom="pencil"/>Modifier</a>
                                <form action="${racine}/comptes/etat" method="post">
                                    <input type="hidden" name="id" value="${u.id}">
                                    <button class="bouton secondaire">${u.actif ? 'Désactiver' : 'Réactiver'}</button>
                                </form>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
            </table>
        </div>
    </jsp:body>
</neo:page>