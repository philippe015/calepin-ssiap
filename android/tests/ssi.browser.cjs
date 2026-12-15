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
  if(name==="probe.js"){
    res.writeHead(200,{"Content-Type":"application/javascript; charset=utf-8"});
    return res.end("("+exercise.toString()+")()");
  }
  if(!Object.hasOwn(mime,name)){res.writeHead(404);return res.end()}
  let file=fs.readFileSync(path.join(root,name),"utf8");
  if(name==="index.html")file=file.replace("</head>",'<script defer src="probe.js"></script></head>');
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
