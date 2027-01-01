using System;
using System.Diagnostics;
using System.IO;
using System.Linq;
using System.Threading.Tasks;
using System.Windows;
using System.Windows.Controls;
using System.Windows.Markup;
using System.Windows.Media;
using System.Windows.Media.Imaging;

namespace AllMonitorSetup
{
    public class SetupWindow : Window
    {
        static readonly Brush Ink = Hex("#0C1832"), Mut = Hex("#526084"), Pri = Hex("#1D4ED8"), Soft = Hex("#E8EFFF"), Line = Hex("#E1E8F7"), Bg = Hex("#F4F7FE");
        static Brush Hex(string c) => (Brush)new BrushConverter().ConvertFromString(c);

        readonly WrapPanel drives = new WrapPanel();
        readonly TextBox dirBox = Field(), dataBox = Field();
        readonly CheckBox sameData = new CheckBox { Content = "Simpan data akun di dalam folder aplikasi (disarankan)", IsChecked = true, Margin = new Thickness(0, 0, 0, 8) };
        readonly CheckBox desktop = new CheckBox { Content = "Buat ikon di desktop", IsChecked = true, Margin = new Thickness(0, 10, 0, 0) };
        readonly StackPanel form = new StackPanel();
        readonly StackPanel done = new StackPanel { Visibility = Visibility.Collapsed, VerticalAlignment = VerticalAlignment.Center };
        readonly ProgressBar bar = new ProgressBar { Height = 6, Maximum = 1, Visibility = Visibility.Hidden, Foreground = Pri, Background = Soft, BorderThickness = new Thickness(0) };
        readonly Button install;
        readonly string existing = Installer.Existing();
        string installedDir;
        bool busy;

        public SetupWindow()
        {
            Title = "Pasang All Monitor";
            // Muat juga di layar kecil atau skala Windows 150%.
            var area = SystemParameters.WorkArea;
            Width = Math.Min(820, area.Width - 16); Height = Math.Min(600, area.Height - 16);
            ResizeMode = ResizeMode.CanMinimize;
            WindowStartupLocation = WindowStartupLocation.CenterScreen;
            Background = Bg; Foreground = Ink;
            FontFamily = new FontFamily("Segoe UI Variable Text, Segoe UI"); FontSize = 13.5;
            using (var i = System.Drawing.Icon.ExtractAssociatedIcon(System.Reflection.Assembly.GetExecutingAssembly().Location))
                Icon = System.Windows.Interop.Imaging.CreateBitmapSourceFromHIcon(i.Handle, Int32Rect.Empty, BitmapSizeOptions.FromEmptyOptions());

            // Panel biru di kiri
            var side = new StackPanel { Margin = new Thickness(28) };
            side.Children.Add(new Border
            {
                Width = 64, Height = 64, CornerRadius = new CornerRadius(18), Background = Brushes.White,
                HorizontalAlignment = HorizontalAlignment.Left, Child = new Image { Source = Icon, Width = 44, Height = 44 }
            });
            side.Children.Add(Text("All Monitor", 26, Brushes.White, true, new Thickness(0, 20, 0, 4)));
            side.Children.Add(Text("Semua akun AI dalam satu aplikasi.", 14, Hex("#DCE7FF")));
            foreach (var line in new[] { "Login tiap akun terpisah", "Layar terbagi dua AI", "Tidak harus di drive C:" })
                side.Children.Add(Text("✓  " + line, 13, Brushes.White, false, new Thickness(0, 16, 0, 0)));
            var left = new Border { Background = Pri, Child = side };

            // Isian di kanan
            form.Children.Add(Text(existing == null ? "Pasang di mana?" : "Perbarui All Monitor", 24, Ink, true));
            form.Children.Add(Text(existing == null ? "Pilih drive, lalu klik Pasang." : "Sudah terpasang. Data akun Anda tidak diubah.",
                13.5, Mut, false, new Thickness(0, 4, 0, 14)));
            form.Children.Add(drives);
            form.Children.Add(Text("Folder aplikasi", 13, Ink, true, new Thickness(0, 6, 0, 6)));
            form.Children.Add(PathRow(dirBox, "pilihAplikasi", "Pilih folder aplikasi", "AllMonitor"));

            var dataPanel = new StackPanel { Margin = new Thickness(0, 16, 0, 0), Visibility = existing == null ? Visibility.Visible : Visibility.Collapsed };
            var dataRow = PathRow(dataBox, "pilihData", "Pilih folder data", "AllMonitorData");
            dataRow.Visibility = Visibility.Collapsed;
            sameData.Unchecked += (s, e) => dataRow.Visibility = Visibility.Visible;
            sameData.Checked += (s, e) => dataRow.Visibility = Visibility.Collapsed;
            dataPanel.Children.Add(sameData);
            dataPanel.Children.Add(dataRow);
            form.Children.Add(dataPanel);
            form.Children.Add(desktop);

            install = MakeButton(existing == null ? "Pasang" : "Perbarui", true, "pasang");
            install.Height = 48; install.FontSize = 15; install.Margin = new Thickness(0, 12, 0, 0);
            install.Click += async (s, e) => await Run();

            var bottom = new StackPanel();
            bottom.Children.Add(bar);
            bottom.Children.Add(install);
            var right = new DockPanel { Margin = new Thickness(28, 22, 28, 20) };
            DockPanel.SetDock(bottom, Dock.Bottom);
            right.Children.Add(bottom);
            var body = new Grid();
            done.IsHitTestVisible = false;
            body.Children.Add(new ScrollViewer { Content = form, VerticalScrollBarVisibility = ScrollBarVisibility.Auto });
            body.Children.Add(done);
            right.Children.Add(body);

            var grid = new Grid();
            grid.ColumnDefinitions.Add(new ColumnDefinition { Width = new GridLength(240) });
            grid.ColumnDefinitions.Add(new ColumnDefinition());
            Grid.SetColumn(right, 1);
            grid.Children.Add(left);
            grid.Children.Add(right);
            Content = grid;

            FillDrives();
            Closing += (s, e) => e.Cancel = busy;
        }

