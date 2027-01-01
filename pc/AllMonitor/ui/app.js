'use strict';
const host = window.chrome.webview;
const send = m => host.postMessage(m);
const $ = s => document.querySelector(s);
const esc = v => String(v ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const icon = (p, s = 22) => `<svg aria-hidden="true" width="${s}" height="${s}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">${p}</svg>`;
const I = {
  home: '<path d="M3 11l9-7 9 7v8a2 2 0 0 1-2 2h-4v-6H9v6H5a2 2 0 0 1-2-2z"/>',
  chart: '<path d="M4 20V10M10 20V4M16 20v-7M22 20H2"/>',
  gear: '<circle cx="12" cy="12" r="3"/><path d="M12 2v3M12 19v3M2 12h3M19 12h3M4.9 4.9L7 7M17 17l2.1 2.1M4.9 19.1L7 17M17 7l2.1-2.1"/>',
  moon: '<path d="M20 14.5A8 8 0 0 1 9.5 4 8 8 0 1 0 20 14.5z"/>',
  plus: '<path d="M12 5v14M5 12h14"/>',
  minus: '<path d="M5 12h14"/>',
  reload: '<path d="M20 12a8 8 0 1 1-2.3-5.6M20 4v5h-5"/>',
  split: '<rect x="3" y="4" width="18" height="16" rx="2"/><path d="M12 4v16"/>',
  chat: '<path d="M21 12a8 8 0 0 1-11.5 7.2L4 20.5l1.3-4.8A8 8 0 1 1 21 12z"/>',
  side: '<rect x="3" y="4" width="18" height="16" rx="2"/><path d="M9 4v16"/>',
  more: '<circle cx="5" cy="12" r="1.4"/><circle cx="12" cy="12" r="1.4"/><circle cx="19" cy="12" r="1.4"/>'
};

let S = null, page = 'beranda', selected = null, second = null, split = false, query = '', modal = null, drag = null, lastPage = null, toastTimer;

const account = id => S.accounts.find(a => a.id === id);
const platform = id => S.platforms.find(p => p.id === id);

function fixSelection() {
  const ids = S.accounts.map(a => a.id);
  if (!ids.includes(selected)) selected = ids[0] || null;
  if (!ids.includes(second) || second === selected) second = ids.find(i => i !== selected) || null;
}

function pick(id) {
  if (split && id === second) second = selected;
  selected = id;
  page = 'akun';
  lastLayout = '';
  render();
}

// Semua logo ikut di dalam aplikasi. Ikon situs diberi latar putih, sama seperti di HP.
const SITE = ['muse', 'claude', 'flow', 'perplexity', 'kimi', 'copilot', 'manus'];
const badge = p => `<span class="badge logo ${SITE.includes(p.id) ? 'site' : ''}"><img src="logos/${p.id}.png" alt=""></span>`;

const toggle = a => `<button class="switch" role="switch" aria-checked="${a.enabled}" data-do="toggle" data-id="${a.id}"
  aria-label="Saklar ${esc(a.name)}" title="${a.enabled ? 'Matikan akun' : 'Nyalakan akun'}"><i></i></button>`;

/* Kuota Muse: angka yang sudah terpakai, sama seperti di HP. */
const level = used => used >= 90 ? 'full' : used >= 70 ? 'warn' : '';
const hasQuota = q => q && (q.weekly != null || q.permanent != null);
const weeklyDetail = q => { const r = (q.weeklyReset || '').trim(); return !r || /atur ulang|reset/i.test(r) ? r : 'Diatur ulang ' + r; };
const permanentDetail = q => {
  const raw = (q.permanentLeft || '').trim();
  const text = raw.match(/\(([^)]*)\)/)?.[1].trim() ?? (raw.includes('%') ? '' : raw);
  return text.charAt(0).toUpperCase() + text.slice(1);
};
const quotaRow = (title, used, detail) => `<div class="quota"><div class="row small"><span class="grow mut">${title}</span>
  <strong class="${level(used)}">${used == null ? 'Belum terbaca' : used + '% terpakai'}</strong></div>
  ${used == null ? '' : `<div class="meter"><i class="${level(used)}" style="width:${used}%"></i></div>`}
  ${detail ? `<div class="mut small detail">${esc(detail)}</div>` : ''}</div>`;
