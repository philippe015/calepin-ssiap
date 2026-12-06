from ime_visibility import ime_visibility
import re, subprocess, time, json, base64, zlib, struct, pathlib, unicodedata, xml.etree.ElementTree as ET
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
    xml=adb("exec-out","cat","/sdcard/calepin-window.xml")
    (DIAG/"last-window.xml").write_text(xml,encoding="utf-8")
    return ET.fromstring(xml).iter("node")
def find(value,timeout=60,scroll=False):
    end=time.monotonic()+timeout
    wanted=norm(value)
    seen=[]
    while time.monotonic()<end:
        try:
            seen=[]
            for n in nodes():
                if n.get("package")!=PKG:
                    continue
                text=n.get("text") or ""
                desc=n.get("content-desc") or ""
                if text or desc:
                    seen.append((text,desc))
                if wanted in (norm(text),norm(desc),norm(text.split("\n")[0])):
                    bounds=list(map(int,re.findall(r"\d+",n.get("bounds") or "")))
                    if len(bounds)==4 and bounds[2]>bounds[0] and bounds[3]>bounds[1]:
                        return n
        except (subprocess.CalledProcessError,ET.ParseError) as e:
            print("Lecture interface : ",str(e)[:240],flush=True)
        crash=adb("logcat","-d","-s","AndroidRuntime:E")
        if "FATAL EXCEPTION" in crash and "Process: "+PKG in crash:
            raise RuntimeError("Crash Android détecté : "+crash)
        if scroll:
            size=adb("shell","wm","size").strip().splitlines()[-1]
            width,height=map(int,re.findall(r"\d+",size)[-2:])
            adb("shell","input","swipe",str(width//2),str(height*3//4),str(width//2),str(height//3),"350")
        time.sleep(1)
    raise RuntimeError("Interface absente : "+value+" ; éléments visibles : "+repr(seen))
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
            find("Calepin SSIAP",timeout=20)
            return
        except RuntimeError as e:
            if "Crash Android" in str(e) or attempt==2:
                raise
            print("Accueil non visible : nouvelle activation",flush=True)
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
try:
    adb("logcat","-c")
    adb("shell","wm","size","720x1280")
    adb("shell","wm","density","240")
    adb("shell","settings","put","system","screen_off_timeout","2147483647")
    launch()
    find("Calepin SSIAP")
    find("by Philou Cyberpunk")
    tap("Scanner document")
    find("Prendre une photo")
    find("Importer un document")
    tap("Annuler")
    tap("Reconnaissance OCR")
    find("Prendre une photo")
    find("Importer un document")
    tap("Annuler")
    find("Calepin SSIAP")
    print("PASS : raccourcis Scanner et OCR sur l’accueil.")
    tap("Thème : Automatique")
    tap("Sombre")
    find("Thème : Sombre")
    tap("+ Nouvelle note")
    tap("Titre de la note")
    adb("shell","input","text","TestCalepin")
    hide_keyboard()
    find("Appareil photo")
    find("Importer photo")
    tap("Photos du cours · 0")
    find("Photos du cours")
    find("Aucune photo pour cette note. Utilisez Appareil photo ou Importer photo.")
    tap("Fermer")
    find("Note personnelle")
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
    saved=read_store()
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
    find("Note personnelle")
    find("Manuscrit · 1 trait(s)")
    tap("Retour")
    find("Calepin SSIAP")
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
    # Synthetic PNG fixture tests actual gallery rendering and searchable caption persistence.
    # It does not simulate a hardware camera capture.
    adb("shell","am","force-stop",PKG)
    saved=read_store()
    def chunk(kind,data):
        return struct.pack(">I",len(data))+kind+data+struct.pack(">I",zlib.crc32(kind+data)&0xffffffff)
    png=b"\x89PNG\r\n\x1a\n"+chunk(b"IHDR",struct.pack(">IIBBBBB",400,300,8,2,0,0,0))+chunk(b"IDAT",zlib.compress((b"\0"+b"\x20\x90\xc0"*400)*300))+chunk(b"IEND",b"")
    note=next(n for n in saved if n["title"]=="TestCalepin")
    # Printed document for actual offline OCR. Retains the original synthetic-image checks.
    fixture=DIAG/"ocr-fixture.png"
    subprocess.run(["java","-Djava.awt.headless=true","android/tests/OcrFixture.java",str(fixture)],check=True)
    png=fixture.read_bytes()
    note["images"]=["data:image/png;base64,"+base64.b64encode(png).decode()]
    note["photoMeta"]=[{"caption":"","addedAt":0}]
    subprocess.run(["adb","shell","run-as",PKG,"tee","files/calepin-native.json"],input=json.dumps(saved),text=True,stdout=subprocess.DEVNULL,check=True)
    launch()
    tap("TestCalepin",scroll=True)
    tap("Photos du cours · 1",scroll=True)
    tap("Photo 1")
    find("Photo zoomable")
    tap("+ Zoom")
    tap("Légende de la photo")
    adb("shell","input","text","SupportSSI")
    hide_keyboard()
    tap("Enregistrer légende")
    find("Note personnelle")
    find("Photos du cours · 1")
    saved=read_store()
    assert next(n for n in saved if n["title"]=="TestCalepin")["photoMeta"][0]["caption"]=="SupportSSI"
    tap("Retour")
    find("Calepin SSIAP")
    tap("Rechercher une note",scroll=True)
    adb("shell","input","text","SupportSSI")
    hide_keyboard()
    find("TestCalepin",scroll=True)
    print("PASS : thèmes, manuscrit, persistance, galerie et légende de photo.")
    adb("shell","am","force-stop",PKG)
    launch()
    tap("Calendrier / Agenda")
    find("Fermer agenda")
    tap("+ Nouvel événement",scroll=True)
    find("Note personnelle")
    tap("Titre de la note")
    adb("shell","input","text","FormationTest")
    hide_keyboard()
    tap("Enregistrer")
    find("Calepin SSIAP")
    saved=read_store()
    event=next(n for n in saved if n["title"]=="FormationTest")
    assert event["agendaDate"]==adb("shell","date","+%Y-%m-%d").strip()
    assert event["agendaType"]=="Formation" and event["agendaTime"]==""
    adb("shell","am","force-stop",PKG)
    launch()
    tap("Calendrier / Agenda")
    find("Événement FormationTest",scroll=True)
    tap("Événement FormationTest",scroll=True)
    find("FormationTest")
    print("PASS : événement agenda créé, enregistré et rouvert après redémarrage.")
    tap("Retour")
    find("Calepin SSIAP")
    tap("Calendrier / Agenda")
    find("* Jour férié national · • Événement personnel",scroll=True)
    tap("Fermer agenda")
    # The fixed-date check uses the current year, navigating to December.
    tap("Calendrier / Agenda")
    year,month=map(int,adb("shell","date","+%Y-%m").strip().split("-"))
    for _ in range(12-month):
        tap("Mois suivant")
    tap("Date "+str(year)+"-12-25 · Jour férié : Noël",scroll=True)
    find("Jour férié : Noël",scroll=True)
    print("PASS : jour férié visible et consultable dans l’agenda.")
    tap("Fermer agenda")
    find("Calepin SSIAP")
    tap("Aide-mémoire juridique")
    tap("CPP 53 – Flagrant délit")
    find("Article 53 du Code de procédure pénale",scroll=True)
    tap("Retour aux fiches")
    tap("CPP 73 – Interpellation")
    find("Article 73 du Code de procédure pénale",scroll=True)
    tap("Retour aux fiches")
    tap("CSI R631-10 – Déontologie")
    find("Article R631-10 du Code de la sécurité intérieure",scroll=True)
    tap("Retour aux fiches")
    tap("CP 223-6 – Assistance à personne")
    find("Article 223-6 du Code pénal",scroll=True)
    find("Procédure : protéger, alerter, secourir",scroll=True)
    print("PASS : quatre fiches juridiques accessibles hors connexion.")
    for title,heading in [
        ("CP 122-5 – Légitime défense","Article 122-5 du Code pénal"),
        ("CP 122-6 – Présomption","Article 122-6 du Code pénal"),
        ("CP 122-7 – État de nécessité","Article 122-7 du Code pénal"),
        ("CPP 78-2 – Contrôle d’identité","Article 78-2 du Code de procédure pénale"),
        ("CSI L613-2 – Bagages et palpations","Article L613-2 du Code de la sécurité intérieure"),
        ("RGPD – Protection des données","RGPD – articles 5, 6 et 32")]:
        tap("Retour aux fiches")
        tap(title,scroll=True)
        find(heading,scroll=True)
    for title,heading in [
        ("Travail L1152-1 – Harcèlement moral","Article L1152-1 du Code du travail"),
        ("Travail L1153-1 – Harcèlement sexuel","Article L1153-1 du Code du travail"),
        ("Travail L1152-2 / L1153-2 – Protection","Articles L1152-2 et L1153-2 du Code du travail"),
        ("Travail L1154-1 – Preuve et recours","Article L1154-1 du Code du travail"),
        ("CPP 15-3 / 40 / 8 – Dépôt de plainte","Article 15-3 du Code de procédure pénale")]:
        tap("Retour aux fiches")
        tap(title,scroll=True)
        find(heading,scroll=True)
    tap("Retour aux fiches")
    tap("Rechercher un article")
    adb("shell","input","text","122-5")
    hide_keyboard()
    tap("CP 122-5 – Légitime défense")
    find("Article 122-5 du Code pénal")
    tap("Retour aux fiches")
    tap("Fermer les fiches")
    find("Calepin SSIAP")
    tap("Mes formations")
    find("FormationTest",scroll=True)
    tap("Fermer formations")
    tap("Rapports et modèles")
    tap("Ronde de sécurité")
    find("Ronde de sécurité")
    n=find("Écrire ici…",scroll=True)
    assert "Points vérifiés" in (n.get("text") or ""), "Modèle de ronde incomplet"
    tap("Retour")
    find("Calepin SSIAP")
    print("PASS : quinze fiches, recherche juridique, formations et modèles de rapports.")
    tap("TestCalepin",scroll=True)
    tap("Photos du cours · 1",scroll=True)
    tap("Photo 1 · SupportSSI")
    tap("Scanner le document")
    find("Quatre coins du document")
    tap("Rotation 90°")
    tap("Réinitialiser les coins")
    tap("Aperçu du scan")
    find("Aperçu du document")
    tap("Enregistrer le scan")
    find("Photos du cours · 2")
    saved=read_store()
    note=next(n for n in saved if n["title"]=="TestCalepin")
    assert len(note["images"])==2 and note["images"][0].startswith("data:image/png;")
    assert note["images"][1].startswith("data:image/jpeg;") and note["photoMeta"][1]["caption"]=="Scan · SupportSSI"
    tap("Scanner document")
    tap("Utiliser une photo de la note")
    tap("Photo 1 · SupportSSI")
    find("Scanner de documents")
    tap("Réinitialiser les coins")
    tap("Enregistrer le scan")
    find("Photos du cours · 3")
    saved=read_store()
    note=next(n for n in saved if n["title"]=="TestCalepin")
    assert len(note["images"])==3 and note["images"][0].startswith("data:image/png;") and note["images"][2].startswith("data:image/jpeg;")
    tap("Retour")
    find("Calepin SSIAP")
    print("PASS : scanner, rotation, aperçu, enregistrement direct et conservation de l’original.")
    tap("TestCalepin",scroll=True)
    tap("PDF multipage",scroll=True)
    find("3 page(s) sélectionnée(s) sur 3")
    tap("Descendre photo 1")
    find("Page 1 · Photo 2 · Scan · SupportSSI")
    tap("Inclure photo 1")
    find("2 page(s) sélectionnée(s) sur 3")
    tap("Aperçu photo 2")
    find("Aperçu photo 2")
    tap("Retour aux pages")
    tap("Tout désélectionner")
    find("0 page(s) sélectionnée(s) sur 3")
    tap("Tout sélectionner")
    find("3 page(s) sélectionnée(s) sur 3")
    tap("Exporter le PDF")
    find("Exporter un PDF non chiffré ?")
    tap("Annuler")
    tap("Fermer PDF")
    find("Note personnelle")
    tap("Retour")
    find("Calepin SSIAP")
    print("PASS : sélection, ordre, aperçu et confirmation PDF multipage.")
    tap("TestCalepin",scroll=True)
    tap("Photos du cours · 3",scroll=True)
    tap("Photo 1 · SupportSSI")
    tap("Lire le texte OCR")
    find("Texte reconnu",timeout=180)
    result=find("Texte OCR")
    assert "FORMATION" in (result.get("text") or "").upper(), "Le moteur OCR n’a pas reconnu le texte imprimé"
    tap("Enregistrer le texte")
    find("Note personnelle")
    saved=read_store()
    note=next(n for n in saved if n["title"]=="TestCalepin")
    assert "FORMATION" in note["photoMeta"][0]["ocrText"].upper()
    tap("Reconnaissance OCR")
    tap("Utiliser une photo de la note")
    tap("Photo 1 · SupportSSI")
    find("Texte reconnu")
    tap("Ajouter à la note")
    find("Note personnelle")
    saved=read_store(lambda notes: any(n.get("title")=="TestCalepin" and "FORMATION" in n.get("content","").upper() for n in notes))
    assert "FORMATION" in next(n for n in saved if n["title"]=="TestCalepin")["content"].upper()
    tap("Retour")
    find("Calepin SSIAP")
    tap("Rechercher une note",scroll=True)
    adb("shell","input","text","PREVENTION")
    hide_keyboard()
    find("TestCalepin",scroll=True)
    adb("shell","am","force-stop",PKG)
    launch()
    find("Calepin SSIAP")
    print("PASS : OCR hors connexion, texte conservé, insertion et recherche.")
    tap("TestCalepin",scroll=True)
    tap("Classer dans un dossier",scroll=True)
    tap("Nom du dossier")
    adb("shell","input","text","SSIAP%s1")
    tap("Sous-dossier / chapitre")
    adb("shell","input","text","Incendie")
    hide_keyboard()
    tap("Classer")
    find("Dossier : SSIAP 1 / Incendie",scroll=True)
    # Return to top to save / leave the editor.
    size=adb("shell","wm","size").strip().splitlines()[-1]
    width,height=map(int,re.findall(r"\d+",size)[-2:])
    for _ in range(4):
        adb("shell","input","swipe",str(width//2),str(height//3),str(width//2),str(height*3//4),"250")
    tap("Enregistrer")
    find("Calepin SSIAP")
    saved=read_store()
    note=next(n for n in saved if n["title"]=="TestCalepin")
    assert note["folder"]=="SSIAP 1" and note["chapter"]=="Incendie" and len(note["images"])==3
    tap("Mes formations")
    tap("Dossier SSIAP 1")
    tap("Couleur du dossier")
    tap("Vert")
    tap("Chapitre Incendie")
    find("TestCalepin",scroll=True)
    tap("Fermer formations")
    saved=read_store()
    assert next(n for n in saved if n["title"]=="TestCalepin")["folderColor"]==2
    adb("shell","am","force-stop",PKG)
    launch()
    tap("Mes formations")
    tap("Dossier SSIAP 1")
    tap("Chapitre Incendie")
    find("TestCalepin",scroll=True)
    tap("Fermer formations")
    find("Calepin SSIAP")
    print("PASS : classement, sous-dossier, couleur, photos conservées et persistance.")
    adb("shell","pm","grant",PKG,"android.permission.RECORD_AUDIO")
    tap("TestCalepin",scroll=True)
    tap("Audio · 0",scroll=True)
    tap("+ Enregistrer un audio")
    find("Autorisation d’enregistrer")
    tap("J’ai l’autorisation")
    find("Pause audio",timeout=45)
    time.sleep(2)
    tap("Pause audio")
    find("Reprendre audio")
    tap("Reprendre audio")
    time.sleep(2)
    tap("Terminer audio")
    find("Audio · 1",scroll=True)
    saved=read_store(lambda notes:any(n.get("title")=="TestCalepin" and len(n.get("audio",[]))==1 for n in notes))
    clip=next(n for n in saved if n["title"]=="TestCalepin")["audio"][0]
    raw_audio=base64.b64decode(clip["data"])
    assert raw_audio[4:8]==b"ftyp" and clip["durationMs"]>=1000
    tap("Audio · 1")
    tap(clip["name"]+" · "+str(clip["durationMs"]//60000).zfill(2)+":"+str((clip["durationMs"]//1000)%60).zfill(2))
    tap("Lecture audio")
    find("Pause lecture",timeout=10)
    tap("Fermer")
    size=adb("shell","wm","size").strip().splitlines()[-1]
    width,height=map(int,re.findall(r"\d+",size)[-2:])
    for _ in range(4):
        adb("shell","input","swipe",str(width//2),str(height//3),str(width//2),str(height*3//4),"250")
    tap("Retour")
    find("Calepin SSIAP")
    print("PASS : enregistrement audio, pause, reprise, persistance M4A et lecture.")
    adb("shell","am","force-stop",PKG)
    saved=read_store()
    voice=next(n for n in saved if n["title"]=="TestCalepin")["audio"][0]
    voice["data"]=base64.b64encode((DIAG/"voice-fixture.m4a").read_bytes()).decode()
    voice["name"]="VoixTest"
    voice["durationMs"]=8000
    # Valid one-page PDF fixture, injected into the existing private-store test fixture.
    pdf=bytearray(b"%PDF-1.4\n")
    offsets=[0]
    for index,obj in enumerate([b"<< /Type /Catalog /Pages 2 0 R >>",b"<< /Type /Pages /Kids [3 0 R] /Count 1 >>",b"<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << >> >>"],1):
        offsets.append(len(pdf))
        pdf.extend(str(index).encode()+b" 0 obj\n"+obj+b"\nendobj\n")
    xref=len(pdf)
    pdf.extend(b"xref\n0 4\n0000000000 65535 f \n")
    for offset in offsets[1:]:
        pdf.extend(f"{offset:010d} 00000 n \n".encode())
    pdf.extend(b"trailer\n<< /Size 4 /Root 1 0 R >>\nstartxref\n"+str(xref).encode()+b"\n%%EOF\n")
    next(n for n in saved if n["title"]=="TestCalepin")["pdfAttachments"]=[{"id":"pdf-fixture","name":"DocumentTest.pdf","data":base64.b64encode(pdf).decode()}]
    subprocess.run(["adb","shell","run-as",PKG,"tee","files/calepin-native.json"],input=json.dumps(saved),text=True,stdout=subprocess.DEVNULL,check=True)
    launch()
    tap("TestCalepin",scroll=True)
    tap("Audio · 1",scroll=True)
    tap("VoixTest · 00:08")
    tap("Transcrire en français")
    find("Transcription audio",timeout=240)
    result=find("Texte transcrit")
    recognized=norm(result.get("text") or "")
    assert any(word in recognized for word in ("bonjour","sécurité","incendie")), "Reconnaissance locale non démontrée : "+recognized
    tap("Enregistrer transcription")
    find("Note personnelle")
    saved=read_store(lambda notes:any(n.get("title")=="TestCalepin" and n.get("audio",[{}])[0].get("transcript") for n in notes))
    clip=next(n for n in saved if n["title"]=="TestCalepin")["audio"][0]
    assert clip["transcript"].strip()
    tap("Audio · 1",scroll=True)
    tap("VoixTest · 00:08")
    tap("Transcrire en français")
    find("Transcription audio")
    tap("Ajouter à la note")
    find("Note personnelle")
    read_store(lambda notes:any(n.get("title")=="TestCalepin" and "[Transcription audio" in n.get("content","") for n in notes))
    tap("Retour")
    find("Calepin SSIAP")
    print("PASS : reconnaissance Vosk française hors connexion, stockage et ajout à la note.")
    tap("Menu")
    tap("Gestion du stockage",scroll=True)
    find("Gestion du stockage")
    assert any(any(q in (n.get("text") or "") for q in ["32,0 Mio","48,0 Mio","64,0 Mio"]) and "Carnet :" in (n.get("text") or "") for n in nodes()), "Quota du carnet incorrect"
    assert any("1 audio(s)" in (n.get("text") or "") for n in nodes()), "Compteur audio incorrect"
    assert any("1 PDF" in (n.get("text") or "") for n in nodes()), "Compteur PDF incorrect"
    find("Photos compactes (nouvelles photos ordinaires)",scroll=True)
    tap("Nettoyer les fichiers temporaires anciens",scroll=True)
    find("Nettoyer le cache temporaire ?")
    tap("Annuler")
    tap("Fermer")
    find("Calepin SSIAP")
    print("PASS : tableau de stockage et comptage des audios.")
    tap("Menu")
    tap("Backup Pro",scroll=True)
    find("Backup Pro")
    tap("Créer une sauvegarde")
    find("Sauvegarde chiffrée")
    tap("Annuler")
    find("Calepin SSIAP")
    print("PASS : accès Backup Pro et préparation de la sauvegarde chiffrée.")
    tap("Assistant SSIAP Intelligence",scroll=True)
    find("SSIAP Intelligence")
    tap("Moteur IA local")
    find("Mode du moteur IA",scroll=True)
    find("Tester le moteur IA",scroll=True)
    find("Télécharger Gemma 4 E2B GPU · 2,34 Go",scroll=True)
    find("Gemma 3 270M léger · 304 Mo",scroll=True)
    find("Importer un modèle .litertlm",scroll=True)
    tap("Fermer")
    n=find("Votre question SSIAP")
    tap("Votre question SSIAP")
    adb("shell","input","text","SDI")
    hide_keyboard()
    tap("Rechercher les fiches")
    assert any("Recherche documentaire ·" in (n.get("text") or "") for n in nodes()), "Recherche documentaire absente"
    find("SDI – Détection incendie",scroll=True)
    tap("Fermer assistant")
    find("Calepin SSIAP")
    print("PASS : assistant documentaire hors connexion, sans modèle IA.")
    tap("TestCalepin",scroll=True)
    tap("Mettre à la corbeille",scroll=True)
    find("Mettre cette note à la corbeille ?")
    tap("Mettre à la corbeille")
    read_store(lambda notes:any(n.get("title")=="TestCalepin" and n.get("deletedAt",0)>0 for n in notes))
    adb("shell","am","force-stop",PKG)
    launch()
    tap("Menu")
    tap("Corbeille",scroll=True)
    find("1 note(s) récupérable(s) · aucun effacement automatique")
    tap("Restaurer la note")
    find("Corbeille vide")
    tap("Fermer corbeille")
    read_store(lambda notes:any(n.get("title")=="TestCalepin" and not n.get("deletedAt") and n.get("pdfAttachments") for n in notes))
    print("PASS : corbeille persistante, restauration de la note et ses pièces jointes.")
    tap("Sécurité du carnet",scroll=True)
    tap("Paramètres Security Pro",scroll=True)
    find("Paramètres Security Pro")
    tap("Annuler")
    tap("Main courante personnelle",scroll=True)
    find("Main courante personnelle")
    find("Aucun événement correspondant.")
    tap("+ Événement")
    tap("Ronde")
    find("Note personnelle")
    tap("Enregistrer")
    find("Calepin SSIAP")
    tap("Main courante personnelle",scroll=True)
    find("1 événement(s) · 1 ronde(s) · 0 anomalie(s) · 0 intervention(s)")
    tap("Toutes les dates")
    tap("Aujourd’hui")
    find("1 événement(s) · 1 ronde(s) · 0 anomalie(s) · 0 intervention(s)")
    tap("Exporter le journal PDF")
    find("Exporter un PDF non chiffré ?")
    tap("Annuler")
    tap("Fermer la main courante")
    find("Calepin SSIAP")
    print("PASS : main courante, création de ronde, filtre du jour et confirmation export.")
    tap("Planning Pro",scroll=True)
    find("Planning Pro")
    find("Aucun événement de planning.",scroll=True)
    tap("Fermer planning")
    tap("Planning Pro",scroll=True)
    tap("+ Vacation",scroll=True)
    find("Planning · Vacation")
    tap("Service effectué",scroll=True)
    tap("Enregistrer planning")
    find("Vacations : 1 · 12 h 00 planifiées")
    assert any("Heures effectuées : 12 h 00" in (n.get("text") or "") for n in nodes()), "Total heures incorrect"
    tap("Vue annuelle")
    find("Vacations : 1 · 12 h 00 planifiées")
    tap("Vue mensuelle")
    tap("+ Congé",scroll=True)
    find("Planning · Congé")
    tap("Enregistrer planning")
    assert any("Congés saisis" in (n.get("text") or "") and "1 jour(s) distinct(s)" in (n.get("text") or "") for n in nodes()), "Décompte congés incorrect"
    tap("Exporter le planning PDF")
    find("Exporter un PDF non chiffré ?")
    tap("Annuler")
    tap("Fermer planning")
    print("PASS : planning mensuel/annuel, vacation effectuée, congé et confirmation PDF.")
    tap("Sécurité du carnet",scroll=True)
    tap("Activer le chiffrement local")
    find("Chiffrer le carnet ?")
    tap("Chiffrer")
    find("Calepin SSIAP")
    raw=read_store(encrypted=True)
    assert raw[:4]==b"CSL\x01" and b"TestCalepin" not in raw and b"FormationTest" not in raw and b"DocumentTest.pdf" not in raw
    adb("shell","am","force-stop",PKG)
    launch()
    find("Calepin SSIAP")
    tap("Mes formations")
    find("FormationTest",scroll=True)
    tap("Fermer formations")
    tap("TestCalepin",scroll=True)
    find("Audio · 1",scroll=True)
    tap("Documents PDF · 1",scroll=True)
    find("Documents PDF")
    tap("DocumentTest.pdf · 0,0 Mio")
    tap("Exporter le PDF")
    find("Exporter un PDF non chiffré ?")
    tap("Annuler")
    print("PASS : migration chiffrée et réouverture des notes avec audio et PDF après redémarrage.")
    tap("Retour")
    find("Calepin SSIAP")
    tap("Révisions SSIAP 1 / SSIAP 2",scroll=True)
    find("SSIAP 1 : 229 questions · SSIAP 2 : 182 questions")
    find("Banque intégrée · disponible hors connexion")
    tap("Examen intensif · 4 × 40",scroll=True)
    find("SSIAP 1 · Question 1/160")
    find("Examen intensif · Série 1/4 · Question 1/40")
    find("Examen blanc · score masqué")
    tap("Quitter la série",scroll=True)
    tap("Abandonner")
    tap("Fermer révisions",scroll=True)
    fixture={"schema":1,"questions":[
        {"id":"test-one","level":1,"chapter":"Test","question":"Question test 1","options":["Choix A","Choix B","Choix C"],"correct":[0,2],"source":"Fixture CI","sheet":"Test","row":1},
        {"id":"test-two","level":2,"chapter":"Test","question":"Question test 2","options":["Choix A","Choix B"],"correct":[1],"source":"Fixture CI","sheet":"Test","row":2}
    ]}
    adb("shell","am","force-stop",PKG)
    subprocess.run(["adb","shell","run-as",PKG,"tee","files/ssiap-qcm-bank.json"],input=json.dumps(fixture),text=True,stdout=subprocess.DEVNULL,check=True)
    launch()
    tap("Révisions SSIAP 1 / SSIAP 2",scroll=True)
    find("SSIAP 1 : 229 questions · SSIAP 2 : 182 questions")
    tap("Utiliser ma banque personnelle")
    find("SSIAP 1 : 1 questions · SSIAP 2 : 1 questions")
    tap("Chronomètre : 30 secondes par question",scroll=True)
    tap("Commencer la série",scroll=True)
    find("Question test 1")
    tap("Réponse 1",scroll=True)
    tap("Question favorite",scroll=True)
    tap("Quitter la série",scroll=True)
    tap("Sauvegarder et quitter")
    find("Calepin SSIAP")
    adb("shell","am","force-stop",PKG)
    launch()
    tap("Révisions SSIAP 1 / SSIAP 2",scroll=True)
    tap("Reprendre la série sauvegardée",scroll=True)
    find("Question test 1")
    assert find("Réponse 1").get("checked")=="true", "Sélection sauvegardée perdue"
    tap("Réponse 3",scroll=True)
    assert find("Question favorite",scroll=True).get("checked")=="true", "Favori sauvegardé perdu"
    tap("Valider la réponse",scroll=True)
    find("Réponse correcte")
    find("Score : 1 / 1 · 20,0/20")
    find("Bonnes : 1 · Erreurs : 0 · Passées : 0")
    tap("Question suivante",scroll=True)
    find("Résultat SSIAP 1")
    find("Note : 20,0/20")
    tap("Nouvelle série",scroll=True)
    tap("SSIAP 2")
    tap("Commencer la série",scroll=True)
    find("Question test 2")
    tap("Réponse 1",scroll=True)
    tap("Valider la réponse",scroll=True)
    find("Correction")
    find("Score : 0 / 1 · 0,0/20")
    find("Bonnes : 0 · Erreurs : 1 · Passées : 0")
    tap("Question suivante",scroll=True)
    find("Note : 0,0/20")
    tap("Nouvelle série",scroll=True)
    find("Questions à revoir : 1",scroll=True)
    tap("Smart Learning",scroll=True)
    find("Smart Learning · SSIAP 2")
    find("À retravailler : 1")
    find("Objectif quotidien : 1 / 40 réponses évaluées")
    tap("Retour aux révisions",scroll=True)
    tap("Revoir mes erreurs",scroll=True)
    find("Question test 2")
    tap("Réponse 2",scroll=True)
    tap("Valider la réponse",scroll=True)
    tap("Question suivante",scroll=True)
    find("Note : 20,0/20")
    tap("Nouvelle série",scroll=True)
    find("Questions à revoir : 0",scroll=True)
    tap("Historique et progression",scroll=True)
    find("Historique SSIAP 2")
    find("Examens et entraînements terminés · 2 (100 derniers)")
    tap("Retour aux révisions",scroll=True)
    tap("Statistiques par chapitre",scroll=True)
    find("Test · 1/2 · 10,0/20")
    tap("Retour aux révisions",scroll=True)
    tap("Smart Learning",scroll=True)
    find("À consolider : 1")
    find("À retravailler : 0")
    find("Objectif quotidien : 2 / 40 réponses évaluées")
    tap("Retour aux révisions",scroll=True)
    tap("SSIAP 1")
    tap("Smart Learning",scroll=True)
    find("À consolider : 1")
    tap("Réviser mes favoris · 1",scroll=True)
    find("Question test 1")
    tap("Quitter la série",scroll=True)
    tap("Abandonner")
    tap("Utiliser la banque intégrée")
    find("SSIAP 1 : 229 questions · SSIAP 2 : 182 questions")
    tap("Fermer révisions",scroll=True)
    print("PASS : banque embarquée 411 questions, banque personnelle conservée, niveaux distincts, réponses multiples, barème exact et reprise des erreurs.")
    find("Calepin SSIAP")
    tap("Encyclopédie SSIAP",scroll=True)
    find("21 fiches techniques · hors connexion")
    tap("Rechercher une fiche")
    adb("shell","input","text","systeme%ssecurite%sincendie")
    hide_keyboard()
    tap("SSI – Système de sécurité incendie",scroll=True)
    find("SSI – Système de sécurité incendie")
    tap("Fiche favorite")
    tap("Retour encyclopédie")
    tap("Mes fiches favorites")
    find("1 fiche(s)")
    tap("Fermer encyclopédie")
    adb("shell","am","force-stop",PKG)
    launch()
    tap("Encyclopédie SSIAP",scroll=True)
    tap("Mes fiches favorites")
    find("1 fiche(s)")
    tap("SSI – Système de sécurité incendie")
    assert find("Fiche favorite").get("checked")=="true"
    tap("Retour encyclopédie")
    tap("Fermer encyclopédie")
    print("PASS : encyclopédie hors connexion, recherche sans accents, favoris après redémarrage.")
except Exception:
    diagnostics()
    try:
        print(adb("logcat","-d","-s","AndroidRuntime:E","CalepinNative:V"))
    except Exception as e:
        print("Logcat indisponible :",repr(e))
    raise
