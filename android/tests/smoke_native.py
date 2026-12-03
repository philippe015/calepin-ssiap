import re, subprocess, time, json, xml.etree.ElementTree as ET
PKG="fr.philou.calepinssiap"
def adb(*args):
    return subprocess.check_output(["adb",*args],text=True,stderr=subprocess.STDOUT)
def nodes():
    adb("shell","rm","-f","/sdcard/calepin-window.xml")
    adb("shell","uiautomator","dump","/sdcard/calepin-window.xml")
    return ET.fromstring(adb("exec-out","cat","/sdcard/calepin-window.xml")).iter("node")
def find(value,timeout=45,scroll=False):
    end=time.monotonic()+timeout
    while time.monotonic()<end:
        try:
            for n in nodes():
                if value in (n.get("text"),n.get("content-desc")) or (n.get("text") or "").startswith(value+"\n"):
                    return n
        except (subprocess.CalledProcessError,ET.ParseError):
            pass
        crash=adb("logcat","-d","-s","AndroidRuntime:E")
        if "FATAL EXCEPTION" in crash and "Process: "+PKG in crash:
            raise RuntimeError("Crash Android détecté : "+crash)
        if scroll:
            size=adb("shell","wm","size").strip().splitlines()[-1]
            width,height=map(int,re.findall(r"\d+",size)[-2:])
            adb("shell","input","swipe",str(width//2),str(height*3//4),str(width//2),str(height//3),"350")
        time.sleep(1)
    raise RuntimeError("Interface absente : "+value)
def tap(value,scroll=False):
    n=find(value,scroll=scroll)
    x1,y1,x2,y2=map(int,re.findall(r"\d+",n.get("bounds")))
    adb("shell","input","tap",str((x1+x2)//2),str((y1+y2)//2))
def launch():
    adb("shell","am","start","-W","-n",PKG+"/.NativeCalepinActivity")
try:
    adb("logcat","-c")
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
    find("Appareil photo")
    find("Importer photo")
    tap("Photos du cours · 0")
    find("Photos du cours")
    tap("Fermer")
    tap("Manuscrit · 0 trait(s)")
    n=find("Surface manuscrite")
    x1,y1,x2,y2=map(int,re.findall(r"\d+",n.get("bounds")))
    cx,cy=(x1+x2)//2,(y1+y2)//2
    adb("shell","input","swipe",str(cx-15),str(cy-12),str(cx+15),str(cy+12),"450")
    find("1 trait(s) · Doigt et stylet")
    tap("Terminer le manuscrit")
    find("Manuscrit · 1 trait(s)")
    tap("Enregistrer")
    find("TestCalepin",scroll=True)
    saved=json.loads(adb("shell","run-as",PKG,"cat","files/calepin-native.json"))
    assert len(next(n for n in saved if n["title"]=="TestCalepin")["ink"])==1
    adb("shell","am","force-stop",PKG)
    launch()
    find("Thème : Sombre")
    find("TestCalepin",scroll=True)
    tap("TestCalepin",scroll=True)
    find("TestCalepin",scroll=True)
    tap("Manuscrit · 1 trait(s)")
    find("1 trait(s) · Doigt et stylet")
    tap("Terminer le manuscrit")
    adb("shell","input","keyevent","4")
    tap("Thème : Sombre")
    tap("Clair")
    find("Thème : Clair")
    find("TestCalepin",scroll=True)
    size=adb("shell","wm","size").strip().splitlines()[-1]
    width,height=map(int,re.findall(r"\d+",size)[-2:])
    adb("shell","input","swipe",str(width//2),str(height//3),str(width//2),str(height*3//4),"350")
    tap("Thème : Clair")
    tap("Automatique")
    find("Thème : Automatique")
    print("PASS : thèmes, manuscrit, sauvegarde vectorielle et réouverture hors connexion.")
except Exception:
    print(adb("logcat","-d","-s","AndroidRuntime:E","CalepinNative:V"))
    raise
