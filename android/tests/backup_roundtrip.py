"""Android CSP round trip. Seeds synthetic data and clears only a CI emulator."""
import base64
import json
import os
import re
import struct
import subprocess
import time
import xml.etree.ElementTree as ET
import zlib


def check_backup(adb, nodes, tap, find, launch, hide_keyboard, read_store, pkg):
    if os.environ.get("CALEPIN_DISPOSABLE_EMULATOR") != "1" or (
        adb("shell", "getprop", "ro.kernel.qemu").strip() != "1"
        and adb("shell", "getprop", "ro.boot.qemu").strip() != "1"
    ):
        raise RuntimeError("Le test CSP efface les données : émulateur CI jetable obligatoire.")

    def reset():
        assert "Success" in adb("shell", "pm", "clear", pkg)
        launch()

    def fill(hint, value):
        tap(hint)
        adb("shell", "input", "text", value)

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

    def use_backup(action, filename):
        backup_menu(action)
        downloads()
        click(document(lambda n: n.get("text") == filename or n.get("content-desc") == filename, filename))
        find("Déchiffrer la sauvegarde")
        fill("Mot de passe de sauvegarde", password)
        hide_keyboard()
        tap("Ouvrir")

    def seed(path, content):
        subprocess.run(["adb", "shell", "run-as", pkg, "tee", path], input=content,
                       text=True, stdout=subprocess.DEVNULL, check=True, timeout=15)

    def png_chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind+data)&0xffffffff)

    pixel = (b"\x89PNG\r\n\x1a\n"
             + png_chunk(b"IHDR", struct.pack(">IIBBBBB", 1, 1, 8, 2, 0, 0, 0))
             + png_chunk(b"IDAT", zlib.compress(b"\0\x05\x60\x89")) + png_chunk(b"IEND", b""))
    image = "data:image/png;base64," + base64.b64encode(pixel).decode("ascii")
    note = dict(id="csp-test-note", title="Note CSP test", content="Exercice extincteurs",
                createdAt=1797091200000, updatedAt=1797091200000, images=[image],
                photoMeta=[dict(caption="Etiquette bleue", addedAt=1797091200000)])
    history = '[{"date":"12/12/2026","correct":9,"total":10,"grade":"18,0/20"}]'
    prefs = '<map><boolean name="answer-sounds" value="false"/><int name="sessions-1" value="1"/>' \
            '<string name="last-1">18,0/20</string><string name="history-bundled-1">' + history + '</string></map>'
    password = "CalepinFixtureCsp2026"  # disposable fixture, never a real user's secret
    adb("shell", "am", "force-stop", pkg)
    adb("shell", "run-as", pkg, "mkdir", "-p", "files", "shared_prefs")
    seed("files/calepin-native.json", json.dumps([note]))
    seed("shared_prefs/qcm-academy.xml", prefs)
    launch()
    tap("Reprendre la dernière note", scroll="up")
    find("Note personnelle")
    find("Photos du cours · 1")
    adb("shell", "am", "force-stop", pkg)
    launch()
    def prepare_export():
        find("Sauvegarde chiffrée")
        fill("Mot de passe de sauvegarde", password)
        fill("Confirmer le mot de passe", password)
        hide_keyboard()
        tap("Préparer")

    # Share only encrypted data; no Drive account or transfer is needed in CI.
    backup_menu("Exporter vers Google Drive")
    find("Sauvegarde sur Google Drive")
    tap("Partager vers Drive")
    prepare_export()
    deadline = time.monotonic() + 30
    while time.monotonic() < deadline:
        focus = [l.lower() for l in adb("shell","dumpsys","window").splitlines() if "mCurrentFocus" in l]
        if any("chooser" in l or "intentresolver" in l for l in focus):
            break
        time.sleep(.5)
    else:
        raise RuntimeError("Le sélecteur Android de partage ne s’est pas ouvert")
    staged = adb("shell","run-as",pkg,"ls","cache/backup-share").splitlines()
    assert len(staged) == 1 and staged[0].endswith(".csp"), staged
    sealed = subprocess.check_output(["adb","exec-out","run-as",pkg,"cat",
                                      "cache/backup-share/"+staged[0]], timeout=10)
    assert sealed.startswith(b"CSP\x01") and len(sealed)>48 and note["content"].encode() not in sealed
    adb("shell","input","keyevent","4")
    find("Calepin SSIAP", scroll="up")
    print("PASS : partage Android ouvert pour une archive chiffrée, annulé sans choisir de compte.", flush=True)

    backup_menu("Créer une sauvegarde")
    find("Sauvegarde chiffrée")
    tap("Générer un code de secours", scroll=True)
    find("J’ai noté mon code de secours")
    codes=[n.get("text","") for n in nodes() if re.fullmatch(r"[2-9A-HJ-NP-Z]{4}(-[2-9A-HJ-NP-Z]{4}){3}",n.get("text",""))]
    assert len(codes)==1, "Code de secours absent ou ambigu"
    password=codes[0]
    tap("Préparer")
    find("Sauvegarde chiffrée")
    tap("J’ai noté mon code de secours")
    tap("Préparer")
    print("PASS : code généré sans double saisie, confirmation obligatoire.", flush=True)
    downloads()
    filename = document(lambda n: bool(re.fullmatch(r"calepin-\d{4}-\d{2}-\d{2}_\d{6}\.csp",
                                                      n.get("text",""))), "nom daté du fichier").get("text")
    print("Export CSP : destination Téléchargements, nom daté confirmé.", flush=True)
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
            stamp = ET.fromstring(receipt.stdout).find("./long[@name='lastBackup']")
            if stamp is not None and int(stamp.get("value", "0")) > 0:
                break
        except (ET.ParseError, ValueError):
            pass
        time.sleep(.5)
    else:
        raise RuntimeError("CSP : Android a rendu la main, mais Calepin n’a pas confirmé l’écriture.")
    print("Export CSP : écriture confirmée par Calepin ; contrôle de l’archive via le sélecteur Android.", flush=True)

    # The app checks the CSP header and authenticates AES-GCM during Verify.
    # Clearing app data then restores the same external document from scratch.
    use_backup("Vérifier une sauvegarde CSP", filename)
    find("Intégrité de la sauvegarde vérifiée")
    tap("Fermer")
    reset()
    use_backup("Restaurer une sauvegarde", filename)
    find("Importer 1 note(s) ?")
    tap("Choisir les modules")
    find("Restauration sélective CSP")
    tap("Vérifier la sélection")
    tap("Restaurer")
    find("Calepin SSIAP", scroll="up")
    restored = read_store(lambda rows: any(n["id"] == note["id"] for n in rows))
    restored_note = next(n for n in restored if n["id"] == note["id"])
    for key in ("title", "content", "images"):
        assert restored_note[key] == note[key], key
    assert restored_note["photoMeta"][0]["caption"] == "Etiquette bleue"
    restored_prefs = ET.fromstring(adb("exec-out", "run-as", pkg, "cat", "shared_prefs/qcm-academy.xml"))
    assert restored_prefs.find("./boolean[@name='answer-sounds']").get("value") == "false"
    assert restored_prefs.find("./int[@name='sessions-1']").get("value") == "1"
    assert restored_prefs.find("./string[@name='last-1']").text == "18,0/20"
    assert json.loads(restored_prefs.find("./string[@name='history-bundled-1']").text) == json.loads(history)
    tap("Reprendre la dernière note", scroll="up")
    tap("Photos du cours · 1", scroll=True)
    find("Photo 1 · Etiquette bleue", scroll=True)
    reset()
    print("PASS : CSP exporté, vérifié puis restauré après effacement sur émulateur jetable : note, PNG, légende, historique et sons désactivés.", flush=True)