const quotaBlock = q => quotaRow('Kuota mingguan', q.weekly, weeklyDetail(q)) +
  (q.permanent != null || q.permanentLeft ? quotaRow('Kuota permanen', q.permanent, permanentDetail(q)) : '');
const syncButton = (a, cls = 'btn') => `<button class="${cls}" data-do="quota" data-id="${a.id}" ${a.enabled ? '' : 'disabled'}>${icon(I.reload, 15)}Sinkron</button>`;

function quotaPanel() {
  const a = [account(selected), ...S.accounts].find(x => x?.platform === 'muse');
  if (!a) return '';
  return `<section class="kredit txt" aria-label="Kuota Muse"><div class="row"><strong class="grow cut">Kuota ${esc(a.name)}</strong>${syncButton(a, 'tool')}</div>
    ${hasQuota(a.quota) ? quotaBlock(a.quota) : '<div class="mut small">Belum terbaca. Login di muse.ai lalu klik Sinkron.</div>'}</section>`;
}

function row(a, n) {
  const p = platform(a.platform);
  const sub = p.label + (!a.enabled ? ' · Mati' : a.unread ? ` · ${a.unread} pesan baru` : '');
  return `<div class="acc ${a.id === selected && page === 'akun' ? 'on' : ''} ${a.enabled ? '' : 'off'}" data-id="${a.id}" role="button" tabindex="0"
      title="${esc(a.name)}${n < 9 ? ' (Ctrl+' + (n + 1) + ')' : ''}" aria-label="${esc(a.name)}, ${esc(sub)}">
    <span class="mark">${badge(p)}${a.running && a.enabled ? '<i class="live"></i>' : ''}${a.unread ? '<i class="new"></i>' : ''}</span>
    <span class="grow txt"><div class="name cut">${esc(a.name)}</div><div class="mut small cut">${esc(sub)}</div></span>
    <span class="txt">${toggle(a)}</span></div>`;
}

function listHtml() {
  const q = query.toLowerCase();
  const rows = S.accounts.map((a, n) => [a, n]).filter(([a]) => !q || (a.name + ' ' + platform(a.platform).label).toLowerCase().includes(q));
  if (!S.accounts.length) return '<div class="mut small txt" style="padding:8px">Belum ada akun.</div>';
  return rows.map(([a, n]) => row(a, n)).join('') || '<div class="mut small txt" style="padding:8px">Tidak ketemu.</div>';
}

const isMini = () => S.settings.mini || innerWidth < 1000;

function sidebar() {
  const nav = (k, label, ic) => `<button class="nav ${page === k ? 'on' : ''}" data-page="${k}" title="${label}" aria-label="${label}">${icon(ic, 20)}<span class="txt">${label}</span></button>`;
  return `<aside class="side">
    <div class="brand"><img src="brand.svg" alt=""><strong class="grow txt">All Monitor</strong>
      <button class="icon" data-do="mini" title="Ciutkan atau lebarkan menu" aria-label="Ciutkan atau lebarkan menu">${icon(I.side, 18)}</button></div>
    <input class="search txt" id="search" placeholder="Cari akun   Ctrl+K" aria-label="Cari akun" value="${esc(query)}">
    <div class="list" id="list">${listHtml()}</div>
    ${quotaPanel()}
    <button class="btn pri" data-do="add" title="Tambah akun" aria-label="Tambah akun">${icon(I.plus, 18)}<span class="txt">Tambah akun</span></button>
    <nav class="foot">${nav('beranda', 'Beranda', I.home)}${nav('monitor', 'Monitor', I.chart)}${nav('atur', 'Pengaturan', I.gear)}
      <button class="nav" data-do="theme" title="Mode gelap atau terang" aria-label="Mode gelap atau terang">${icon(I.moon, 20)}<span class="txt">Tema</span></button></nav>
  </aside>`;
}

