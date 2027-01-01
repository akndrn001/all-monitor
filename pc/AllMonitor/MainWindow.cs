using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.IO;
using System.Linq;
using System.Runtime.InteropServices;
using System.Text;
using System.Threading.Tasks;
using System.Web.Script.Serialization;
using System.Windows;
using System.Windows.Controls;
using System.Windows.Input;
using System.Windows.Media.Imaging;
using Microsoft.Web.WebView2.Core;
using Microsoft.Web.WebView2.Wpf;

namespace AllMonitor
{
    /// <summary>
    /// Jendela terdiri dari satu WebView2 "tampilan" (menu, daftar akun, monitor) dan satu WebView2
    /// per akun yang diletakkan tepat di atas area kosong yang dilaporkan tampilan.
    /// </summary>
    public class MainWindow : Window
    {
        const string UiHost = "tampilan.allmonitor";
        static readonly string[] LoginHints = { "login", "log-in", "signin", "sign-in", "signup", "sign-up", "auth", "verify", "onboarding", "/callback" };

        readonly Grid root = new Grid();
        readonly WebView2 shell = new WebView2();
        readonly JavaScriptSerializer json = new JavaScriptSerializer();
        readonly Dictionary<string, WebView2> views = new Dictionary<string, WebView2>();
        readonly Dictionary<string, Task> starting = new Dictionary<string, Task>();
        readonly List<string> recent = new List<string>();
        readonly Dictionary<string, TaskCompletionSource<bool>> quotaWaits = new Dictionary<string, TaskCompletionSource<bool>>();
        HashSet<string> shown = new HashSet<string>();
        List<Pane> panes = new List<Pane>();
        CoreWebView2Environment shellEnv, accountEnv;
        Store store;
        Icons icons;
        long dirBytes, memory;

        static readonly string AppDir = AppDomain.CurrentDomain.BaseDirectory;
        static readonly string ConfigFile = Path.Combine(AppDir, "folder-data.txt");

        class Pane { public string id; public double x, y, w, h; }

        [DllImport("user32.dll")]
        static extern bool SetWindowPos(IntPtr hWnd, IntPtr after, int x, int y, int cx, int cy, uint flags);

        [DllImport("dwmapi.dll")]
        static extern int DwmSetWindowAttribute(IntPtr hWnd, int attribute, ref int value, int size);

        /// <summary>Warna bilah judul ikut tema. Windows lama mengabaikan atribut yang tidak dikenalnya.</summary>
        void ThemeTitleBar(bool dark)
        {
            var handle = new System.Windows.Interop.WindowInteropHelper(this).Handle;
            if (handle == IntPtr.Zero) return;
            var on = dark ? 1 : 0;
            DwmSetWindowAttribute(handle, 20, ref on, 4);          // mode gelap (Windows 10 dan 11)
            var back = dark ? 0x301B12 : 0xFFFFFF;                 // 0x00BBGGRR, sama dengan menu samping
            var text = dark ? 0xFFF2ED : 0x32180C;
            DwmSetWindowAttribute(handle, 35, ref back, 4);        // warna bilah (Windows 11)
            DwmSetWindowAttribute(handle, 36, ref text, 4);        // warna tulisan (Windows 11)
        }

        public MainWindow()
        {
            Title = "All Monitor";
            FitScreen();
            var icon = Process.GetCurrentProcess().MainModule.FileName;
            using (var i = System.Drawing.Icon.ExtractAssociatedIcon(icon))
                Icon = System.Windows.Interop.Imaging.CreateBitmapSourceFromHIcon(i.Handle, Int32Rect.Empty, BitmapSizeOptions.FromEmptyOptions());
            root.Children.Add(shell);
            Content = root;
            Loaded += async (s, e) => await Start();
            Closing += (s, e) => { RememberBounds(); store?.Save(); };
        }

