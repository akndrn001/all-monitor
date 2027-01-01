using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.IO;
using System.IO.Compression;
using System.Linq;
using System.Reflection;
using System.Text;
using Microsoft.Win32;

namespace AllMonitorSetup
{
    /// <summary>Pasang dan copot. Copot hanya menghapus berkas yang dulu dipasang; data akun dibiarkan.</summary>
    static class Installer
    {
        const string ListFile = "daftar-pasang.txt";
        const string RegKey = @"Software\Microsoft\Windows\CurrentVersion\Uninstall\AllMonitor";
        static string Self => Assembly.GetExecutingAssembly().Location;

        static string Shortcut(Environment.SpecialFolder folder) =>
            Path.Combine(Environment.GetFolderPath(folder), "All Monitor.lnk");

        public static bool IsRunning(string dir)
        {
            var exe = Path.Combine(dir, "AllMonitor.exe");
            foreach (var p in Process.GetProcessesByName("AllMonitor"))
                try { if (string.Equals(p.MainModule.FileName, exe, StringComparison.OrdinalIgnoreCase)) return true; }
                catch (System.ComponentModel.Win32Exception) { return true; }
                catch (InvalidOperationException) { }
            return false;
        }

        /// <summary>Folder pemasangan yang sudah ada, kalau pernah dipasang.</summary>
        public static string Existing()
        {
            using (var k = Registry.CurrentUser.OpenSubKey(RegKey))
            {
                var dir = k?.GetValue("InstallLocation") as string;
                return dir != null && File.Exists(Path.Combine(dir, "AllMonitor.exe")) ? dir : null;
            }
        }

        /// <summary>Rapikan pilihan pengguna: folder yang sudah berisi file lain diberi subfolder AllMonitor.</summary>
        public static string Normalize(string raw)
        {
            var text = (raw ?? "").Trim().Trim('"');
            if (text.Length < 3 || !Path.IsPathRooted(text) || text[1] != ':')
                throw new ArgumentException("Tulis alamat folder lengkap, misalnya D:\\AllMonitor");
            var dir = Path.GetFullPath(text).TrimEnd('\\');
            var drive = dir.Length <= 2;
            var others = !drive && Directory.Exists(dir) && Directory.EnumerateFileSystemEntries(dir).Any()
                         && !File.Exists(Path.Combine(dir, "AllMonitor.exe")) && !File.Exists(Path.Combine(dir, ListFile))
                         && !File.Exists(Path.Combine(dir, "folder-data.txt")); // bekas copot yang datanya disimpan
            return drive || others ? Path.Combine(dir + "\\", "AllMonitor") : dir;
        }

        public static void Install(string dir, string dataDir, bool desktop, Action<double> progress)
        {
            if (IsRunning(dir)) throw new InvalidOperationException("Tutup dulu All Monitor, lalu klik Pasang lagi.");
            Directory.CreateDirectory(dir);
            var installed = new List<string>();
            var root = Path.GetFullPath(dir).TrimEnd('\\') + "\\";
            using (var stream = Assembly.GetExecutingAssembly().GetManifestResourceStream("payload.zip"))
            using (var zip = new ZipArchive(stream))
            {
                var entries = zip.Entries.Where(e => e.Name != "").ToList();
                for (var i = 0; i < entries.Count; i++)
                {
                    var target = Path.GetFullPath(Path.Combine(root, entries[i].FullName));
                    if (!target.StartsWith(root, StringComparison.OrdinalIgnoreCase))
                        throw new InvalidDataException("Isi installer tidak valid.");
                    Directory.CreateDirectory(Path.GetDirectoryName(target));
                    using (var from = entries[i].Open())
                    using (var to = File.Create(target))
                        from.CopyTo(to);
                    installed.Add(target.Substring(root.Length));
                    progress((i + 1.0) / entries.Count * 0.9);
                }
            }

            var uninstaller = Path.Combine(dir, "Uninstall.exe");
            if (!string.Equals(Self, uninstaller, StringComparison.OrdinalIgnoreCase)) File.Copy(Self, uninstaller, true);
            installed.Add("Uninstall.exe");

            // Folder data hanya ditulis saat pasang baru.
            var config = Path.Combine(dir, "folder-data.txt");
            if (dataDir != null && !(dataDir == "Data" && File.Exists(config)))
            {
                Directory.CreateDirectory(Path.Combine(dir, dataDir));
                File.WriteAllText(config, dataDir, Encoding.UTF8);
            }
            installed.Add("folder-data.txt");
            File.WriteAllLines(Path.Combine(dir, ListFile), installed, Encoding.UTF8);

            var exe = Path.Combine(dir, "AllMonitor.exe");
            MakeShortcut(Shortcut(Environment.SpecialFolder.Programs), exe);
            if (desktop) MakeShortcut(Shortcut(Environment.SpecialFolder.DesktopDirectory), exe);

            using (var k = Registry.CurrentUser.CreateSubKey(RegKey))
            {
                k.SetValue("DisplayName", "All Monitor");
                k.SetValue("DisplayVersion", "0.1");
                k.SetValue("Publisher", "akndrn001");
                k.SetValue("InstallLocation", dir);
                k.SetValue("DisplayIcon", exe);
                k.SetValue("UninstallString", "\"" + uninstaller + "\" /uninstall");
                k.SetValue("NoModify", 1, RegistryValueKind.DWord);
                k.SetValue("NoRepair", 1, RegistryValueKind.DWord);
            }
            progress(1);
        }

