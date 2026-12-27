# Uji asap: pasang APK di emulator, jalankan alur utama, ambil screenshot.
import glob, re, subprocess, sys, time, os

def adb(*a):
    return subprocess.run(["adb", *a], capture_output=True).stdout

os.makedirs("shots", exist_ok=True)
log = []

def crashed():
    out = adb("logcat", "-d", "-b", "crash").decode(errors="ignore")
    return out if "com.allmonitor.app" in out else ""

def save_log():
    open("shots/catatan.txt", "w").write("\n".join(log))
    open("shots/logcat.txt", "wb").write(adb("logcat", "-d", "-t", "3000"))

def check(step):
    pid = adb("shell", "pidof", "com.allmonitor.app").strip()
    log.append(f"{step}: pid={pid.decode() or '-'}")
    save_log()
    if crashed() or not pid:
        log.append(crashed())
        shot("gagal")
        save_log()
        print(f"::error::Aplikasi berhenti di langkah {step}", flush=True)
        sys.exit(1)

def shot(name):
    open(f"shots/{name}.png", "wb").write(adb("exec-out", "screencap", "-p"))

def tap(text, wait=4):
    adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
    xml = adb("exec-out", "cat", "/sdcard/ui.xml").decode(errors="ignore")
    for node in re.findall(r"<node [^>]*>", xml):
        if f'text="{text}"' in node or f'content-desc="{text}"' in node:
            x1, y1, x2, y2 = map(int, re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', node).groups())
            adb("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))
            time.sleep(wait)
            check(text)
            return True
    log.append(f"tidak ketemu: {text}")
    return False

import atexit, traceback
atexit.register(save_log)
sys.excepthook = lambda *e: (log.append("".join(traceback.format_exception(*e))), print("::error::" + log[-1].replace("\n", "%0A"), flush=True))
server = subprocess.Popen(["python3", "-m", "http.server", "8000", "-d", ".github/mock"], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
atexit.register(server.kill)
adb("install", "-g", glob.glob("app/build/outputs/apk/release/*.apk")[0])
adb("logcat", "-c")
adb("shell", "settings", "put", "global", "hide_error_dialogs", "1")
time.sleep(45); adb("shell", "am", "broadcast", "-a", "android.intent.action.CLOSE_SYSTEM_DIALOGS")
adb("shell", "am", "start", "-n", "com.allmonitor.app/.MainActivity")
time.sleep(20); check("buka aplikasi")
def add(name, first=False):
    if not first:
        tap("Tambah Akun"); 
    tap(name)
    if not tap("Lanjut login " + name, 8):
        adb("shell", "input", "swipe", "500", "1800", "500", "600"); time.sleep(2)
        tap("Lanjut login " + name, 8)
    adb("shell", "input", "keyevent", "4"); time.sleep(4)
shot("0-pilih-ai-ikon")
adb("shell", "input", "swipe", "540", "2000", "540", "700", "300"); time.sleep(2); shot("0b-pilih-ai-bawah")
adb("shell", "input", "swipe", "540", "700", "540", "2000", "300"); time.sleep(2)
add("Muse", True); add("ChatGPT"); add("DeepSeek")
shot("1-akun")
tap("Monitor"); shot("2-monitor")
adb("shell", "input", "swipe", "540", "1800", "540", "900", "300"); time.sleep(2)
tap("Sinkron kuota", 3); shot("3-menyinkron")
time.sleep(45); shot("4-hasil-sinkron")
tap("Akun"); tap("Saklar Muse 1")
tap("All Space"); tap("Pesan untuk semua AI")
for part in ["https://www.youtube.com/watch?v=jNQXAC9IVRw", "https://www.tiktok.com/@scout2015/video/6718335390845095173", "https://www.instagram.com/instagram/"]:
    adb("shell", "input", "text", part + "%s")
time.sleep(2); tap("Kirim", 1); time.sleep(70); check("link"); shot("5-link")
adb("shell", "input", "keyevent", "4"); time.sleep(2); shot("6-link-penuh")
check("akhir")
open("shots/catatan.txt", "w").write("\n".join(log))
for line in log:
    print(f"::notice::{line}")
