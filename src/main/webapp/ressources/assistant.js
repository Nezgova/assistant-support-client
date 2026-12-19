// Page du chatbot : envoie les messages et affiche les réponses sans recharger la page.
// Les textes sont toujours placés avec textContent : du code HTML écrit par quelqu'un ne s'exécute jamais.

const discussion = document.getElementById('discussion');
const saisie = document.getElementById('saisie'); // absent si la conversation est terminée

if (saisie) {
    const texte = document.getElementById('texte');
    const envoyer = document.getElementById('envoyer');
    let attente = null; // bulle « ... » affichée pendant que l'assistant répond

    // "assistant" devient "ws://localhost:8080/neo/ws/assistant/12"
    const adresse = new URL('ws/assistant/' + discussion.dataset.conversation, location.href);
    adresse.protocol = location.protocol === 'https:' ? 'wss:' : 'ws:';
    const socket = new WebSocket(adresse);

    function ajouter(modele, contenu) {
        const ligne = document.getElementById(modele).content.firstElementChild.cloneNode(true);
        ligne.querySelector('.bulle').textContent = contenu;
        discussion.append(ligne);
        saisie.scrollIntoView({block: 'end'});
        return ligne;
    }

    function ajouterSource(ligne, article) {
        const source = document.getElementById('modele-source').content.firstElementChild.cloneNode(true);
        source.querySelector('span').textContent = article.titre;
        source.querySelector('p').textContent = article.solution;
        ligne.querySelector('.bulle').parentElement.append(source);
    }

    // Bloque la saisie pendant la réponse : un message à la fois.
    function bloquer(bloque) {
        texte.disabled = bloque;
        envoyer.disabled = bloque;
    }

    function poser(question) {
        ajouter('modele-moi', question);
        attente = ajouter('modele-assistant', '');
        attente.querySelector('.bulle').classList.add('attente');
        attente.querySelector('.bulle').setAttribute('aria-label', "L'assistant écrit");
        bloquer(true);
        socket.send(question);
    }

    bloquer(true); // jusqu'à l'ouverture de la connexion

    socket.onopen = () => {
        bloquer(false);
        texte.focus();
        if (discussion.dataset.premierMessage) {
            poser(discussion.dataset.premierMessage);
        }
    };

    socket.onmessage = evenement => {
        const reponse = JSON.parse(evenement.data);
        attente.remove();
        attente = null;
        bloquer(false);
        texte.focus();
        if (reponse.erreur) {
            ajouter('modele-assistant', reponse.erreur);
            return;
        }
        const ligne = ajouter('modele-assistant', reponse.contenu);
        reponse.articles.forEach(article => ajouterSource(ligne, article));
        document.getElementById('suite').hidden = false;
        saisie.scrollIntoView({block: 'end'});
    };

    socket.onclose = () => {
        if (attente) {
            attente.remove();
        }
        bloquer(true);
        ajouter('modele-assistant', 'La connexion est coupée. Rechargez la page pour continuer.');
    };

    saisie.addEventListener('submit', evenement => {
        evenement.preventDefault();
        const question = texte.value.trim();
        if (question) {
            poser(question);
            texte.value = '';
        }
    });
}