        /// <summary>Ukuran awal mengikuti layar: tidak memenuhi layar besar, penuh di layar kecil.</summary>
        void FitScreen()
        {
            var area = SystemParameters.WorkArea;
            MinWidth = Math.Min(760, area.Width);
            MinHeight = Math.Min(500, area.Height);
            Width = Math.Max(MinWidth, Math.Min(1360, area.Width * 0.84));
            Height = Math.Max(MinHeight, Math.Min(860, area.Height * 0.88));
            Left = area.Left + (area.Width - Width) / 2;
            Top = area.Top + (area.Height - Height) / 2;
            if (area.Width < 1280 || area.Height < 720) WindowState = WindowState.Maximized;
        }

        void RestoreBounds_()
        {
            var s = store?.Saved.settings;
            if (s == null) return;
            var area = SystemParameters.WorkArea;
            // Pakai posisi lama hanya kalau masih muat di layar sekarang (monitor bisa berganti).
            if (s.winW >= MinWidth && s.winH >= MinHeight && s.winW <= area.Width && s.winH <= area.Height &&
                s.winX >= area.Left && s.winY >= area.Top && s.winX + s.winW <= area.Right + 8 && s.winY + s.winH <= area.Bottom + 8)
            {
                Left = s.winX; Top = s.winY; Width = s.winW; Height = s.winH;
                WindowState = s.winMax ? WindowState.Maximized : WindowState.Normal;
            }
            else if (s.winMax) WindowState = WindowState.Maximized;
        }

        void RememberBounds()
        {
            var s = store?.Saved.settings;
            if (s == null) return;
            var b = RestoreBounds;
            if (!b.IsEmpty) { s.winX = b.Left; s.winY = b.Top; s.winW = b.Width; s.winH = b.Height; }
            s.winMax = WindowState == WindowState.Maximized;
        }

        async Task Start()
        {
            try
            {
                LoadStore();
                RestoreBounds_();
                var dark = store?.Saved.settings.dark == true;
                ThemeTitleBar(dark);
                shell.DefaultBackgroundColor = dark ? System.Drawing.Color.FromArgb(11, 18, 34) : System.Drawing.Color.FromArgb(244, 247, 254);
                shellEnv = await CoreWebView2Environment.CreateAsync(null, Path.Combine(AppDir, "cache-tampilan"));
                await shell.EnsureCoreWebView2Async(shellEnv);
            }
            catch (WebView2RuntimeNotFoundException)
            {
                MessageBox.Show("Komputer ini belum punya WebView2. Unduh \"Microsoft Edge WebView2 Runtime\" dari situs Microsoft, lalu buka lagi.", "All Monitor");
                Close();
                return;
            }
            var core = shell.CoreWebView2;
            core.Settings.AreDevToolsEnabled = false;
            core.Settings.AreDefaultContextMenusEnabled = false;
            core.Settings.IsZoomControlEnabled = false;
            core.Settings.AreBrowserAcceleratorKeysEnabled = false;
            core.SetVirtualHostNameToFolderMapping(UiHost, Path.Combine(AppDir, "ui"), CoreWebView2HostResourceAccessKind.Deny);
            core.NavigationStarting += (s, e) => { if (!e.Uri.StartsWith("https://" + UiHost + "/")) e.Cancel = true; };
            core.NewWindowRequested += (s, e) => e.Handled = true;
            core.WebMessageReceived += OnShellMessage;
            core.ProcessFailed += (s, e) =>
            {
                Log.Write("Proses menu berhenti: " + e.ProcessFailedKind);
                if (e.ProcessFailedKind == CoreWebView2ProcessFailedKind.RenderProcessExited) core.Reload();
            };
            shell.PreviewKeyDown += OnKey;
            core.Navigate("https://" + UiHost + "/index.html");
        }

        void LoadStore()
        {
            if (!File.Exists(ConfigFile)) return;
            var dir = File.ReadAllText(ConfigFile, Encoding.UTF8).Trim();
            // Folder relatif (dibuat di dalam folder aplikasi) ikut pindah kalau aplikasinya dipindah.
            try { store = new Store(Path.GetFullPath(Path.Combine(AppDir, dir))); }
            catch (Exception e) { Log.Write("Folder data tidak bisa dibuka: " + e.Message); }
        }

