using System;
using System.IO;
using System.Threading;
using System.Windows;

namespace AllMonitor
{
    static class Program
    {
        [STAThread]
        static void Main()
        {
            // Satu jendela saja: dua proses akan saling menimpa daftar akun.
            var key = "AllMonitor-" + AppDomain.CurrentDomain.BaseDirectory.ToLowerInvariant().GetHashCode();
            using (var mutex = new Mutex(true, key, out var first))
            {
                if (!first)
                {
                    MessageBox.Show("All Monitor sudah terbuka.", "All Monitor");
                    return;
                }
                var probe = Path.Combine(AppDomain.CurrentDomain.BaseDirectory, "cek-tulis.tmp");
                try { File.WriteAllText(probe, ""); File.Delete(probe); }
                catch
                {
                    MessageBox.Show("Pindahkan folder All Monitor ke tempat yang bisa ditulis, misalnya D:\\AllMonitor.", "All Monitor");
                    return;
                }
                var app = new Application();
                app.DispatcherUnhandledException += (s, e) =>
                {
                    Log.Write(e.Exception.ToString());
                    MessageBox.Show("Terjadi kesalahan: " + e.Exception.Message, "All Monitor");
                    e.Handled = true;
                };
                app.Run(new MainWindow());
            }
        }
    }
}
