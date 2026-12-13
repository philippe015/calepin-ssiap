"""Real release APK update on a disposable emulator, via the native UI."""
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

PKG = "fr.philou.calepinssiap"


def adb(*args):
    return subprocess.check_output(["adb", *args], text=True,
                                   stderr=subprocess.STDOUT, timeout=100)


def start():
    adb("shell", "input", "keyevent", "224")
    adb("shell", "wm", "dismiss-keyguard")
    adb("shell", "am", "start", "-W", "-n", PKG + "/.NativeCalepinActivity")


def find(text, tap=False, scroll=False):
    end = time.monotonic() + 55
    last = []
    while time.monotonic() < end:
        try:
            adb("shell", "uiautomator", "dump", "/sdcard/test-update-window.xml")
            root = ET.fromstring(adb("exec-out", "cat", "/sdcard/test-update-window.xml"))
            last = []
            for n in root.iter("node"):
                if n.get("package") != PKG:
                    continue
                value = n.get("text") or n.get("content-desc") or ""
                last.append(value)
                if value.split("\n")[0] != text:
                    continue
                if tap:
                    x1, y1, x2, y2 = map(int, re.findall(r"\d+", n.get("bounds", "")))
                    adb("shell", "input", "tap", str((x1+x2)//2), str((y1+y2)//2))
                return n
        except (subprocess.CalledProcessError, ET.ParseError):
            pass
        if scroll:
            adb("shell", "input", "swipe", "360", "900", "360", "425", "340")
        time.sleep(.4)
    raise AssertionError(f"Interface : {text!r} absent ; visibles : {last[-30:]}")


def main(old, new):
    # Never run this test against a handset with an installed carnet.
    assert any(adb("shell", "getprop", p).strip() == "1" for p in ("ro.kernel.qemu", "ro.boot.qemu"))
    assert not adb("shell", "pm", "list", "packages", PKG).strip(), "Installation préexistante"
    adb("shell", "wm", "size", "720x1280")
    adb("shell", "wm", "density", "240")
    assert "Success" in adb("install", old)
    start()
    find("Calepin SSIAP")
    find("+ Nouvelle note", tap=True)
    find("Titre de la note", tap=True)
    adb("shell", "input", "text", "NoteFixtureMaj")
    adb("shell", "input", "keyevent", "4")
    find("Écrire ici…", tap=True)
    adb("shell", "input", "text", "ContenuFixtureSSIAP")
    adb("shell", "input", "keyevent", "4")
    find("Enregistrer", tap=True)
    find("Reprendre la dernière note")
    find("Thème : Automatique", tap=True)
    find("Sombre", tap=True)
    find("Thème : Sombre")
    adb("shell", "am", "force-stop", PKG)

    # No uninstall or pm clear: Android validates the update, retains state.
    assert "Success" in adb("install", "-r", new)
    start()
    package = adb("shell", "dumpsys", "package", PKG)
    assert re.search(r"(?m)^\s*versionName=1\.0\.1-signature-test\s*$", package)
    find("Thème : Sombre")
    find("Reprendre la dernière note", tap=True)
    find("Note personnelle")
    find("NoteFixtureMaj")
    find("ContenuFixtureSSIAP")
    print("PASS : installation puis mise à jour signée sans désinstallation ; note, texte et thème conservés.", flush=True)


if __name__ == "__main__":
    main(*sys.argv[1:])
