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
                         && !File.Exists(Path.Combine(dir, "AllMonitor.exe")) && !File.Exists(Path.Combine(dir, ListFile));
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
            if (dataDir != null)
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

        public static void Uninstall(string dir)
        {
            if (IsRunning(dir)) throw new InvalidOperationException("Tutup dulu All Monitor, lalu copot lagi.");
            var list = Path.Combine(dir, ListFile);
            if (!File.Exists(list)) throw new FileNotFoundException("Daftar pemasangan tidak ditemukan di " + dir);
            var root = Path.GetFullPath(dir).TrimEnd('\\') + "\\";
            var folders = new HashSet<string>(StringComparer.OrdinalIgnoreCase);
            foreach (var name in File.ReadAllLines(list, Encoding.UTF8).Concat(new[] { ListFile, "catatan-error.txt" }))
            {
                var file = Path.GetFullPath(Path.Combine(root, name));
                if (!file.StartsWith(root, StringComparison.OrdinalIgnoreCase) || !File.Exists(file)) continue;
                File.Delete(file);
                for (var d = Path.GetDirectoryName(file); d.Length >= root.Length; d = Path.GetDirectoryName(d))
                    folders.Add(d);
            }
            // Cache tampilan menu dibuat aplikasi sendiri; aman dihapus.
            var cache = Path.Combine(dir, "cache-tampilan");
            if (Directory.Exists(cache))
                try { Directory.Delete(cache, true); }
                catch (IOException) { }
                catch (UnauthorizedAccessException) { }
            foreach (var d in folders.OrderByDescending(f => f.Length).Concat(new[] { dir }))
                if (Directory.Exists(d) && !Directory.EnumerateFileSystemEntries(d).Any()) Directory.Delete(d);

            foreach (var link in new[] { Shortcut(Environment.SpecialFolder.Programs), Shortcut(Environment.SpecialFolder.DesktopDirectory) })
                if (File.Exists(link)) File.Delete(link);
            Registry.CurrentUser.DeleteSubKey(RegKey, false);
        }
    }
}
