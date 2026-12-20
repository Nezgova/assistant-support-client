<%@ page contentType="text/html; charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<c:set var="racine" value="${pageContext.request.contextPath}"/>
<neo:page titre="${empty compte ? 'Ajouter un compte' : 'Modifier le compte'}" actif="comptes">
    <div class="panneau">
        <c:if test="${not empty erreur}">
            <p class="message erreur"><c:out value="${erreur}"/></p>
        </c:if>

        <form action="${racine}/comptes/edition" method="post">
            <input type="hidden" name="id" value="${compte.id}">

            <label class="champ"><span>Nom</span>
                <input name="nom" value="<c:out value='${empty param.nom ? compte.nom : param.nom}'/>" required>
            </label>
            <label class="champ"><span>Prénom</span>
                <input name="prenom" value="<c:out value='${empty param.prenom ? compte.prenom : param.prenom}'/>" required>
            </label>
            <label class="champ"><span>E-mail</span>
                <input type="email" name="email" value="<c:out value='${empty param.email ? compte.email : param.email}'/>" required>
            </label>
            <label class="champ"><span>Rôle</span>
                <select name="role">
                    <option value="EMPLOYE" ${compte.role == 'EMPLOYE' ? 'selected' : ''}>Employé</option>
                    <option value="TECHNICIEN" ${compte.role == 'TECHNICIEN' ? 'selected' : ''}>Technicien</option>
                    <option value="MANAGER" ${compte.role == 'MANAGER' ? 'selected' : ''}>Manager</option>
                </select>
            </label>
            <label class="champ"><span>Service</span>
                <input name="service" value="<c:out value='${empty param.service ? compte.service : param.service}'/>">
            </label>
            <label class="champ"><span>Mot de passe ${empty compte ? '' : '(laisser vide pour ne pas le changer)'}</span>
                <input type="password" name="motDePasse">
            </label>

            <div class="actions">
                <button class="bouton"><neo:icone nom="check"/>Enregistrer</button>
                <a class="bouton secondaire" href="${racine}/comptes">Annuler</a>
            </div>
        </form>
    </div>
</neo:page>