        // ---------------------------------------------------------------- pesan dari tampilan

        async void OnShellMessage(object sender, CoreWebView2WebMessageReceivedEventArgs e)
        {
            if (!e.Source.StartsWith("https://" + UiHost + "/")) return;
            try
            {
                var m = json.Deserialize<Dictionary<string, object>>(e.WebMessageAsJson);
                await Handle(m);
            }
            catch (Exception ex)
            {
                Log.Write(ex.ToString());
                Toast("Gagal: " + ex.Message);
            }
        }

        static string Str(Dictionary<string, object> m, string k) => m.TryGetValue(k, out var v) ? v as string : null;
        Account Find(string id) => store?.Saved.accounts.FirstOrDefault(a => a.id == id);

        async Task Handle(Dictionary<string, object> m)
        {
            var type = Str(m, "type");
            var account = Find(Str(m, "id"));
            switch (type)
            {
                case "ready": PushState(); LoadIcons(); return;
                case "titlebar": ThemeTitleBar((bool)m["dark"]); return;
                case "browse":
                    using (var d = new System.Windows.Forms.FolderBrowserDialog { Description = "Pilih tempat menyimpan data All Monitor" })
                        if (d.ShowDialog() == System.Windows.Forms.DialogResult.OK)
                            Post(new { type = "folder", path = Path.Combine(d.SelectedPath, "AllMonitorData") });
                    return;
                case "setup":
                    var dir = (Str(m, "path") ?? "").Trim();
                    if (!Path.IsPathRooted(dir)) { Toast("Tulis alamat folder lengkap, misalnya D:\\AllMonitor\\Data"); return; }
                    store = new Store(dir);
                    File.WriteAllText(ConfigFile, dir, Encoding.UTF8);
                    RememberFolder(store.Dir);
                    PushState();
                    LoadIcons();
                    return;
            }
            if (store == null) return;
            var list = store.Saved.accounts;
            switch (type)
            {
                case "layout":
                    panes = ((System.Collections.IEnumerable)m["panes"]).Cast<object>()
                        .Select(o => json.ConvertToType<Pane>(o)).ToList();
                    await ApplyLayout();
                    return;
                case "add":
                    var p = Platform.ById(Str(m, "platform"));
                    var name = (Str(m, "name") ?? "").Trim();
                    if (name == "") name = p.label + " " + (list.Count(a => a.platform == p.id) + 1);
                    var added = new Account { id = "a" + Guid.NewGuid().ToString("N").Substring(0, 16), name = name, platform = p.id };
                    list.Add(added);
                    Saved_();
                    Post(new { type = "select", id = added.id });
                    return;
                case "rename":
                    if (account == null || string.IsNullOrWhiteSpace(Str(m, "name"))) return;
                    account.name = Str(m, "name").Trim();
                    break;
                case "enable":
                    if (account == null) return;
                    account.enabled = (bool)m["value"];
                    if (!account.enabled) Drop(account.id);
                    break;
                case "delete":
                    if (account == null) return;
                    await Wipe(account, delete: true);
                    list.Remove(account);
                    break;
                case "reset":
                    if (account == null) return;
                    await Wipe(account, delete: false);
                    account.lastUrl = null; account.quota = null; account.unread = 0;
                    Saved_();
                    await ApplyLayout();
                    Toast("Sesi direset. Silakan login lagi.");
                    return;
                case "reorder":
                    var ids = ((System.Collections.IEnumerable)m["ids"]).Cast<string>().ToList();
                    store.Saved.accounts = ids.Select(Find).Where(a => a != null)
                        .Concat(list.Where(a => !ids.Contains(a.id))).ToList();
                    break;
                case "newchat":
                    if (account != null && views.TryGetValue(account.id, out var v1))
                    {
                        var pf = Platform.ById(account.platform);
                        v1.CoreWebView2?.Navigate(pf.newChatUrl ?? pf.url);
                    }
                    return;
                case "reload":
                    if (account != null && views.TryGetValue(account.id, out var v2)) v2.CoreWebView2?.Reload();
                    return;
                case "setting":
                    if (m.ContainsKey("dark")) store.Saved.settings.dark = (bool)m["dark"];
                    if (m.ContainsKey("newChat")) store.Saved.settings.newChat = (bool)m["newChat"];
                    if (m.ContainsKey("limit")) store.Saved.settings.limit = Math.Max(2, Math.Min(8, Convert.ToInt32(m["limit"])));
                    if (m.ContainsKey("followSystem")) store.Saved.settings.followSystem = (bool)m["followSystem"];
                    if (m.ContainsKey("mini")) store.Saved.settings.mini = (bool)m["mini"];
                    Trim();
                    break;
                case "monitor": MeasureMemory(); await MeasureDir(); break;
                case "clearcache": await ClearCache(); break;
                case "quota": if (account != null) await SyncQuota(account); return;
                case "openfolder":
                    Process.Start("explorer.exe", "\"" + store.Dir + "\"");
                    return;
                case "changefolder":
                    if (MessageBox.Show("Aplikasi akan ditutup. Saat dibuka lagi, Anda bisa memilih folder data baru. Data lama tidak dipindah atau dihapus.",
                            "Ganti folder data", MessageBoxButton.OKCancel) != MessageBoxResult.OK) return;
                    RememberFolder(store.Dir);
                    File.Delete(ConfigFile);
                    Close();
                    return;
                default: return;
            }
            Saved_();
        }

