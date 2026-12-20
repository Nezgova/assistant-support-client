<%@ page contentType="text/html; charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ page import="ma.emsi.neo.ticket.Dates" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<%-- Lecture d'un article. Les boutons Modifier et Publier ne s'affichent qu'aux rédacteurs,
     mais c'est ArticleService qui vérifie vraiment les droits. --%>
<c:set var="racine" value="${pageContext.request.contextPath}"/>
<c:set var="publie" value="${article.statut == 'PUBLIE'}"/>
<neo:page titre="${article.titre}" actif="articles"
          sousTitre="Article n° ${article.id}, ${article.categorie.libelle}">
    <jsp:attribute name="outils">
        <c:choose>
            <c:when test="${publie}"><span class="etiquette RESOLU"><neo:icone nom="circle-check"/>Publié</span></c:when>
            <c:otherwise><span class="etiquette EN_ATTENTE"><neo:icone nom="pencil"/>Brouillon</span></c:otherwise>
        </c:choose>
        <c:if test="${redacteur}">
            <a class="bouton secondaire" href="${racine}/articles/edition?id=${article.id}"><neo:icone nom="pencil"/>Modifier</a>
        </c:if>
    </jsp:attribute>
    <jsp:body>
        <c:if test="${not empty message}"><p class="message"><neo:icone nom="circle-check"/><c:out value="${message}"/></p></c:if>
        <c:if test="${not empty erreur}"><p class="message erreur"><neo:icone nom="circle-alert"/><c:out value="${erreur}"/></p></c:if>

        <div class="deux-colonnes">
            <div>
                <div class="panneau">
                    <h2>Problème</h2>
                    <p style="white-space: pre-line"><c:out value="${article.probleme}"/></p>
                </div>
                <div class="panneau">
                    <h2>Solution</h2>
                    <p style="white-space: pre-line"><c:out value="${article.solution}"/></p>
                </div>
                <p style="margin-top: 20px"><a class="bouton secondaire" href="${racine}/articles"><neo:icone nom="arrow-left"/>Tous les articles</a></p>
            </div>

            <aside>
                <c:if test="${redacteur}">
                    <form class="panneau" action="${racine}/articles/edition" method="post">
                        <h2>Publication</h2>
                        <input type="hidden" name="id" value="${article.id}">
                        <c:choose>
                            <c:when test="${publie}">
                                <p class="doux" style="margin-bottom: 16px">Les employés peuvent lire cet article, et l'assistant peut le proposer.</p>
                                <button class="bouton secondaire large" name="action" value="retirer"><neo:icone nom="eye-off"/>Repasser en brouillon</button>
                            </c:when>
                            <c:otherwise>
                                <p class="doux" style="margin-bottom: 16px">Seuls les techniciens et le manager voient ce brouillon. L'assistant ne l'utilise pas.</p>
                                <button class="bouton large" name="action" value="publier-seul"><neo:icone nom="send"/>Publier</button>
                            </c:otherwise>
                        </c:choose>
                    </form>
                </c:if>
                <c:if test="${not redacteur}">
                    <div class="encadre"><neo:icone nom="bot"/>
                        <p>Toujours bloqué ? Décrivez votre problème à <a href="${racine}/assistant">l'assistant</a>, puis créez un ticket si besoin.</p>
                    </div>
                </c:if>

                <div class="panneau" style="margin-top: 20px"><h2>Détails</h2>
                    <dl class="details">
                        <div><neo:icone nom="${article.categorie.icone}"/><dt>Catégorie</dt><dd><c:out value="${article.categorie.libelle}"/></dd></div>
                        <div><neo:icone nom="user-round"/><dt>Auteur</dt><dd><c:out value="${article.auteur.nomComplet}"/></dd></div>
                        <div><neo:icone nom="calendar"/><dt>Écrit le</dt><dd>${Dates.texte(article.dateCreation)}</dd></div>
                        <c:if test="${not empty article.dateModification}">
                            <div><neo:icone nom="history"/><dt>Modifié le</dt><dd>${Dates.texte(article.dateModification)}</dd></div>
                        </c:if>
                        <c:if test="${redacteur and not empty article.motsCles}">
                            <div><neo:icone nom="tags"/><dt>Mots-clés</dt><dd><c:out value="${article.motsCles}"/></dd></div>
                        </c:if>
                    </dl>
                </div>
            </aside>
        </div>
    </jsp:body>
</neo:page>
