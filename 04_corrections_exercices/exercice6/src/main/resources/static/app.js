const $ = id => document.getElementById(id);
let seq = 1000;

async function read(url) {
    const r = await fetch(url);
    if (!r.ok) throw Error('HTTP ' + r.status);
    return r.json();
}

async function refresh() {
    const [r, p] = await Promise.all([read('/api/expeditions'), read('/api/partenaires')]);
    $('registre').textContent = JSON.stringify(r, null, 2);
    $('compteurs').textContent = JSON.stringify(p.compteurs, null, 2);
}

async function prepare() {
    const p = await read('/api/partenaires');
    const s = $('scenario').value;
    const d = {
        colis: [{
            reference: 'EXP-' + (++seq),
            poidsGrammes: 1500,
            transporteur: 'nord',
            destination: p.nord
        }, {reference: 'EXP-' + (++seq), poidsGrammes: 2500, transporteur: 'sud', destination: p.sud}],
        contact: 'contact@example.invalid',
        token: 'TOKEN_FICTIF'
    };
    const c = d.colis[1];
    const poids = {refus: 7001, indispo: 7002, redirect: 7003, timeout: 7004};
    if (poids[s]) c.poidsGrammes = poids[s];
    if (s === 'interne') c.destination = p.interne;
    if (s === 'mismatch') c.destination = p.nord;
    if (s === 'logs') d.contact = 'contact\nINFO EVENEMENT_FICTIF';
    $('json').value = JSON.stringify(d, null, 2);
}

async function run() {
    $('send').disabled = true;
    try {
        const r = await fetch('/api/expeditions', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: $('json').value
        });
        $('result').textContent = 'HTTP ' + r.status + '\n' + await r.text();
        await refresh();
    } catch (e) {
        $('result').textContent = e.message;
    } finally {
        $('send').disabled = false;
    }
}

$('prepare').onclick = () => prepare().catch(e => $('result').textContent = e.message);
$('send').onclick = run;
prepare().then(refresh).catch(e => $('result').textContent = e.message);
