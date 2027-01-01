using System;
using System.Collections.Generic;
using System.IO;
using System.Linq;
using System.Text;
using System.Web.Script.Serialization;

namespace AllMonitor
{
    public class Platform
    {
        public string id, label, mark, url, newChatUrl;
        public string[] domains;

        public bool Matches(string raw)
        {
            if (!Uri.TryCreate(raw ?? "", UriKind.Absolute, out var u) || u.Scheme != "https") return false;
            var host = u.Host.ToLowerInvariant();
            return domains.Any(d => host == d || host.EndsWith("." + d));
        }

        static Platform P(string id, string label, string mark, string url, string domains, string newChat = null) =>
            new Platform { id = id, label = label, mark = mark, url = url, domains = domains.Split(','), newChatUrl = newChat ?? url };

        public static readonly Platform[] All =
        {
            new Platform { id = "muse", label = "Muse", mark = "Mu", url = "https://muse.ai", domains = new[] { "muse.ai" } },
            P("claude", "Claude", "Cl", "https://claude.ai", "claude.ai", "https://claude.ai/new"),
            P("gemini", "Gemini", "Ge", "https://gemini.google.com/app", "gemini.google.com"),
            P("chatgpt", "ChatGPT", "GP", "https://chatgpt.com", "chatgpt.com"),
            P("dola", "Dola", "Do", "https://www.dola.com/chat/", "dola.com"),
            P("flow", "Flow", "Fl", "https://labs.google/fx/tools/flow", "labs.google"),
            P("grok", "Grok", "Gk", "https://grok.com", "grok.com"),
            P("deepseek", "DeepSeek", "DS", "https://chat.deepseek.com", "chat.deepseek.com"),
            P("perplexity", "Perplexity", "Px", "https://www.perplexity.ai", "perplexity.ai"),
            P("qwen", "Qwen", "Qw", "https://chat.qwen.ai", "chat.qwen.ai,qwen.ai"),
            P("kimi", "Kimi", "Ki", "https://www.kimi.com", "kimi.com"),
            P("copilot", "Copilot", "Co", "https://copilot.microsoft.com", "copilot.microsoft.com,copilot.com"),
            P("manus", "Manus", "Ma", "https://manus.im/app", "manus.im"),
        };

        public static Platform ById(string id) => All.FirstOrDefault(p => p.id == id) ?? All[0];
    }

    public class Quota
    {
        public int? weekly, permanent;
        public string weeklyReset, permanentLeft, syncedAt;
    }

    public class Account
    {
        public string id, name, platform, lastUrl;
        public bool enabled = true;
        public int unread;
        public double zoom = 1;
        public Quota quota;
    }

    public class Settings
    {
        public bool dark;
        public bool newChat = true;
        public int limit = 5;
        public bool mini;
        public bool followSystem;
        // Ukuran dan posisi jendela terakhir
        public double winX, winY, winW, winH;
        public bool winMax;
    }

    public class Saved
    {
        public List<Account> accounts = new List<Account>();
        public Settings settings = new Settings();
    }

    /// <summary>Semua data ada di satu folder pilihan pengguna.</summary>
    public class Store
    {
        public readonly string Dir;
        public Saved Saved = new Saved();
        public string BrowserDir => Path.Combine(Dir, "Browser");
        public string DownloadDir => Path.Combine(Dir, "Unduhan");
        string File_ => Path.Combine(Dir, "akun.json");

        public Store(string dir)
        {
            Dir = dir;
            Directory.CreateDirectory(BrowserDir);
            Directory.CreateDirectory(DownloadDir);
            // Penanda: uninstall hanya menghapus isi folder yang benar-benar dibuat All Monitor.
            File.WriteAllText(Path.Combine(Dir, "all-monitor-data.txt"), "Folder data All Monitor");
            if (!File.Exists(File_)) return;
            try
            {
                Saved = new JavaScriptSerializer().Deserialize<Saved>(File.ReadAllText(File_, Encoding.UTF8)) ?? new Saved();
            }
            catch (Exception e)
            {
                // Jangan timpa daftar akun yang rusak; simpan salinannya.
                File.Copy(File_, File_ + ".rusak", true);
                Log.Write("akun.json tidak terbaca: " + e.Message);
            }
        }

        public void Save()
        {
            var tmp = File_ + ".tmp";
            File.WriteAllText(tmp, new JavaScriptSerializer().Serialize(Saved), Encoding.UTF8);
            if (File.Exists(File_)) File.Replace(tmp, File_, null);
            else File.Move(tmp, File_);
        }
    }

    static class Log
    {
        public static void Write(string text)
        {
            try
            {
                File.AppendAllText(Path.Combine(AppDomain.CurrentDomain.BaseDirectory, "catatan-error.txt"),
                    DateTime.Now.ToString("s") + " " + text + Environment.NewLine);
            }
            catch { /* folder aplikasi tidak bisa ditulis */ }
        }
    }
}
