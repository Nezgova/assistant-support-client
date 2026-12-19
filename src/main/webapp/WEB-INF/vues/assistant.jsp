<%@ page contentType="text/html; charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<c:set var="racine" value="${pageContext.request.contextPath}"/>
<c:set var="ouverte" value="${conversation.statut == 'OUVERTE'}"/>
<neo:page titre="Assistant" sousTitre="Décrivez votre problème, il cherche une solution." actif="assistant">
    <jsp:attribute name="outils">
        <form action="${racine}/assistant" method="post">
            <button class="bouton secondaire"><neo:icone nom="plus"/>Nouvelle conversation</button>
        </form>
    </jsp:attribute>
    <jsp:body>
        <div class="deux-colonnes">
            <section class="panneau">
                <div class="discussion" id="discussion" aria-live="polite" data-conversation="${conversation.id}"
                     data-premier-message="<c:out value="${premierMessage}"/>">
                    <c:if test="${ouverte}">
                        <div class="ligne"><img class="robot" src="${racine}/ressources/icone.png" alt="Assistant">
                            <div class="bulle">Bonjour, quel est votre problème ?</div>
                        </div>
                    </c:if>
                    <c:forEach var="message" items="${messages}">
                        <c:choose>
                            <c:when test="${message.emetteur == 'EMPLOYE'}">
                                <div class="ligne moi"><div class="bulle"><c:out value="${message.contenu}"/></div></div>
                            </c:when>
                            <c:otherwise>
                                <div class="ligne"><img class="robot" src="${racine}/ressources/icone.png" alt="Assistant">
                                    <div>
                                        <div class="bulle"><c:out value="${message.contenu}"/></div>
                                        <c:forEach var="article" items="${message.articles}">
                                            <details class="source">
                                                <summary><neo:icone nom="book-open"/><c:out value="${article.titre}"/></summary>
                                                <p><c:out value="${article.solution}"/></p>
                                            </details>
                                        </c:forEach>
                                    </div>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </c:forEach>
                </div>

                <c:choose>
                    <c:when test="${ouverte}">
                        <%-- RG-02 : un ticket n'est possible qu'après une réponse de l'assistant --%>
                        <form class="actions suite" id="suite" action="${racine}/assistant" method="post" ${empty messages ? 'hidden' : ''}>
                            <button class="bouton secondaire" name="resolue" value="${conversation.id}"><neo:icone nom="check"/>Problème résolu</button>
                            <a class="bouton secondaire" href="${racine}/tickets/nouveau?conversation=${conversation.id}"><neo:icone nom="ticket"/>Créer un ticket</a>
                        </form>
                        <form class="saisie" id="saisie">
                            <input id="texte" placeholder="Écrivez votre message" aria-label="Votre message" maxlength="2000" autocomplete="off" required autofocus>
                            <button class="bouton-icone plein" id="envoyer" aria-label="Envoyer"><neo:icone nom="send"/></button>
                        </form>
                        <p class="doux" style="margin-top: 10px">Ne saisissez jamais de mot de passe ici.</p>
                    </c:when>
                    <c:when test="${conversation.statut == 'RESOLUE'}">
                        <p class="message" style="margin: 0"><neo:icone nom="circle-check"/>Problème résolu. Cette conversation est terminée.</p>
                    </c:when>
                    <c:when test="${conversation.statut == 'ESCALADEE'}">
                        <p class="encadre"><neo:icone nom="ticket"/><span>Cette conversation a donné un ticket. <a href="${racine}/tickets">Voir mes tickets</a></span></p>
                    </c:when>
                    <c:otherwise>
                        <p class="encadre"><neo:icone nom="history"/><span>Cette conversation est terminée. Pour continuer, commencez-en une nouvelle.</span></p>
                    </c:otherwise>
                </c:choose>
            </section>

            <aside class="panneau">
                <h2>Vos conversations</h2>
                <c:if test="${empty historique}"><p class="doux">Elles apparaîtront ici.</p></c:if>
                <ul class="conversations">
                    <c:forEach var="premier" items="${historique}">
                        <li><a href="${racine}/assistant?conversation=${premier.conversation.id}" ${premier.conversation.id == conversation.id ? 'aria-current="page"' : ''}>
                            <span><c:out value="${premier.contenu}"/></span>
                            <span class="etiquette ${premier.conversation.statut}">${premier.conversation.statut.libelle}</span>
                        </a></li>
                    </c:forEach>
                </ul>
            </aside>
        </div>

        <%-- Modèles copiés par assistant.js pour chaque nouveau message --%>
        <template id="modele-moi"><div class="ligne moi"><div class="bulle"></div></div></template>
        <template id="modele-assistant">
            <div class="ligne"><img class="robot" src="${racine}/ressources/icone.png" alt="Assistant"><div><div class="bulle"></div></div></div>
        </template>
        <template id="modele-source">
            <details class="source"><summary><neo:icone nom="book-open"/><span></span></summary><p></p></details>
        </template>
        <script src="${racine}/ressources/assistant.js"></script>
    </jsp:body>
</neo:page>
