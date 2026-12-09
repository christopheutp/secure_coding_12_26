'use strict';
const $ = id => document.getElementById(id);
let session;

async function call(path, body) {
    const options = {headers: {Accept: 'application/json'}};
    if (body !== undefined) {
        options.method = 'POST';
        options.headers['Content-Type'] = 'application/json';
        options.headers[session.header] = session.csrf;
        options.body = JSON.stringify(body);
    }
    const r = await fetch(path, options);
    const text = await r.text();
    let data;
    try {
        data = JSON.parse(text);
    } catch {
        data = text;
    }
    $('status').textContent = `${options.method || 'GET'} ${path} — HTTP ${r.status}`;
    $('result').textContent = typeof data === 'string' ? data : JSON.stringify(data, null, 2);
    return r.ok ? data : null;
}

function table(id, rows, keys) {
    const root = $(id);
    root.replaceChildren();
    if (!Array.isArray(rows)) return;
    const w = document.createElement('div');
    w.className = 'table-wrap';
    const t = document.createElement('table');
    const h = t.createTHead().insertRow();
    keys.forEach(k => {
        const cell = document.createElement('th');
        cell.textContent = k;
        h.append(cell);
    });
    const b = t.createTBody();
    rows.forEach(row => {
        const tr = b.insertRow();
        keys.forEach(k => tr.insertCell().textContent = String(row[k] ?? ''));
    });
    w.append(t);
    root.append(w);
}

async function events() {
    table('events', await call('/api/evenements?q=' + encodeURIComponent($('q').value)), ['id', 'titre', 'prixCentimes', 'places']);
}

async function orders() {
    table('orders', await call('/api/reservations'), ['reference', 'client', 'evenementId', 'quantite', 'totalCentimes', 'statut']);
}

async function main() {
    session = await call('/api/session');
    if (!session || !session.nom) {
        $('identite').textContent = 'Session indisponible';
        return;
    }
    $('identite').textContent = `${session.nom} — ${session.role}`;
    $('achat').hidden = session.role !== 'CLIENT';
    $('refund').hidden = session.role !== 'AGENT';
    $('search').onclick = events;
    $('list').onclick = orders;
    $('detail').onclick = () => call('/api/reservations/' + encodeURIComponent($('ref').value));
    $('buy').onsubmit = async e => {
        e.preventDefault();
        const obj = Object.fromEntries(new FormData(e.target));
        obj.quantite = Number(obj.quantite);
        await call('/api/achats', obj);
    };
    $('request').onclick = () => call('/api/remboursements/' + encodeURIComponent($('refundref').value) + '/demande', {motif: $('motif').value});
    $('approve').onclick = () => call('/api/remboursements/' + encodeURIComponent($('refundref').value) + '/validation', {motif: $('motif').value});
    $('logout').onclick = () => {
        const f = document.createElement('form');
        f.method = 'POST';
        f.action = '/logout';
        const i = document.createElement('input');
        i.type = 'hidden';
        i.name = '_csrf';
        i.value = session.csrf;
        f.append(i);
        document.body.append(f);
        f.submit();
    };
    await events();
    await orders();
}

main().catch(e => {
    $('status').textContent = 'Communication indisponible : ' + e.message;
});
