<%@ page contentType="text/html; charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<c:set var="racine" value="${pageContext.request.contextPath}"/>
<neo:page titre="Comptes" actif="comptes" sousTitre="Employés, techniciens et managers">
    <div class="panneau">
        <table class="tableau">
            <tr>
                <th>Nom</th>
                <th>E-mail</th>
                <th>Rôle</th>
                <th>Service</th>
                <th>État</th>
            </tr>
            <c:forEach var="u" items="${comptes}">
                <tr>
                    <td><c:out value="${u.nomComplet}"/></td>
                    <td><c:out value="${u.email}"/></td>
                    <td>${u.role}</td>
                    <td><c:out value="${u.service}"/></td>
                    <td>${u.actif ? 'Actif' : 'Désactivé'}</td>
                </tr>
            </c:forEach>
        </table>
    </div>
</neo:page>