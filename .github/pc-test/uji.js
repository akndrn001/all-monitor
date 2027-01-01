// Uji di Windows: jalankan aplikasi, klik lewat DevTools WebView2, ambil foto layar.
const { chromium } = require('playwright-core');
const { spawn, execFileSync } = require('child_process');
const fs = require('fs');
const path = require('path');
const app = path.resolve(process.argv[2]);
const shots = path.resolve('shots');
fs.mkdirSync(shots, { recursive: true });
const sleep = ms => new Promise(r => setTimeout(r, ms));
const shot = name => execFileSync('powershell', ['-NoProfile', '-Command',
  `Add-Type -AssemblyName System.Windows.Forms,System.Drawing; $b=[System.Windows.Forms.Screen]::PrimaryScreen.Bounds; ` +
  `$i=New-Object System.Drawing.Bitmap $b.Width,$b.Height; [System.Drawing.Graphics]::FromImage($i).CopyFromScreen(0,0,0,0,$i.Size); ` +
  `$i.Save('${path.join(shots, name + '.png')}')`]);
const fail = m => { throw new Error(m); };

// Hanya di mesin uji: buka port DevTools WebView2 lewat kebijakan Windows.
for (const hive of ['HKLM', 'HKCU'])
  execFileSync('reg', ['add', `${hive}\\Software\\Policies\\Microsoft\\Edge\\WebView2\\AdditionalBrowserArguments`,
    '/v', 'AllMonitor.exe', '/t', 'REG_SZ', '/d', '--remote-debugging-port=9222', '/f']);

async function start() {
  const child = spawn(path.join(app, 'AllMonitor.exe'), [], {
    env: { ...process.env, WEBVIEW2_ADDITIONAL_BROWSER_ARGUMENTS: '--remote-debugging-port=9222' }
  });
  let browser, page, last = '';
  for (let i = 0; i < 60 && !page; i++) {
    await sleep(1000);
    try {
      browser ??= await chromium.connectOverCDP('http://127.0.0.1:9222');
      page = browser.contexts().flatMap(c => c.pages()).find(p => p.url().startsWith('https://tampilan.allmonitor/'));
    } catch (e) { last = String(e).slice(0, 600); }
  }
  if (!page) {
    shot('gagal');
    console.log('galat sambung:', last);
    try { console.log('target:', await (await fetch('http://127.0.0.1:9222/json')).text()); }
    catch (e) { console.log('port tidak terbuka:', String(e.cause || e)); }
    try {
      console.log(execFileSync('powershell', ['-NoProfile', '-Command',
        'Get-CimInstance Win32_Process -Filter "name=\'msedgewebview2.exe\'" | Select-Object -First 1 -ExpandProperty CommandLine']).toString());
    } catch {}
    fail('tampilan tidak muncul');
  }
  return { child, browser, page };
}
async function stop({ child, browser }) {
  await browser.close().catch(() => {});
  execFileSync('powershell', ['-NoProfile', '-Command', `(Get-Process -Id ${child.pid}).CloseMainWindow() | Out-Null`]);
  await sleep(4000);
  child.kill();
  await sleep(2000);
}
const names = page => page.$$eval('.acc .name', l => l.map(x => x.textContent));