function pane(id, first) {
  const a = account(id);
  if (!a) return '';
  const p = platform(a.platform);
  const off = !a.enabled;
  return `<section class="pane">
    <header>${badge(p)}<span class="grow"><strong class="cut">${esc(a.name)}</strong></span>
      <span class="zoom" role="group" aria-label="Ukuran tampilan">
        <button class="tool" data-do="zoom" data-step="-1" data-id="${a.id}" title="Perkecil (Ctrl -)" aria-label="Perkecil" ${off || a.zoom <= 0.5 ? 'disabled' : ''}>${icon(I.minus, 16)}</button>
        <button class="tool pct" data-do="zoom" data-step="0" data-id="${a.id}" title="Kembali ke 100% (Ctrl 0)" ${off ? 'disabled' : ''}>${Math.round((a.zoom || 1) * 100)}%</button>
        <button class="tool" data-do="zoom" data-step="1" data-id="${a.id}" title="Perbesar (Ctrl +)" aria-label="Perbesar" ${off || a.zoom >= 2 ? 'disabled' : ''}>${icon(I.plus, 16)}</button></span>
      <button class="tool" data-do="newchat" data-id="${a.id}" title="Chat baru" ${off ? 'disabled' : ''}>${icon(I.chat, 16)}<span class="lbl">Chat baru</span></button>
      <button class="tool" data-do="reload" data-id="${a.id}" title="Muat ulang" aria-label="Muat ulang" ${off ? 'disabled' : ''}>${icon(I.reload, 16)}</button>
      ${first ? `<button class="tool ${split ? 'on' : ''}" data-do="split" title="Layar terbagi" aria-label="Layar terbagi" ${S.accounts.length < 2 ? 'disabled' : ''}>${icon(I.split, 16)}<span class="lbl">Terbagi</span></button>` : ''}
      <button class="tool" data-do="menu" data-id="${a.id}" title="Atur akun" aria-label="Atur akun">${icon(I.more, 16)}</button>
    </header>
    <div class="slot" data-slot="${off ? '' : a.id}">${off
      ? `<strong>Akun dimatikan</strong><button class="btn pri" data-do="enable" data-id="${a.id}">Nyalakan</button>`
      : '<div class="spin" role="status" aria-label="Memuat"></div><div class="mut">Membuka ' + p.label + '…</div>'}</div></section>`;
}

function homeCard(a) {
  const p = platform(a.platform);
  const status = !a.enabled ? 'Mati' : a.unread ? `${a.unread} pesan baru` : a.running ? 'Aktif di RAM' : 'Siap';
  const pill = (title, used) => used == null ? '' : `<div class="row"><span class="grow">${title}</span><b class="pill ${level(used)}">${used}%</b></div>`;
  const summary = a.platform !== 'muse' ? '<div class="note">Login tersimpan terpisah untuk akun ini.</div>'
    : hasQuota(a.quota) ? pill('Mingguan terpakai', a.quota.weekly) + pill('Permanen terpakai', a.quota.permanent)
    : '<div class="note">Kuota belum terbaca.</div>';
  return `<article class="home-card ${a.enabled ? '' : 'off'}">
    <div class="row">${badge(p)}<div class="grow"><strong class="cut">${esc(a.name)}</strong><span class="small cut">${p.label} · ${status}</span></div>${toggle(a)}</div>
    <div class="summary">${summary}</div>
    <div class="row"><button class="open" data-do="open" data-id="${a.id}">Buka ${p.label}</button>
      ${a.platform === 'muse' ? syncButton(a, 'ghost') : ''}
      <button class="ghost" data-do="menu" data-id="${a.id}" title="Atur akun" aria-label="Atur ${esc(a.name)}">${icon(I.more, 16)}</button></div></article>`;
}