        void FillDrives()
        {
            var list = DriveInfo.GetDrives().Where(d => d.DriveType == DriveType.Fixed && d.IsReady).ToList();
            // Utamakan drive selain C: (D:, E:, ...)
            var start = list.FirstOrDefault(d => !d.Name.StartsWith("C", StringComparison.OrdinalIgnoreCase)) ?? list.FirstOrDefault();
            var root = start?.Name ?? "C:\\";
            dirBox.Text = existing ?? Path.Combine(root, "AllMonitor");
            dataBox.Text = Path.Combine(root, "AllMonitorData");
            dirBox.IsReadOnly = existing != null;
            if (existing != null) return;
            foreach (var d in list)
            {
                var content = new StackPanel();
                content.Children.Add(Text("Drive " + d.Name.TrimEnd('\\'), 15, Ink, true));
                content.Children.Add(Text($"{d.AvailableFreeSpace / 1073741824.0:0} GB kosong", 12, Mut));
                var radio = new RadioButton { Content = content, GroupName = "drive", Style = CardStyle(), Tag = d.Name, IsChecked = d == start };
                radio.Checked += (s, e) => dirBox.Text = Path.Combine((string)((RadioButton)s).Tag, "AllMonitor");
                System.Windows.Automation.AutomationProperties.SetName(radio, "Drive " + d.Name.TrimEnd('\\'));
                drives.Children.Add(radio);
            }
        }

        async Task Run()
        {
            try
            {
                if (installedDir != null)
                {
                    Process.Start(new ProcessStartInfo(Path.Combine(installedDir, "AllMonitor.exe")) { WorkingDirectory = installedDir });
                    Close();
                    return;
                }
                var dir = Installer.Normalize(dirBox.Text);
                string data = null;
                if (existing == null)
                {
                    data = sameData.IsChecked == true ? "Data" : dataBox.Text.Trim();
                    if (sameData.IsChecked != true && (data.Length < 3 || !Path.IsPathRooted(data)))
                        throw new ArgumentException("Tulis alamat folder data lengkap, misalnya E:\\AllMonitorData");
                }
                var icon = desktop.IsChecked == true;
                busy = true; install.IsEnabled = false; form.IsEnabled = false; bar.Visibility = Visibility.Visible;
                await Task.Run(() => Installer.Install(dir, data, icon, p => Dispatcher.Invoke(() => bar.Value = p)));
                installedDir = dir;
                form.Visibility = Visibility.Collapsed; bar.Visibility = Visibility.Hidden;
                done.Visibility = Visibility.Visible;
                done.Children.Add(Text("Selesai dipasang", 26, Ink, true));
                done.Children.Add(Text("All Monitor ada di " + dir, 13.5, Mut, false, new Thickness(0, 8, 0, 0)));
                done.Children.Add(Text("Bisa dicopot lewat Pengaturan Windows → Aplikasi.", 13.5, Mut, false, new Thickness(0, 4, 0, 0)));
                install.Content = "Buka All Monitor";
            }
            catch (Exception e)
            {
                MessageBox.Show(this, e.Message, "All Monitor");
                form.IsEnabled = true; bar.Visibility = Visibility.Hidden;
            }
            finally { busy = false; install.IsEnabled = true; }
        }

