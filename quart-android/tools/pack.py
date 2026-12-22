"""Bundle only Quart de nuit, including both maps, illustrations, audio and trailer."""
import base64, pathlib, shutil, sys, re
root = pathlib.Path(__file__).resolve().parents[2]
src = root / 'presentation/gestion'
dst = root / 'quart-android/app/build/generated/gameAssets/gestion'
if dst.exists(): shutil.rmtree(dst)
dst.mkdir(parents=True)
allowed = {'.html','.css','.js','.webp','.svg','.jpg','.mp4'}
for f in src.iterdir():
    if f.is_file() and f.suffix in allowed: shutil.copyfile(f,dst/f.name)
wasm = pathlib.Path(sys.argv[1]).read_bytes()
encoded = base64.b64encode(wasm).decode('ascii')
(dst/'rust-totals.js').write_text("""'use strict';
globalThis.QuartRust = (() => {
 try {
  const b = Uint8Array.from(atob('"""+encoded+"""'), c=>c.charCodeAt(0));
  const e = new WebAssembly.Instance(new WebAssembly.Module(b)).exports;
  return {aggregate(records, agents) {
    if (agents>32768 || records.length>98304) return null;
    new Int32Array(e.memory.buffer,e.input_ptr(),records.length).set(records);
    if (!e.aggregate(records.length/3,agents)) return null;
    return new Int32Array(e.memory.buffer,e.output_ptr(),agents*5).slice();
  }};
 } catch (_) { return null; }
})();
""")
p=dst/'direction.js'; s=p.read_text()
needle='  function mark(s,d,i){'
bulk="""  // Agrégation en une passe (Rust/Wasm). Repli sur la référence pour tout cas inattendu.
  function bulkTotals(s){
    const engine=globalThis.QuartRust, fallback=()=>s.energy.map((_,i)=>totals(s,i));
    if(!engine||s.energy.length>32768)return fallback();
    try{
      const data=[];
      for(let d=0;d<s.plan.length;d++){
        const row=s.plan[d],seen=new Set(),weekend=weekday(s.month,d)>=5;
        for(let k=0;k<row.length;k++){
          const i=row[k];if(!Number.isInteger(i)||i<0||i>=s.energy.length||seen.has(i))continue;
          seen.add(i);
          const h=shift(s,d,k).hours;if(!Number.isInteger(h)||h<0||h>48)return fallback();
          data.push(i,(k%2)|(weekend?2:0)|(d<s.history.length?4:0),h);
        }
      }
      const result=engine.aggregate(data,s.energy.length);
      if(!result)return fallback();
      return s.energy.map((_,i)=>{const a=i*5,hours=result[a+3],limit=target(s,i);
        return {day:result[a],night:result[a+1],weekend:result[a+2],hours,done:result[a+4],limit,extra:Math.max(0,hours-limit)};
      });
    }catch(_){return fallback()}
  }
"""
assert s.count(needle)==1
s=s.replace(needle,bulk+needle)
for a,b in [('stats=s.energy.map((_,i)=>totals(s,i))','stats=bulkTotals(s)'),('s.energy.map((_,i)=>totals(s,i).hours)','bulkTotals(s).map(t=>t.hours)'),('game.energy.map((_,i)=>totals(game,i).hours)','bulkTotals(game).map(t=>t.hours)'),('shift,totals,mark','shift,totals,bulkTotals,mark')]:
    assert a in s,a
    s=s.replace(a,b)
p.write_text(s)
for p in dst.glob('*.html'):
    s=p.read_text()
    s=s.replace('href="../#quart-de-nuit"','href="index.html"').replace('href="../"','href="index.html"')
    s=s.replace('</head>','<script defer src="android-bridge.js"></script>\n</head>')
    if p.name=='index.html':
        s=s.replace('<script defer src="direction.js','<script defer src="rust-totals.js"></script>\n<script defer src="direction.js')
        s=s.replace('Quart de nuit V49 ·','Quart de nuit V49.2 Android ·')
    p.write_text(s)
shutil.copyfile(root/'quart-android/tools/android-bridge.js',dst/'android-bridge.js')
print(f"{len(list(dst.iterdir()))} fichiers, {sum(f.stat().st_size for f in dst.iterdir())/1e6:.2f} Mo")