function homePage() {
  if (!S.accounts.length) return `<main class="main"><div class="center"><div class="welcome">
      <img src="brand.svg" alt=""><h1>Pilih AI pertama Anda</h1><div class="mut">Setiap akun punya login sendiri dan tidak saling tercampur.</div>
      <div class="grid4">${S.platforms.map(p => `<button class="pick" data-do="quick" data-p="${p.id}">${badge(p)}<span>${p.label}</span></button>`).join('')}</div>
    </div></div></main>`;
  const on = S.accounts.filter(a => a.enabled).length;
  return `<main class="page"><div><h1>Beranda</h1><div class="mut">${S.accounts.length} akun · ${on} menyala</div></div>
    <div class="cards">${S.accounts.map(homeCard).join('')}</div></main>`;
}

function accountsPage() {
  if (!S.accounts.length) return homePage();
  const two = split && second;
  return `<main class="main"><div class="panes">${pane(selected, true)}${two ? pane(second, false) : ''}</div></main>`;
}

const size = b => !b ? 'menghitung…' : b > 1073741824 ? (b / 1073741824).toFixed(1).replace('.', ',') + ' GB' : Math.round(b / 1048576) + ' MB';
function monitorPage() {
  const stat = (l, v, n) => `<div class="card"><div class="mut">${l}</div><div class="big">${v}</div><div class="mut small cut">${n}</div></div>`;
  const muse = S.accounts.filter(a => a.platform === 'muse');
  return `<main class="page"><h1>Monitor</h1>
    <div class="cards">${stat('Akun berjalan', `${S.running} / ${S.settings.limit}`, 'Yang lama ditutup otomatis')}
      ${stat('Memori aplikasi', size(S.memory), 'Termasuk halaman yang terbuka')}
      ${stat('Ukuran folder data', size(S.dirBytes), esc(S.dir))}</div>
    <div class="cards">${muse.map(a => `<div class="card"><div class="row">${badge(platform('muse'))}<strong class="grow cut">${esc(a.name)}</strong>
        ${syncButton(a)}</div>
      ${hasQuota(a.quota) ? quotaBlock(a.quota) + `<div class="mut small" style="margin-top:10px">Diperbarui ${esc(a.quota.syncedAt)}</div>`
        : '<div class="mut small" style="margin-top:14px">Kuota belum pernah dibaca.</div>'}</div>`).join('')}</div>
    <div class="card row"><div class="grow"><strong>Cache</strong><div class="mut small">Membersihkan cache tidak membuat akun keluar.</div></div>
      <button class="btn" data-do="clearcache">Bersihkan cache</button></div></main>`;
}

function settingsPage() {
  const s = S.settings;
  return `<main class="page"><h1>Pengaturan</h1>
    <div class="card row"><div class="grow"><strong>Tema</strong><div class="mut small">Bisa mengikuti mode Windows.</div></div>
      ${[['terang', 'Terang'], ['gelap', 'Gelap'], ['ikut', 'Ikuti Windows']].map(([k, l]) => `<button class="btn ${themeName() === k ? 'pri' : ''}" data-do="pickTheme" data-v="${k}" aria-pressed="${themeName() === k}">${l}</button>`).join('')}</div>
    <div class="card row"><div class="grow"><strong>Chat baru setiap pindah akun</strong><div class="mut small">Muse selalu melanjutkan halaman terakhir.</div></div>
      <button class="btn ${s.newChat ? 'pri' : ''}" data-do="newChatSetting" aria-pressed="${s.newChat}">${s.newChat ? 'Nyala' : 'Mati'}</button></div>
    <div class="card row"><div class="grow"><strong>Halaman yang tetap berjalan</strong><div class="mut small">Makin banyak, makin besar pemakaian RAM.</div></div>
      <select id="limit" class="btn" aria-label="Batas halaman">${[2, 3, 4, 5, 6, 8].map(n => `<option ${n === s.limit ? 'selected' : ''}>${n}</option>`).join('')}</select></div>
    <div class="card row"><div class="grow" style="min-width:0"><strong>Folder data</strong><div class="mut small cut">${esc(S.dir)}</div></div>
      <button class="btn" data-do="openfolder">Buka folder</button><button class="btn" data-do="changefolder">Ganti</button></div>
    <div class="mut small">All Monitor 0.1 untuk PC. Unduhan tersimpan di folder data, di dalam "Unduhan".</div></main>`;
}

