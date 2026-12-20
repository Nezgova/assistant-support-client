// Discussion en temps réel sur un ticket (tâche 11)
// Les textes sont placés avec textContent : du HTML écrit par quelqu'un ne s'exécute jamais.

const discussion = document.getElementById('discussion');
const formulaire = document.getElementById('saisie-ticket');
const texte = document.getElementById('texte-ticket');

const ticketId = discussion.dataset.ticket;
const moi = discussion.dataset.moi;

// Exemple : ws://localhost:8080/neo/ws/tickets/2
const protocole = location.protocol === 'https:' ? 'wss://' : 'ws://';
const socket = new WebSocket(protocole + location.host + discussion.dataset.racine + '/ws/tickets/' + ticketId);

// Ajoute un message dans la discussion
function afficher(message) {
    const ligne = document.createElement('div');
    ligne.className = 'ligne';

    const avatar = document.createElement('span');
    avatar.className = 'avatar';
    avatar.textContent = message.initiales;

    if (String(message.auteurId) === moi) {
        ligne.className = 'ligne moi';      // mon message : à droite
    } else {
        avatar.className = 'avatar beige';  // message de l'autre : à gauche
    }

    const bloc = document.createElement('div');

    const bulle = document.createElement('div');
    bulle.className = 'bulle';
    bulle.textContent = message.contenu;

    const info = document.createElement('div');
    info.className = 'doux';
    info.textContent = message.auteur + ' · ' + message.date;

    bloc.append(bulle, info);
    ligne.append(avatar, bloc);
    discussion.append(ligne);
}

// Le serveur envoie un message (ancien ou nouveau)
socket.onmessage = evenement => {
    const message = JSON.parse(evenement.data);
    if (message.erreur) {
        alert(message.erreur);
        return;
    }
    afficher(message);
};

socket.onclose = () => {
    const info = document.createElement('p');
    info.className = 'doux';
    info.textContent = 'La connexion est coupée. Rechargez la page pour continuer.';
    discussion.append(info);
};

// Envoi d'un message sans recharger la page.
// Sur un ticket clôturé ou annulé, la page n'affiche pas de formulaire : on lit seulement les messages.
formulaire?.addEventListener('submit', evenement => {
    evenement.preventDefault();
    const contenu = texte.value.trim();
    if (contenu) {
        socket.send(contenu);
        texte.value = '';
    }
});