        void Saved_() { store.Save(); PushState(); }

        /// <summary>Catat setiap folder data yang pernah dipakai, supaya uninstall bisa membersihkannya.</summary>
        static void RememberFolder(string dir)
        {
            var file = Path.Combine(AppDir, "folder-data-lama.txt");
            var known = File.Exists(file) ? File.ReadAllLines(file, Encoding.UTF8).ToList() : new List<string>();
            if (!known.Contains(dir, StringComparer.OrdinalIgnoreCase)) File.AppendAllText(file, dir + Environment.NewLine, Encoding.UTF8);
        }

        void Post(object message) => shell.CoreWebView2?.PostWebMessageAsJson(json.Serialize(message));
        void Toast(string text) => Post(new { type = "toast", text });

        void PushState()
        {
            Post(new
            {
                type = "state",
                setup = store == null,
                suggested = Path.Combine(AppDir, "Data"),
                dir = store?.Dir,
                accounts = store?.Saved.accounts.Select(a => new
                {
                    a.id, a.name, a.platform, a.enabled, a.unread, a.quota,
                    running = views.ContainsKey(a.id)
                }),
                settings = store?.Saved.settings,
                platforms = Platform.All.Select(x => new { x.id, x.label, x.mark }),
                running = views.Count,
                memory,
                dirBytes
            });
        }

        // ---------------------------------------------------------------- tampilan akun

        async void LoadIcons()
        {
            if (store == null) return;
            if (icons == null) icons = new Icons(Path.Combine(store.Dir, "Ikon"), map => Post(new { type = "icons", icons = map }));
            try { await icons.Load(); }
            catch (Exception e) { Log.Write("Ikon: " + e.Message); }
        }