        static TextBlock Text(string text, double size, Brush color, bool bold = false, Thickness margin = default(Thickness)) => new TextBlock
        {
            Text = text, FontSize = size, Foreground = color, Margin = margin, TextWrapping = TextWrapping.Wrap,
            FontWeight = bold ? FontWeights.Bold : FontWeights.Normal
        };

        static TextBox Field() => new TextBox
        {
            Height = 40, VerticalContentAlignment = VerticalAlignment.Center, Padding = new Thickness(10, 0, 10, 0),
            BorderBrush = Line, Background = Brushes.White
        };

        DockPanel PathRow(TextBox box, string id, string description, string folder)
        {
            var browse = MakeButton("Pilih folder", false, id);
            browse.Margin = new Thickness(8, 0, 0, 0);
            browse.Click += (s, e) =>
            {
                if (box.IsReadOnly) return;
                using (var d = new System.Windows.Forms.FolderBrowserDialog { Description = description })
                    if (d.ShowDialog() == System.Windows.Forms.DialogResult.OK)
                        box.Text = Path.Combine(d.SelectedPath, folder);
            };
            var row = new DockPanel();
            DockPanel.SetDock(browse, Dock.Right);
            row.Children.Add(browse);
            row.Children.Add(box);
            return row;
        }

        const string Ns = "xmlns='http://schemas.microsoft.com/winfx/2006/xaml/presentation' xmlns:x='http://schemas.microsoft.com/winfx/2006/xaml'";

        static Button MakeButton(string text, bool primary, string id)
        {
            var button = new Button
            {
                Content = text, Height = 40, Padding = new Thickness(16, 0, 16, 0), FontWeight = FontWeights.SemiBold,
                Cursor = System.Windows.Input.Cursors.Hand, Background = primary ? Pri : Brushes.White,
                Foreground = primary ? Brushes.White : Ink, BorderBrush = primary ? Pri : Line
            };
            System.Windows.Automation.AutomationProperties.SetAutomationId(button, id);
            button.Template = (ControlTemplate)XamlReader.Parse(
                "<ControlTemplate " + Ns + " TargetType='Button'>" +
                "<Border x:Name='b' CornerRadius='12' Background='{TemplateBinding Background}' BorderBrush='{TemplateBinding BorderBrush}' BorderThickness='1' Padding='{TemplateBinding Padding}'>" +
                "<ContentPresenter HorizontalAlignment='Center' VerticalAlignment='Center'/></Border>" +
                "<ControlTemplate.Triggers><Trigger Property='IsMouseOver' Value='True'><Setter TargetName='b' Property='Opacity' Value='0.88'/></Trigger>" +
                "<Trigger Property='IsKeyboardFocused' Value='True'><Setter TargetName='b' Property='BorderThickness' Value='3'/></Trigger>" +
                "<Trigger Property='IsEnabled' Value='False'><Setter TargetName='b' Property='Opacity' Value='0.5'/></Trigger></ControlTemplate.Triggers></ControlTemplate>");
            return button;
        }

        static Style CardStyle() => (Style)XamlReader.Parse(
            "<Style " + Ns + " TargetType='RadioButton'>" +
            "<Setter Property='Cursor' Value='Hand'/><Setter Property='Margin' Value='0,0,10,10'/>" +
            "<Setter Property='Template'><Setter.Value><ControlTemplate TargetType='RadioButton'>" +
            "<Border x:Name='b' Width='150' CornerRadius='14' Background='White' BorderBrush='#E1E8F7' BorderThickness='2' Padding='14,10'><ContentPresenter/></Border>" +
            "<ControlTemplate.Triggers><Trigger Property='IsChecked' Value='True'><Setter TargetName='b' Property='BorderBrush' Value='#1D4ED8'/><Setter TargetName='b' Property='Background' Value='#E8EFFF'/></Trigger>" +
            "<Trigger Property='IsKeyboardFocused' Value='True'><Setter TargetName='b' Property='BorderBrush' Value='#0C1832'/></Trigger>" +
            "</ControlTemplate.Triggers></ControlTemplate></Setter.Value></Setter></Style>");
    }
}