(async () => {
  let s = await start();
  let p = s.page;
  await p.waitForSelector('#dir'); await sleep(1500); shot('1-folder');
  const data = path.join(app, 'Data');
  await p.fill('#dir', data);
  await p.click('[data-do=setup]');
  for (const id of ['muse', 'claude', 'chatgpt']) {
    if (id === 'muse') await p.click(`.welcome [data-p=${id}]`);
    else {
      await p.click('.side [data-do=add]');
      if (id === 'claude') { await sleep(1500); shot('2b-tambah-akun'); }
      await p.click(`.dialog [data-p=${id}]`);
    }
    await sleep(7000);
  }
  shot('2-akun');
  console.log('urutan awal', await names(p));
  const rows = await p.$$('.acc');
  const a = await rows[0].boundingBox(), c = await rows[2].boundingBox();
  await p.mouse.move(a.x + 100, a.y + a.height / 2);
  await p.mouse.down();
  await p.mouse.move(a.x + 100, c.y + c.height - 5, { steps: 25 });
  await sleep(500); shot('3-seret');
  await p.mouse.up();
  await sleep(2000);
  const after = await names(p);
  console.log('setelah seret', after);
  if (after[2] !== 'Muse 1') fail('urutan tidak berubah');
  // Saklar on/off di menu samping
  const sw = '.acc:nth-child(1) .switch';
  await p.click(sw); await sleep(2000);
  if (await p.getAttribute(sw, 'aria-checked') !== 'false') fail('saklar tidak mematikan akun');
  await p.click(sw); await sleep(2000);
  if (await p.getAttribute(sw, 'aria-checked') !== 'true') fail('saklar tidak menyalakan akun');
  await p.click('[data-page=beranda]');
  await sleep(6000); shot('3b-beranda');
  const cards = await p.$$eval('.home-card', l => l.length);
  if (cards !== 3) fail('kartu beranda tidak lengkap');
  const icons = await p.$$eval('.badge img', l => l.map(i => i.complete && i.naturalWidth > 0));
  console.log('ikon termuat', icons.filter(Boolean).length, 'dari', icons.length);
  if (!icons.length || icons.includes(false)) fail('ada ikon yang rusak');
  await p.click('.home-card [data-do=open]');
  await sleep(3000);
  // Perbesar halaman akun dua kali
  const plus = '.pane [data-do=zoom][data-step="1"]', pct = '.pane .pct';
  await sleep(4000);
  await p.click(plus); await sleep(1000);
  await p.click(plus); await sleep(4000);
  const zoomed = await p.textContent(pct);
  console.log('ukuran tampilan', zoomed);
  if (zoomed !== '120%') fail('tombol perbesar tidak jalan');
  shot('3c-diperbesar');
  await p.click('[data-do=split]');
  await sleep(8000); shot('4-terbagi');
  await p.click('[data-do=theme]');
  await p.click('[data-page=monitor]');
  await sleep(4000); shot('5-monitor-gelap');
  await p.click('[data-page=atur]');
  await sleep(1500); shot('6-pengaturan');
  await stop(s);

  s = await start(); p = s.page;
  await p.waitForSelector('.acc'); await sleep(6000);
  const again = await names(p);
  console.log('dibuka ulang', again);
  if (again.join() !== after.join()) fail('urutan tidak tersimpan');
  shot('7-dibuka-ulang');
  // Akun yang tadi diperbesar harus tetap 120% setelah aplikasi dibuka ulang
  const sizes = [];
  for (const row of await p.$$eval('.acc', l => l.map(x => x.dataset.id))) {
    await p.click(`.acc[data-id="${row}"]`);
    await sleep(2000);
    sizes.push(await p.textContent('.pane .pct'));
  }
  console.log('ukuran tersimpan', sizes.join(' '));
  if (!sizes.includes('120%')) fail('ukuran tampilan tidak tersimpan');
  await p.click('.acc');
  await sleep(3000);
  // Hapus akun
  await p.click('.pane [data-do=menu]');
  await p.click('[data-do=askdelete]');
  await p.click('[data-do=delete]');
  await sleep(6000);
  const left = await names(p);
  console.log('setelah hapus', left);
  if (left.length !== 2) fail('akun tidak terhapus');
  shot('8-hapus');
  await stop(s);
  // Layar kecil: jendela tidak boleh melebihi layar dan menu tetap bisa dipakai
  execFileSync('powershell', ['-NoProfile', '-Command', 'Set-DisplayResolution -Width 1366 -Height 768 -Force']);
  await sleep(3000);
  s = await start(); p = s.page;
  await p.waitForSelector('.acc'); await sleep(6000);
  const fit = await p.evaluate(() => ({ w: innerWidth, h: innerHeight, sw: screen.availWidth, sh: screen.availHeight, over: document.documentElement.scrollWidth > innerWidth }));
  console.log('layar kecil', JSON.stringify(fit));
  if (fit.w > fit.sw || fit.h > fit.sh || fit.over) fail('jendela tidak pas di layar kecil');
  shot('9-layar-kecil');
  await p.click('[data-do=mini]');
  await sleep(3000); shot('10-menu-ciut');
  await stop(s);
  console.log('LULUS');
  process.exit(0);
})().catch(e => {
  console.error(e);
  process.exit(1);
});
