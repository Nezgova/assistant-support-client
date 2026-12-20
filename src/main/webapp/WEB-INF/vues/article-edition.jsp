<%@ page contentType="text/html; charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<%-- Écriture ou modification d'un article, par un technicien ou le manager.
     ${article} est l'article à modifier, un article vide, ou ce qui a été saisi si l'enregistrement a échoué. --%>
<c:set var="racine" value="${pageContext.request.contextPath}"/>
<neo:page titre="${empty id ? 'Écrire un article' : 'Modifier l’article'}" actif="articles">
    <c:if test="${not empty erreur}"><p class="message erreur"><neo:icone nom="circle-alert"/><c:out value="${erreur}"/></p></c:if>
    <div class="deux-colonnes">
        <form class="panneau" action="${racine}/articles/edition" method="post">
            <c:if test="${not empty id}"><input type="hidden" name="id" value="${id}"></c:if>
            <label class="champ"><span>Titre</span>
                <input name="titre" maxlength="150" required value="<c:out value="${article.titre}"/>"
                       placeholder="Par exemple : imprimante qui n'imprime pas">
            </label>
            <label class="champ"><span>Catégorie</span>
                <select name="categorie" required>
                    <option value="">Choisir une catégorie</option>
                    <c:forEach var="categorie" items="${categories}">
                        <option value="${categorie.id}" ${categorie.id == categorieId ? 'selected' : ''}><c:out value="${categorie.libelle}"/></option>
                    </c:forEach>
                </select>
            </label>
            <label class="champ"><span>Problème</span>
                <textarea name="probleme" required placeholder="Ce que l'employé voit, avec ses mots"><c:out value="${article.probleme}"/></textarea>
            </label>
            <label class="champ"><span>Solution</span>
                <textarea name="solution" required style="min-height: 180px"
                          placeholder="1. Première étape&#10;2. Deuxième étape"><c:out value="${article.solution}"/></textarea>
            </label>
            <label class="champ"><span>Mots-clés</span>
                <input name="motsCles" maxlength="255" value="<c:out value="${article.motsCles}"/>"
                       placeholder="imprimante impression papier bloquée">
            </label>
            <div class="actions">
                <c:choose>
                    <c:when test="${article.statut == 'PUBLIE'}">
                        <button class="bouton" name="action" value="enregistrer"><neo:icone nom="check"/>Enregistrer</button>
                    </c:when>
                    <c:otherwise>
                        <button class="bouton" name="action" value="publier"><neo:icone nom="send"/>Publier</button>
                        <button class="bouton secondaire" name="action" value="enregistrer"><neo:icone nom="pencil"/>Enregistrer le brouillon</button>
                    </c:otherwise>
                </c:choose>
                <a class="bouton secondaire" href="${racine}/articles${empty id ? '' : '?id='}${id}">Annuler</a>
            </div>
        </form>
        <aside>
            <div class="encadre"><neo:icone nom="bot"/><p>L'assistant ne propose que les articles publiés. Il les trouve grâce au titre, au problème et aux mots-clés.</p></div>
            <div class="panneau" style="margin-top: 20px"><h2>Conseils</h2>
                <dl class="details">
                    <div><neo:icone nom="message-circle"/><dt>Problème</dt><dd>Les mots de l'employé</dd></div>
                    <div><neo:icone nom="circle-check"/><dt>Solution</dt><dd>Des étapes courtes, numérotées</dd></div>
                    <div><neo:icone nom="search"/><dt>Mots-clés</dt><dd>Synonymes, au singulier</dd></div>
                </dl>
            </div>
        </aside>
    </div>
</neo:page>
