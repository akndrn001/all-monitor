using System;
using System.Diagnostics;
using System.IO;
using System.Linq;
using System.Reflection;
using System.Windows;

namespace AllMonitorSetup
{
    static class Program
    {
        static string Arg(string[] args, string name) =>
            args.FirstOrDefault(a => a.StartsWith(name + "=", StringComparison.OrdinalIgnoreCase))?.Substring(name.Length + 1);

        [STAThread]
        static int Main(string[] args)
        {
            var silent = args.Contains("/silent");
            try
            {
                if (args.Contains("/uninstall")) return Uninstall(args, silent);
                if (silent)
                {
                    var dir = Installer.Normalize(Arg(args, "/dir"));
                    var same = string.Equals(Installer.Existing(), dir, StringComparison.OrdinalIgnoreCase);
                    Installer.Install(dir, same ? null : "Data", true, p => { });
                    return 0;
                }
                new Application().Run(new SetupWindow());
                return 0;
            }
            catch (Exception e)
            {
                if (!silent) MessageBox.Show(e.Message, "All Monitor");
                return 1;
            }
        }

        static int Uninstall(string[] args, bool silent)
        {
            var self = Assembly.GetExecutingAssembly().Location;
            var dir = Arg(args, "/dir");
            if (dir == null)
            {
                // Berkas yang sedang berjalan tidak bisa dihapus: lanjutkan dari salinan di folder sementara.
                dir = Path.GetDirectoryName(self);
                if (!silent && MessageBox.Show("Copot All Monitor dari " + dir + "?\n\nFolder data (login akun) tidak dihapus.",
                        "All Monitor", MessageBoxButton.YesNo) != MessageBoxResult.Yes) return 0;
                var copy = Path.Combine(Path.GetTempPath(), "AllMonitor-copot.exe");
                File.Copy(self, copy, true);
                Process.Start(new ProcessStartInfo(copy, "/uninstall \"/dir=" + dir + "\"" + (silent ? " /silent" : "")) { UseShellExecute = false });
                return 0;
            }
            System.Threading.Thread.Sleep(1500);
            Installer.Uninstall(dir);
            if (!silent) MessageBox.Show("All Monitor sudah dicopot. Folder data tetap ada.", "All Monitor");
            return 0;
        }
    }
}
