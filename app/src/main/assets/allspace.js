// Jembatan All Space: mengetik pesan ke halaman chat dan membaca balasannya.
(function () {
  if (window.__space) return;
  var SELECTORS = {
    chatgpt: '[data-message-author-role="assistant"]',
    claude: '.font-claude-response, .font-claude-message',
    gemini: 'model-response message-content, model-response',
    deepseek: '.ds-markdown',
    perplexity: '[id^="markdown-content"]',
    grok: '.response-content-markdown',
    copilot: '[data-content="ai-message"]',
    qwen: '.qwen-markdown'
  };
  var GENERIC = '[data-message-author-role="assistant"], [data-message-role="assistant"], [data-role="assistant"], ' +
    '[data-testid*="assistant-message" i], .markdown, .prose, [class*="markdown"]';

  function visible(el) {
    var r = el.getBoundingClientRect();
    return r.width >= 40 && r.height >= 12;
  }
  function composer() {
    var all = document.querySelectorAll('textarea, [contenteditable="true"], [contenteditable=""]');
    var best = null, bottom = -Infinity;
    for (var i = 0; i < all.length; i++) {
      var el = all[i];
      if (el.disabled || el.readOnly || !visible(el)) continue;
      var b = el.getBoundingClientRect().bottom;
      if (b >= bottom) { best = el; bottom = b; }
    }
    return best;
  }
  function valueOf(el) {
    return el ? String(el.tagName === 'TEXTAREA' ? el.value : el.innerText || '').trim() : '';
  }
  function norm(s) { return String(s || '').replace(/\s+/g, ' ').trim(); }

  function replies(platform, sent) {
    var list = [];
    if (SELECTORS[platform]) list = document.querySelectorAll(SELECTORS[platform]);
    if (!list.length) list = document.querySelectorAll(GENERIC);
    var input = composer(), mine = norm(sent), out = [], kept = [];
    for (var i = 0; i < list.length; i++) {
      var el = list[i];
      if (input && (el === input || el.contains(input) || input.contains(el))) continue;
      if (kept.some(function (k) { return k.contains(el); })) continue;
      var t = String(el.innerText || '').trim();
      if (!t) continue;
      var n = norm(t);
      // Lewati gema pesan kita sendiri
      if (mine && n.indexOf(mine) >= 0 && n.length <= mine.length + 24) continue;
      kept.push(el);
      out.push(t);
    }
    return out;
  }
  function busy() {
    var el = document.querySelectorAll(
      'button[aria-label*="stop" i], button[aria-label*="hentikan" i], button[data-testid*="stop" i], ' +
      '[data-is-streaming="true"], [data-streaming="true"], .result-streaming');
    for (var i = 0; i < el.length; i++) {
      var r = el[i].getBoundingClientRect();
      if (r.width > 0 && r.height > 0) return true;
    }
    return false;
  }
  function usable(btn) {
    if (!btn || btn.disabled || btn.getAttribute('aria-disabled') === 'true') return false;
    var r = btn.getBoundingClientRect();
    return r.width > 12 && r.height > 12;
  }
  function sendButton(input) {
    var direct = ['button[data-testid*="send" i]', 'button[aria-label*="send" i]', 'button[aria-label*="kirim" i]',
      'button[aria-label*="submit" i]', 'button[type="submit"]'];
    var scope = input;
    // Cari dari sekitar kolom ketik dulu supaya tidak menekan tombol lain di halaman
    for (var up = 0; up < 6 && scope && scope.parentElement; up++) {
      scope = scope.parentElement;
      for (var i = 0; i < direct.length; i++) {
        var found = scope.querySelectorAll(direct[i]);
        for (var j = found.length - 1; j >= 0; j--) if (usable(found[j])) return found[j];
      }
    }
    return null;
  }

  var staged = [];
  function accepts(input, file) {
    var rule = (input.getAttribute('accept') || '').trim().toLowerCase();
    if (!rule) return true;
    var name = file.name.toLowerCase(), type = file.type.toLowerCase();
    return rule.split(',').some(function (r) {
      r = r.trim();
      if (r.charAt(0) === '.') return name.slice(-r.length) === r;
      if (r.slice(-2) === '/*') return type.indexOf(r.slice(0, -1)) === 0;
      return r === '*/*' || r === type;
    });
  }
  function fileInput(input, files) {
    var scope = input;
    for (var up = 0; up < 8 && scope; up++, scope = scope.parentElement) {
      var found = scope.querySelectorAll('input[type="file"]');
      for (var i = found.length - 1; i >= 0; i--) {
        var el = found[i];
        if (el.disabled || (files.length > 1 && !el.multiple)) continue;
        if (files.every(function (f) { return accepts(el, f); })) return el;
      }
    }
    return null;
  }

  window.__space = {
    begin: function (reset, name, type) {
      if (reset) staged = [];
      staged.push({ name: name, type: type, parts: [] });
      return JSON.stringify({ ok: true });
    },
    chunk: function (b64) {
      if (!staged.length) return JSON.stringify({ ok: false });
      var bin = atob(b64), bytes = new Uint8Array(bin.length);
      for (var i = 0; i < bin.length; i++) bytes[i] = bin.charCodeAt(i);
      staged[staged.length - 1].parts.push(bytes);
      return JSON.stringify({ ok: true });
    },
    // Pasang file ke halaman: kolom unggah, kalau tidak ada lewat tempel atau seret
    attach: function () {
      var el = composer();
      if (!el || !staged.length) return JSON.stringify({ ok: false });
      var dt = new DataTransfer();
      staged.forEach(function (s) { dt.items.add(new File(s.parts, s.name, { type: s.type })); });
      staged = [];
      var files = Array.prototype.slice.call(dt.files);
      var target = fileInput(el, files);
      if (target) {
        target.files = dt.files;
        target.dispatchEvent(new Event('input', { bubbles: true }));
        target.dispatchEvent(new Event('change', { bubbles: true }));
        return JSON.stringify({ ok: true, via: 'input' });
      }
      el.focus();
      // dispatchEvent bernilai false kalau halaman menangani kejadiannya
      if (!el.dispatchEvent(new ClipboardEvent('paste', { bubbles: true, cancelable: true, clipboardData: dt }))) {
        return JSON.stringify({ ok: true, via: 'paste' });
      }
      var drop = null;
      ['dragenter', 'dragover', 'drop'].forEach(function (type) {
        var ev = new DragEvent(type, { bubbles: true, cancelable: true, dataTransfer: dt });
        var free = el.dispatchEvent(ev);
        if (type === 'drop') drop = !free;
      });
      return JSON.stringify({ ok: drop === true, via: 'drop' });
    },
    state: function (platform, sent) {
      var input = composer(), r = replies(platform, sent);
      return JSON.stringify({
        ready: !!input, pending: valueOf(input), busy: busy(),
        count: r.length, last: r.length ? r[r.length - 1] : ''
      });
    },
    fill: function (text) {
      var el = composer();
      if (!el) return JSON.stringify({ ok: false });
      el.focus();
      if (el.tagName === 'TEXTAREA') {
        var setter = Object.getOwnPropertyDescriptor(HTMLTextAreaElement.prototype, 'value').set;
        setter.call(el, text);
        el.dispatchEvent(new Event('input', { bubbles: true }));
      } else {
        var range = document.createRange();
        range.selectNodeContents(el);
        var sel = window.getSelection();
        sel.removeAllRanges();
        sel.addRange(range);
        if (!document.execCommand('insertText', false, text) || !valueOf(el)) {
          el.textContent = text;
          el.dispatchEvent(new InputEvent('input', { bubbles: true, inputType: 'insertText', data: text }));
        }
      }
      return JSON.stringify({ ok: !!valueOf(el) });
    },
    submit: function (useEnter) {
      var el = composer();
      if (!el) return JSON.stringify({ ok: false });
      var btn = useEnter ? null : sendButton(el);
      if (btn) { btn.click(); return JSON.stringify({ ok: true }); }
      ['keydown', 'keypress', 'keyup'].forEach(function (type) {
        el.dispatchEvent(new KeyboardEvent(type, { key: 'Enter', code: 'Enter', keyCode: 13, which: 13, bubbles: true, cancelable: true }));
      });
      return JSON.stringify({ ok: true });
    }
  };
})();
