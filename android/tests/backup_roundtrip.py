"""Android JSON round trip without credentials. Seeds synthetic data and clears only a CI emulator."""
import base64
import json
import os
import re
import struct
import subprocess
import time
import tempfile
import xml.etree.ElementTree as ET
import zlib


def check_backup(adb, nodes, tap, find, launch, hide_keyboard, read_store, pkg):
    if os.environ.get("CALEPIN_DISPOSABLE_EMULATOR") != "1" or (
        adb("shell", "getprop", "ro.kernel.qemu").strip() != "1"
        and adb("shell", "getprop", "ro.boot.qemu").strip() != "1"
    ):
        raise RuntimeError("Le test JSON efface les données : émulateur CI jetable obligatoire.")

    def reset():
        assert "Success" in adb("shell", "pm", "clear", pkg)
        launch()

    def click(node):
        x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds", "")))
        adb("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))

    def document(predicate, description, timeout=35):
        deadline = time.monotonic() + timeout
        visible = []
        while time.monotonic() < deadline:
            try:
                visible = [n for n in nodes() if "documentsui" in n.get("package", "").lower()]
                matches = [n for n in visible if predicate(n)]
                if matches:
                    return matches[0]
            except (ET.ParseError, subprocess.CalledProcessError):
                pass
            time.sleep(.5)
        raise RuntimeError("Sélecteur Android : " + description + " ; " + repr([n.attrib for n in visible])[:3500])

    folders = ("downloads", "téléchargements")

    def current_downloads(n):
        return (n.get("resource-id", "").endswith(":id/breadcrumb_text")
                and n.get("text", "").lower() in folders)

    def downloads():
        try:
            document(current_downloads, "dossier Téléchargements déjà ouvert", 5)
            return
        except RuntimeError:
            pass
        click(document(lambda n:
            n.get("enabled") == "true" and n.get("clickable") == "true"
            and (any(word in n.get("content-desc", "").lower() for word in
                     ("show roots", "open navigation drawer", "afficher les racines", "afficher les emplacements"))
                 or n.get("resource-id", "").endswith(":id/drawer_open")), "menu des emplacements"))
        click(document(lambda n: n.get("text", "").lower() in folders
                       and n.get("resource-id", "").rsplit("/", 1)[-1] in ("title", "root_title"),
                       "emplacement Téléchargements dans le menu"))
        document(current_downloads, "dossier Téléchargements")

    def backup_menu(action):
        tap("Menu", scroll="up")
        tap("Backup Pro", scroll=True)
        tap(action, scroll=True)

    def seed(path, content):
        subprocess.run(["adb", "shell", "run-as", pkg, "tee", path], input=content,
                       text=True, stdout=subprocess.DEVNULL, check=True, timeout=15)

    def png_chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind+data)&0xffffffff)

    pixel = (b"\x89PNG\r\n\x1a\n"
             + png_chunk(b"IHDR", struct.pack(">IIBBBBB", 1, 1, 8, 2, 0, 0, 0))
             + png_chunk(b"IDAT", zlib.compress(b"\0\x05\x60\x89")) + png_chunk(b"IEND", b""))
    image = "data:image/png;base64," + base64.b64encode(pixel).decode("ascii")
    note = dict(id="json-test-note", title="Note JSON test", content="Exercice extincteurs",
                createdAt=1797091200000, updatedAt=1797091200000, images=[image],
                photoMeta=[dict(caption="Etiquette bleue", addedAt=1797091200000)])
    today = adb("shell", "date", "+%Y-%m-%d").strip()
    note.update(planning=dict(kind="Vacation", day=today, start="07:00", end="19:00", **{"break": 15}, done=True),
                agendaDate=today, agendaTime="07:00", agendaType="Service")
    history = '[{"date":"12/12/2026","correct":9,"total":10,"grade":"18,0/20"}]'
    prefs = '<map><boolean name="answer-sounds" value="false"/><int name="sessions-1" value="1"/>' \
            '<string name="last-1">18,0/20</string><string name="history-bundled-1">' + history + '</string></map>'
    adb("shell", "am", "force-stop", pkg)
    adb("shell", "run-as", pkg, "mkdir", "-p", "files", "shared_prefs")
    seed("files/calepin-native.json", json.dumps([note]))
    prefs=prefs.replace("</map>",'<boolean name="show-pictures" value="false"/></map>')
    seed("shared_prefs/qcm-academy.xml", prefs)
    signals = {
        "technical-memos": {"fav/ke-briefing":True,"question/ke-briefing/0":False},
        "formation-sst-v1": {"read.15":True,"done.19":True,"error.199":True,"last":"17 / 20"},
        "formation-aps": {"read.carte":True,"miss.carte.q0":True,"last":"8 / 10   ·   16,0 / 20"},
        "terrain-academy-v1": {"Alarme incendie au PC":True,
                              "series/Transmissions":"v1\nAlarme incendie au PC\t0",
                              "time/series/Transmissions":1797091200000},
        "ccn-bookmarks": {"Champ d’application":True},
        "legal-favorites": {"flagrance":True},
        "ateliers-APS": {"rdv":True}, "ateliers-PC": {"plan":False},
        "ateliers-TERRAIN": {"terrain/cable":True},
        "ssiap-expert-exam": {"illustrations":False}
    }
    for store, values in signals.items():
        doc=ET.Element("map")
        for key,value in values.items():
            if isinstance(value,str):
                ET.SubElement(doc,"string",name=key).text=value
            else:
                ET.SubElement(doc,"boolean" if isinstance(value,bool) else "long",
                              name=key,value=str(value).lower())
        seed("shared_prefs/"+store+".xml",ET.tostring(doc,encoding="unicode"))
    launch()
    tap("Reprendre la dernière note", scroll="up")
    find("Note personnelle")
    find("Photos du cours · 1")
    adb("shell", "am", "force-stop", pkg)
    launch()
    backup_menu("Créer une sauvegarde")
    find("Sauvegarde sans code")
    assert any("Toute personne" in n.get("text","") or "toute personne" in n.get("text","") for n in nodes())
    tap("Exporter sans code")
    downloads()
    filename = document(lambda n: bool(re.fullmatch(r"calepin-sans-code-\d{4}-\d{2}-\d{2}_\d{6}\.json",
                                                      n.get("text",""))), "nom daté du fichier").get("text")
    print("Export JSON : destination Téléchargements, nom daté confirmé.", flush=True)
    click(document(lambda n: n.get("resource-id") == "android:id/button1"
                   and n.get("text", "").lower() in ("save", "enregistrer")
                   and n.get("enabled") == "true" and n.get("clickable") == "true",
                   "bouton Enregistrer de DocumentsUI"))
    # Wait for the document picker to return the URI and for the application's
    # write receipt. adb exec-out cat can emit a shell error as stdout before
    # DocumentsUI returns, and Downloads may be backed by a content provider.
    find("Calepin SSIAP", scroll="up")
    deadline = time.monotonic() + 20
    while time.monotonic() < deadline:
        receipt = subprocess.run(["adb", "exec-out", "run-as", pkg, "cat",
                                  "shared_prefs/NativeCalepinActivity.xml"],
                                 capture_output=True, timeout=10)
        try:
            stamp = ET.fromstring(receipt.stdout).find("./long[@name='lastPlainBackup']")
            if stamp is not None and int(stamp.get("value", "0")) > 0:
                break
        except (ET.ParseError, ValueError):
            pass
        time.sleep(.5)
    else:
        raise RuntimeError("JSON : Android a rendu la main, mais Calepin n’a pas confirmé l’écriture.")
    print("Export JSON : écriture confirmée par Calepin ; contrôle de l’archive via le sélecteur Android.", flush=True)

    # The document is external. Restore from scratch without any credential prompt.
    reset()
    backup_menu("Restaurer une sauvegarde")
    downloads()
    click(document(lambda n: n.get("text")==filename or n.get("content-desc")==filename,filename))
    find("Importer 1 note(s) ?")
    tap("Choisir les modules")
    find("Restauration sélective")
    tap("Vérifier la sélection")
    tap("Restaurer")
    find("Calepin SSIAP", scroll="up")
    restored = read_store(lambda rows: any(n["id"] == note["id"] for n in rows))
    restored_note = next(n for n in restored if n["id"] == note["id"])
    for key in ("title", "content", "images", "planning", "agendaDate", "agendaTime", "agendaType"):
        assert restored_note[key] == note[key], key
    assert restored_note["photoMeta"][0]["caption"] == "Etiquette bleue"
    restored_prefs = ET.fromstring(adb("exec-out", "run-as", pkg, "cat", "shared_prefs/qcm-academy.xml"))
    for setting in ("answer-sounds","show-pictures"):
        assert restored_prefs.find("./boolean[@name='"+setting+"']").get("value")=="false"
    for store,expected in signals.items():
        doc=ET.fromstring(adb("exec-out","run-as",pkg,"cat","shared_prefs/"+store+".xml"))
        restored_values={e.get("name"):e.text if e.tag=="string" else e.get("value") for e in doc}
        for key,value in expected.items():
            assert restored_values.get(key)==(value if isinstance(value,str) else str(value).lower()), (store,key,restored_values)
    print("PASS : export et restauration des huit nouveaux modules et des réglages d’illustration.",flush=True)
    assert restored_prefs.find("./int[@name='sessions-1']").get("value") == "1"
    assert restored_prefs.find("./string[@name='last-1']").text == "18,0/20"
    assert json.loads(restored_prefs.find("./string[@name='history-bundled-1']").text) == json.loads(history)
    tap("Reprendre la dernière note", scroll="up")
    tap("Photos du cours · 1", scroll=True)
    find("Photo 1 · Etiquette bleue", scroll=True)
    adb("shell", "am", "force-stop", pkg)
    launch()
    tap("Menu", scroll="up")
    tap("Calendrier / Agenda", scroll=True)
    tap("Événement Note JSON test", scroll=True)
    find(f"Vacation · {today} · 07:00–19:00 · 11 h 45 net · Effectuée · Historique", scroll=True)
    print("PASS : ancienne vacation préservée dans la sauvegarde, restaurée et consultable dans l’Agenda.", flush=True)
    reset()
    print("PASS : JSON exporté puis restauré sans code après effacement sur émulateur jetable : note, PNG, légende, historique et sons désactivés.", flush=True)

    # Restore a v14 archive with the last of two identical distractors selected.
    # A different imported question deliberately shares the id of the bundled one.
    qid="2c9df1e664b939a7"
    old="jC2Cfs4MXIE+dO6499SDTnWnkaF5NUqesx/aVBjtT5E="
    draft=dict(id="rc30-draft", index=0, timed=False, exam=False, questions=[qid],
               signatures=[old], attempts=[], selected=[5])
    bank={"schema":1,"questions":[dict(id=qid,level=1,chapter="Test",question="Question distincte",
          options=["Premier","Second"],correct=[0],source="Test",sheet="Test",row=1)]}
    state={g:{} for g in ("profile","planning","library","qcm","regulation","oral","oralQcm","pc","ssi","rounds","expert")}
    state.update(schema=3,personalBank=base64.b64encode(json.dumps(bank).encode()).decode())
    state["qcm"]={"missed-1":[qid],"draft-bundled-1":json.dumps(draft),
                  "learning-v1-bundled-1":json.dumps({qid:dict(fingerprint=old,attempts=1,lastCorrect=False,favorite=True)})}
    old_file="rc30.json"
    with tempfile.NamedTemporaryFile("w",suffix=".json") as fixture:
        json.dump(dict(type="calepin_full_backup",version=14,count=0,data=[],portable=state),fixture)
        fixture.flush()
        adb("push",fixture.name,"/sdcard/Download/"+old_file)
    adb("shell","am","broadcast","-a","android.intent.action.MEDIA_SCANNER_SCAN_FILE",
        "-d","file:///sdcard/Download/"+old_file)
    backup_menu("Restaurer une sauvegarde")
    downloads()
    click(document(lambda n:n.get("text")==old_file or n.get("content-desc")==old_file,old_file))
    find("Importer 0 note(s) ?")
    tap("Choisir les modules")
    tap("Vérifier la sélection")
    tap("Restaurer")
    find("Calepin SSIAP",scroll="up")
    tap("Révisions SSIAP 1 / SSIAP 2",scroll=True)
    tap("Utiliser ma banque personnelle",scroll=True)
    find("Questions à revoir : 0",scroll=True)
    tap("Utiliser la banque intégrée",scroll="up")
    find("Questions à revoir : 1",scroll=True)
    tap("Reprendre la série sauvegardée",scroll=True)
    find("SSIAP 1 · Question 1/1")
    assert find("Réponse 5",scroll=True).get("checked")=="true"
    assert find("Question favorite",scroll=True).get("checked")=="true"
    print("PASS : import RC30 v14, erreurs isolées à identifiant égal, série et favori conservés, doublon réaffecté.",flush=True)
    reset()