        static void MakeShortcut(string link, string exe)
        {
            var type = Type.GetTypeFromProgID("WScript.Shell");
            var shell = Activator.CreateInstance(type);
            var s = type.InvokeMember("CreateShortcut", BindingFlags.InvokeMethod, null, shell, new object[] { link });
            var st = s.GetType();
            st.InvokeMember("TargetPath", BindingFlags.SetProperty, null, s, new object[] { exe });
            st.InvokeMember("WorkingDirectory", BindingFlags.SetProperty, null, s, new object[] { Path.GetDirectoryName(exe) });
            st.InvokeMember("Save", BindingFlags.InvokeMethod, null, s, null);
        }

        /// <summary>Semua folder data yang pernah dipakai aplikasi ini.</summary>
        public static List<string> DataFolders(string dir)
        {
            var all = new List<string>();
            foreach (var name in new[] { "folder-data.txt", "folder-data-lama.txt" })
            {
                var file = Path.Combine(dir, name);
                if (!File.Exists(file)) continue;
                foreach (var line in File.ReadAllLines(file, Encoding.UTF8).Where(l => l.Trim() != ""))
                    all.Add(Path.GetFullPath(Path.Combine(dir, line.Trim())).TrimEnd('\\'));
            }
            // Hanya folder yang memang dibuat All Monitor.
            return all.Distinct(StringComparer.OrdinalIgnoreCase)
                .Where(d => File.Exists(Path.Combine(d, "all-monitor-data.txt")) || File.Exists(Path.Combine(d, "akun.json")))
                .ToList();
        }

        public static int DownloadCount(string dir) => DataFolders(dir)
            .Select(d => Path.Combine(d, "Unduhan")).Where(Directory.Exists)
            .Sum(d => Directory.GetFiles(d, "*", SearchOption.AllDirectories).Length);

        /// <summary>Hapus folder beserta isinya. Proses WebView2 bisa masih memegang file beberapa detik.</summary>
        static bool DeleteTree(string path)
        {
            for (var i = 0; i < 20 && Directory.Exists(path); i++)
            {
                try { Directory.Delete(path, true); }
                catch (IOException) { System.Threading.Thread.Sleep(500); }
                catch (UnauthorizedAccessException) { System.Threading.Thread.Sleep(500); }
            }
            return !Directory.Exists(path);
        }

        static void RemoveIfEmpty(string d)
        {
            if (Directory.Exists(d) && !Directory.EnumerateFileSystemEntries(d).Any()) Directory.Delete(d);
        }

        /// <returns>Daftar yang gagal dihapus (kosong = bersih).</returns>
        public static List<string> Uninstall(string dir, bool data, bool downloads)
        {
            if (IsRunning(dir)) throw new InvalidOperationException("Tutup dulu All Monitor, lalu copot lagi.");
            var list = Path.Combine(dir, ListFile);
            if (!File.Exists(list)) throw new FileNotFoundException("Daftar pemasangan tidak ditemukan di " + dir);
            var left = new List<string>();

            // Data dulu, selagi catatan letaknya masih ada.
            if (data)
                foreach (var folder in DataFolders(dir))
                {
                    // Hanya isi buatan All Monitor; file lain di folder itu tidak disentuh.
                    var browser = Path.Combine(folder, "Browser");
                    if (!DeleteTree(Path.Combine(browser, "EBWebView"))) left.Add(browser);
                    RemoveIfEmpty(browser);
                    var down = Path.Combine(folder, "Unduhan");
                    if (downloads && !DeleteTree(down)) left.Add(down);
                    RemoveIfEmpty(down);
                    var icons = Path.Combine(folder, "Ikon");
                    if (!DeleteTree(icons)) left.Add(icons);
                    foreach (var name in new[] { "akun.json", "akun.json.tmp", "akun.json.rusak", "all-monitor-data.txt" })
                        File.Delete(Path.Combine(folder, name));
                    RemoveIfEmpty(folder);
                }

            var root = Path.GetFullPath(dir).TrimEnd('\\') + "\\";
            var folders = new HashSet<string>(StringComparer.OrdinalIgnoreCase);
            var extra = new List<string> { ListFile, "catatan-error.txt", "cek-tulis.tmp" };
            if (data) extra.Add("folder-data-lama.txt");
            foreach (var name in File.ReadAllLines(list, Encoding.UTF8).Concat(extra))
            {
                // Kalau data disimpan, catatan letaknya ikut disimpan agar pemasangan berikutnya menemukannya.
                if (!data && name == "folder-data.txt") continue;
                var file = Path.GetFullPath(Path.Combine(root, name));
                if (!file.StartsWith(root, StringComparison.OrdinalIgnoreCase) || !File.Exists(file)) continue;
                File.Delete(file);
                for (var d = Path.GetDirectoryName(file); d.Length >= root.Length; d = Path.GetDirectoryName(d))
                    folders.Add(d);
            }
            var cache = Path.Combine(dir, "cache-tampilan");
            if (!DeleteTree(cache)) left.Add(cache);
            foreach (var d in folders.OrderByDescending(f => f.Length)) RemoveIfEmpty(d);
            RemoveIfEmpty(dir);

            foreach (var link in new[] { Shortcut(Environment.SpecialFolder.Programs), Shortcut(Environment.SpecialFolder.DesktopDirectory) })
                if (File.Exists(link)) File.Delete(link);
            Registry.CurrentUser.DeleteSubKey(RegKey, false);
            return left;
        }
    }
}
