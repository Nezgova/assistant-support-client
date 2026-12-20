<%@ page contentType="text/html; charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<c:set var="racine" value="${pageContext.request.contextPath}"/>
<neo:page titre="${empty categorie ? 'Ajouter une catégorie' : 'Modifier la catégorie'}" actif="categories">
    <div class="panneau">
        <c:if test="${not empty erreur}">
            <p class="message erreur"><c:out value="${erreur}"/></p>
        </c:if>

        <form action="${racine}/categories/edition" method="post">
            <input type="hidden" name="id" value="${categorie.id}">

            <label class="champ"><span>Nom</span>
                <input name="libelle" value="<c:out value='${categorie.libelle}'/>" required>
            </label>
            <label class="champ"><span>Description</span>
                <textarea name="description"><c:out value="${categorie.description}"/></textarea>
            </label>
            <label class="champ"><span>Urgence par défaut</span>
                <select name="urgence">
                    <option value="BASSE" ${categorie.urgenceDefaut == 'BASSE' ? 'selected' : ''}>Basse</option>
                    <option value="MOYENNE" ${categorie.urgenceDefaut == 'MOYENNE' ? 'selected' : ''}>Moyenne</option>
                    <option value="HAUTE" ${categorie.urgenceDefaut == 'HAUTE' ? 'selected' : ''}>Haute</option>
                </select>
            </label>
            <label class="champ"><span>Icône</span>
                <select name="icone">
                    <c:forEach var="nom" items="circle-help,shield-alert,monitor,wifi,key-round,mail,app-window,printer,hard-drive-download">
                        <option value="${nom}" ${categorie.icone == nom ? 'selected' : ''}>${nom}</option>
                    </c:forEach>
                </select>
            </label>

            <div class="actions">
                <button class="bouton"><neo:icone nom="check"/>Enregistrer</button>
                <a class="bouton secondaire" href="${racine}/categories">Annuler</a>
            </div>
        </form>
    </div>
</neo:page>