function setupPage() {
  return `<div class="center"><div class="card setup enter">
    <div><strong style="color:var(--pri)">Langkah pertama</strong><h1 style="font-size:28px">Simpan data di mana?</h1>
      <div class="mut">Semua login, cache, dan unduhan disimpan di satu folder pilihan Anda, tidak harus di drive C:.</div></div>
    <label><strong>Folder data</strong><div class="row" style="margin-top:6px"><input class="field" id="dir" value="${esc(S.suggested)}">
      <button class="btn" data-do="browse" style="height:44px">Pilih folder</button></div></label>
    <button class="btn pri" data-do="setup" style="height:48px">Mulai pakai</button></div></div>`;
}

const systemDark = matchMedia('(prefers-color-scheme: dark)');
systemDark.addEventListener('change', () => render());
const isDark = () => S.settings?.followSystem ? systemDark.matches : !!S.settings?.dark;
let titleDark;
const themeName = () => S.settings.followSystem ? 'ikut' : S.settings.dark ? 'gelap' : 'terang';

function render() {
  if (!S || drag) return;
  document.documentElement.classList.toggle('dark', isDark());
  // Bilah judul Windows (tombol kecilkan, perbesar, tutup) mengikuti tema aplikasi.
  if (isDark() !== titleDark) send({ type: 'titlebar', dark: titleDark = isDark() });
  const app = $('#app');
  if (S.setup) { app.innerHTML = setupPage(); layout(); return; }
  fixSelection();
  const focus = document.activeElement?.id === 'search';
  const scroll = $('#list')?.scrollTop, pageScroll = $('.page')?.scrollTop;
  app.className = isMini() ? 'mini' : '';
  app.innerHTML = sidebar() + ({ beranda: homePage, akun: accountsPage, monitor: monitorPage, atur: settingsPage })[page]();
  const entering = page !== lastPage;
  if (entering) { $('.main, .page')?.classList.add('enter'); lastPage = page; }
  if (scroll && $('#list')) $('#list').scrollTop = scroll;
  if (pageScroll && $('.page')) $('.page').scrollTop = pageScroll;
  if (focus && !isMini()) { const s = $('#search'); s.focus(); s.setSelectionRange(s.value.length, s.value.length); }
  layout(entering ? 220 : 0);
}

/* Beri tahu aplikasi di mana halaman akun harus diletakkan. */
let layoutFrame, lastLayout = '';
let layoutTimer;
function layout(delay = 0) {
  cancelAnimationFrame(layoutFrame);
  clearTimeout(layoutTimer);
  layoutFrame = requestAnimationFrame(() => layoutTimer = setTimeout(() => {
    const panes = modal ? [] : [...document.querySelectorAll('[data-slot]:not([data-slot=""])')].map(el => {
      const r = el.getBoundingClientRect();
      return { id: el.dataset.slot, x: r.left, y: r.top, w: r.width, h: r.height };
    });
    const key = JSON.stringify(panes);
    if (key === lastLayout) return;
    lastLayout = key;
    send({ type: 'layout', panes });
  }, delay));
}

