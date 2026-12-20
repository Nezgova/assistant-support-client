<%@ page contentType="text/html; charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<c:set var="racine" value="${pageContext.request.contextPath}"/>
<neo:page titre="Catégories" actif="categories" sousTitre="Types de problèmes et urgence">
    <jsp:attribute name="outils">
        <a class="bouton" href="${racine}/categories/edition"><neo:icone nom="plus"/>Ajouter une catégorie</a>
    </jsp:attribute>
    <jsp:body>
        <div class="panneau">
            <table class="tableau">
                <tr>
                    <th></th>
                    <th>Nom</th>
                    <th>Urgence par défaut</th>
                    <th>État</th>
                    <th></th>
                </tr>
                <c:forEach var="cat" items="${categories}">
                    <tr>
                        <td><neo:icone nom="${cat.icone}"/></td>
                        <td><c:out value="${cat.libelle}"/></td>
                        <td>${cat.urgenceDefaut}</td>
                        <td>${cat.active ? 'Active' : 'Désactivée'}</td>
                        <td>
                            <a href="${racine}/categories/edition?id=${cat.id}">Modifier</a>
                            <form action="${racine}/categories/etat" method="post" style="display:inline">
                                <input type="hidden" name="id" value="${cat.id}">
                                <button class="bouton secondaire">${cat.active ? 'Désactiver' : 'Réactiver'}</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
            </table>
        </div>
    </jsp:body>
</neo:page>