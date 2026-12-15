"use strict";
const test=require("node:test"),assert=require("node:assert/strict"),fs=require("node:fs"),path=require("node:path");
const {selectRelease,compareVersion,FALLBACK}=require("../presentation/releases.js");
const BASE="https://github.com/philippe015/calepin-ssiap";
function release(version,opts={}){
 const tag="android-v"+version,file="Calepin-SSIAP-"+version+"-debug.apk",prefix=BASE+"/releases/download/"+tag+"/";
 return {tag_name:tag,draft:false,prerelease:true,assets:[{name:file,browser_download_url:prefix+file,size:105840502},{name:"SHA256SUMS.txt",browser_download_url:prefix+"SHA256SUMS.txt"}],...opts};
}
test("RC numériques, versions finales et changement de version",()=>{
 assert.equal(selectRelease(["0.9.9","1.0.0-rc4","1.0.0-rc9","1.0.0-rc10"].map(v=>release(v))).version,"1.0.0-rc10");
 assert.equal(selectRelease(["1.0.0","1.0.0-rc99"].map(v=>release(v))).version,"1.0.0");
 assert.equal(selectRelease(["1.0.0","1.0.1-rc1"].map(v=>release(v))).version,"1.0.1-rc1");
 assert.ok(compareVersion(selectRelease([release("1.0.0-rc4")]).parts,FALLBACK)<0);
 assert.equal(compareVersion(selectRelease([release("1.0.0-rc20")]).parts,FALLBACK),0);
});
test("Ignore les brouillons, archives incomplètes et liens non conformes",()=>{
 const bad=release("1.0.0-rc20");bad.assets[0].browser_download_url="https://example.com/fake.apk";
 assert.equal(selectRelease([release("1.0.0-rc21",{draft:true}),bad,release("1.0.0-rc10",{assets:[]}),release("1.0.0-rc9")]).version,"1.0.0-rc9");
 assert.equal(selectRelease([release("1.0.0-beta1")]),null);
});
test("Référence RC20 cohérente sur les trois liens et la somme de contrôle",()=>{
 const html=fs.readFileSync(path.join(__dirname,"../presentation/index.html"),"utf8");
 const expected=selectRelease([release("1.0.0-rc20")]);
 assert.equal((html.match(/data-apk href="/g)||[]).length,3);
 for(const m of html.matchAll(/data-apk href="([^"]+)"/g))assert.equal(m[1],expected.apk);
 assert.ok(html.includes('data-release href="'+expected.release+'"'));
 assert.ok(html.includes('data-sha href="'+expected.sha+'"'));
 const versions=Array.from(html.matchAll(/data-version>([^<]+)</g),m=>m[1]);
 assert.deepEqual(versions,["v"+expected.version,"v"+expected.version]);
 const readme=fs.readFileSync(path.join(__dirname,"../README.md"),"utf8");
 for(const link of [expected.apk,expected.release,expected.sha]) assert.ok(readme.includes(link));
});

test("Les liens gardent la RC20 hors ligne et changent ensemble pour une nouvelle version",async()=>{
 const vm=require("node:vm");
 const script=fs.readFileSync(path.join(__dirname,"../presentation/releases.js"),"utf8");
 const ref=selectRelease([release("1.0.0-rc20")]);
 for(const version of [null,"1.0.0-rc10","1.0.0-rc21"]){
   const links={
     "[data-apk]":Array.from({length:3},()=>({href:ref.apk})),
     "[data-release]":[{href:ref.release}],
     "[data-sha]":[{href:ref.sha}],
     "[data-version]":[{textContent:"v"+ref.version}],
     "[data-size]":[{}]
   };
   const status={};
   const document={getElementById:()=>status,querySelectorAll:selector=>links[selector]};
   const fetch=async()=>{
     if(!version)throw Error("hors ligne");
     return {ok:true,json:async()=>[release(version)]};
   };
   await vm.runInNewContext(script,{document,fetch,AbortController,setTimeout,clearTimeout});
   const expected=version==="1.0.0-rc21"?selectRelease([release(version)]):ref;
   for(const link of links["[data-apk]"])assert.equal(link.href,expected.apk);
   assert.equal(links["[data-version]"][0].textContent,"v"+expected.version);
   assert.equal(links["[data-release]"][0].href,expected.release);
   assert.equal(links["[data-sha]"][0].href,expected.sha);
   assert.ok(status.textContent.includes(expected.version));
 }
});

test("Trois aperçus du programme Android sont disponibles sur le site",()=>{
 const html=fs.readFileSync(path.join(__dirname,"../presentation/index.html"),"utf8");
 const images=[...html.matchAll(/<img src="(cours\/ssiap_[12]_\d_\d\.webp)"[^>]+alt="[^"]+"/g)];
 assert.equal(new Set(images.map(m=>m[1])).size,3);
 for(const [,file] of images){
   const image=fs.readFileSync(path.join(__dirname,"../presentation",file));
   assert.equal(image.toString("ascii",8,12),"WEBP");
 }
 assert.ok(html.includes("générées par IA"));
});

test("Les aperçus du simulateur PC sont distincts et légendés",()=>{
 const html=fs.readFileSync(path.join(__dirname,"../presentation/index.html"),"utf8");
 assert.ok(html.includes('id="simulateur-pc"'));
 const images=[...html.matchAll(/<img src="(pcs\/[a-z]+\.webp)"[^>]+alt="[^"]+"/g)];
 assert.deepEqual(images.map(m=>m[1]),["pcs/reserve.webp","pcs/fumee.webp","pcs/issue.webp"]);
 for(const [,file] of images){
   const image=fs.readFileSync(path.join(__dirname,"../presentation",file));
   assert.equal(image.toString("ascii",8,12),"WEBP");
 }
});

test("Terrain Academy présente les nouveaux duos et les deux niveaux",()=>{
 const html=fs.readFileSync(path.join(__dirname,"../presentation/index.html"),"utf8");
 assert.ok(html.includes('id="terrain-academy"'));
 assert.ok(html.includes("70 CAS SSIAP 1 · 70 CAS SSIAP 2"));
 assert.match(html,/<strong>140<\/strong><span>Cas pratiques/);
 const images=[...html.matchAll(/<img src="(terrain\/[a-z]+\.webp)"[^>]+alt="[^"]+"/g)];
 assert.deepEqual(images.map(m=>m[1]),["terrain/chaises.webp","terrain/linge.webp","terrain/rassemblement.webp"]);
 for(const [,file] of images){
   const image=fs.readFileSync(path.join(__dirname,"../presentation",file));
   assert.equal(image.toString("ascii",8,12),"WEBP");
 }
});

test("Le simulateur SSI du site contient le tableau et les dix exercices",()=>{
 const html=fs.readFileSync(path.join(__dirname,"../presentation/index.html"),"utf8");
 assert.ok(html.includes('href="../simulateur-ssi/"'));
 const page=fs.readFileSync(path.join(__dirname,"../simulateur-ssi/index.html"),"utf8");
 for(const file of ["console.css","engine.js","panel.js"]){
   assert.ok(page.includes('"'+file+'"'));
   assert.ok(fs.statSync(path.join(__dirname,"../simulateur-ssi",file)).size>0);
 }
 const {exercises,functions,reports}=require("../simulateur-ssi/engine.js");
 assert.equal(Object.keys(exercises).length,10);
 assert.equal(functions.length,4);
 assert.ok(page.includes('id="radio"'));
 assert.ok(html.includes('Enregistrer la levée de doute'));
 assert.match(exercises.steam[1],/00:15/);
 assert.equal(Object.keys(reports).length,5);
 assert.equal(Object.keys(reports).filter(k=>reports[k].negative).join(","),"steam");
});

test("Réserve · la fin de diffusion ouvre la validation à 05:19",()=>{
 const {Panel}=require("../simulateur-ssi/engine.js");
 const p=new Panel("store");
 p.advance(15);p.recordReport();p.advance(4);p.evacuate();
 p.advance(299);assert.equal(p.reviewDue,false);
 p.advance(1);assert.equal(p.reviewDue,true);assert.equal(p.ended,false);
 p.finish();assert.equal(p.reviewDue,false);
 p.reset();assert.equal(p.completed,true);assert.equal(p.active,false);
});

test("Encyclopédie · trois exemples du quiz ERP sont accessibles",()=>{
 const html=fs.readFileSync(path.join(__dirname,"../presentation/index.html"),"utf8");
 assert.ok(html.includes('id="encyclopedie"'));
 assert.ok(html.includes("Quiz ERP en images"));
 for(const file of ["m","ga","ref"]){
  const image="encyclopedie/"+file+".webp";
  assert.ok(html.includes('src="'+image+'"'));
  const bytes=fs.readFileSync(path.join(__dirname,"../presentation",image));
  assert.equal(bytes.toString("ascii",8,12),"WEBP");
 }
});

test("Formation sûreté APS et illustrations accessibles",()=>{
 const html=fs.readFileSync(path.join(__dirname,"../presentation/index.html"),"utf8");
 assert.ok(html.includes('id="surete"') && html.includes("Formation sûreté · Agent de sécurité"));
 for(const file of ["accueil","releve","conflit"]){
  const image="surete/"+file+".webp";
  assert.ok(html.includes('src="'+image+'"'));
  const data=fs.readFileSync(path.join(__dirname,"../presentation",image));
  assert.equal(data.toString("ascii",8,12),"WEBP");
 }
});
