<%@ page contentType="text/html; charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<c:set var="racine" value="${pageContext.request.contextPath}"/>
<neo:page titre="Catégories" actif="categories" sousTitre="Types de problèmes et urgence">
    <jsp:attribute name="outils">
        <a class="bouton" href="${racine}/categories/edition"><neo:icone nom="plus"/>Ajouter une catégorie</a>
    </jsp:attribute>
    <jsp:body>
        <div class="panneau defile">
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
                        <td><span class="pastille"><neo:icone nom="${cat.icone}"/></span></td>
                        <td><c:out value="${cat.libelle}"/></td>
                        <td><span class="etiquette ${cat.urgenceDefaut}">${cat.urgenceDefaut.libelle}</span></td>
                        <td><span class="etiquette ${cat.active ? 'RESOLU' : ''}">${cat.active ? 'Active' : 'Désactivée'}</span></td>
                        <td>
                            <div class="actions">
                                <a class="bouton secondaire" href="${racine}/categories/edition?id=${cat.id}"><neo:icone nom="pencil"/>Modifier</a>
                                <form action="${racine}/categories/etat" method="post">
                                    <input type="hidden" name="id" value="${cat.id}">
                                    <button class="bouton secondaire">${cat.active ? 'Désactiver' : 'Réactiver'}</button>
                                </form>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
            </table>
        </div>
    </jsp:body>
</neo:page>