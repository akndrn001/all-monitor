using System;
using System.Collections.Generic;
using System.IO;
using System.Linq;
using System.Net.Http;
using System.Threading.Tasks;
using System.Windows.Media.Imaging;

namespace AllMonitor
{
    /// <summary>
    /// Ikon AI yang tidak ikut di dalam aplikasi diambil dari situs resminya (seperti ikon tab browser),
    /// lalu disimpan di folder data. Sama dengan versi HP.
    /// </summary>
    class Icons
    {
        static readonly string[] Bundled = { "chatgpt", "gemini", "grok", "deepseek", "qwen", "dola" };
        readonly string folder;
        readonly Action<Dictionary<string, string>> changed;
        readonly Dictionary<string, string> images = new Dictionary<string, string>();
        readonly Dictionary<string, int> sizes = new Dictionary<string, int>();
        Task loading;

        public Icons(string folder, Action<Dictionary<string, string>> changed)
        {
            this.folder = folder;
            this.changed = changed;
        }

        public Task Load()
        {
            changed(images);
            return loading ?? (loading = LoadAll());
        }

        async Task LoadAll()
        {
            Directory.CreateDirectory(folder);
            var wanted = Platform.All.Where(p => !Bundled.Contains(p.id)).ToList();
            foreach (var p in wanted)
            {
                var file = Path.Combine(folder, p.id + ".img");
                if (File.Exists(file)) Offer(p.id, File.ReadAllBytes(file));
            }
            using (var http = new HttpClient { Timeout = TimeSpan.FromSeconds(8), MaxResponseContentBufferSize = 2000000 })
                await Task.WhenAll(wanted.Where(p => !images.ContainsKey(p.id)).Select(async p =>
                {
                    var site = new Uri(p.url).GetLeftPart(UriPartial.Authority);
                    foreach (var path in new[] { "/apple-touch-icon.png", "/favicon.ico" })
                        try
                        {
                            if (Offer(p.id, await http.GetByteArrayAsync(site + path))) return;
                        }
                        catch (HttpRequestException) { }
                        catch (TaskCanceledException) { }
                }));
        }

        /// <summary>Simpan kalau lebih tajam daripada yang sudah ada.</summary>
        public bool Offer(string id, byte[] data)
        {
            if (Bundled.Contains(id)) return false;
            var mime = data.Length > 8 && data[0] == 0x89 && data[1] == 0x50 ? "image/png"
                : data.Length > 8 && data[0] == 0 && data[1] == 0 && data[2] == 1 && data[3] == 0 ? "image/x-icon"
                : data.Length > 8 && data[0] == 0xFF && data[1] == 0xD8 ? "image/jpeg" : null;
            if (mime == null) return false; // halaman galat atau format lain
            int width;
            try
            {
                using (var stream = new MemoryStream(data))
                    width = BitmapDecoder.Create(stream, BitmapCreateOptions.None, BitmapCacheOption.OnLoad).Frames.Max(f => f.PixelWidth);
            }
            catch (Exception e) when (e is NotSupportedException || e is FileFormatException || e is ArgumentException) { return false; }
            if (width < 16 || sizes.TryGetValue(id, out var old) && width <= old) return false;
            sizes[id] = width;
            images[id] = "data:" + mime + ";base64," + Convert.ToBase64String(data);
            File.WriteAllBytes(Path.Combine(folder, id + ".img"), data);
            changed(images);
            return true;
        }
    }
}
