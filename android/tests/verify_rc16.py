from ime_visibility import ime_visibility
from backup_roundtrip import check_backup
import os, re, subprocess, time, json, base64, zlib, struct, pathlib, unicodedata, xml.etree.ElementTree as ET
PKG="fr.philou.calepinssiap"
def adb(*args):
    try:
        return subprocess.check_output(["adb",*args],text=True,stderr=subprocess.STDOUT,timeout=45)
    except subprocess.CalledProcessError as e:
        print("ADB échec :",args,"code",e.returncode,"sortie :",str(e.output)[:1200],flush=True)
        raise

def read_store(predicate=None, encrypted=False, timeout=30):
    """Read the committed AtomicFile, never its temporary .new or .bak file.
    Wait for the actual expected data, not just a successful adb command."""
    deadline=time.monotonic()+timeout
    last="aucune lecture"
    while time.monotonic()<deadline:
        try:
            result=subprocess.run(["adb","exec-out","run-as",PKG,"cat","files/calepin-native.json"],
                                  stdout=subprocess.PIPE,stderr=subprocess.PIPE,timeout=10)
            if result.returncode:
                last="adb code "+str(result.returncode)+": "+result.stderr.decode("utf-8",errors="replace")[:1000]
            else:
                raw=result.stdout
                value=raw if encrypted else json.loads(raw.decode("utf-8"))
                if (encrypted and raw.startswith(b"CSL\x01") or not encrypted and isinstance(value,list)) and (predicate is None or predicate(value)):
                    return value
                last="Le fichier ne contient pas encore les données attendues"
        except (subprocess.TimeoutExpired,UnicodeError,json.JSONDecodeError,OSError) as e:
            last=repr(e)
        print("Attente de persistance :",last,flush=True)
        time.sleep(1)
    try:
        print("Diagnostic stockage :",adb("shell","run-as",PKG,"ls","-la","files"),flush=True)
    except Exception as e:
        print("Diagnostic stockage indisponible :",repr(e),flush=True)
    raise RuntimeError("Persistance non validée après "+str(timeout)+" s : "+last)

DIAG=pathlib.Path("android-test-diagnostics")
DIAG.mkdir(exist_ok=True)
def norm(s):
    return " ".join(unicodedata.normalize("NFKC",s or "").casefold().split())
def nodes():
    adb("shell","rm","-f","/sdcard/calepin-window.xml")
    result=adb("shell","uiautomator","dump","/sdcard/calepin-window.xml")
    if "dumped to" not in result.lower():
        print("UIAutomator :",result.strip()[:400],flush=True)
    xml=adb("exec-out","cat","/sdcard/calepin-window.xml")
    (DIAG/"last-window.xml").write_text(xml,encoding="utf-8")
    return ET.fromstring(xml).iter("node")
def matches_ui_node(n,wanted,node_class=None,clickable=None):
    if n.get("package")!=PKG:
        return False
    if node_class is not None and n.get("class")!=node_class:
        return False
    if clickable is not None and n.get("clickable")!=str(clickable).lower():
        return False
    text=n.get("text") or ""
    desc=n.get("content-desc") or ""
    return wanted in (norm(text),norm(desc),norm(text.split("\n")[0]))

def test_ui_selector():
    # Reproduce the ambiguity: the input contains the same text as the result.
    query="Exutoire en toiture"
    field=ET.Element("node",{"package":PKG,"class":"android.widget.EditText","clickable":"true","text":query})
    row=ET.Element("node",{"package":PKG,"class":"android.widget.Button","clickable":"true","text":query+"\nSSIAP 1 et 2"})
    heading=ET.Element("node",{"package":PKG,"class":"android.widget.TextView","clickable":"false","text":query})
    disabled=ET.Element("node",{"package":PKG,"class":"android.widget.Button","clickable":"false","text":query})
    candidates=[field,row,heading,disabled]
    wanted=norm(query)
    assert [n for n in candidates if matches_ui_node(n,wanted,"android.widget.Button",True)]==[row]
    assert [n for n in candidates if matches_ui_node(n,wanted,"android.widget.TextView")]==[heading]
    assert [n for n in candidates if matches_ui_node(n,wanted,"android.widget.EditText")]==[field]
    print("PASS : sélecteurs UI distincts pour champ de recherche, bouton de résultat et titre.",flush=True)

