<%@ page contentType="text/html; charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<%-- Création d'un ticket par l'employé (maquette 3). ${formulaire} est vide, ou contient ce qu'il a déjà saisi. --%>
<c:set var="racine" value="${pageContext.request.contextPath}"/>
<neo:page titre="Créer un ticket" actif="tickets">
    <c:if test="${not empty erreur}"><p class="message erreur"><neo:icone nom="circle-alert"/><c:out value="${erreur}"/></p></c:if>
    <div class="deux-colonnes">
        <form class="panneau" action="${racine}/tickets/nouveau" method="post">
            <input type="hidden" name="conversation" value="${conversationId}">
            <label class="champ"><span>Titre</span>
                <input name="titre" maxlength="150" required value="<c:out value="${formulaire.titre}"/>"
                       placeholder="Par exemple : imprimante du 2e étage en panne">
            </label>
            <label class="champ"><span>Description</span>
                <textarea name="description" required placeholder="Ce qui se passe, et ce que vous avez déjà essayé"><c:out value="${formulaire.description}"/></textarea>
            </label>
            <label class="champ"><span>Catégorie</span>
                <select name="categorie" required>
                    <option value="">Choisir une catégorie</option>
                    <c:forEach var="categorie" items="${categories}">
                        <option value="${categorie.id}" ${categorie.id == formulaire.categorie.id ? 'selected' : ''}><c:out value="${categorie.libelle}"/></option>
                    </c:forEach>
                </select>
            </label>
            <fieldset class="choix"><legend>Qui est touché ?</legend>
                <c:forEach var="impact" items="${impacts}">
                    <%-- Par défaut : « Moi seulement », le cas le plus courant. --%>
                    <c:set var="coche" value="${impact == formulaire.impact or (empty formulaire.impact and impact == 'INDIVIDUEL')}"/>
                    <label><input type="radio" name="impact" value="${impact}" ${coche ? 'checked' : ''}>
                        <neo:icone nom="${impact == 'INDIVIDUEL' ? 'user-round' : (impact == 'SERVICE' ? 'users' : 'building-2')}"/>${impact.libelle}</label>
                </c:forEach>
            </fieldset>
            <label class="case"><input type="checkbox" name="bloque" ${bloque ? 'checked' : ''}> Je ne peux plus travailler</label>
            <div class="actions">
                <button class="bouton"><neo:icone nom="send"/>Envoyer le ticket</button>
                <a class="bouton secondaire" href="${racine}/assistant${empty conversationId ? '' : '?conversation='}${conversationId}">Retour à l'assistant</a>
            </div>
        </form>
        <aside>
            <div class="encadre"><neo:icone nom="bot"/><p>${empty conversationId ? "Décrivez votre problème avec vos mots." : "L'assistant a rempli ce formulaire avec votre conversation. Vérifiez-le avant de l'envoyer."}</p></div>
            <div class="panneau" style="margin-top: 20px"><h2>Et ensuite ?</h2>
                <dl class="details">
                    <div><neo:icone nom="flag"/><dt>Manager</dt><dd>Fixe la priorité</dd></div>
                    <div><neo:icone nom="wrench"/><dt>Technicien</dt><dd>Vous répond ici</dd></div>
                    <div><neo:icone nom="circle-check"/><dt>Vous</dt><dd>Confirmez la solution</dd></div>
                </dl>
            </div>
        </aside>
    </div>
</neo:page>