        async Task ApplyLayout()
        {
            var wanted = new HashSet<string>(panes.Select(p => p.id));
            foreach (var pair in views)
                if (!wanted.Contains(pair.Key)) pair.Value.Visibility = Visibility.Hidden;

            var before = shown;
            // Area kosong (mis. saat membuka Monitor) tidak dihitung sebagai pindah akun.
            if (wanted.Count > 0) shown = wanted;

            foreach (var pane in panes.ToList())
            {
                var account = Find(pane.id);
                if (account == null || !account.enabled) continue;
                var existed = views.ContainsKey(account.id);
                var view = await View(account);
                var now = panes.FirstOrDefault(p => p.id == account.id);
                if (now == null || view == null) continue;
                view.Margin = new Thickness(now.x, now.y, 0, 0);
                view.Width = Math.Max(1, now.w);
                view.Height = Math.Max(1, now.h);
                view.Visibility = Visibility.Visible;
                SetWindowPos(view.Handle, IntPtr.Zero, 0, 0, 0, 0, 0x0001 | 0x0002 | 0x0010);
                if (!before.Contains(account.id))
                {
                    if (existed && store.Saved.settings.newChat && account.unread == 0) StartNewChat(account, view);
                    if (account.unread != 0) { account.unread = 0; Saved_(); }
                    recent.Remove(account.id);
                    recent.Add(account.id);
                }
            }
            Trim();
        }

        static bool IsLoginPage(string url) =>
            Uri.TryCreate(url, UriKind.Absolute, out var u) && LoginHints.Any(h => u.AbsolutePath.ToLowerInvariant().Contains(h));

        void StartNewChat(Account account, WebView2 view)
        {
            var p = Platform.ById(account.platform);
            var current = view.CoreWebView2?.Source;
            if (p.newChatUrl == null || !p.Matches(current) || IsLoginPage(current)) return;
            view.CoreWebView2.Navigate(p.newChatUrl);
        }

        async Task<WebView2> View(Account account)
        {
            if (!views.TryGetValue(account.id, out var view))
            {
                view = new WebView2
                {
                    HorizontalAlignment = HorizontalAlignment.Left,
                    VerticalAlignment = VerticalAlignment.Top,
                    Width = 800, Height = 600,
                    Visibility = Visibility.Hidden
                };
                views[account.id] = view;
                root.Children.Add(view);
                starting[account.id] = Init(view, account);
            }
            try { await starting[account.id]; }
            catch (Exception e)
            {
                Log.Write(e.ToString());
                Drop(account.id);
                Toast("Halaman " + account.name + " gagal dibuka.");
                return null;
            }
            return views.TryGetValue(account.id, out var still) ? still : null;
        }

        async Task Init(WebView2 view, Account account)
        {
            var platform = Platform.ById(account.platform);
            if (accountEnv == null)
                accountEnv = await CoreWebView2Environment.CreateAsync(null, store.BrowserDir);
            var options = accountEnv.CreateCoreWebView2ControllerOptions();
            options.ProfileName = account.id;
            await view.EnsureCoreWebView2Async(accountEnv, options);
            var core = view.CoreWebView2;
            core.Profile.DefaultDownloadFolderPath = store.DownloadDir;
            core.Settings.IsWebMessageEnabled = platform.id == "muse";
            view.PreviewKeyDown += OnKey;

            core.SourceChanged += (s, e) =>
            {
                var url = core.Source;
                if (!platform.Matches(url) || IsLoginPage(url) || (url.Contains("code=") && url.Contains("state="))) return;
                account.lastUrl = url;
            };
            core.ProcessFailed += (s, e) =>
            {
                if (e.ProcessFailedKind != CoreWebView2ProcessFailedKind.RenderProcessExited &&
                    e.ProcessFailedKind != CoreWebView2ProcessFailedKind.BrowserProcessExited) return;
                Log.Write("Proses halaman berhenti: " + e.ProcessFailedKind);
                if (e.ProcessFailedKind == CoreWebView2ProcessFailedKind.BrowserProcessExited) accountEnv = null;
                Drop(account.id);
                Toast("Halaman " + account.name + " berhenti. Klik akunnya lagi untuk memuat ulang.");
            };

            // Ikon situs juga diambil dari halaman yang dibuka, untuk situs yang menolak unduhan langsung.
            core.FaviconChanged += async (s, e) =>
            {
                try
                {
                    if (icons == null || !platform.Matches(core.Source)) return;
                    using (var image = await core.GetFaviconAsync(CoreWebView2FaviconImageFormat.Png))
                    using (var buffer = new MemoryStream())
                    {
                        await image.CopyToAsync(buffer);
                        icons.Offer(platform.id, buffer.ToArray());
                    }
                }
                catch (Exception ex) { Log.Write("Ikon " + platform.id + ": " + ex.Message); }
            };

            if (platform.id == "muse")
            {
                core.WebMessageReceived += (s, e) => OnMuseMessage(account, platform, e);
                var script = File.ReadAllText(Path.Combine(AppDir, "muse-usage.js"), Encoding.UTF8);
                const string bridge =
                    "(function(){ if (window.MuseContainerBridge || !window.chrome || !chrome.webview) return;" +
                    "var names=['onUsageParsed','onSyncFailed','onIncomingMessage','onConnectorComplete'];var b={};" +
                    "names.forEach(function(n){b[n]=function(){chrome.webview.postMessage({n:n,a:Array.prototype.slice.call(arguments)});};});" +
                    "window.MuseContainerBridge=b;})();";
                await core.AddScriptToExecuteOnDocumentCreatedAsync(
                    bridge + "\ndocument.addEventListener('DOMContentLoaded', function(){\n" + script + "\n});");
            }

            var last = platform.Matches(account.lastUrl) ? account.lastUrl : null;
            var fresh = last != null && platform.newChatUrl != null && store.Saved.settings.newChat && account.unread == 0;
            core.Navigate(fresh ? platform.newChatUrl : last ?? platform.url);
        }