def find(value,timeout=60,scroll=False,*,node_class=None,clickable=None):
    end=time.monotonic()+timeout
    wanted=norm(value)
    seen=[]
    # Home grows as modules are added. Search real visible UI nodes in both
    # directions, reversing at a scroll boundary instead of assuming the top.
    direction="up" if scroll=="up" else "down"
    previous_signature=None
    while time.monotonic()<end:
        try:
            seen=[]
            for n in nodes():
                if n.get("package")!=PKG:
                    continue
                text=n.get("text") or ""
                desc=n.get("content-desc") or ""
                if text or desc:
                    seen.append((text,desc,n.get("class"),n.get("clickable")) if node_class is not None or clickable is not None else (text,desc))
                if matches_ui_node(n,wanted,node_class,clickable):
                    bounds=list(map(int,re.findall(r"\d+",n.get("bounds") or "")))
                    if len(bounds)==4 and bounds[2]>bounds[0] and bounds[3]>bounds[1]:
                        return n
        except (subprocess.CalledProcessError,ET.ParseError) as e:
            print("Lecture interface : ",str(e)[:240],flush=True)
        crash=adb("logcat","-d","-s","AndroidRuntime:E")
        if "FATAL EXCEPTION" in crash and "Process: "+PKG in crash:
            raise RuntimeError("Crash Android détecté : "+crash)
        if scroll:
            signature=tuple(seen)
            if signature and signature==previous_signature:
                direction="up" if direction=="down" else "down"
            previous_signature=signature
            size=adb("shell","wm","size").strip().splitlines()[-1]
            width,height=map(int,re.findall(r"\d+",size)[-2:])
            start_y,end_y=(height*3//4,height//3) if direction=="down" else (height//3,height*3//4)
            adb("shell","input","swipe",str(width//2),str(start_y),str(width//2),str(end_y),"350")
        time.sleep(1)
    raise RuntimeError("Interface absente : "+value+" ; classe attendue : "+str(node_class)+" ; cliquable : "+str(clickable)+" ; éléments visibles : "+repr(seen))
def tap(value,scroll=False):
    n=find(value,scroll=scroll)
    x1,y1,x2,y2=map(int,re.findall(r"\d+",n.get("bounds")))
    adb("shell","input","tap",str((x1+x2)//2),str((y1+y2)//2))
    print("Action : "+value,flush=True)
def launch():
    adb("wait-for-device")
    adb("shell","input","keyevent","224")
    adb("shell","wm","dismiss-keyguard")
    adb("shell","am","start","-W","-n",PKG+"/.NativeCalepinActivity")
    # Emulator startup occasionally leaves the launcher or keyguard in front.
    # Only repeat the launch if our activity is not visible; never reset app data.
    for attempt in range(3):
        try:
            find("Calepin SSIAP",timeout=20,scroll="up")
            return
        except RuntimeError as e:
            if "Crash Android" in str(e) or attempt==2:
                raise
            print("Accueil non visible : nouvelle activation",flush=True)
            focus=adb("shell","dumpsys","window")
            if "Application Not Responding: com.google.android.apps.nexuslauncher" in focus:
                # The stock launcher, not Calepin, sometimes hangs during AVD boot.
                adb("shell","am","force-stop","com.google.android.apps.nexuslauncher")
            adb("shell","input","keyevent","224")
            adb("shell","wm","dismiss-keyguard")
            adb("shell","am","start","-W","-n",PKG+"/.NativeCalepinActivity")
def keyboard_state():
    last=None
    for attempt in range(3):
        try:
            state=adb("shell","dumpsys","-t","15","window")
            visible=ime_visibility(state)
            if visible is not None:
                print("Visibilité IME (WindowManager) :",visible,flush=True)
                return visible
            last=RuntimeError("Sources IME absentes ou contradictoires")
            (DIAG/"ime-window.txt").write_text(state,encoding="utf-8")
        except (subprocess.CalledProcessError,subprocess.TimeoutExpired) as e:
            last=e
        time.sleep(attempt+1)
    raise RuntimeError("Impossible de confirmer la visibilité réelle du clavier") from last

def hide_keyboard():
    if not keyboard_state():
        return
    adb("shell","input","keyevent","4")
    # Wait for the real insets to settle; never send Back again blindly.
    for _ in range(5):
        time.sleep(0.6)
        if not keyboard_state():
            return
    raise RuntimeError("Le clavier Android reste réellement visible après fermeture")
def cancel_photo_import():
    tap("Importer photo",scroll=True)
    deadline=time.monotonic()+25
    while time.monotonic()<deadline:
        window=adb("shell","dumpsys","window")
        if any("documentsui" in line.lower() for line in window.splitlines() if "mCurrentFocus" in line):
            adb("shell","input","keyevent","4")
            find("Note personnelle",scroll="up")
            return
        time.sleep(0.5)
    raise RuntimeError("Le sélecteur Android de photos n’a pas pris le focus")

def diagnostics():
    for name,args in [
        ("logcat.txt",("logcat","-d","-s","AndroidRuntime:E","CalepinNative:V")),
        ("windows.txt",("shell","dumpsys","window")),
        ("activities.txt",("shell","dumpsys","activity","activities"))]:
        try:
            (DIAG/name).write_text(adb(*args),encoding="utf-8")
        except Exception as exc:
            print("Diagnostic indisponible :",name,exc)
    try:
        (DIAG/"screen.png").write_bytes(subprocess.check_output(["adb","exec-out","screencap","-p"]))
    except Exception as exc:
        print("Capture indisponible :",exc)
    try:
        list(nodes())
    except Exception:
        pass
def check_terrain():
    tap("Terrain Academy — cas pratiques",scroll=True)
    find("140 cas illustrés · 70 SSIAP 1 + 70 SSIAP 2 · hors connexion",scroll=True)
    tap("Cas en duo — 20 situations",scroll=True)
    tap("Salle de conférence",scroll=True)
    find("Cas 1/2 · Score 0/0")
    find("Agent")
    tap("Agrandir la situation · Trois chaises supplémentaires dans l’allée centrale.",scroll=True)
    find("Illustration agrandie · Les places de dernière minute")
    tap("+ Zoom")
    tap("Fermer l’image")
    tap("Les chaises ne sont pas de la même couleur",scroll=True)
    find("Réponse incorrecte",scroll=True)
    tap("Cas suivant",scroll=True)
    find("Cas 2/2 · Score 0/1")
    find("Chef d’équipe")
    tap("La confirmation sur place de l’allée libre et de la disposition prévue",scroll=True)
    tap("Voir le bilan",scroll=True)
    find("Résultat : 1/2 · 10,0/20")
    tap("Rejouer les erreurs — 1 cas",scroll=True)
    find("Cas 1/1 · Score 0/0")
    tap("L’allée prévue pour circuler est occupée par des sièges",scroll=True)
    tap("Voir le bilan",scroll=True)
    find("Résultat : 1/1 · 20,0/20")
    tap("Quitter Terrain Academy")
    find("Tous les 140 cas",scroll=True)
    tap("Intensif SSIAP 2 — 70 cas",scroll=True)
    find("Cas 1/70 · Score 0/0")
    find("SSIAP 2",scroll=True)
    tap("Quitter Terrain Academy")
    tap("SSIAP 1 — 10 cas",scroll=True)
    find("Cas 1/10 · Score 0/0")
    find("SSIAP 1",scroll=True)
    assert find("Cas suivant",scroll=True).get("enabled")=="false", "Avancement possible sans réponse"
    tap("Quitter Terrain Academy")
    find("Terrain Academy")
    tap("Fermer Terrain Academy")
    print("PASS : Terrain Academy hors connexion, zoom, duo illustré, bilan, reprise et séries par niveau.")

def check_pc_training():
    tap("Simulateur PC sécurité incendie",scroll=True)
    find("SSIAP 2 · 8 scénarios · 32 décisions · hors connexion",scroll=True)
    tap("ERP — Départ de feu dans un commerce",scroll=True)
    find("ALARME FEU · réserve niveau 0",scroll=True)
    tap("Agrandir la scène · Rayonnages de la réserve au niveau 0.",scroll=True)
    find("Illustration agrandie · ALARME FEU · réserve niveau 0")
    tap("Fermer l’image")
    tap("Identifier la zone et organiser la levée de doute selon les consignes, en maintenant le PC tenu.",scroll=True)
    tap("Incident suivant",scroll=True)
    find("FEU CONFIRMÉ · fumée visible",scroll=True)
    tap("Attendre la fin d’une tentative d’extinction avant toute alerte.",scroll=True)
    find("Relance radio simulée",scroll=True)
    tap("Feu éteint, réserve accessible.",scroll=True)
    find("Cette affirmation n’est pas établie. Relisez le journal et reformulez.",scroll=True)
    tap("Fumée visible, agent en zone sûre.",scroll=True)
    find("Transmission validée",scroll=True)
    tap("Journal du PC")
    find("Journal fictif du PC")
    tap("Fermer le journal")
    tap("Incident suivant",scroll=True)
    find("ANOMALIE · issue encombrée")
    tap("Faire orienter les occupants vers les cheminements utilisables selon les consignes et signaler l’obstacle.",scroll=True)
    tap("Incident suivant",scroll=True)
    find("SECOURS · arrivée annoncée")
    tap("Communiquer localisation, faits confirmés, personnes menacées et état connu des installations ; préparer l’accueil.",scroll=True)
    tap("Terminer l’exercice",scroll=True)
    find("Résultat indicatif : 3/4 · 15,0/20")
    find("Priorités critiques à revoir · 1 erreur(s) critique(s)")
    tap("Reprendre les incidents à revoir (1)",scroll=True)
    find("Avant cet incident",scroll=True)
    find("FEU CONFIRMÉ · fumée visible",scroll=True)
    tap("Déclencher l’organisation d’urgence prévue, alerter les secours et coordonner la mise en sécurité.",scroll=True)
    tap("Terminer l’exercice",scroll=True)
    find("Résultat indicatif : 1/1 · 20,0/20")
    tap("Retour au simulateur")
    tap("Historique du simulateur",scroll=True)
    tap("Fermer")
    tap("Fermer simulateur")
    print("PASS : simulateur PC illustré hors ligne, relance radio, journal, bilan et reprise ciblée.",flush=True)

def capture_panel(name):
    (DIAG/(name+".png")).write_bytes(subprocess.check_output(["adb","exec-out","screencap","-p"],timeout=20))

adb("logcat","-c")
adb("shell","wm","size","720x1280")
adb("shell","wm","density","240")
adb("shell","settings","put","system","screen_off_timeout","2147483647")
launch()
tap("Simulateur SSI",scroll=True)
for _ in range(25):
    time.sleep(1)
    if "SSI_PANEL_READY" in adb("logcat","-d","-s","CalepinNative:I"):break
time.sleep(2)
capture_panel("1-veille")
adb("shell","input","tap","450","115")
time.sleep(1)
capture_panel("2-choix")
def screen(name):
    try:
        tree=list(nodes())
        (DIAG/(name+".xml")).write_bytes((DIAG/"last-window.xml").read_bytes())
        for n in tree:
            a=(n.get("text") or "")+" "+(n.get("content-desc") or "")
            if any(k in a.lower() for k in ["vapeur","radio","levée","cuisine","00:15","enregistrer","confir","00:45"]):
                print(name,a[:130],n.get("bounds"))
        return tree
    except Exception as e:
        print(str(e)[:200])
        return []
tree=screen("2-choix")
x,y=345,754
for n in tree:
    if "Vapeur en cuisine" in str(n.attrib) or "ex-steam" in str(n.attrib):
        l,t,r,b=map(int,re.findall(r"\d+",n.get("bounds")))
        x,y=(l+r)//2,(t+b)//2
        break
print("Sélection",x,y)
adb("shell","input","tap",str(x),str(y))
start=time.monotonic()
for at in [2,13,17,21]:
    time.sleep(max(0,start+at-time.monotonic()))
    capture_panel("temps-"+str(at))
screen("3-resultat")
print(adb("logcat","-d","-s","AndroidRuntime:E","CalepinNative:I","chromium:E")[-1100:])
