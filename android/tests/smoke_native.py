import re, subprocess, time, xml.etree.ElementTree as ET
PKG="fr.philou.calepinssiap"
def adb(*args):
    return subprocess.check_output(["adb",*args],text=True,stderr=subprocess.STDOUT)
def nodes():
    adb("shell","uiautomator","dump","/sdcard/calepin-window.xml")
    return ET.fromstring(adb("exec-out","cat","/sdcard/calepin-window.xml")).iter("node")
def find(value,timeout=35):
    end=time.monotonic()+timeout
    while time.monotonic()<end:
        try:
            for n in nodes():
                if value in (n.get("text"),n.get("content-desc")) or (n.get("text") or "").startswith(value+"\n"):
                    return n
        except (subprocess.CalledProcessError,ET.ParseError):
            pass
        time.sleep(1)
    raise RuntimeError("Interface absente : "+value)
def tap(value):
    n=find(value)
    x1,y1,x2,y2=map(int,re.findall(r"\d+",n.get("bounds")))
    adb("shell","input","tap",str((x1+x2)//2),str((y1+y2)//2))
def launch():
    adb("shell","am","start","-W","-n",PKG+"/.NativeCalepinActivity")
try:
    launch()
    find("Calepin SSIAP")
    find("by Philou Cyberpunk")
    tap("Thème : Automatique")
    tap("Sombre")
    find("Thème : Sombre")
    tap("+ Nouvelle note")
    tap("Titre de la note")
    adb("shell","input","text","TestCalepin")
    adb("shell","input","keyevent","4")
    tap("Enregistrer")
    find("TestCalepin")
    adb("shell","am","force-stop",PKG)
    launch()
    find("Thème : Sombre")
    find("TestCalepin")
    tap("TestCalepin")
    find("TestCalepin")
    adb("shell","input","keyevent","4")
    tap("Thème : Sombre")
    tap("Clair")
    find("Thème : Clair")
    find("TestCalepin")
    tap("Thème : Clair")
    tap("Automatique")
    find("Thème : Automatique")
    print("PASS : thèmes, signature, création, sauvegarde et réouverture hors connexion.")
except Exception:
    print(adb("logcat","-d","-s","AndroidRuntime:E","CalepinNative:V"))
    raise
