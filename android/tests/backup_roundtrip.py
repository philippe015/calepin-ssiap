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

    def downloads():
        try:
            menu = document(lambda n:
                any(word in n.get("content-desc","").lower() for word in
                    ("show roots", "open navigation drawer", "afficher les racines", "afficher les emplacements"))
                or n.get("resource-id","").endswith(":id/drawer_open"), "menu des emplacements", 5)
        except RuntimeError:
            # Some picker variants already have the drawer open.
            menu = None
        if menu is not None:
            click(menu)
        click(document(lambda n: n.get("text","").lower() in ("downloads", "téléchargements")
                       and not n.get("resource-id","").endswith(":id/toolbar_title"), "Téléchargements"))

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
    backup_menu("Créer une sauvegarde")
    find("Sauvegarde chiffrée")
    fill("Mot de passe de sauvegarde", password)
    fill("Confirmer le mot de passe", password)
    hide_keyboard()
    tap("Préparer")
    downloads()
    filename = document(lambda n: bool(re.fullmatch(r"calepin-\d{4}-\d{2}-\d{2}_\d{6}\.csp",
                                                      n.get("text",""))), "nom daté du fichier").get("text")
    click(document(lambda n: n.get("text","").lower() in ("save", "enregistrer"),
                   "bouton Enregistrer de DocumentsUI"))
    path = "/sdcard/Download/" + filename
    deadline = time.monotonic() + 15
    while time.monotonic() < deadline:
        r = subprocess.run(["adb", "exec-out", "cat", path], capture_output=True, timeout=10)
        if r.returncode == 0 and len(r.stdout) > 40:
            assert r.stdout.startswith(b"CSP\x01")
            assert note["content"].encode() not in r.stdout
            break
        time.sleep(.5)
    else:
        raise RuntimeError("Pas de sauvegarde CSP écrite dans Téléchargements : " + filename)

    # Verify then reset app storage exactly as on a clean destination. The CSP stays external.
    find("Calepin SSIAP", scroll="up")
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
    adb("shell", "rm", "-f", path)
    reset()
    print("PASS : CSP exporté, vérifié puis restauré après effacement sur émulateur jetable : note, PNG, légende, historique et sons désactivés.", flush=True)
