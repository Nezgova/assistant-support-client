<%@ page contentType="text/html; charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ page import="ma.emsi.neo.ticket.Dates" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<%-- Détail d'un ticket (maquette 5). Les boutons affichés dépendent du rôle et du statut,
     mais c'est TicketService qui vérifie vraiment les droits. --%>
<c:set var="racine" value="${pageContext.request.contextPath}"/>
<c:set var="moi" value="${sessionScope.utilisateur}"/>
<c:set var="statut" value="${ticket.statut.name()}"/>
<c:set var="estDemandeur" value="${ticket.demandeur.id == moi.id}"/>
<c:set var="estTechnicien" value="${moi.role == 'TECHNICIEN' and ticket.technicien.id == moi.id}"/>
<c:set var="estManager" value="${moi.role == 'MANAGER'}"/>
<%-- Étape atteinte, de 0 (Nouveau) à 4 (Clôturé). En attente reste à l'étape « En cours ». --%>
<c:choose>
    <c:when test="${statut == 'NOUVEAU'}"><c:set var="etape" value="0"/></c:when>
    <c:when test="${statut == 'ASSIGNE'}"><c:set var="etape" value="1"/></c:when>
    <c:when test="${statut == 'EN_COURS' or statut == 'EN_ATTENTE'}"><c:set var="etape" value="2"/></c:when>
    <c:when test="${statut == 'RESOLU'}"><c:set var="etape" value="3"/></c:when>
    <c:otherwise><c:set var="etape" value="5"/></c:otherwise>
</c:choose>
<c:set var="libelles" value="${fn:split('Nouveau,Assigné,En cours,Résolu,Clôturé', ',')}"/>
<c:set var="icones" value="${fn:split('ticket,user-round,wrench,circle-check,lock', ',')}"/>

