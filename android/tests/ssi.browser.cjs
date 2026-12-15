"use strict";
// Exercise the packaged files with the runner's installed browser, without npm dependencies.
const http=require("node:http"),fs=require("node:fs"),path=require("node:path");
const {execFile}=require("node:child_process");
const run=require("node:util").promisify(execFile);
const root=path.resolve(__dirname,"../app/src/main/assets/ssi");
function exercise(){
  const $=id=>document.getElementById(id);
  const check=(v,m)=>{if(!v) throw Error(m)};
  const click=id=>$(id).click();
  try{
    check(document.title==="SSI · VEILLE","démarrage");
    check(document.querySelectorAll(".led").length===23,"voyants");
    check($("power").classList.contains("on"),"alimentation");
    check(getComputedStyle($("rows").firstChild).display==="grid","style local");
    check(document.documentElement.scrollWidth<=innerWidth,"largeur "+innerWidth);
    click("scenarios");click("ex-store");
    check($("fire").classList.contains("on")&&$("alarm").classList.contains("on"),"alarme feu");
    check($("led00").classList.contains("flash"),"commande ZC 01");
    click("silence");click("ack");click("reset");
    check($("fire").classList.contains("on"),"feu conservé");
    click("general");check($("evac").classList.contains("on"),"diffusion générale");
    click("display");check($("details").textContent.includes("DAI 014"),"localisation");
    click("close");click("history");check($("details").textContent.includes("Réarmement bloqué"),"journal");
    click("close");click("scenarios");click("ex-mains");
    check($("backup").classList.contains("on"),"batterie");
    click("trainer");click("finish");click("reset");
    check(document.title==="SSI · VEILLE","retour en veille");
    click("lampTest");check($("console").classList.contains("testing"),"essai");
    click("balance");check($("led32").classList.contains("on"),"bilan");
    click("cmd3");check($("led30").classList.contains("flash"),"UCMC");
    click("pause");click("speed");if(!$("fit").classList.contains("active"))click("fit");
    check($("speed").textContent==="×5" && $("pause").textContent==="Reprise","horloge");
    check(document.querySelector(".chassis").getBoundingClientRect().bottom<=innerHeight+1,"vue entière");
    for(const mode of ["tableau","history","trainer","radio","display","guide"]){
      click("scenarios");click("ex-steam");
      check($("radioState").textContent.includes("15 s"),"décompte initial");
      click("silence");click("pause");window.step(1000);
      check($("clock").textContent==="00:00","pause manuelle");click("pause");
      if(mode!=="tableau") click(mode);
      for(let i=0;i<14;i++)window.step(1000);
      check(!$("recordReport") && $("clock").textContent==="00:14","avant radio "+mode);
      window.step(1000);
      check($("heading").textContent==="Retour radio · 00:15" && $("recordReport") && !$("cover").hidden,"radio "+mode);
      window.step(2000);check($("timer").textContent==="T 00:45","lecture en pause");
      click("close");check($("radioState").textContent.includes("Lire"),"rappel");
      click("radio");click("recordReport");check($("ack").classList.contains("ready"),"UGA éclairée");
      click("ack");check($("timer").textContent==="ACQUITTÉ","acquittement");
      check(!$("cover").hidden && $("finish") && $("details").textContent.includes("Processus acquitté"),"formateur cuisine");
      click("close");click("history");check($("details").textContent.includes("levée de doute enregistrée"),"trace");
      click("close");
    }
    click("scenarios");click("ex-steam");click("speed");click("speed");
    window.step(1900);check($("clock").textContent==="00:15"&&$("recordReport"),"passage à vitesse ×10");
    click("close");click("scenarios");click("ex-line");window.step(1000);
    check($("radio").hidden && $("cover").hidden,"nettoyage exercice");
    for(const id of ["store","manual","double","blocked"]){
      click("scenarios");click("ex-"+id);
      for(let i=0;i<15;i++)window.step(1000);
      check(!$("cover").hidden && $("recordReport") && $("clock").textContent==="00:15","radio "+id);
      click("cover");
      check(!$("cover").hidden,"maintien du retour");
      click("recordReport");click("ack");
      check(!$("ack").classList.contains("ready")&&$("timer").textContent==="T 00:45","verrouillage "+id);
    }
    click("scenarios");click("ex-store");window.step(8000);click("silence");
    window.step(7000);click("recordReport");window.step(2000);window.step(2000);
    click("general");click("speed");click("speed");
    window.step(2700);click("trainer");
    check(!$("finish") && $("details").textContent.includes("04:33"),"validation prématurée");
    click("close");
    for(let i=0;i<9;i++)window.step(3000);
    window.step(200);
    check($("clock").textContent==="05:18" && $("cover").hidden,"une seconde avant la fin");
    window.step(1200);
    check(!$("cover").hidden && $("heading").textContent==="Formateur · 05:19" && $("finish"),"ouverture automatique en réserve");
    window.step(2000);
    check($("clock").textContent==="05:19" && $("details").textContent.includes("Diffusion terminée"),"lecture figée");
    click("close");window.step(2000);
    check($("cover").hidden && $("trainer").classList.contains("ready"),"rappel sans doublon");
    click("reset");check($("fire").classList.contains("on"),"aucun réarmement anticipé");
    click("history");
    check($("details").textContent.split("validation de fin d’incident disponible").length===2,"trace unique");
    $("details").querySelector("button").click();click("finish");
    check($("reset").classList.contains("ready") && document.title==="SSI · FIN D’INCIDENT","validation manuelle");
    click("reset");click("history");
    check(document.title==="SSI · VEILLE" && $("details").textContent.includes("Séance terminée"),"fin de séance");
    click("close");click("scenarios");click("ex-blocked");window.step(15000);click("recordReport");
    click("speed");click("speed");
    for(let i=0;i<12;i++)window.step(3000);
    check($("heading").textContent==="Formateur · 06:00" && $("details").textContent.includes("Retour de position absent"),"diffusion automatique avec anomalie");
    document.body.textContent="PASS-SIMULATION "+innerWidth+" × "+innerHeight;
  }catch(e){document.body.textContent="ECHEC-SIMULATION "+e.message}
}
const mime={"index.html":"text/html","console.css":"text/css","panel.js":"application/javascript","engine.js":"application/javascript"};
const server=http.createServer((req,res)=>{
  const name=req.url.slice(1);
  if(name==="mobile.html"){
    // Desktop headless Chrome clamps the outer window to at least 500 px.
    res.writeHead(200,{"Content-Type":"text/html; charset=utf-8"});
    return res.end(`<!doctype html><iframe width="360" height="800" src="index.html"></iframe>
      <script>window.onload=()=>{document.body.textContent=document.querySelector("iframe").contentDocument.body.textContent}</script>`);
  }
  if(name==="clock.js"){
    // Control the browser tick only in the test server, never in the APK.
    res.writeHead(200,{"Content-Type":"application/javascript; charset=utf-8"});
    return res.end(`let ms=0;let interval;performance.now=()=>ms;
      window.setInterval=f=>{interval=f};window.step=delta=>{ms+=delta;interval()};`);
  }
  if(name==="probe.js"){
    res.writeHead(200,{"Content-Type":"application/javascript; charset=utf-8"});
    return res.end("("+exercise.toString()+")()");
  }
  if(!Object.hasOwn(mime,name)){res.writeHead(404);return res.end()}
  let file=fs.readFileSync(path.join(root,name),"utf8");
  if(name==="index.html")file=file.replace('<script defer src="panel.js">','<script defer src="clock.js"></script><script defer src="panel.js">').replace("</head>",'<script defer src="probe.js"></script></head>');
  res.writeHead(200,{"Content-Type":mime[name]+"; charset=utf-8"});res.end(file);
});
server.listen(0,"127.0.0.1",async()=>{
  try{
    for(const size of ["360,800","844,430","1280,900"]){
      const {stdout}=await run("google-chrome",["--headless","--disable-gpu","--no-first-run",
        "--window-size="+size,"--dump-dom","http://127.0.0.1:"+server.address().port+(size.startsWith("360")?"/mobile.html":"/index.html")],{timeout:30000});
      if(!stdout.includes("PASS-SIMULATION "+size.split(",")[0]+" ×"))throw Error(size+" "+stdout.slice(-700));
      console.log(stdout.match(/PASS-SIMULATION [^<]+/)[0]);
    }
  }finally{server.close()}
});
