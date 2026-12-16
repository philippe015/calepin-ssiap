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
 assert.equal(compareVersion(selectRelease([release("1.0.0-rc24")]).parts,FALLBACK),0);
});
test("Ignore les brouillons, archives incomplètes et liens non conformes",()=>{
 const bad=release("1.0.0-rc24");bad.assets[0].browser_download_url="https://example.com/fake.apk";
 assert.equal(selectRelease([release("1.0.0-rc25",{draft:true}),bad,release("1.0.0-rc10",{assets:[]}),release("1.0.0-rc9")]).version,"1.0.0-rc9");
 assert.equal(selectRelease([release("1.0.0-beta1")]),null);
});
test("Référence RC24 cohérente sur les trois liens et la somme de contrôle",()=>{
 const html=fs.readFileSync(path.join(__dirname,"../presentation/index.html"),"utf8");
 const expected=selectRelease([release("1.0.0-rc24")]);
 assert.equal((html.match(/data-apk href="/g)||[]).length,3);
 for(const m of html.matchAll(/data-apk href="([^"]+)"/g))assert.equal(m[1],expected.apk);
 assert.ok(html.includes('data-release href="'+expected.release+'"'));
 assert.ok(html.includes('data-sha href="'+expected.sha+'"'));
 const versions=Array.from(html.matchAll(/data-version>([^<]+)</g),m=>m[1]);
 assert.deepEqual(versions,["v"+expected.version,"v"+expected.version]);
 const readme=fs.readFileSync(path.join(__dirname,"../README.md"),"utf8");
 for(const link of [expected.apk,expected.release,expected.sha]) assert.ok(readme.includes(link));
});

test("Les liens gardent la RC24 hors ligne et changent ensemble pour une nouvelle version",async()=>{
 const vm=require("node:vm");
 const script=fs.readFileSync(path.join(__dirname,"../presentation/releases.js"),"utf8");
 const ref=selectRelease([release("1.0.0-rc24")]);
 for(const version of [null,"1.0.0-rc10","1.0.0-rc25"]){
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
   const expected=version==="1.0.0-rc25"?selectRelease([release(version)]):ref;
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
 assert.ok(html.includes("24 cours illustrés") && html.includes("24 cas pratiques") && html.includes("72 questions"));
 assert.ok(html.includes("10 thèmes différents"));
 for(const file of ["accueil","releve","conflit","radio","plan","ecrit"]){
  const image="surete/"+file+".webp";
  assert.ok(html.includes('src="'+image+'"'));
  const data=fs.readFileSync(path.join(__dirname,"../presentation",image));
  assert.equal(data.toString("ascii",8,12),"WEBP");
 }
});

test("Démonstration APS · 12 cas avec choix distincts, corrections et images",()=>{
 const cases=require("../presentation/aps-cas.js");
 assert.equal(cases.length,12);
 assert.equal(new Set(cases.map(item=>item.id)).size,12);
 for(const item of cases){
  assert.equal(new Set([item.answer,...item.others]).size,3);
  assert.ok(item.why.length>20 && item.prompt.length>20);
  const file=path.join(__dirname,"../presentation/surete",item.id+".webp");
  assert.equal(fs.readFileSync(file).toString("ascii",8,12),"WEBP");
 }
 const html=fs.readFileSync(path.join(__dirname,"../presentation/index.html"),"utf8");
 assert.ok(html.includes('href="aps.html"') && html.includes("La mise à jour directe depuis la RC20 est impossible"));
});

test("Parcours APS sur le site · score, reprise des erreurs et nouvelle série",()=>{
 const vm=require("node:vm");
 class Element {
  constructor(){this.children=[];this.dataset={};}
  append(child){this.children.push(child);}
  prepend(child){this.children.unshift(child);}
  replaceChildren(){this.children=[];}
  scrollIntoView(){}
  focus(){}
 }
 const nodes={};
 const el=id=>nodes[id]??=new Element();
 const context={
  document:{getElementById:el,createElement:()=>new Element(),querySelector:el},
  window:{scrollTo(){}},casesAPS:require("../presentation/aps-cas.js")
 };
 vm.runInNewContext(fs.readFileSync(path.join(__dirname,"../presentation/aps.js"),"utf8"),context);
 const missed=new Set();
 for(const length of [12,6]){
  const seen=new Set();
  for(let i=0;i<length;i++){
   const prompt=el("prompt").textContent;
   assert.ok(!seen.has(prompt));
   seen.add(prompt);
   const wrong=length===12 && i%2===0;
   if(wrong)missed.add(prompt);
   if(length===6)assert.ok(missed.has(prompt));
   const options=el("choices").children;
   assert.equal(options.length,3);
   const option=options.find(b=>(b.dataset.answer==="yes")!==wrong);
   option.onclick();
   option.onclick();
   assert.equal(el("progress").value,i+1);
   assert.ok(options.every(b=>b.disabled));
   assert.equal(el("result").textContent,wrong?"Réponse à revoir":"Bonne réponse");
   el("next").onclick();
  }
  assert.equal(el("title").textContent,length===12?"10,0 / 20":"20,0 / 20");
  el("choices").children[0].onclick();
 }
 assert.equal(el("index").textContent,"Cas 1 sur 12");
 assert.equal(el("score").textContent,"Score 0 / 0");
});

test("IDCC 1351 · fiches distinctes, sources officielles, recherche et filtres",()=>{
 const {cards,grid}=require("../presentation/convention-data.js");
 const {searchCCN}=require("../presentation/convention.js");
 assert.equal(cards.length,70);
 assert.equal(new Set(cards.map(c=>c.title)).size,70);
 assert.equal(Object.keys(grid).length,25);
 for(const c of cards){
  const u=new URL(c.url);
  assert.equal(u.protocol,"https:");
  assert.ok(["www.legifrance.gouv.fr","www.service-public.gouv.fr","code.travail.gouv.fr"].includes(u.hostname));
  assert.ok(c.body.length>30);
 }
 for(const [q,t] of [
  ["dimanche de nuit","Cumul nuit et dimanche"],["CP N-1","Solde N-1 et congés non pris"],
  ["panier 12h","Panier et vacation de 12 heures"],["prime etalement","Prime d’étalement des vacances"],
  ["fractionnement","Congés payés et fractionnement"],["jour ferie","Jour férié travaillé"],
  ["art. 9.05","Jour férié travaillé"],["L 3121-16","Pause de vingt minutes"],
  ["conges anciennete","Congés supplémentaires"],["SSIAP2","Coefficients minimaux SSIAP 1, 2 et 3"],
  ["enfant malade","Enfant malade ou hospitalisé"],["arrêt maladie","Prévenir le poste en cas d’arrêt maladie"]
 ])assert.equal(searchCCN(cards,q)[0]?.title,t,q);
 assert.equal(searchCCN(cards,"art 7.07").length,3);
 assert.equal(searchCCN(cards,"panier","Classification").length,0);
 assert.equal(searchCCN(cards,"zzzz").length,0);
});

test("IDCC 1351 · majorations séparées par jour, minutes et soldes N-1",()=>{
 const {shiftCCN,leaveCCN}=require("../presentation/convention.js");
 const {grid}=require("../presentation/convention-data.js");
 const base=grid["Exploitation 140"];
 assert.deepEqual(shiftCCN(5,"20:00","08:00",base),{duration:720,night:540,sunday:480,common:360,nightCents:1166,sundayCents:1037});
 assert.equal(shiftCCN(6,"21:15","06:15",base).common,165);
 assert.equal(shiftCCN(0,"06:00","21:00",base).night,0);
 assert.equal(shiftCCN(5,"23:59","00:00",base).sunday,0);
 assert.equal(shiftCCN(2,"23:59","00:00",base).duration,1);
 assert.equal(shiftCCN(0,"08:00","08:00",base),null);
 assert.equal(shiftCCN(0,"24:00","08:00",base),null);
 assert.equal(shiftCCN(1,"","08:00",base),null);
 assert.equal(leaveCCN("12,5","6"),6.5);
 assert.equal(leaveCCN("2","4.50"),-2.5);
 assert.equal(leaveCCN("2.01","2"),0.01);
 for(const val of ["-1","1.001","", "366","1e2","n/a"])assert.equal(leaveCCN(val,"0"),null);
});

test("Aide juridique · fiches, références, exemples, modèles et filtres",()=>{
 const {cards,themes}=require("../presentation/juridique-data.js");
 const {legalSearch}=require("../presentation/juridique.js");
 assert.equal(cards.length,30);
 assert.equal(new Set(cards.map(c=>c.key)).size,30);
 assert.equal(legalSearch(cards,"","",true).length,8);
 assert.equal(legalSearch(cards,"","Intervention",true).length,0);
 assert.equal(legalSearch(cards,"alcootest","Recours").length,0);
 for(const c of cards) {
  assert.ok(c.example.length>30 && c.sections.length>=2 && themes.includes(c.topic));
  assert.equal(legalSearch(cards,c.title)[0]?.key,c.key);
  assert.ok(c.urls.length>0);
  for (const url of c.urls){
   const u=new URL(url);
   assert.equal(u.protocol,"https:");
   assert.ok(["www.legifrance.gouv.fr","www.cnil.fr","www.service-public.gouv.fr","cnaps.interieur.gouv.fr","eur-lex.europa.eu"].includes(u.hostname));
  }
 }
 for(const [q,key] of [["droit de retrait L4131-1","retrait"],["carte R612-17","carte"],["Que faire si mon salaire n’est pas payé ?","salaire"],["cpp73","apprehension"],["art. 73","apprehension"],["L. 1152-1","moral"],["R.612-17","carte"],["fouille sac","bagage"],["prud'hommes","prudhommes"],["alcootest","alcool"],["salaire impayé","salaire"]]) assert.equal(legalSearch(cards,q)[0]?.key,key,q);
});

test("Accueil · outils en ligne, ancres et fichiers de présentation",()=>{
 const folder=path.join(__dirname,"../presentation");
 const page=fs.readFileSync(path.join(folder,"index.html"),"utf8");
 const ids=[...page.matchAll(/\sid="([^"]+)"/g)].map(m=>m[1]);
 assert.equal(ids.length,new Set(ids).size);
 for(const [,url] of page.matchAll(/(?:src|href)="([^"]+)"/g)){
  if(url.startsWith("https://")) continue;
  if(url.startsWith("#")) assert.ok(ids.includes(url.slice(1)),url);
  else assert.ok(fs.existsSync(path.join(folder,url.split(/[?#]/)[0])),url);
 }
 const shortcuts=page.split('id="outils"')[1].split('</section>')[0];
 for(const url of ["juridique.html","convention.html","aps.html","../simulateur-ssi/"])
  assert.ok(shortcuts.includes('href="'+url+'"'));
 const {cards}=require("../presentation/juridique-data.js");
 for(const [,key] of page.matchAll(/href="juridique\.html#([^"]+)"/g))
  assert.ok(key==="modeles" || cards.some(card=>card.key===key));
});

test("Accueil · recherche locale par référence et changement des illustrations",()=>{
 const vm=require("node:vm");
 const elements={};
 const node=()=>({hidden:true,addEventListener(name,callback){this[name]=callback;}});
 const buttons=[-1,1].map(step=>({...node(),dataset:{step}}));
 const arrows={...node(),querySelectorAll:()=>buttons};
 const scenes=[{hidden:false},node(),node()];
 const results=[];
 for(const id of ["legal-preview","quick-query","quick-results","quick-status"])elements[id]=node();
 Object.assign(elements["quick-results"],{replaceChildren(){results.length=0;},append(item){results.push(item);}});
 const input=elements["quick-query"];
 input.value="";
 const context=vm.createContext({window:node(),document:{
  getElementById:id=>elements[id],createElement:node,querySelectorAll:()=>scenes,querySelector:()=>arrows
 }});
 for(const source of ["juridique-data.js","juridique.js","accueil.js"])
  vm.runInContext(fs.readFileSync(path.join(__dirname,"../presentation",source),"utf8"),context);
 assert.equal(arrows.hidden,false);
 buttons[0].click();
 assert.deepEqual(scenes.map(s=>s.hidden),[true,true,false]);
 buttons[1].click();
 assert.deepEqual(scenes.map(s=>s.hidden),[false,true,true]);
 assert.equal(elements["legal-preview"].hidden,false);
 for(const [query,key] of [["carte R612-17","carte"],["CPP 73","apprehension"],["alcoolémie","alcool"]]){
  input.value=query;input.input();
  assert.equal(results[0].href,"juridique.html#"+key);
 }
 input.value="zzzz";input.input();
 assert.equal(results.length,0);
 assert.match(elements["quick-status"].textContent,/Aucune fiche/);
 input.value="";input.input();
 assert.equal(elements["quick-status"].textContent,"");
});
