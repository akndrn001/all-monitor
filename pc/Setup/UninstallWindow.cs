using System;
using System.Threading.Tasks;
using System.Windows;
using System.Windows.Controls;
using System.Windows.Media;

namespace AllMonitorSetup
{
    public class UninstallWindow : Window
    {
        public UninstallWindow(string dir)
        {
            Title = "Copot All Monitor";
            Width = Math.Min(520, SystemParameters.WorkArea.Width - 16);
            SizeToContent = SizeToContent.Height;
            ResizeMode = ResizeMode.NoResize;
            WindowStartupLocation = WindowStartupLocation.CenterScreen;
            FontFamily = new FontFamily("Segoe UI Variable Text, Segoe UI"); FontSize = 13.5;

            int files;
            try { files = Installer.DownloadCount(dir); }
            catch (Exception) { files = 0; }

            var title = new TextBlock { Text = "Copot All Monitor?", FontSize = 22, FontWeight = FontWeights.Bold };
            var info = new TextBlock { Text = "Aplikasi di " + dir + " akan dihapus.", TextWrapping = TextWrapping.Wrap, Margin = new Thickness(0, 8, 0, 16) };
            var data = new CheckBox { Content = "Hapus semua data akun (login dan cache)", IsChecked = true, Margin = new Thickness(0, 0, 0, 10) };
            var downloads = new CheckBox
            {
                // File unduhan milik pengguna: tidak dicentang kecuali diminta.
                Content = "Hapus juga " + files + " file unduhan di folder Unduhan", IsChecked = files == 0,
                Visibility = files == 0 ? Visibility.Collapsed : Visibility.Visible, Margin = new Thickness(0, 0, 0, 10)
            };
            data.Checked += (s, e) => downloads.IsEnabled = true;
            data.Unchecked += (s, e) => downloads.IsEnabled = false;

            var cancel = new Button { Content = "Batal", Width = 100, Height = 36, IsCancel = true, Margin = new Thickness(0, 0, 8, 0) };
            var remove = new Button { Content = "Copot", Width = 100, Height = 36 };
            System.Windows.Automation.AutomationProperties.SetAutomationId(remove, "copot");
            var buttons = new StackPanel { Orientation = Orientation.Horizontal, HorizontalAlignment = HorizontalAlignment.Right, Margin = new Thickness(0, 12, 0, 0) };
            buttons.Children.Add(cancel);
            buttons.Children.Add(remove);

            var panel = new StackPanel { Margin = new Thickness(24) };
            foreach (var child in new UIElement[] { title, info, data, downloads, buttons }) panel.Children.Add(child);
            Content = panel;

            var finished = false;
            var busy = false;
            cancel.Click += (s, e) => Close();
            Closing += (s, e) => e.Cancel = busy;
            remove.Click += async (s, e) =>
            {
                if (finished) { Close(); return; }
                var all = data.IsChecked == true;
                var alsoDownloads = all && downloads.IsChecked == true;
                busy = true; remove.IsEnabled = false; cancel.IsEnabled = false; remove.Content = "Mencopot…";
                try
                {
                    var left = await Task.Run(() => Installer.Uninstall(dir, all, alsoDownloads));
                    finished = true;
                    title.Text = left.Count == 0 ? "Sudah dicopot" : "Dicopot, ada sisa";
                    info.Text = left.Count == 0
                        ? (all ? "All Monitor dan data akunnya sudah dihapus." + (files > 0 && !alsoDownloads ? " File unduhan dibiarkan." : "")
                               : "All Monitor sudah dihapus. Data akun disimpan.")
                        : "Tidak bisa dihapus (masih dipakai program lain). Hapus manual setelah komputer dinyalakan ulang:\n" + string.Join("\n", left);
                    data.Visibility = downloads.Visibility = cancel.Visibility = Visibility.Collapsed;
                    remove.Content = "Selesai";
                }
                catch (Exception ex)
                {
                    MessageBox.Show(this, ex.Message, "All Monitor");
                    remove.Content = "Copot"; cancel.IsEnabled = true;
                }
                finally { busy = false; remove.IsEnabled = true; }
            };
        }
    }
}