<neo:page titre="${ticket.titre}" actif="tickets"
          sousTitre="Ticket n° ${ticket.id}, créé ${Dates.depuis(ticket.dateCreation)} par ${ticket.demandeur.nomComplet}">
    <jsp:attribute name="outils">
        <c:if test="${not empty ticket.priorite}"><span class="etiquette ${ticket.priorite}"><neo:icone nom="flag"/>${ticket.priorite.libelle}</span></c:if>
        <c:if test="${ticket.enRetard}"><span class="etiquette retard"><neo:icone nom="alarm-clock"/>En retard</span></c:if>
        <span class="etiquette ${ticket.statut}">${ticket.statut.libelle}</span>
    </jsp:attribute>
    <jsp:body>
        <c:if test="${not empty message}"><p class="message"><neo:icone nom="circle-check"/><c:out value="${message}"/></p></c:if>
        <c:if test="${not empty erreur}"><p class="message erreur"><neo:icone nom="circle-alert"/><c:out value="${erreur}"/></p></c:if>

        <c:choose>
            <c:when test="${statut == 'ANNULE'}">
                <p class="encadre" style="margin-bottom: 24px"><neo:icone nom="x"/><span>Ce ticket a été annulé.</span></p>
            </c:when>
            <c:otherwise>
                <ol class="etapes">
                    <c:forEach var="libelle" items="${libelles}" varStatus="i">
                        <li class="${i.index < etape ? 'fait' : (i.index == etape ? 'ici' : '')}">
                            <span><neo:icone nom="${i.index < etape ? 'check' : (i.index == 2 and statut == 'EN_ATTENTE' ? 'pause' : icones[i.index])}"/></span>
                            ${i.index == 2 and statut == 'EN_ATTENTE' ? 'En attente' : libelle}
                        </li>
                    </c:forEach>
                </ol>
            </c:otherwise>
        </c:choose>

        <div class="deux-colonnes">
            <div>
                <div class="panneau">
                    <h2>Description</h2>
                    <p style="margin: 0; white-space: pre-line"><c:out value="${ticket.description}"/></p>
                </div>
                <div class="panneau">
                    <h2>Discussion</h2>
                    <%-- Rempli par Soufiane (tâche 11) : messages en temps réel avec /ws/tickets/{ticketId}. --%>
                    <div id="discussion" class="discussion" data-ticket="${ticket.id}" data-moi="${sessionScope.utilisateur.id}" data-racine="${racine}"></div>
                    <c:choose>
                        <c:when test="${statut == 'CLOTURE' or statut == 'ANNULE'}">
                            <p class="doux" style="margin: 12px 0 0">Ce ticket est terminé : la discussion est fermée.</p>
                        </c:when>
                        <c:otherwise>
                            <form class="saisie" id="saisie-ticket">
                                <input id="texte-ticket" placeholder="Écrivez votre message" aria-label="Votre message" maxlength="2000" autocomplete="off" required>
                                <button class="bouton-icone plein" aria-label="Envoyer"><neo:icone nom="send"/></button>
                            </form>
                        </c:otherwise>
                    </c:choose>
                    <script src="${racine}/ressources/discussion.js"></script>
                </div>
                <div class="panneau">
                    <h2>Historique</h2>
                    <ol style="display: grid; gap: 12px; margin: 0; padding: 0; list-style: none">
                        <c:forEach var="ligne" items="${historique}">
                            <li><strong><c:out value="${ligne.auteur}"/></strong> <c:out value="${ligne.texte}"/>
                                <span class="doux" style="display: block">${Dates.texte(ligne.date)}</span></li>
                        </c:forEach>
                    </ol>
                </div>
                <c:if test="${not empty echange and not estDemandeur}">
                    <div class="panneau" id="echange">
                        <h2>Conversation avec l'assistant</h2>
                        <div class="discussion" style="margin: 0">
                            <c:forEach var="m" items="${echange}">
                                <div class="ligne ${m.emetteur == 'EMPLOYE' ? '' : 'moi'}">
                                    <c:choose>
                                        <c:when test="${m.emetteur == 'EMPLOYE'}"><span class="avatar beige">${ticket.demandeur.initiales}</span></c:when>
                                        <c:otherwise><img class="robot" src="${racine}/ressources/icone.png" alt="Assistant"></c:otherwise>
                                    </c:choose>
                                    <div class="bulle"><c:out value="${m.contenu}"/></div>
                                </div>
                            </c:forEach>
                        </div>
                    </div>
                </c:if>
            </div>

            <aside>
                <%-- Technicien affecté : commencer, mettre en attente, reprendre, résoudre --%>
                <c:if test="${estTechnicien and (statut == 'ASSIGNE' or statut == 'EN_ATTENTE')}">
                    <form class="panneau" action="${racine}/tickets/action" method="post">
                        <h2>Traitement</h2>
                        <input type="hidden" name="id" value="${ticket.id}">
                        <p class="doux" style="margin-bottom: 16px">${statut == 'ASSIGNE' ? 'Ce ticket vous a été confié.' : 'Ce ticket est en attente.'}</p>
                        <button class="bouton large" name="action" value="commencer"><neo:icone nom="play"/>${statut == 'ASSIGNE' ? 'Commencer' : 'Reprendre'}</button>
                    </form>
                </c:if>
                <c:if test="${estTechnicien and statut == 'EN_COURS'}">
                    <form class="panneau" action="${racine}/tickets/action" method="post">
                        <h2>Solution</h2>
                        <input type="hidden" name="id" value="${ticket.id}">
                        <label class="champ"><textarea name="solution" placeholder="Expliquez ce qui a réglé le problème" aria-label="Solution"></textarea></label>
                        <div class="actions">
                            <button class="bouton" name="action" value="resoudre"><neo:icone nom="circle-check"/>Résoudre</button>
                            <button class="bouton secondaire" name="action" value="attente"><neo:icone nom="pause"/>En attente</button>
                        </div>
                    </form>
                </c:if>

                <%-- Demandeur : confirmer ou refuser la solution (RG-11) --%>
                <c:if test="${estDemandeur and statut == 'RESOLU'}">
                    <form class="panneau" action="${racine}/tickets/action" method="post">
                        <h2>Le problème est-il réglé ?</h2>
                        <input type="hidden" name="id" value="${ticket.id}">
                        <p style="margin-bottom: 16px; white-space: pre-line"><c:out value="${ticket.solution}"/></p>
                        <div class="actions">
                            <button class="bouton" name="action" value="confirmer"><neo:icone nom="check"/>Oui, c'est réglé</button>
                            <button class="bouton secondaire" name="action" value="refuser"><neo:icone nom="undo-2"/>Non, pas encore</button>
                        </div>
                    </form>
                </c:if>
                <c:if test="${not empty ticket.solution and not (estDemandeur and statut == 'RESOLU')}">
                    <div class="panneau"><h2>Solution</h2><p style="margin: 0; white-space: pre-line"><c:out value="${ticket.solution}"/></p></div>
                </c:if>

                <%-- Manager : affecter ou réaffecter tant que le ticket n'est pas résolu (RG-06, RG-07) --%>
                <c:if test="${estManager and (statut == 'NOUVEAU' or statut == 'ASSIGNE' or statut == 'EN_COURS' or statut == 'EN_ATTENTE')}">
                    <div class="panneau">
                        <h2>${statut == 'NOUVEAU' ? 'Affectation' : 'Réaffectation'}</h2>
                        <c:set var="aAffecterTicket" value="${ticket}"/>
                        <c:set var="retourListe" value="${false}"/>
                        <%@ include file="ticket-affectation.jspf" %>
                    </div>
                </c:if>

                <%-- Annulation d'un ticket NOUVEAU, par son demandeur ou le manager (RG-12) --%>
                <c:if test="${statut == 'NOUVEAU' and (estDemandeur or estManager)}">
                    <form class="panneau" action="${racine}/tickets/action" method="post">
                        <input type="hidden" name="id" value="${ticket.id}">
                        <button class="bouton secondaire large" name="action" value="annuler"><neo:icone nom="x"/>Annuler le ticket</button>
                    </form>
                </c:if>

                <div class="panneau"><h2>Détails</h2>
                    <dl class="details">
                        <div><neo:icone nom="${ticket.categorie.icone}"/><dt>Catégorie</dt><dd><c:out value="${ticket.categorie.libelle}"/></dd></div>
                        <div><neo:icone nom="${ticket.impact == 'INDIVIDUEL' ? 'user-round' : (ticket.impact == 'SERVICE' ? 'users' : 'building-2')}"/><dt>Impact</dt><dd>${ticket.impact.libelle}</dd></div>
                        <div><neo:icone nom="user-round"/><dt>Demandeur</dt><dd><c:out value="${ticket.demandeur.nomComplet}"/></dd></div>
                        <div><neo:icone nom="wrench"/><dt>Technicien</dt><dd>${empty ticket.technicien ? 'Pas encore choisi' : fn:escapeXml(ticket.technicien.nomComplet)}</dd></div>
                        <c:if test="${empty ticket.priorite}">
                            <div><neo:icone nom="flag"/><dt>Priorité</dt><dd>${ticket.prioriteProposee.libelle} (proposée)</dd></div>
                        </c:if>
                        <div><neo:icone nom="calendar"/><dt>Créé le</dt><dd>${Dates.texte(ticket.dateCreation)}</dd></div>
                        <c:if test="${not empty ticket.dateEcheance}">
                            <div><neo:icone nom="clock"/><dt>Échéance</dt><dd>${Dates.texte(ticket.dateEcheance)}</dd></div>
                        </c:if>
                    </dl>
                </div>
            </aside>
        </div>
    </jsp:body>
</neo:page>
