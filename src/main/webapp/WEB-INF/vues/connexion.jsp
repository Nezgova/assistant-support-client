<%@ page contentType="text/html; charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="neo" tagdir="/WEB-INF/tags" %>
<c:set var="racine" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Connexion - Neo</title>
    <link rel="icon" href="${racine}/ressources/icone.png">
    <link rel="stylesheet" href="${racine}/ressources/neo.css">
</head>
<body class="entree">
<main class="formulaire">
    <img class="logo" src="${racine}/ressources/logo.png" alt="Neo" width="720" height="245">
    <h1>Bienvenue</h1>
    <p>Connectez-vous avec votre compte de l'entreprise.</p>

    <c:if test="${not empty erreur}">
        <div class="message erreur"><c:out value="${erreur}"/></div>
    </c:if>

    <form action="${racine}/connexion" method="post">
        <label class="champ"><span>E-mail</span>
            <span class="avec-icone"><neo:icone nom="mail"/>
                <input type="email" name="email" value="<c:out value='${email}'/>" required>
            </span>
        </label>
        <label class="champ"><span>Mot de passe</span>
            <span class="avec-icone"><neo:icone nom="lock"/>
                <input type="password" name="motDePasse" required>
            </span>
        </label>
        <button class="bouton large">Se connecter <neo:icone nom="arrow-right"/></button>
    </form>
</main>
<aside class="presentation">
    <svg class="orbite" viewBox="0 0 600 800" preserveAspectRatio="xMaxYMid slice" aria-hidden="true"><path fill="currentColor" d="M330 48C470 6 640 20 628 190 612 420 360 690 90 790 340 660 560 420 592 220 612 80 480 34 330 48z"/></svg>
    <h2>Une solution d'abord, un ticket si besoin.</h2>
    <div class="parcours">
        <div class="ligne moi"><div class="bulle">Mon imprimante ne marche pas.</div></div>
        <div class="ligne"><img class="robot" src="${racine}/ressources/icone.png" alt=""><div class="bulle">Annulez les documents bloqués, puis redémarrez-la.</div></div>
        <div class="panneau">
            <span class="pastille vert"><neo:icone nom="circle-check"/></span>
            <span><strong>Problème résolu</strong><br><span class="doux">Aucun ticket nécessaire</span></span>
        </div>
    </div>
</aside>
</body>
</html>