function closeModal() { modal = null; $('#modal').hidden = true; layout(); }
function openModal(html) {
  modal = true;
  $('#modal').innerHTML = `<div class="card dialog enter" role="dialog" aria-modal="true">${html}</div>`;
  $('#modal').hidden = false;
  layout();
}

function addDialog() {
  openModal(`<h1>Tambah akun</h1><label>Nama (boleh kosong)<input class="field" id="newName" maxlength="40"></label>
    <div>Pilih AI</div><div class="grid3">${S.platforms.map(p => `<button class="pick" data-do="create" data-p="${p.id}">${badge(p)}<span>${p.label}</span></button>`).join('')}</div>
    <div class="row"><span class="grow"></span><button class="btn" data-do="close">Batal</button></div>`);
}
function menuDialog(a) {
  openModal(`<h1>${esc(a.name)}</h1>
    <label>Nama<div class="row"><input class="field" id="newName" maxlength="40" value="${esc(a.name)}"><button class="btn" data-do="rename" data-id="${a.id}">Simpan</button></div></label>
    <button class="btn" data-do="${a.enabled ? 'disable' : 'enable'}" data-id="${a.id}">${a.enabled ? 'Matikan akun' : 'Nyalakan akun'}</button>
    <button class="btn" data-do="askreset" data-id="${a.id}">Reset sesi (keluar akun)</button>
    <button class="btn bad" data-do="askdelete" data-id="${a.id}">Hapus akun</button>
    <div class="row"><span class="grow"></span><button class="btn" data-do="close">Tutup</button></div>`);
}
function confirmDialog(title, text, action, id) {
  openModal(`<h1>${title}</h1><div class="mut">${esc(text)}</div><div class="row"><span class="grow"></span>
    <button class="btn" data-do="close">Batal</button><button class="btn pri" data-do="${action}" data-id="${id}">Lanjutkan</button></div>`);
}

document.addEventListener('click', e => {
  const nav = e.target.closest('[data-page]');
  if (nav) { page = nav.dataset.page; if (page === 'monitor') send({ type: 'monitor' }); render(); return; }
  const b = e.target.closest('[data-do]');
  if (!b) return;
  const id = b.dataset.id, a = id && account(id);
  switch (b.dataset.do) {
    case 'add': addDialog(); break;
    case 'quick': send({ type: 'add', platform: b.dataset.p, name: '' }); break;
    case 'mini': send({ type: 'setting', mini: !S.settings.mini }); break;
    case 'close': closeModal(); break;
    case 'create': send({ type: 'add', platform: b.dataset.p, name: $('#newName').value }); closeModal(); break;
    case 'menu': menuDialog(a); break;
    case 'rename': send({ type: 'rename', id, name: $('#newName').value }); closeModal(); break;
    case 'enable': send({ type: 'enable', id, value: true }); closeModal(); lastLayout = ''; break;
    case 'disable': send({ type: 'enable', id, value: false }); closeModal(); break;
    case 'askreset': confirmDialog('Reset sesi?', `Login "${a.name}" akan dihapus. Anda perlu login lagi.`, 'reset', id); break;
    case 'askdelete': confirmDialog('Hapus akun?', `"${a.name}" beserta loginnya akan dihapus permanen.`, 'delete', id); break;
    case 'reset': case 'delete': send({ type: b.dataset.do, id }); closeModal(); break;
    case 'split': split = !split; render(); break;
    case 'theme': send({ type: 'setting', dark: !isDark(), followSystem: false }); break;
    case 'pickTheme': send({ type: 'setting', followSystem: b.dataset.v === 'ikut', dark: b.dataset.v === 'ikut' ? systemDark.matches : b.dataset.v === 'gelap' }); break;
    case 'toggle': send({ type: 'enable', id, value: !a.enabled }); lastLayout = ''; break;
    case 'open': pick(id); break;
    case 'zoom': send({ type: 'zoom', id, step: +b.dataset.step }); break;
    case 'newChatSetting': send({ type: 'setting', newChat: !S.settings.newChat }); break;
    case 'clearcache': b.disabled = true; send({ type: 'clearcache' }); break;
    case 'quota': b.disabled = true; send({ type: 'quota', id }); break;
    case 'setup': send({ type: 'setup', path: $('#dir').value }); break;
    default: send({ type: b.dataset.do, id });
  }
});
document.addEventListener('change', e => { if (e.target.id === 'limit') send({ type: 'setting', limit: +e.target.value }); });
document.addEventListener('input', e => {
  if (e.target.id !== 'search') return;
  query = e.target.value;
  $('#list').innerHTML = listHtml();
});
document.addEventListener('keydown', e => {
  if (e.key === 'Escape' && modal) closeModal();
  const row = e.target.closest?.('.acc');
  if (row && row === e.target && (e.key === 'Enter' || e.key === ' ')) { e.preventDefault(); pick(row.dataset.id); }
});

