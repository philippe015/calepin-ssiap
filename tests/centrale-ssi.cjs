"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js"),A=require("../presentation/gestion/sauvegarde.js"),Son=require("../presentation/gestion/son.js");
function start(extra={}){
 const s=Q.prepare(94,"2027-01",Q.defaults({}));
 Object.assign(s.desk,{ssi:true,video:true,extendedVideo:true,chief:true,radio:true,double:true,visits:true,dual:true,maintenance:true},extra);
 s.freeBudget=true;assert(Q.launch(s,true));return s;
}
function reopen(s){
 const copy=A.read(JSON.stringify(A.capture({setup:false,game:s,tab:s.finish?"history":"desk",day:s.day})));
 assert(copy);return copy.game;
}
function until(s,task){
 while(Q.dossier(s)&&Q.dossier(s).task!==task)assert(Q.decide(s,1));
 const m=Q.dossier(s);assert.equal(m?.task,task);return m;
}
function close(s){
 while(Q.dossier(s))assert(Q.decide(s,1));
 assert(Q.advance(s));assert(Q.valid(s));
}
test("Plan du site, trajets, caméras et zones uniques",()=>{
 assert.equal(Q.site.length,12);
 assert.deepEqual(Q.site.flatMap(x=>x[1]).sort((a,b)=>a-b),Array.from({length:16},(_,i)=>i));
 for(const area of Q.fireAreas){
  const {path,metres,minutes}=Q.travel(area);
  assert(metres>0);assert.equal(minutes,2+Math.ceil(metres/55));
  assert.deepEqual(Q.along(path,0),path[0]);assert.deepEqual(Q.along(path,1),path.at(-1));
  assert.notDeepEqual(Q.along(path,.5),path.at(-1));
 }
});
test("Alarme puis départ SSIAP, retour, accueil APS et clôture par le PC",()=>{
 let s=start();const m=until(s,"ssi");
 assert.equal(m.fire,undefined);assert.equal(Son.situation(Q,s).cue,"ssi");
 assert(!Q.locate(s,0));assert(!Q.decide(s,1));assert(Q.locate(s,m.area));
 s=reopen(s);const agent=Q.mobile(s).find(x=>x.ready);
 assert.equal(Q.grade(agent.k,s,s.day),1);
 assert(Q.decide(s,0,agent.i,"En route"));
 assert(Q.beginTransit(s,Q.serviceMinute(m.time)));
 assert.equal(Son.situation(Q,s).cue,null);
 assert(!Q.tick(s,1,60));assert(!Q.advance(s));assert(!Q.decide(s,1));
 s.desk.paused=true;s=reopen(s);const at=Q.timeNow(s);
 assert(!Q.tick(s,90,600));assert.equal(Q.timeNow(s),at);
 s.desk.paused=false;assert(Q.tick(s,90,600));
 const check=Q.dossier(s);assert.equal(check.task,"checkSSI");assert(check.fire);assert.equal(check.r,1);
 assert.equal(Q.serviceMinute(check.time)-Q.serviceMinute(m.time),Q.travel(m.area).minutes);
 assert(!Q.decide(s,0,agent.i));assert(Q.decide(s,1));
 assert.equal(Q.dossier(s).task,"closeSSI");assert(!Q.decide(s,0));assert(!Q.advance(s));assert(Q.decide(s,1,null,"Fin confirmée"));
 close(s);assert.equal(s.desk.located,undefined);
 assert.deepEqual(reopen(s).history[0].records.filter(Q.isSSI).map(r=>r.note),["En route",undefined,"Fin confirmée"]);
});
test("Les archives refusent une zone, une heure, un ordre ou une clôture incohérents",()=>{
 const s=start();const m=until(s,"ssi");assert(Q.locate(s,m.area));assert(Q.decide(s,1));
 const invalid=structuredClone(s);invalid.desk.records.at(-1).zone=5;assert(!Q.valid(invalid));
 close(s);
 for(const edit of [{zone:1},{time:"03:40"},{task:"ssi"},{duration:12}]){
  const bad=structuredClone(s);Object.assign(bad.history[0].records.find(r=>r.task==="closeSSI"),edit);assert(!Q.valid(bad));
 }
 s.history[0].records=s.history[0].records.filter(r=>r.task!=="closeSSI");assert(!Q.valid(s));
});
test("Horloge sans dépassement ni fuite d’alerte vidéo",()=>{
 const s=start({ssi:false});until(s,"camera");const target=Q.targetTime(s);
 assert(!Q.beginTransit(s,target));assert(Q.beginTransit(s,target-1));assert(!Q.beginTransit(s,0));
 assert(!Q.tick(s,-1,1));assert(!Q.tick(s,3,0));
 assert(Q.videoWall(s).every(x=>!x.cases.length));assert(Q.tick(s,1,3600));
 assert.equal(Q.timeNow(s),target);assert(Q.videoWall(s).some(x=>x.cases[0]?.state==="alert"));
});
test("Désactivation du SSI et reprise V38 sans insertion en cours de service",()=>{
 for(const ssi of [undefined,false]){
  const s=reopen(start({ssi}));close(s);assert(!s.history[0].records.some(Q.isSSI));
 }
});
test("Mois entier avec rondes, doubles appels et 16 vignettes SSI",()=>{
 const s=start(),images=new Set(),types=new Set();
 while(!s.finish){
  if(!s.desk.active)assert(Q.launch(s,true));
  let time=0;
  while(Q.dossier(s)){
   const m=Q.dossier(s);
   assert(Q.timeNow(s)>=time);time=Q.timeNow(s);
   if(m.task==="ssi"){assert(Q.locate(s,m.area));types.add(m.sensor);}
   if(Q.isSSI(m))images.add(Q.sceneFor(m));
   assert(Q.decide(s,m.task==="radio"||m.choices[2]&&["dispatch","field","finding","exit"].includes(m.task)?2:1));
  }
  close(s);
 }
 assert.equal(types.size,3);assert.deepEqual(images,new Set(Array.from({length:16},(_,i)=>256+i)));
 assert.equal(reopen(s).history.flatMap(h=>h.records).filter(Q.isSSI).length,33);
 assert.equal(s.cash,4500+s.history.reduce((sum,h)=>sum+h.net-h.spent,0));
});