        void OnMuseMessage(Account account, Platform platform, CoreWebView2WebMessageReceivedEventArgs e)
        {
            if (!platform.Matches(e.Source)) return;
            try
            {
                var m = json.Deserialize<Dictionary<string, object>>(e.WebMessageAsJson);
                var args = ((System.Collections.IEnumerable)m["a"]).Cast<object>().ToArray();
                switch (Str(m, "n"))
                {
                    case "onUsageParsed":
                        var q = json.Deserialize<Dictionary<string, object>>((string)args[0]);
                        int? Percent(string k) => q.TryGetValue(k, out var v) && v != null
                            ? Math.Max(0, Math.Min(100, (int)Math.Round(Convert.ToDouble(v)))) : (int?)null;
                        var quota = new Quota
                        {
                            weekly = Percent("weeklyUsedPercent"),
                            permanent = Percent("additionalUsedPercent"),
                            weeklyReset = Str(q, "weeklyResetText"),
                            permanentLeft = Str(q, "additionalLeftText"),
                            syncedAt = DateTime.Now.ToString("d MMM HH:mm")
                        };
                        if (quota.weekly == null && quota.permanent == null) return;
                        account.quota = quota;
                        if (quotaWaits.TryGetValue(account.id, out var ok)) ok.TrySetResult(true);
                        Saved_();
                        break;
                    case "onSyncFailed":
                        if (quotaWaits.TryGetValue(account.id, out var fail)) fail.TrySetResult(false);
                        break;
                    case "onIncomingMessage":
                        if (views.TryGetValue(account.id, out var v) && v.Visibility == Visibility.Visible) return;
                        account.unread++;
                        Saved_();
                        break;
                    case "onConnectorComplete":
                        if (views.TryGetValue(account.id, out var cv)) cv.CoreWebView2?.Navigate(platform.url);
                        break;
                }
            }
            catch (Exception ex) { Log.Write("Pesan Muse: " + ex.Message); }
        }

        void Drop(string id)
        {
            if (!views.TryGetValue(id, out var view)) return;
            views.Remove(id);
            starting.Remove(id);
            recent.Remove(id);
            shown.Remove(id);
            root.Children.Remove(view);
            view.Dispose();
        }

        /// <summary>Tutup halaman yang paling lama tidak dipakai agar RAM tidak membengkak.</summary>
        void Trim()
        {
            var visible = new HashSet<string>(panes.Select(p => p.id));
            foreach (var id in recent.ToList())
            {
                if (views.Count <= store.Saved.settings.limit) break;
                if (!visible.Contains(id) && !quotaWaits.ContainsKey(id)) Drop(id);
            }
        }

