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
                var copy = Path.Combine(Path.GetTempPath(), "AllMonitor-copot.exe");
                File.Copy(self, copy, true);
                var pass = string.Join(" ", args.Where(a => a.StartsWith("/")));
                Process.Start(new ProcessStartInfo(copy, pass + " \"/dir=" + Path.GetDirectoryName(self) + "\"") { UseShellExecute = false });
                return 0;
            }
            try
            {
                System.Threading.Thread.Sleep(1500);
                if (silent)
                    return Installer.Uninstall(dir, args.Contains("/hapusdata"), args.Contains("/hapusdata")).Count == 0 ? 0 : 2;
                new Application().Run(new UninstallWindow(dir));
                return 0;
            }
            finally { RemoveSelfLater(self); }
        }

        /// <summary>Salinan di folder sementara ikut dihapus setelah proses ini selesai.</summary>
        static void RemoveSelfLater(string self)
        {
            Process.Start(new ProcessStartInfo("cmd.exe", "/c ping 127.0.0.1 -n 4 >nul & del /f /q \"" + self + "\"")
            {
                UseShellExecute = false, CreateNoWindow = true, WorkingDirectory = Path.GetTempPath()
            });
        }
    }
}
