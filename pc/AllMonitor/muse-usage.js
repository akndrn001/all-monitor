// Sama dengan pembaca kuota di versi Android (MuseWebViewManager.kt).
(function() {
  if (!location.hostname || location.hostname.indexOf('muse.ai') === -1) return;

  if (!window.__museVisibilityPatched) {
    window.__museVisibilityPatched = true;
    try {
      Object.defineProperty(document, 'hidden', { configurable: true, get: function() { return false; } });
      Object.defineProperty(document, 'visibilityState', { configurable: true, get: function() { return 'visible'; } });
    } catch (e) {}
  }

  if (!window.__museClosePatched) {
    window.__museClosePatched = true;
    try {
      var origWinClose = typeof window.close === 'function' ? window.close.bind(window) : null;
      window.close = function() {
        try {
          if (window.MuseContainerBridge && window.MuseContainerBridge.onConnectorComplete) {
            window.MuseContainerBridge.onConnectorComplete('close');
            return;
          }
        } catch (e) {}
        if (origWinClose) {
          try { origWinClose(); } catch (e) {}
        }
      };
    } catch (e) {}
  }


  if (!window.__museUrlTrackerInstalled) {
    window.__museUrlTrackerInstalled = true;
    var notifyUrl = function() {
      try {
        if (window.MuseContainerBridge && window.MuseContainerBridge.onUrlChanged) {
          window.MuseContainerBridge.onUrlChanged(String(location.href || ''));
        }
      } catch (e) {}
    };
    var origPush = history.pushState;
    var origReplace = history.replaceState;
    if (origPush) {
      history.pushState = function() {
        var r = origPush.apply(this, arguments);
        notifyUrl();
        return r;
      };
    }
    if (origReplace) {
      history.replaceState = function() {
        var r = origReplace.apply(this, arguments);
        notifyUrl();
        return r;
      };
    }
    window.addEventListener('popstate', notifyUrl);
    notifyUrl();
  }

  var FALLBACK_SUB_ACTION_ID = '406cd44441421b58cea8309747129141947de9f499';

  function parseSubscriptionObject(sub) {
    if (!sub || typeof sub !== 'object') return null;
    var usage = sub.usage || {};
    var weeklyPct = typeof usage.percentUsed === 'number' ? Math.round(usage.percentUsed) : null;
    if (weeklyPct === null && typeof sub.usageRowValueLabel === 'string') {
      var wm = sub.usageRowValueLabel.match(/(\d{1,3})\s*%/);
      if (wm) weeklyPct = parseInt(wm[1], 10);
    }

    var resetText = '';
    if (typeof sub.statusSubtitle === 'string' && sub.statusSubtitle.trim()) {
      resetText = sub.statusSubtitle
        .replace(/^weekly\s+limit\s+resets?(?:\s+on)?\s+/i, '')
        .replace(/^resets?(?:\s+on)?\s+/i, '')
        .trim();
    } else if (typeof usage.resetsAt === 'number' && usage.resetsAt > 0) {
      try {
        var d = new Date(usage.resetsAt * 1000);
        resetText = d.toLocaleDateString('en-US', { month: 'short', day: 'numeric' });
      } catch (e) {}
    }

    var planName = '';
    if (typeof sub.usageRowLabel === 'string' && sub.usageRowLabel.trim()) {
      planName = sub.usageRowLabel.trim();
    } else if (sub.tier && typeof sub.tier.name === 'string') {
      planName = sub.tier.name.trim();
    }

    var addPct = null;
    var addLeft = '';
    if (typeof sub.topupRowValueLabel === 'string' && sub.topupRowValueLabel.trim()) {
      var am = sub.topupRowValueLabel.match(/(\d{1,3})\s*%\s*(?:used|terpakai|digunakan)(?:\s*\(([^)]+)\))?/i);
      if (am) {
        addPct = parseInt(am[1], 10);
        if (am[2]) addLeft = am[2].trim();
      } else {
        addLeft = sub.topupRowValueLabel.trim();
      }
    }
    if (addPct === null && typeof sub.topupTotal === 'number' && sub.topupTotal > 0 && typeof sub.topupBalance === 'number') {
      addPct = Math.max(0, Math.min(100, Math.round((1 - (sub.topupBalance / sub.topupTotal)) * 100)));
    }
    var addPermanent = !!(
      (typeof sub.topupTotal === 'number' && sub.topupTotal > 0) ||
      (typeof sub.topupBalance === 'number' && sub.topupBalance > 0) ||
      (typeof sub.topupRowLabel === 'string' && sub.topupRowLabel.trim())
    );

    if (weeklyPct === null && addPct === null) return null;
    return {
      planName: planName,
      weeklyUsedPercent: weeklyPct,
      weeklyResetText: resetText,
      additionalUsedPercent: addPct,
      additionalLeftText: addLeft,
      additionalPermanent: addPermanent
    };
  }

  function parseRscText(text) {
    if (!text || text.indexOf('"subscription"') === -1) return null;
    var lines = text.split(/\r?\n/);
    for (var i = 0; i < lines.length; i++) {
      var line = lines[i].trim();
      var colonIdx = line.indexOf(':');
      var jsonPart = colonIdx > 0 && colonIdx <= 4 ? line.slice(colonIdx + 1) : line;
      if (jsonPart.charAt(0) !== '{') continue;
      try {
        var parsed = JSON.parse(jsonPart);
        if (parsed && parsed.subscription) {
          return parseSubscriptionObject(parsed.subscription);
        }
      } catch (e) {}
    }
    return null;
  }

  function extractDomUsage() {
    var body = document.body;
    if (!body) return null;
    var rawText = body.innerText || '';
    if (!rawText || (!/%\s*(used|terpakai|digunakan)|weekly limit|batas mingguan/i.test(rawText))) {
      return null;
    }

    var lines = rawText.split(/\r?\n/).map(function(s) { return s.trim(); }).filter(Boolean);
    var usageIdx = -1;
    for (var i = 0; i < lines.length; i++) {
      if (/^usage$/i.test(lines[i])) {
        usageIdx = i;
        break;
      }
    }

    var slice = usageIdx >= 0 ? lines.slice(usageIdx + 1, usageIdx + 24) : lines;
    var endIdx = slice.length;
    for (var j = 0; j < slice.length; j++) {
      if (/^(language|appearance|meta account|redeem invite code)$/i.test(slice[j])) {
        endIdx = j;
        break;
      }
    }
    var block = slice.slice(0, endIdx);
    var addIdx = -1;
    for (var k = 0; k < block.length; k++) {
      if (/additional\s+tokens/i.test(block[k])) {
        addIdx = k;
        break;
      }
    }

    var weeklyLines = addIdx >= 0 ? block.slice(0, addIdx) : block;
    var addLines = addIdx >= 0 ? block.slice(addIdx) : [];

    var weeklyText = weeklyLines.join('\n');
    var addText = addLines.join('\n');

    var weeklyPctMatch = weeklyText.match(/(\d{1,3})\s*%\s*(?:used|terpakai|digunakan)/i);
    var weeklyResetMatch = weeklyText.match(/weekly\s+limit\s+resets?(?:\s+on)?\s+([^\n]+)/i);
    var planName = '';
    for (var p = 0; p < weeklyLines.length; p++) {
      var line = weeklyLines[p];
      if (/%|\bweekly\b|\bupgrade\b|\bnever expires\b/i.test(line)) continue;
      if (line.length >= 2 && line.length <= 36) {
        planName = line;
        break;
      }
    }

    var addPctMatch = addText.match(/(\d{1,3})\s*%\s*(?:used|terpakai|digunakan)(?:\s*\(([^)]+)\))?/i);
    var addLeftMatch = addText.match(/\(([^)]*(?:left|tokens)[^)]*)\)/i);
    var addPermanent = /never\s+expires/i.test(addText);

    var weeklyPct = weeklyPctMatch ? parseInt(weeklyPctMatch[1], 10) : null;
    var addPct = addPctMatch ? parseInt(addPctMatch[1], 10) : null;
    if (weeklyPct === null && addPct === null) return null;

    return {
      planName: planName,
      weeklyUsedPercent: weeklyPct,
      weeklyResetText: weeklyResetMatch ? weeklyResetMatch[1].trim() : '',
      additionalUsedPercent: addPct,
      additionalLeftText: addPctMatch && addPctMatch[2]
        ? addPctMatch[2].trim()
        : (addLeftMatch ? addLeftMatch[1].trim() : ''),
      additionalPermanent: addPermanent
    };
  }

  function emitQuota(parsed, isManual) {
    if (!parsed) return false;
    var key = JSON.stringify(parsed);
    if (isManual || window.__museLastUsagePayload !== key) {
      window.__museLastUsagePayload = key;
      if (window.MuseContainerBridge && window.MuseContainerBridge.onUsageParsed) {
        window.MuseContainerBridge.onUsageParsed(key, !!isManual);
      }
    }
    return true;
  }

  async function resolveSubscriptionActionId() {
    if (window.__museSubActionId) return window.__museSubActionId;
    try {
      var scripts = document.querySelectorAll('script[src*="/_next/static/"]');
      for (var i = 0; i < scripts.length; i++) {
        var src = scripts[i].src;
        if (!src) continue;
        try {
          var res = await window.__museRawFetch(src, { cache: 'force-cache' });
          var txt = await res.text();
          var m = txt.match(/["']([0-9a-f]{40,42})["'][^;\n]{0,120}"fetchSubscriptionAction"/);
          if (m && m[1]) {
            window.__museSubActionId = m[1];
            return m[1];
          }
        } catch (e) {}
      }
    } catch (e) {}
    return FALLBACK_SUB_ACTION_ID;
  }

  async function fetchQuotaDirect(isManual) {
    // Tombol Sinkron menunggu pembacaan otomatis selesai, bukan langsung dianggap gagal
    for (var w = 0; isManual && window.__museQuotaFetching && w < 60; w++) {
      await new Promise(function(done) { setTimeout(done, 300); });
    }
    if (window.__museQuotaFetching) {
      window.__museSyncReason = 'pembacaan lain masih berjalan';
      return false;
    }
    window.__museQuotaFetching = true;
    try {
      var actionId = await resolveSubscriptionActionId();
      var endpoints = [location.pathname || '/', '/'];
      for (var ei = 0; ei < endpoints.length; ei++) {
        var res = await window.__museRawFetch(endpoints[ei], {
          method: 'POST',
          credentials: 'include',
          headers: {
            'Accept': 'text/x-component',
            'Content-Type': 'text/plain;charset=UTF-8',
            'Next-Action': actionId
          },
          body: JSON.stringify([{ includeAgreement: false }])
        });
        window.__museSyncReason = res ? 'server menjawab ' + res.status : 'tidak ada jawaban server';
        if (res && res.ok) {
          window.__museSyncReason = 'data kuota tidak ada di jawaban server';
          var txt = await res.text();
          var parsed = parseRscText(txt);
          if (parsed) {
            return emitQuota(parsed, isManual);
          }
        }
      }
    } catch (e) {
      window.__museSyncReason = 'permintaan gagal';
    } finally {
      window.__museQuotaFetching = false;
    }
    return false;
  }

  window.__museSyncUsageNow = async function(isManual) {
    var ok = await fetchQuotaDirect(isManual);
    if (!ok) {
      var domParsed = extractDomUsage();
      ok = emitQuota(domParsed, isManual);
    }
    if (!ok && isManual && window.MuseContainerBridge && window.MuseContainerBridge.onSyncFailed) {
      window.MuseContainerBridge.onSyncFailed();
    }
    return ok;
  };

  if (!window.__museRawFetch) {
    window.__museRawFetch = window.fetch.bind(window);
    window.fetch = async function() {
      var args = arguments;
      var url = typeof args[0] === 'string' ? args[0] : (args[0] && args[0].url) || '';
      var res = await window.__museRawFetch.apply(window, args);
      try {
        if (url && url.indexOf('/api/session') !== -1) {
          var sClone = res.clone();
          sClone.json().then(function(sData) {
            if (window.MuseContainerBridge && window.MuseContainerBridge.onSessionStatus) {
              window.MuseContainerBridge.onSessionStatus(
                sData && (sData.vm_state || sData.status) ? String(sData.vm_state || sData.status) : '',
                sData && sData.vm_name ? String(sData.vm_name) : '',
                res.status === 401
              );
            }
          }).catch(function() {
            if (res.status === 401 && window.MuseContainerBridge && window.MuseContainerBridge.onSessionStatus) {
              window.MuseContainerBridge.onSessionStatus('', '', true);
            }
          });
        } else if (res.status === 401 && url && url.indexOf('muse.ai') !== -1) {
          if (window.MuseContainerBridge && window.MuseContainerBridge.onSessionStatus) {
            window.MuseContainerBridge.onSessionStatus('', '', true);
          }
        }
        if (url && (url === '/' || url.indexOf('muse.ai/') !== -1) && url.indexOf('/api/falco') === -1) {
          var clone = res.clone();
          clone.text().then(function(txt) {
            var subParsed = parseRscText(txt);
            if (subParsed) {
              emitQuota(subParsed, false);
            } else if (/\/api\/hatch\/.*(chat|message|run|agent|stream)/i.test(url)) {
              if (window.__musePostChatTimer) clearTimeout(window.__musePostChatTimer);
              window.__musePostChatTimer = setTimeout(function() {
                window.__museSyncUsageNow(false);
              }, 2200);
            }
          }).catch(function() {});
        }
      } catch (e) {}
      return res;
    };
  }

  if (!window.__museUsageObserverInstalled) {
    window.__museUsageObserverInstalled = true;
    var timer = null;
    var observer = new MutationObserver(function() {
      if (timer) clearTimeout(timer);
      timer = setTimeout(function() {
        var domParsed = extractDomUsage();
        if (domParsed) emitQuota(domParsed, false);
      }, 500);
    });
    if (document.body) {
      observer.observe(document.body, { childList: true, subtree: true, characterData: true });
    }
  }

  if (!window.__museExtendedObserversInstalled) {
    window.__museExtendedObserversInstalled = true;
    window.__musePageSettled = false;
    window.__museInBackground = false;
    window.__museBgBaselineText = '';
    window.__museBgLastEmittedText = '';
    window.__museBgPollTimer = null;
    window.__museLastAssistantCount = 0;
    window.__museLastAssistantText = '';
    window.__musePendingPreview = '';
    window.__museReplyDebounce = null;
    window.__museLastIdentity = '';
    window.__museLastApprovals = -1;
    window.__museLastTasksJson = '';

    function queryAssistantNodes() {
      var primary = document.querySelectorAll(
        '[data-message-item][data-message-role="assistant"], ' +
        '[data-message-author-role="assistant"], ' +
        '[data-testid*="assistant-message" i], ' +
        '[aria-label*="Assistant message" i], ' +
        '[data-role="assistant"]'
      );
      if (primary && primary.length > 0) return primary;
      return document.querySelectorAll('main [class*="prose"], main article');
    }

    function extractCleanText(el) {
      if (!el) return '';
      return String(el.innerText || el.textContent || '').replace(/\s+/g, ' ').trim();
    }

    function getReadableBodyText() {
      try {
        var root = document.querySelector('main') || document.body;
        if (!root) return '';
        var raw = String(root.innerText || '').replace(/\b\d{1,2}:\d{2}(?::\d{2})?\b/g, '').replace(/\s+/g, ' ').trim();
        return raw;
      } catch (e) {
        return '';
      }
    }

    function checkBackgroundBodyDelta() {
      try {
        if (!window.__museInBackground || !window.__museBgReady || !window.__musePageSettled) return;
        // When structured assistant message nodes exist, rely strictly on detectIncomingAssistant()
        // so UI banners, hydration, status text, or modals never trigger false unread badges.
        var structuredNodes = queryAssistantNodes();
        if (structuredNodes && structuredNodes.length > 0) return;
        var nowText = getReadableBodyText();
        if (!nowText) return;
        if (!window.__museBgBaselineText || window.__museBgBaselineText.length < 20) {
          window.__museBgBaselineText = nowText;
          window.__museBgLastEmittedText = nowText.slice(-140);
          return;
        }
        // Only trigger when genuinely new reply text is added (length grows by >= 20 chars)
        var grew = nowText.length - window.__museBgBaselineText.length >= 20;
        var tailNow = nowText.slice(-140);
        if (grew && tailNow !== window.__museBgLastEmittedText) {
          window.__museBgBaselineText = nowText;
          window.__museBgLastEmittedText = tailNow;
          if (window.MuseContainerBridge && window.MuseContainerBridge.onIncomingMessage) {
            window.MuseContainerBridge.onIncomingMessage(tailNow);
          }
        }
      } catch (e) {}
    }

    window.__museResetUnreadBaseline = function() {
      try {
        if (window.__museReplyDebounce) {
          clearTimeout(window.__museReplyDebounce);
          window.__museReplyDebounce = null;
        }
        var msgs = queryAssistantNodes();
        window.__museLastAssistantCount = msgs.length;
        window.__museLastAssistantText = msgs.length > 0 ? extractCleanText(msgs[msgs.length - 1]) : '';
        window.__museBgBaselineText = getReadableBodyText();
        window.__museBgLastEmittedText = window.__museBgBaselineText.slice(-140);
      } catch (e) {}
    };

    window.__museSetBackground = function(inBg) {
      window.__museInBackground = !!inBg;
      window.__museBgReady = false;
      if (window.__museBgPollTimer) {
        clearInterval(window.__museBgPollTimer);
        window.__museBgPollTimer = null;
      }
      if (window.__museBgArmTimer) {
        clearTimeout(window.__museBgArmTimer);
        window.__museBgArmTimer = null;
      }
      if (window.__museReplyDebounce) {
        clearTimeout(window.__museReplyDebounce);
        window.__museReplyDebounce = null;
      }
      if (window.__museInBackground) {
        // Snapshot baseline immediately and re-snapshot after settle so hydration/transitions are ignored
        window.__museResetUnreadBaseline();
        window.__museBgArmTimer = setTimeout(function() {
          if (!window.__museInBackground) return;
          window.__museResetUnreadBaseline();
          window.__museBgReady = true;
          window.__museBgPollTimer = setInterval(checkBackgroundBodyDelta, 1500);
        }, 1200);
      } else {
        window.__museBgBaselineText = '';
        window.__museBgLastEmittedText = '';
        var msgs = queryAssistantNodes();
        window.__museLastAssistantCount = msgs.length;
        window.__museLastAssistantText = msgs.length > 0 ? extractCleanText(msgs[msgs.length - 1]) : '';
      }
    };

    function probeSessionOnce() {
      try {
        if (window.__museSessionProbed) return;
        window.__museSessionProbed = true;
        window.__museRawFetch('/api/session', { credentials: 'include' }).then(function(r) {
          if (!r.ok) {
            if (r.status === 401 && window.MuseContainerBridge && window.MuseContainerBridge.onSessionStatus) {
              window.MuseContainerBridge.onSessionStatus('', '', true);
            }
            return null;
          }
          return r.json();
        }).then(function(sData) {
          if (sData && window.MuseContainerBridge && window.MuseContainerBridge.onSessionStatus) {
            var st = sData.vm_state || sData.status || (sData.vm && sData.vm.state) || '';
            var nm = sData.vm_name || (sData.vm && sData.vm.name) || '';
            if (st || nm) {
              window.MuseContainerBridge.onSessionStatus(String(st), String(nm), false);
            }
          }
        }).catch(function() {});
      } catch (e) {}
    }

    function detectIdentity() {
      try {
        var t = document.title || '';
        var m = t.match(/Chat\s*[—\-]\s*(.+)$/i);
        var name = m && m[1] ? m[1].trim() : '';
        if (!name) {
          var idEl = document.querySelector('[data-testid="hatch-status-panel-sliding-surface"] [data-testid*="identity"], header [data-testid*="user"]');
          if (idEl && idEl.textContent) name = idEl.textContent.trim().split('\n')[0].trim();
        }
        if (name && name !== window.__museLastIdentity && window.MuseContainerBridge && window.MuseContainerBridge.onIdentityDetected) {
          window.__museLastIdentity = name;
          window.MuseContainerBridge.onIdentityDetected(name);
        }
      } catch (e) {}
    }

    function detectPanelState() {
      try {
        var panel = document.querySelector('[data-testid="hatch-status-panel-sliding-surface"]');
        if (!panel) return;
        var text = panel.innerText || '';
        var apprMatch = text.match(/Approvals?\s*\(?(\d+)\)?/i);
        var apprCount = apprMatch ? parseInt(apprMatch[1], 10) : 0;
        if (apprCount !== window.__museLastApprovals && window.MuseContainerBridge && window.MuseContainerBridge.onApprovalsUpdated) {
          window.__museLastApprovals = apprCount;
          window.MuseContainerBridge.onApprovalsUpdated(apprCount);
        }
        var tasks = [];
        var headings = panel.querySelectorAll('h3');
        for (var i = 0; i < headings.length; i++) {
          var ht = (headings[i].textContent || '').trim();
          if (/scheduled tasks?/i.test(ht)) {
            tasks.push(ht);
            var nextEl = headings[i].nextElementSibling;
            if (nextEl) {
              var items = nextEl.querySelectorAll('li, [role="listitem"], p');
              for (var j = 0; j < items.length && tasks.length < 6; j++) {
                var it = (items[j].textContent || '').trim();
                if (it) tasks.push(it);
              }
            }
          }
        }
        var tJson = JSON.stringify(tasks);
        if (tJson !== window.__museLastTasksJson && window.MuseContainerBridge && window.MuseContainerBridge.onScheduledTasksUpdated) {
          window.__museLastTasksJson = tJson;
          window.MuseContainerBridge.onScheduledTasksUpdated(tJson);
        }
      } catch (e) {}
    }

    function detectIncomingAssistant() {
      try {
        if (!window.__museInBackground) return;
        var msgs = queryAssistantNodes();
        var count = msgs.length;
        var last = count > 0 ? msgs[count - 1] : null;
        var lastText = extractCleanText(last);

        if (!window.__musePageSettled) {
          window.__museLastAssistantCount = count;
          window.__museLastAssistantText = lastText;
          return;
        }

        var countIncreased = count > window.__museLastAssistantCount;
        var textChangedSignificantly = count > 0 &&
          lastText.length >= 6 &&
          lastText !== window.__museLastAssistantText &&
          (lastText.length - window.__museLastAssistantText.length >= 6 || countIncreased);

        if (countIncreased || textChangedSignificantly) {
          window.__museLastAssistantCount = count;
          window.__musePendingPreview = lastText.slice(0, 140) || 'Pesan baru dari Muse';
          if (window.__museReplyDebounce) clearTimeout(window.__museReplyDebounce);
          window.__museReplyDebounce = setTimeout(function() {
            var latestMsgs = queryAssistantNodes();
            var latestEl = latestMsgs.length > 0 ? latestMsgs[latestMsgs.length - 1] : null;
            var finalText = extractCleanText(latestEl) || window.__musePendingPreview;
            if (finalText && finalText !== window.__museLastAssistantText) {
              window.__museLastAssistantText = finalText;
              if (window.MuseContainerBridge && window.MuseContainerBridge.onIncomingMessage) {
                window.MuseContainerBridge.onIncomingMessage(finalText.slice(0, 140));
              }
            }
          }, 1400);
        }
      } catch (e) {}
    }

    if (window.Notification && !window.__museNotifHooked) {
      window.__museNotifHooked = true;
      var OrigNotif = window.Notification;
      window.Notification = function(title, opts) {
        try {
          var body = (opts && opts.body) ? String(opts.body) : String(title || '');
          if (window.MuseContainerBridge && window.MuseContainerBridge.onIncomingMessage) {
            window.MuseContainerBridge.onIncomingMessage(body.slice(0, 140));
          }
        } catch (e) {}
        return new OrigNotif(title, opts);
      };
      window.Notification.permission = OrigNotif.permission;
      window.Notification.requestPermission = OrigNotif.requestPermission ? OrigNotif.requestPermission.bind(OrigNotif) : undefined;
    }

    function detectConnectorComplete() {
      try {
        if (window.__museConnectorReturnScheduled) return;
        if (document.querySelector('textarea, [contenteditable="true"]')) return;
        var bodyText = String((document.body && document.body.innerText) || '').replace(/\s+/g, ' ').trim();
        if (!bodyText || bodyText.length > 420) return;
        var lower = bodyText.toLowerCase();
        var isConnectedId = lower.indexOf('terhubung') !== -1 && (
          lower.indexOf('aplikasi terhubung') !== -1 ||
          lower.indexOf('meminta muse') !== -1 ||
          lower.indexOf('tutup jendela') !== -1 ||
          lower.indexOf('tutup tab') !== -1
        );
        var isConnectedEn = lower.indexOf('connected') !== -1 && (
          lower.indexOf('connected apps') !== -1 ||
          lower.indexOf('ask muse') !== -1 ||
          lower.indexOf('close this window') !== -1 ||
          lower.indexOf('close this tab') !== -1
        );
        if (isConnectedId || isConnectedEn) {
          window.__museConnectorReturnScheduled = true;
          setTimeout(function() {
            if (!document.querySelector('textarea, [contenteditable="true"]') &&
                window.MuseContainerBridge && window.MuseContainerBridge.onConnectorComplete) {
              window.MuseContainerBridge.onConnectorComplete('connected');
            }
          }, 1800);
        }
      } catch (e) {}
    }

    detectConnectorComplete();

    setTimeout(function() {
      window.__musePageSettled = true;
      detectIdentity();
      detectPanelState();
      detectConnectorComplete();
      probeSessionOnce();
      window.__museResetUnreadBaseline();
    }, 3200);

    var extTimer = null;
    var extObserver = new MutationObserver(function() {
      if (extTimer) clearTimeout(extTimer);
      extTimer = setTimeout(function() {
        detectIdentity();
        detectPanelState();
        detectConnectorComplete();
        detectIncomingAssistant();
        checkBackgroundBodyDelta();
      }, 600);
    });
    if (document.body) {
      extObserver.observe(document.body, { childList: true, subtree: true, characterData: true });
    }
  }

  // Auto-sync once shortly after page load without needing to open General
  if (!window.__museInitialSyncScheduled) {
    window.__museInitialSyncScheduled = true;
    setTimeout(function() {
      window.__museSyncUsageNow(false);
    }, 1400);
  }
})();