        async Task Wipe(Account account, bool delete)
        {
            var view = await View(account);
            var profile = view?.CoreWebView2.Profile;
            if (profile == null) throw new InvalidOperationException("Profil tidak bisa dibuka, coba lagi.");
            await profile.ClearBrowsingDataAsync();
            if (delete) profile.Delete();
            Drop(account.id);
        }

        async Task ClearCache()
        {
            foreach (var account in store.Saved.accounts.ToList())
            {
                var wasRunning = views.ContainsKey(account.id);
                var view = await View(account);
                if (view == null) continue;
                await view.CoreWebView2.Profile.ClearBrowsingDataAsync(
                    CoreWebView2BrowsingDataKinds.DiskCache | CoreWebView2BrowsingDataKinds.CacheStorage);
                if (!wasRunning) Drop(account.id);
            }
            await MeasureDir();
            Toast("Cache dibersihkan. Login tetap tersimpan.");
        }

        void MeasureMemory()
        {
            var total = 0L;
            var pids = new HashSet<int> { Process.GetCurrentProcess().Id };
            foreach (var env in new[] { shellEnv, accountEnv })
                if (env != null)
                    foreach (var info in env.GetProcessInfos()) pids.Add(info.ProcessId);
            foreach (var pid in pids)
                try { using (var pr = Process.GetProcessById(pid)) total += pr.PrivateMemorySize64; }
                catch (ArgumentException) { /* proses sudah selesai */ }
            memory = total;
        }

        async Task MeasureDir()
        {
            var dir = store.Dir;
            dirBytes = await Task.Run(() =>
            {
                long total = 0;
                var stack = new Stack<string>();
                stack.Push(dir);
                while (stack.Count > 0)
                {
                    var current = stack.Pop();
                    try
                    {
                        foreach (var f in new DirectoryInfo(current).EnumerateFiles()) total += f.Length;
                        foreach (var d in Directory.EnumerateDirectories(current)) stack.Push(d);
                    }
                    catch (IOException) { }
                    catch (UnauthorizedAccessException) { }
                }
                return total;
            });
        }

        async Task SyncQuota(Account account)
        {
            if (account.platform != "muse" || !account.enabled || quotaWaits.ContainsKey(account.id)) return;
            var wait = new TaskCompletionSource<bool>();
            quotaWaits[account.id] = wait;
            try
            {
                var view = await View(account);
                if (view == null) return;
                var platform = Platform.ById("muse");
                for (var i = 0; i < 60 && !wait.Task.IsCompleted; i++)
                {
                    if (platform.Matches(view.CoreWebView2.Source))
                    {
                        var ready = await view.CoreWebView2.ExecuteScriptAsync(
                            "document.readyState === 'complete' && !!window.__museSyncUsageNow");
                        if (ready == "true") break;
                    }
                    await Task.Delay(500);
                }
                await view.CoreWebView2.ExecuteScriptAsync("window.__museSyncUsageNow && window.__museSyncUsageNow(true)");
                var done = await Task.WhenAny(wait.Task, Task.Delay(30000));
                Toast(done == wait.Task && wait.Task.Result
                    ? "Kuota " + account.name + " diperbarui."
                    : "Kuota belum terbaca. Pastikan akun sudah login di muse.ai.");
            }
            finally
            {
                quotaWaits.Remove(account.id);
                Trim();
                PushState();
            }
        }

        void OnKey(object sender, KeyEventArgs e)
        {
            if ((Keyboard.Modifiers & ModifierKeys.Control) == 0) return;
            if (e.Key >= Key.D1 && e.Key <= Key.D9)
            {
                e.Handled = true;
                Post(new { type = "key", key = (e.Key - Key.D0).ToString() });
            }
            else if (e.Key == Key.K)
            {
                e.Handled = true;
                shell.Focus();
                Post(new { type = "key", key = "k" });
            }
        }
    }
}
