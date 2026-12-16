import json, sys, collections, unicodedata
from pathlib import Path
bank=json.loads(Path(sys.argv[1]).read_text(encoding="utf-8"))
assert bank["schema"]==1
questions=bank["questions"]
assert len(questions)==412
assert collections.Counter(q["level"] for q in questions)=={1:229,2:183}
assert len({q["id"] for q in questions})==412
keys=set()
for q in questions:
    assert all(isinstance(q[k],str) and q[k].strip() for k in ("id","chapter","question","source","sheet"))
    assert len(q["id"])<=100 and len(q["chapter"])<=100 and len(q["question"])<=2000 and len(q["source"])<=200 and len(q["sheet"])<=100
    assert isinstance(q["row"],int) and q["row"]>0
    options=q["options"]; correct=q["correct"]
    assert 2<=len(options)<=7 and all(isinstance(o,str) and o.strip() and len(o)<=1500 for o in options)
    normalized=[" ".join(unicodedata.normalize("NFKC",o).casefold().split()) for o in options]
    assert len(set(normalized))==len(options), "Choix répété dans "+q["id"]
    assert 1<=len(correct)<=len(options) and len(set(correct))==len(correct)
    assert all(type(i) is int and 0<=i<len(options) for i in correct)
    key=(q["level"]," ".join(q["question"].strip().lower().split()),tuple(o.strip().lower() for o in options))
    assert key not in keys
    keys.add(key)
added=next(q for q in questions if q["id"]=="ssi2-autres-ms-q05-2014")
assert added["level"]==2 and added["sheet"]=="Autres MS" and added["row"]==50
assert added["correct"]==[1,2,4] and len(added["options"])==6
print("PASS : 412 questions corrigées, SSIAP 1 = 229, SSIAP 2 = 183, indices et doublons validés.")

# Les révisions et l’écrit Expert partagent la banque embarquée. Un identifiant reste stable
# lorsque l’ordre des questions change. Les images sont indépendantes des réponses.
assets=Path(sys.argv[1]).parent
def unique_entries(pairs):
    assert len(dict(pairs))==len(pairs), "Identifiant d’illustration répété"
    return dict(pairs)
images=json.loads((assets/"expert/index.json").read_text(encoding="utf-8"), object_pairs_hook=unique_entries)
assert set(images)=={q["id"] for q in questions}, "Couverture Révisions et Expert"
paths=set(images.values())
for name in paths:
    assert not Path(name).is_absolute() and ".." not in Path(name).parts and name.endswith(".webp"),name
    data=(assets/name).read_bytes()
    assert data[:4]==b"RIFF" and data[8:12]==b"WEBP" and int.from_bytes(data[4:8],"little")==len(data)-8,name
assert {p.relative_to(assets).as_posix() for p in (assets/"expert").glob("*.webp")}=={p for p in paths if p.startswith("expert/")}
assert len(paths)>=80
assert {p.relative_to(assets).as_posix() for p in (assets/"revisions").glob("*.webp")}=={p for p in paths if p.startswith("revisions/")}
assert "revisions/formation.webp" in paths
for level in (1,2):
    drawings=[images[q["id"]] for q in questions if q["level"]==level]
    print(f"PASS : Révisions et Expert SSIAP {level} · {len(drawings)} questions illustrées, {len(set(drawings))} scènes.")
print(f"PASS : {len(images)} questions illustrées avec {len(paths)} scènes locales.")