/* Seret baris akun untuk mengurutkan; klik biasa membuka akun. */
document.addEventListener('pointerdown', e => {
  const el = e.target.closest('.acc');
  if (!el || e.button !== 0 || e.target.closest('.switch')) return;
  drag = { el, y: e.clientY, moved: false, pointer: e.pointerId };
  el.setPointerCapture(e.pointerId);
});
document.addEventListener('pointermove', e => {
  if (!drag) return;
  const { el } = drag;
  if (!drag.moved) {
    if (Math.abs(e.clientY - drag.y) < 6 || query) return;
    drag.moved = true;
    el.classList.add('drag');
  }
  let dy = e.clientY - drag.y;
  const swap = (other, before) => {
    const top = el.offsetTop;
    if (before) other.before(el); else other.after(el);
    drag.y += el.offsetTop - top;
    dy = e.clientY - drag.y;
    el.setPointerCapture(drag.pointer);
  };
  const prev = el.previousElementSibling, next = el.nextElementSibling;
  if (next && dy > next.offsetHeight / 2) swap(next, false);
  else if (prev && dy < -prev.offsetHeight / 2) swap(prev, true);
  el.style.transform = `translateY(${dy}px)`;
});
function endDrag() {
  if (!drag) return;
  const { el, moved } = drag;
  drag = null;
  if (!moved) { pick(el.dataset.id); return; }
  const ids = [...document.querySelectorAll('.acc')].map(x => x.dataset.id);
  S.accounts.sort((a, b) => ids.indexOf(a.id) - ids.indexOf(b.id));
  send({ type: 'reorder', ids });
  render();
}
document.addEventListener('pointerup', endDrag);
document.addEventListener('pointercancel', endDrag);
let wasMini;
addEventListener('resize', () => {
  if (S && !S.setup && !modal && isMini() !== wasMini) { wasMini = isMini(); render(); }
  layout();
});


host.addEventListener('message', ({ data: m }) => {
  if (m.type === 'state') {
    S = m;
    S.accounts = S.accounts || [];
    // Jangan menimpa kotak isian yang sedang dipakai di layar awal
    if (!(S.setup && $('#dir'))) render();
  } else if (m.type === 'folder') {
    const d = $('#dir'); if (d) d.value = m.path;
  } else if (m.type === 'select') {
    pick(m.id);
  } else if (m.type === 'key') {
    if (!S || S.setup || modal) return;
    if (m.key === 'k') { if (S.settings.mini) send({ type: 'setting', mini: false }); setTimeout(() => $('#search')?.focus(), 80); }
    else { const a = S.accounts[+m.key - 1]; if (a) pick(a.id); }
  } else if (m.type === 'toast') {
    const t = $('#toast');
    t.textContent = m.text;
    t.hidden = false;
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => t.hidden = true, 4000);
  }
});
send({ type: 'ready' });
