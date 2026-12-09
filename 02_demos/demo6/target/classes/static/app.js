'use strict';
for (const button of document.querySelectorAll('button[data-id]')) {
    button.addEventListener('click', async () => {
        const id = button.dataset.id, cas = button.dataset.case;
        const state = document.getElementById(id + '-state');
        const buttons = [...document.querySelectorAll('button[data-id="' + id + '"]')];
        buttons.forEach(b => b.disabled = true);
        state.textContent = 'Exécution en cours : ' + cas;
        try {
            await Promise.all(['vulnerable', 'corrige'].map(async version => {
                const output = document.getElementById(id + '-' + version);
                output.textContent = 'Exécution en cours…';
                const url = '/api/' + id + '/' + version + '/' + cas;
                try {
                    const response = await fetch(url, {method: 'POST'});
                    const data = await response.json();
                    if (typeof data.sortie !== 'string') throw new Error('Réponse inattendue du serveur (HTTP ' + response.status + ')');
                    output.textContent = 'POST ' + url + '\nHTTP ' + response.status + '\n\nENTRÉE\n' + data.entree + '\n\nSORTIE\n' + data.sortie + '\n\nCONSTAT\n' + data.constat;
                } catch (error) {
                    output.textContent = 'Impossible de vérifier le résultat : ' + error.message;
                    throw error;
                }
            }));
            state.textContent = 'Comparaison terminée : ' + cas;
        } catch (error) {
            state.textContent = 'Erreur d’exécution : vérifier le serveur.';
        } finally {
            buttons.forEach(b => b.disabled = false);
        }
    });
}

for (const button of document.querySelectorAll('.copy-code')) {
    button.addEventListener('click', async () => {
        try {
            await navigator.clipboard.writeText(button.nextElementSibling.textContent);
            button.textContent = 'Code copié';
        } catch (error) {
            button.textContent = 'Copie indisponible : sélectionner le code';
        }
    });
}
