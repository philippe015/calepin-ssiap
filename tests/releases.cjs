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
 assert.equal(compareVersion(selectRelease([release("1.0.0-rc36")]).parts,FALLBACK),0);
});
test("Ignore les brouillons, archives incomplètes et liens non conformes",()=>{
 const bad=release("1.0.0-rc32");bad.assets[0].browser_download_url="https://example.com/fake.apk";
 assert.equal(selectRelease([release("1.0.0-rc33",{draft:true}),bad,release("1.0.0-rc10",{assets:[]}),release("1.0.0-rc9")]).version,"1.0.0-rc9");
 assert.equal(selectRelease([release("1.0.0-beta1")]),null);
});
test("Référence RC36 cohérente sur les trois liens et la somme de contrôle",()=>{
 const html=fs.readFileSync(path.join(__dirname,"../presentation/index.html"),"utf8");
 const expected=selectRelease([release("1.0.0-rc36")]);
 assert.equal((html.match(/data-apk href="/g)||[]).length,3);
 for(const m of html.matchAll(/data-apk href="([^"]+)"/g))assert.equal(m[1],expected.apk);
 assert.ok(html.includes('data-release href="'+expected.release+'"'));
 assert.ok(html.includes('data-sha href="'+expected.sha+'"'));
 const versions=Array.from(html.matchAll(/data-version>([^<]+)</g),m=>m[1]);
 assert.deepEqual(versions,["v"+expected.version,"v"+expected.version]);
 const readme=fs.readFileSync(path.join(__dirname,"../README.md"),"utf8");
 for(const link of [expected.apk,expected.release,expected.sha]) assert.ok(readme.includes(link));
});

test("Les liens gardent la RC36 hors ligne et changent ensemble pour une nouvelle version",async()=>{
 const vm=require("node:vm");
 const script=fs.readFileSync(path.join(__dirname,"../presentation/releases.js"),"utf8");
 const ref=selectRelease([release("1.0.0-rc36")]);
 for(const version of [null,"1.0.0-rc10","1.0.0-rc33","1.0.0-rc34","1.0.0-rc35","1.0.0-rc37"]){
   const links={
     "[data-apk]":Array.from({length:3},()=>({href:ref.apk})),
     "[data-release]":[{href:ref.release}],
     "[data-sha]":[{href:ref.sha}],
     "[data-version]":[{textContent:"v"+ref.version}],
     "[data-size]":[{}],
     "[data-tested]":[{textContent:"RC36 testée sur émulateur Android 15"}],
     "[data-tests]":[{href:"https://github.com/philippe015/calepin-ssiap/actions/runs/52946267123",textContent:"Résultats des tests"}]
   };
   const status={};
   const document={getElementById:()=>status,querySelectorAll:selector=>links[selector]};
   const fetch=async()=>{
     if(!version)throw Error("hors ligne");
     return {ok:true,json:async()=>[release(version)]};
   };
   await vm.runInNewContext(script,{document,fetch,AbortController,setTimeout,clearTimeout});
   const expected=version==="1.0.0-rc37"?selectRelease([release(version)]):ref;
   for(const link of links["[data-apk]"])assert.equal(link.href,expected.apk);
   assert.equal(links["[data-version]"][0].textContent,"v"+expected.version);
   assert.equal(links["[data-release]"][0].href,expected.release);
   assert.equal(links["[data-sha]"][0].href,expected.sha);
   assert.ok(status.textContent.includes(expected.version));
   if(version==="1.0.0-rc37"){
     assert.equal(links["[data-tested]"][0].textContent,"Détails de la v1.0.0-rc37");
     assert.equal(links["[data-tests]"][0].href,expected.release);
   }else{
     assert.equal(links["[data-tested]"][0].textContent,"RC36 testée sur émulateur Android 15");
     assert.equal(links["[data-tests]"][0].href,"https://github.com/philippe015/calepin-ssiap/actions/runs/52946267123");
   }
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
 assert.ok(html.includes("80 CAS SSIAP 1 · 80 CAS SSIAP 2"));
 assert.match(html,/La RC36 s’installe séparément/);
 assert.match(html,/PRÉSENTATION VIDÉO · ENREGISTRÉE SUR ANDROID RC24/);
 assert.match(html,/Essayez 20 scènes sur le site. L’application Android en propose 30, dont 10 sur les transmissions et la relève/);
 assert.match(html,/<strong>160<\/strong><span>Cas pratiques/);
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
 assert.ok(html.includes('href="aps.html"') && html.includes("Les notes et les résultats ne sont pas transférés automatiquement."));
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
 for(const url of ["planning/","convention.html","aps.html","../simulateur-ssi/","terrain.html"])
  assert.ok(shortcuts.includes('href="'+url+'"'));
 assert.equal((shortcuts.match(/class="tool /g)||[]).length,5);
 for(const file of ["index.html","planning.js","style.css"])assert.ok(fs.existsSync(path.join(folder,"planning",file)),file);
});

test("Site · l’ancien guide renvoie vers les outils sans charger de fiches",()=>{
 const folder=path.join(__dirname,"../presentation");
 const page=fs.readFileSync(path.join(folder,"index.html"),"utf8");
 const redirect=fs.readFileSync(path.join(folder,"juridique.html"),"utf8");
 assert.doesNotMatch(page,/juridique|legal-preview|quick-query/i);
 assert.match(redirect,/http-equiv="refresh" content="0; url=\.\/#outils"/);
 assert.doesNotMatch(redirect,/<script|juridique/i);
 for(const file of ["juridique-data.js","juridique.js","juridique.png","juridique-alcool.png"])
  assert.equal(fs.existsSync(path.join(folder,file)),false,file);
});

test("Accueil · changement des illustrations",()=>{
 const vm=require("node:vm");
 const node=()=>({hidden:true,addEventListener(name,callback){this[name]=callback;}});
 const buttons=[-1,1].map(step=>({...node(),dataset:{step}}));
 const arrows={...node(),querySelectorAll:()=>buttons};
 const scenes=[{hidden:false},node(),node()];
 const document={querySelectorAll:()=>scenes,querySelector:()=>arrows};
 vm.runInNewContext(fs.readFileSync(path.join(__dirname,"../presentation/accueil.js"),"utf8"),{document});
 assert.equal(arrows.hidden,false);
 buttons[0].click();
 assert.deepEqual(scenes.map(s=>s.hidden),[true,true,false]);
 buttons[1].click();
 assert.deepEqual(scenes.map(s=>s.hidden),[false,true,true]);
});

test("Vidéo de présentation · lecteur mobile, transcription et MP4 à démarrage rapide",()=>{
 const folder=path.join(__dirname,"../presentation");
 const html=fs.readFileSync(path.join(folder,"index.html"),"utf8");
 const tag=html.match(/<video [^>]*>/)[0];
 assert.match(tag,/controls playsinline preload="none"/);
 assert.doesNotMatch(tag,/autoplay/);
 assert.match(html,/href="#video" data-play-film/);
 assert.match(html,/Lire la transcription descriptive/);
 const movie=fs.readFileSync(path.join(folder,"calepin-ssiap.mp4"));
 assert.equal(movie.toString("ascii",4,8),"ftyp");
 assert.ok(movie.indexOf("moov")>0 && movie.indexOf("moov")<movie.indexOf("mdat"));
 assert.ok(movie.includes("avc1") && movie.includes("mp4a"));
 assert.ok(movie.length<6000000);
 const poster=fs.readFileSync(path.join(folder,"calepin-apercu.jpg"));
 assert.equal(poster.readUInt16BE(0),0xffd8);
});

test("Vidéo · le premier saut de chapitre attend les métadonnées et respecte le choix du visiteur",()=>{
 const vm=require("node:vm");
 const folder=path.join(__dirname,"../presentation");
 const html=fs.readFileSync(path.join(folder,"index.html"),"utf8");
 const element=()=>({addEventListener(event,cb){this[event]=cb;},setAttribute(k,v){this[k]=v;},removeAttribute(k){delete this[k];}});
 const buttons=Array.from(html.matchAll(/data-start="([0-9.]+)"/g),m=>({...element(),dataset:{start:m[1]}}));
 assert.deepEqual(buttons.map(b=>Number(b.dataset.start)),[0,4.8,12,19.2,24,33.6,40.8]);
 let plays=0;
 const demo={...element(),readyState:0,currentTime:0,play(){plays++;},getBoundingClientRect(){return {top:10,bottom:280};}};
 const chapters={hidden:true,querySelectorAll:()=>buttons},link=element();
 const doc={getElementById:k=>({demo,chapters,"movie-error":{}}[k]),querySelectorAll:()=>[link]};
 vm.runInNewContext(fs.readFileSync(path.join(folder,"video.js"),"utf8"),{document:doc,window:{innerHeight:650}});
 assert.equal(plays,0);
 assert.equal(chapters.hidden,false);
 buttons[4].click();
 assert.equal(plays,1);
 assert.equal(demo.currentTime,0);
 demo.readyState=1;
 demo.loadedmetadata();
 assert.equal(demo.currentTime,24);
 demo.timeupdate();
 assert.equal(buttons[4]["aria-current"],"true");
 buttons[2].click();
 demo.timeupdate();
 assert.equal(demo.currentTime,12);
 assert.equal(buttons[4]["aria-current"],undefined);
 assert.equal(buttons[2]["aria-current"],"true");
 demo.ended=true;
 link.click({});
 assert.equal(demo.currentTime,0);
});

test("Terrain Academy · 20 duos illustrés et 40 décisions corrigées",()=>{
 const folder=path.join(__dirname,"../presentation");
 const scenes=require("../presentation/terrain-cas.js");
 assert.equal(scenes.length,20);
 assert.equal(new Set(scenes.map(s=>s.id)).size,20);
 const prompts=new Set();
 for(const scene of scenes){
   assert.match(scene.id,/^[a-z]+$/);
   assert.ok(scene.name && scene.caption);
   const photo=fs.readFileSync(path.join(folder,"terrain",scene.id+".webp"));
   assert.equal(photo.toString("ascii",8,12),"WEBP");
   assert.equal(scene.questions.length,2);
   for(const q of scene.questions){
     assert.ok(q.title && q.prompt && q.why && q.answer);
     assert.equal(q.others.length,2);
     assert.equal(new Set([q.answer,...q.others]).size,3);
     prompts.add(q.prompt);
   }
 }
 assert.equal(prompts.size,40);
 const page=fs.readFileSync(path.join(folder,"index.html"),"utf8");
 const demo=page.split('id="video"')[1].split('</section>')[0];
 assert.match(demo,/href="terrain.html\?scene=linge"/);
 for(const [,id] of page.matchAll(/href="terrain.html\?scene=([^"]+)"/g)){
   assert.ok(scenes.some(s=>s.id===id),id);
 }
 const activity=fs.readFileSync(path.join(folder,"terrain.html"),"utf8");
 for (const file of ["terrain.js","terrain-cas.js","terrain.css"]){
   assert.ok(activity.includes('"'+file+'"'));
   assert.ok(fs.statSync(path.join(folder,file)).size>0);
 }
 assert.doesNotMatch(activity,/juridique/i);
});

test("Terrain Academy · reprise, score par niveau et révision des seules erreurs",()=>{
 const vm=require("node:vm");
 const source=fs.readFileSync(path.join(__dirname,"../presentation/terrain.js"),"utf8");
 const terrainCases=require("../presentation/terrain-cas.js");
 const store=new Map();
 const localStorage={getItem:k=>store.get(k)||null,setItem:(k,v)=>store.set(k,v)};
 function open(){
   const node=()=>({
     children:[],classList:{toggle(){}},setAttribute(){},focus(){},scrollIntoView(){},
     append(child){this.children.push(child);},replaceChildren(){this.children=[];},
     get firstChild(){return this.children[0];},get lastChild(){return this.children.at(-1);},
     querySelector:node
   });
   const nodes={};
   const document={getElementById:id=>nodes[id]??=node(),createElement:node,querySelectorAll:()=>[]};
   const window={addEventListener(){},scrollTo(){}};
   vm.runInNewContext(source,{document,terrainCases,window,URLSearchParams,Image:class{},localStorage,location:{search:""}});
   return nodes;
 }
 let page=open();
 function respond(valid){
   const q=terrainCases.flatMap(s=>s.questions).find(q=>q.prompt===page.prompt.textContent);
   const btn=page.answers.children.find(b=>(b.lastChild.textContent===q.answer)===valid);
   btn.onclick();
   btn.onclick();
   assert.ok(page.answers.children.every(b=>b.disabled));
   page.next.onclick();
 }
 page.short.onclick();
 respond(false);
 page=open();
 assert.equal(page.resume.hidden,false);
 page.resume.onclick();
 assert.match(page.role.textContent,/SSIAP 2/);
 for(let i=1;i<10;i++)respond(true);
 assert.equal(page.grade.textContent,"18 / 20");
 assert.deepEqual(page.levels.children.map(c=>c.firstChild.textContent),["4 / 5","5 / 5"]);
 assert.equal(page.missed.children.length,1);
 page.retry.onclick();
 assert.equal(page.progress.max,1);
 respond(true);
 assert.equal(page.grade.textContent,"20 / 20");
 assert.equal(page.retry.hidden,true);
 page=open();
 assert.equal(page.review.hidden,true);
 assert.equal(page.resume.hidden,true);
});

test("La présentation SST indique le contenu et la limite de sauvegarde",()=>{
 const page=require("node:fs").readFileSync("presentation/index.html","utf8");
 assert.match(page,/id="sst"/);
 assert.match(page,/16 fiches illustrées avec zoom/);
 assert.match(page,/260 questions de SST Academy/);
 assert.match(page,/200 questions initiales/);
 assert.match(page,/suivi SST reste sur votre appareil/);
 assert.match(page,/Depuis la RC33, Backup Pro v16/);
 assert.equal((page.match(/data-size>112,7 Mo/g)||[]).length,2);
});

test("Présentation RC36 : tests, vidéo, historique et tailles",()=>{
 const html=fs.readFileSync(path.join(__dirname,"../presentation/index.html"),"utf8");
 assert.ok(html.includes("releases.js?v=rc36"));
 assert.ok(html.includes("La version de référence est la v1.0.0-rc36."));
 assert.ok(html.includes('<span data-tested>RC36 testée sur émulateur Android 15</span> · <a data-tests href="https://github.com/philippe015/calepin-ssiap/actions/runs/52946267123">Résultats des tests</a>'));
 assert.ok(html.includes("Depuis la RC25, l’application en compte 160."));
 const start=html.indexOf('<details class="history"');
 const section=html.slice(start,html.indexOf("</details>",start));
 assert.ok(section.includes("Historique des versions Android jusqu’à la RC36"));
 const entries=Array.from(section.matchAll(/<span class="number">v1\.0\.0-rc(\d+)<\/span>/g),m=>Number(m[1]));
 assert.deepEqual(entries.slice(0,15),[36,35,34,33,32,31,30,29,28,27,26,25,24,23,22]);
 assert.ok(html.includes("V49.4 · APK de test · 18,3 Mo"));
});

test("La présentation RC35 décrit la formation PLS INRS et sa sauvegarde",()=>{
 const page=fs.readFileSync(path.join(__dirname,"../presentation/index.html"),"utf8");
 const start=page.indexOf('<article id="pls">');
 assert.ok(start>=0);
 const pls=page.slice(start,page.indexOf("</article>",start));
 for(const text of ["Formation PLS","14 étapes","10 situations particulières","8 mises en situation guidées","40 questions de QCM","INRS","V5 (01/2024)","SECOURIR 7","ED 4085","femme enceinte ou personne obèse (PLS sur le côté gauche)","nourrisson","gasps"]) assert.ok(pls.includes(text),text);
 assert.ok(page.includes("Depuis la RC35, il inclut aussi la progression PLS"));
 assert.ok(page.includes("La RC35 restaure les sauvegardes RC33 et RC34"));
});

test("La présentation RC36 décrit le programme SST INRS V9 et le suivi MAC",()=>{
 const page=fs.readFileSync(path.join(__dirname,"../presentation/index.html"),"utf8");
 const start=page.indexOf('<article id="programme-inrs">');
 assert.ok(start>=0);
 const section=page.slice(start,page.indexOf("</article>",start));
 for(const text of ["V9","décembre 2026","6 compétences","8 compétences","accident simulé (7 minutes)","échange sur la prévention (5 minutes)","18 indicateurs","acquis","non acquis","janvier 2024","grille V9 n’est pas encore publiée","Parcours initial (14 h)","24 mois","valide","MAC à anticiper","90 jours","expiré","260 questions SST","V5 (01/2024)","ED 4085","Manuel du formateur SST (01/2024)"]) assert.ok(section.includes(text),text);
 assert.ok(page.includes("Depuis la RC36, Backup Pro inclut également l’auto-évaluation des compétences"));
 assert.ok(page.includes("La RC36 restaure les sauvegardes RC35."));
 assert.ok(section.includes("Programme officiel INRS"));
 const readme=fs.readFileSync(path.join(__dirname,"../README.md"),"utf8");
 assert.ok(readme.includes("Depuis la RC36, elle inclut aussi l’auto-évaluation des 6 compétences"));
 assert.ok(readme.includes("suivi MAC"));
});
