"""Import a synthetic Comète-style screenshot using Android's actual file picker and OCR."""
import re
import subprocess
import time
import xml.etree.ElementTree as ET


def check_comete(adb, nodes, tap, find, read_store, diag):
    image = diag / "comete-test-planning.png"
    subprocess.run(["java", "-Djava.awt.headless=true", "android/tests/CometeFixture.java", str(image)],
                   check=True, timeout=40)
    destination = "/storage/emulated/0/Download/comete-test-planning.png"
    adb("push", str(image), destination)
    # adb push does not register the image with the Android document providers.
    scan = adb("shell", "content", "call", "--uri", "content://media",
               "--method", "scan_file", "--arg", destination)
    # Recent Android builds lazily parcel the result URI. Verify the actual
    # media row rather than assuming the shell prints a literal content URI.
    rows = adb("shell", "content", "query", "--uri", "content://media/external/images/media",
               "--projection", "_id:_display_name")
    if "comete-test-planning.png" not in rows:
        raise RuntimeError("Capture de test absente de MediaStore : " + scan + " ; " + rows[:800])
    print("Capture Comète indexée par MediaStore.",flush=True)

    def docs(predicate, title, seconds=30):
        until = time.monotonic() + seconds
        visible = []
        while time.monotonic() < until:
            try:
                visible = [n for n in nodes() if "documentsui" in n.get("package", "").lower()]
                for n in visible:
                    if predicate(n):
                        return n
            except (ET.ParseError, subprocess.CalledProcessError):
                pass
            time.sleep(.4)
        details = [(n.get("resource-id"), n.get("text"), n.get("content-desc"))
                   for n in visible if n.get("text") or n.get("content-desc") or n.get("clickable")=="true"]
        raise RuntimeError("Import Comète : " + title + " ; " + repr(details)[:3500])

    def click(node):
        a,b,c,d = map(int,re.findall(r"\d+",node.get("bounds", "")))
        adb("shell","input","tap",str((a+c)//2),str((b+d)//2))

    def pick_image():
        tap("Scanner un planning Comète",scroll="up")
        tap("Importer une capture d’écran ou une photo")
        names = ("download", "downloads", "téléchargements")
        is_downloads = lambda n: n.get("text","").lower() in names and n.get("resource-id","").endswith(":id/breadcrumb_text")
        pictured = lambda n: n.get("text") == "comete-test-planning.png" or n.get("content-desc") == "comete-test-planning.png"
        try:
            already=docs(lambda n: pictured(n) or is_downloads(n), "fichier ou dossier Téléchargements",8)
        except RuntimeError:
            click(docs(lambda n: n.get("resource-id","").endswith(":id/drawer_open") or
                       n.get("content-desc","").lower() in ("show roots","open navigation drawer","afficher les racines"),
                       "menu du sélecteur"))
            click(docs(lambda n: n.get("text","").lower() in names and
                       n.get("resource-id","").rsplit("/",1)[-1] in ("title","root_title"), "emplacement Téléchargements"))
            already=None
        if already is None or not pictured(already):
            try:
                already=docs(pictured,"capture synthétique",8)
            except RuntimeError:
                click(docs(lambda n: n.get("resource-id","").endswith(":id/option_menu_list")
                           or n.get("content-desc","").lower() in ("list view","vue liste","afficher sous forme de liste"),
                           "basculer le dossier en vue liste",5))
                already=docs(pictured,"capture synthétique en vue liste")
        click(already)
        find("Planning Comète · texte à vérifier",timeout=55)
        tap("Prévisualiser les créneaux")
        find("Créneaux Comète à vérifier")

    def imported(notes):
        return [n for n in notes if n.get("title") == "Vacation · Comète"]

    assert not imported(read_store())
    pick_image()
    find("2040-12-03 · Vacation · 07:00–19:00",scroll=True)
    find("2040-12-06 · Vacation · 19:00–07:00 (+1 j)",scroll=True)
    assert not imported(read_store()), "Une prévisualisation ne doit pas écrire"
    tap("Ajouter au planning")
    rows = imported(read_store(lambda ns: len(imported(ns)) == 2))
    assert {(n["planning"]["day"],n["planning"]["start"],n["planning"]["end"],n["agendaType"]) for n in rows} == {
        ("2040-12-03","07:00","19:00","Service"), ("2040-12-06","19:00","07:00","Service")}
    assert all(not n["images"] and not n["planning"]["done"] for n in rows)
    find("Planning Pro",timeout=35)
    pick_image()
    find("2040-12-03 · Vacation · 07:00–19:00 · Doublon",scroll=True)
    find("2040-12-06 · Vacation · 19:00–07:00 (+1 j) · Doublon",scroll=True)
    tap("Corriger le texte")
    tap("Annuler le scan")
    assert len(imported(read_store())) == 2
    print("PASS : capture Comète reconnue par OCR, prévisualisation, import jour/nuit et doublons bloqués.",flush=True)
