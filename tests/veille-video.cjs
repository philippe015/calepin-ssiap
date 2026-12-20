"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js"),Archive=require("../presentation/gestion/sauvegarde.js");
const Son=require("../presentation/gestion/son.js");
function start(extra={}){
 const s=Q.prepare(94,"2027-01",Q.defaults({}));
 Object.assign(s.desk,{chief:true,double:true,radio:true,maintenance:true,visits:true,video:true},extra);
 s.freeBudget=true;assert(Q.launch(s,true));return s;
}
function reopen(s){
 const data=Archive.capture({setup:false,game:s,day:s.day,tab:"desk"});
 const saved=Archive.read(JSON.stringify(data));assert(saved);
 return saved.game;
}
function until(s,task){
 for(let i=0;i<19&&Q.dossier(s)?.task!==task;i++)assert(Q.decide(s,1));
 const m=Q.dossier(s);assert.equal(m?.task,task);return m;
}
function close(s){
 while(Q.dossier(s))assert(Q.decide(s,1));
 assert(Q.advance(s));assert(Q.valid(s));
}
test("32 vues vidéo distinctes, notification et retour radio",()=>{
 const scenes=[];
 for(let sector=0;sector<8;sector++)for(const task of ["reference","camera","field","inspection"])scenes.push(Q.sceneFor({task,sector}));
 assert.deepEqual(new Set(scenes),new Set(Array.from({length:32},(_,i)=>176+i)));
 assert.equal(Son.signal({task:"camera"}),"camera");assert.equal(Son.signal({task:"field"}),"radio");
});
test("Alerte du parking, arrivée interne, observation et contrôle sur place",()=>{
 let s=start();
 const m=until(s,"camera"),a=Q.mobile(s).find(x=>x.ready),net=Q.outcome(s).net;
 assert.equal(m.time,"03:40");assert.equal(m.sector,0);
 assert(!Q.decide(s,0));assert(!Q.decide(s,2));assert(!Q.decide(s,0,a.i,"",3));
 assert(Q.decide(s,0,a.i,"Fourgon",1));s=reopen(s);
 const r=Q.outcome(s).records.at(-1);
 assert.equal(Q.observation(r).status,"Observation confirmée");assert.equal(r.note,"Fourgon");
 assert.equal(Q.dossier(s).time,"03:55");assert.equal(Q.dossier(s).task,"field");assert(!Q.advance(s));
 assert.equal(Q.mobile(s).find(x=>x.i===a.i).left,a.left-5);
 assert(Q.decide(s,0,a.i));assert.equal(Q.outcome(s).net,net);
 close(s);assert.equal(s.energy[a.i],a.left-9);assert(!Q.videoDue(s));
});
test("Deux dossiers distincts à 07:40 et 08:05 après désactivation des modes",()=>{
 let s=start();until(s,"exit");assert(Q.decide(s,2));
 until(s,"camera");const base=Q.outcome(s).net;
 assert(Q.decide(s,1,null,"Image peu nette",2));s=reopen(s);
 const f=Q.outcome(s);assert.equal(f.net,base-80);
 assert.equal(Q.observation(f.records.at(-1)).status,"Observation rectifiée");
 assert.equal(Q.dossier(s).time,"04:05");assert(Q.decide(s,2,null,"Conducteur prévenu"));
 close(s);Object.assign(s.desk,{chief:false,visits:false,maintenance:false,video:false});
 s=reopen(s);assert(!Q.advance(s));assert.deepEqual(Q.followups(s).map(x=>x.due),["07:40","08:05"]);
 assert(Q.launch(s,true));until(s,"badge");assert(Q.decide(s,1));
 assert.equal(until(s,"inspection").time,"08:05");assert(!Q.decide(s,2));assert(!Q.advance(s));
 assert(Q.decide(s,1,null,"Emplacement libéré"));close(s);
 const ticket=Q.followups(reopen(s)).find(x=>x.m.task==="field");
 assert.equal(ticket.status,"closed");assert.equal(ticket.end,505);
 assert.equal(ticket.source.note,"Conducteur prévenu");assert.equal(ticket.response.note,"Emplacement libéré");
 for(const [d,task,edit] of [[0,"camera",{sighting:-1}],[0,"field",{time:"04:00"}],[1,"inspection",{sector:3}]]){
  const bad=structuredClone(s);Object.assign(bad.history[d].records.find(r=>r.task===task),edit);
  assert(!Q.valid(bad));
 }
});
test("Doute explicite et refus des relevés incomplets ou altérés",()=>{
 const s=start({chief:false,visits:false,maintenance:false});until(s,"camera");assert(Q.decide(s,1));
 assert.equal(Q.observation(Q.outcome(s).records.at(-1)).status,"Doute signalé");
 const bad=structuredClone(s);delete bad.desk.records.at(-1).sighting;assert(!Q.valid(bad));
 close(s);s.history[0].records=s.history[0].records.filter(r=>r.task!=="field");assert(!Q.valid(s));
});
test("La reprise d’une ancienne partie n’ajoute aucune alerte",()=>{
 let s=start();delete s.desk.video;s=reopen(s);
 while(Q.dossier(s)){assert(!Q.video(Q.dossier(s)));assert(Q.decide(s,1));}
 close(s);assert(!s.history[0].records.some(Q.video));
});
test("Campagne complète, huit secteurs, rondes, rapports, clôture sans consigne hors mois",()=>{
 const s=start(),deck=s.desk.deck,k=deck.indexOf(8);[deck[k],deck[30]]=[deck[30],deck[k]];
 const sectors=new Set();
 while(!s.finish){
  if(!s.desk.active)assert(Q.launch(s,true));
  let minute=0;
  while(Q.dossier(s)){
   const m=Q.dossier(s);assert(Q.serviceMinute(m.time)>=minute);minute=Q.serviceMinute(m.time);
   if(m.task==="camera")sectors.add(m.sector);
   if(m.task==="field"&&s.day===30)assert(!Q.decide(s,2));
   assert(Q.decide(s,m.task==="radio"||m.choices[2]&&["field","finding","exit"].includes(m.task)?2:1));
  }
  close(s);
 }
 assert.equal(sectors.size,8);assert.equal(s.history.length,31);
 assert(Q.followups(s).filter(x=>x.m.task==="field").every(x=>x.status==="closed"));
 assert.equal(s.cash,4500+s.history.reduce((sum,h)=>sum+h.net-h.spent,0));
});
