'use strict';
const auth = name => ({Authorization: 'Basic ' + btoa(name + ':' + name + '-local')});

function request(id, version, choice) {
    if (id === 'idor') return ['/api/idor/' + version + '/' + choice, {headers: auth('alice')}];
    if (id === 'mass') return ['/api/mass/' + version, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(choice === 'attack' ? {
            displayName: 'Nouveau nom',
            role: 'ADMIN'
        } : {displayName: 'Nouveau nom'})
    }];
    if (id === 'actuator') return ['/actuator/' + (version === 'vulnerable' ? 'info' : 'secureinfo'), {
        headers: choice === 'anonymous' ? {'X-Requested-With': 'XMLHttpRequest'} : {
            ...auth(choice),
            'X-Requested-With': 'XMLHttpRequest'
        }
    }];
    if (id === 'design') return ['/api/design/' + version + '/' + choice, {}];
    throw new Error('Cas inconnu');
}

for (const button of document.querySelectorAll('button[data-id]')) {
    button.addEventListener('click', async () => {
        const {id, case: choice} = button.dataset;
        const state = document.getElementById(id + '-state');
        const buttons = [...document.querySelectorAll('button[data-id="' + id + '"]')];
        buttons.forEach(b => b.disabled = true);
        state.textContent = 'Exécution : ' + button.textContent;
        try {
            const [before, after] = await Promise.all(['vulnerable', 'corrige'].map(async version => {
                const output = document.getElementById(id + '-' + version);
                output.textContent = 'Appel en cours…';
                try {
                    const [url, options] = request(id, version, choice);
                    const response = await fetch(url, {...options, credentials: 'omit', cache: 'no-store'});
                    const raw = await response.text();
                    let body = raw || '(aucun corps)';
                    try {
                        body = JSON.stringify(JSON.parse(raw), null, 2);
                    } catch (_) {
                    }
                    output.textContent = (options.method || 'GET') + ' ' + url + '\n' + (options.body ? options.body + '\n' : '') + 'HTTP ' + response.status + '\n\n' + body;
                    let parsed = {};
                    try {
                        parsed = JSON.parse(raw);
                    } catch (_) {
                    }
                    return {status: response.status, data: parsed};
                } catch (error) {
                    output.textContent = 'Échec de l’appel : ' + error.message;
                    throw error;
                }
            }));
            const status = before.status + '/' + after.status;
            let expected = false, conclusion = '';
            if (id === 'idor') {
                expected = choice === '2' ? status === '200/403' && before.data.owner === 'bob' : choice === '1' ? status === '200/200' && before.data.owner === 'alice' && after.data.owner === 'alice' : status === '404/404';
                conclusion = choice === '2' ? 'La version vulnérable divulgue la ressource de Bob ; la version corrigée refuse Alice.' : choice === '1' ? 'Alice conserve l’accès à sa propre ressource.' : 'Une ressource inexistante est refusée par les deux versions.';
            } else if (id === 'mass') {
                expected = status === '200/200' && before.data.role === (choice === 'attack' ? 'ADMIN' : 'USER') && after.data.role === 'USER' && after.data.displayName === 'Nouveau nom';
                conclusion = choice === 'attack' ? 'Le champ role modifie l’objet vulnérable ; le DTO maintient USER dans l’objet corrigé.' : 'La modification autorisée du nom fonctionne dans les deux versions.';
            } else if (id === 'actuator') {
                expected = status === (choice === 'admin' ? '200/200' : choice === 'alice' ? '200/403' : '200/401') && before.data.application?.['internal-zone'] === 'zone-privee-fictive' && (choice !== 'admin' || after.data.application?.['internal-zone'] === 'zone-privee-fictive');
                conclusion = choice === 'admin' ? 'Le compte habilité accède à la supervision.' : 'Les informations publiques sont exposées ; l’endpoint protégé refuse cet accès.';
            } else if (id === 'design') {
                expected = status === (choice === 'alice' ? '200/409' : '200/200') && before.data.state === 'APPROVED' && after.data.state === (choice === 'alice' ? 'PENDING' : 'APPROVED');
                conclusion = choice === 'alice' ? 'La demande est auto-approuvée dans la version vulnérable ; la règle corrigée conserve l’état PENDING.' : 'Une approbation indépendante reste possible.';
            }
            state.textContent = expected ? 'Résultat conforme : ' + conclusion : 'Résultat inattendu (' + status + '). Lire les réponses et vérifier le serveur avant de conclure.';
        } catch (error) {
            state.textContent = 'Comparaison incomplète : vérifier le serveur.';
        } finally {
            buttons.forEach(b => b.disabled = false);
        }
    });
}
for (const button of document.querySelectorAll('.copy-code')) button.addEventListener('click', async () => {
    try {
        await navigator.clipboard.writeText(button.nextElementSibling.textContent);
        button.textContent = 'Code copié';
    } catch (_) {
        button.textContent = 'Sélectionner le code pour le copier';
    }
});
// Coloration légère sans dépendance distante ; le texte reste identique au fichier source.
for (const code of document.querySelectorAll('pre.code code')) {
    const source = code.textContent;
    const tokens = /(\/\/[^\n]*|\/\*[\s\S]*?\*\/|"(?:\\.|[^"\\])*"|\b(?:public|private|class|record|return|if|new|try|throws|import|package|boolean|final|static|void)\b)/g;
    let last = 0;
    const fragment = document.createDocumentFragment();
    for (const match of source.matchAll(tokens)) {
        fragment.append(document.createTextNode(source.slice(last, match.index)));
        const span = document.createElement('span');
        span.className = match[0].startsWith('/') ? 'comment' : match[0].startsWith('"') ? 'string' : 'keyword';
        span.textContent = match[0];
        fragment.append(span);
        last = match.index + match[0].length;
    }
    fragment.append(document.createTextNode(source.slice(last)));
    code.replaceChildren(fragment);
}
