"""Import a synthetic Comète screenshot and PDF through Android file pickers and local OCR."""
import re
import subprocess
import time
import xml.etree.ElementTree as ET


def write_planning_pdf(path):
    """Minimal two-page PDF; use only the standard library on the Android runner."""
    pages = [
        ["Planning Comete - Decembre 2040", "2040-12-03 07:00 - 19:00", "2040-12-11 08:30 - 17:30"],
        ["Planning Comete - Decembre 2040", "2040-12-12 19:00 - 07:00"],
    ]
    objects = [
        b"<< /Type /Catalog /Pages 2 0 R >>",
        b"<< /Type /Pages /Kids [4 0 R 6 0 R] /Count 2 >>",
        b"<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>",
    ]
    for page_index, lines in enumerate(pages):
        page_id = 4 + 2 * page_index
        objects.append(
            f"<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] "
            f"/Resources << /Font << /F1 3 0 R >> >> /Contents {page_id + 1} 0 R >>".encode()
        )
        stream = ("BT /F1 23 Tf 42 TL 48 705 Td " +
                  " T* ".join(f"({line}) Tj" for line in lines) + " ET").encode()
        objects.append(f"<< /Length {len(stream)} >>\nstream\n".encode() + stream + b"\nendstream")
    pdf = bytearray(b"%PDF-1.4\n")
    offsets = [0]
    for obj_id, obj in enumerate(objects, 1):
        offsets.append(len(pdf))
        pdf.extend(f"{obj_id} 0 obj\n".encode() + obj + b"\nendobj\n")
    xref = len(pdf)
    pdf.extend(f"xref\n0 {len(offsets)}\n0000000000 65535 f \n".encode())
    for offset in offsets[1:]:
        pdf.extend(f"{offset:010d} 00000 n \n".encode())
    pdf.extend(f"trailer\n<< /Size {len(offsets)} /Root 1 0 R >>\nstartxref\n{xref}\n%%EOF\n".encode())
    path.write_bytes(pdf)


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

    def pick_document(menu, filename):
        tap("Scanner un planning Comète",scroll="up")
        tap(menu)
        names = ("download", "downloads", "téléchargements")
        is_downloads = lambda n: n.get("text","").lower() in names and n.get("resource-id","").endswith(":id/breadcrumb_text")
        pictured = lambda n: n.get("text") == filename or n.get("content-desc") == filename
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
                already=docs(pictured,"document synthétique",8)
            except RuntimeError:
                click(docs(lambda n: n.get("resource-id","").endswith(":id/option_menu_list")
                           or n.get("content-desc","").lower() in ("list view","vue liste","afficher sous forme de liste"),
                           "basculer le dossier en vue liste",5))
                already=docs(pictured,"document synthétique en vue liste")
        click(already)
        find("Planning Comète · texte à vérifier",timeout=55)
        tap("Prévisualiser les créneaux")
        find("Créneaux Comète à vérifier")

    def imported(notes):
        return [n for n in notes if n.get("title") == "Vacation · Comète"]

    assert not imported(read_store())
    pick_document("Importer une capture d’écran ou une photo", image.name)
    find("2040-12-03 · Vacation · 07:00–19:00",scroll=True)
    find("2040-12-06 · Vacation · 19:00–07:00 (+1 j)",scroll=True)
    assert not imported(read_store()), "Une prévisualisation ne doit pas écrire"
    tap("Ajouter au planning")
    rows = imported(read_store(lambda ns: len(imported(ns)) == 2))
    assert {(n["planning"]["day"],n["planning"]["start"],n["planning"]["end"],n["agendaType"]) for n in rows} == {
        ("2040-12-03","07:00","19:00","Service"), ("2040-12-06","19:00","07:00","Service")}
    assert all(not n["images"] and not n["planning"]["done"] for n in rows)
    find("Planning Pro",timeout=35)
    pick_document("Importer une capture d’écran ou une photo", image.name)
    find("2040-12-03 · Vacation · 07:00–19:00 · Doublon",scroll=True)
    find("2040-12-06 · Vacation · 19:00–07:00 (+1 j) · Doublon",scroll=True)
    tap("Corriger le texte")
    tap("Annuler le scan")
    assert len(imported(read_store())) == 2
    print("PASS : capture Comète reconnue par OCR, prévisualisation, import jour/nuit et doublons bloqués.",flush=True)

    pdf = diag / "comete-test-document.pdf"
    write_planning_pdf(pdf)
    pdf_path = "/storage/emulated/0/Download/" + pdf.name
    adb("push", str(pdf), pdf_path)
    adb("shell", "content", "call", "--uri", "content://media",
        "--method", "scan_file", "--arg", pdf_path)
    pick_document("Importer un document PDF", pdf.name)
    find("2040-12-03 · Vacation · 07:00–19:00 · Doublon", scroll=True)
    find("2040-12-11 · Vacation · 08:30–17:30", scroll=True)
    find("2040-12-12 · Vacation · 19:00–07:00 (+1 j)", scroll=True)
    assert len(imported(read_store())) == 2, "Le PDF ne doit rien ajouter avant validation"
    tap("Ajouter au planning")
    rows = imported(read_store(lambda ns: len(imported(ns)) == 4))
    assert {(n["planning"]["day"], n["planning"]["start"], n["planning"]["end"])
            for n in rows if n["planning"]["day"] in ("2040-12-11", "2040-12-12")} == {
                ("2040-12-11", "08:30", "17:30"), ("2040-12-12", "19:00", "07:00")}
    assert all(not n["images"] and not n["planning"]["done"] for n in rows)
    print("PASS : PDF Comète de deux pages, OCR local, aperçu sans écriture et vacations ajoutées sans doublon.", flush=True)
