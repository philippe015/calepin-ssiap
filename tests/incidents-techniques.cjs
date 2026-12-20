"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js"),Archive=require("../presentation/gestion/sauvegarde.js");
function start(extra={}){
 const s=Q.prepare(94,"2027-01",Q.defaults({}));
 Object.assign(s.desk,{chief:true,double:true,radio:true,maintenance:true},extra);
 assert(Q.launch(s,true));assert(Q.decide(s,2));return s;
}
function reopen(s){
 const data=Archive.capture({setup:false,game:s,day:s.day,tab:"desk"});
 const saved=Archive.read(JSON.stringify(data));assert(saved);
 return saved.game;
}
function close(s){
 while(Q.dossier(s))assert(Q.decide(s,1));
 assert(Q.advance(s));assert(Q.valid(s));
}
test("32 scènes distinctes pour le signalement, le contrôle, les écarts et les reprises",()=>{
 const scenes=[];
 for(let i=0;i<8;i++){
  for(const task of ["fault","verify"])scenes.push(Q.sceneFor({task,issue:i}));
  for(const task of ["finding","review"])scenes.push(Q.sceneFor({task,route:i}));
 }
 assert.deepEqual(new Set(scenes),new Set(Array.from({length:32},(_,i)=>96+i)));
});
test("Accompagnement et contrôle sur place, conservation des observations et de l’énergie",()=>{
 let s=start();
 const m=Q.dossier(s),a=Q.mobile(s).find(x=>x.ready),net=Q.outcome(s).net;
 assert.equal(m.task,"fault");assert.equal(m.time,"20:35");
 assert(!Q.decide(s,0));assert(Q.decide(s,0,a.i,"Chemin dévié"));s=reopen(s);
 assert.equal(Q.dossier(s).time,"21:20");assert.equal(Q.dossier(s).task,"verify");
 assert(!Q.advance(s));assert(!Q.decide(s,2));
 assert.equal(Q.mobile(s).find(x=>x.i===a.i).left,a.left-7);
 assert(Q.decide(s,0,a.i,"Éclairage rétabli"));s=reopen(s);
 const f=Q.outcome(s);assert.equal(f.net,net);
 const state=at=>Q.maintenanceState(f.records,Q.serviceMinute(at));
 assert.equal(state("21:34").state,"checking");assert.equal(state("21:35").state,"closed");
 assert.equal(state("21:35").source.note,"Chemin dévié");
 assert.equal(state("21:35").check.note,"Éclairage rétabli");
 close(s);assert.equal(s.energy[a.i],a.left-11);
});
test("Astreinte et permanence, délai de trente minutes et frais prélevés une seule fois",()=>{
 let s=start({chief:false});
 const net=Q.outcome(s).net;
 assert(Q.decide(s,1));assert.equal(Q.dossier(s).time,"21:05");
 assert.equal(Q.outcome(s).records.at(-1).duration,30);
 assert.equal(Q.outcome(s).net,net-110);assert(Q.decide(s,1));
 s=reopen(s);assert.equal(Q.outcome(s).net,net-175);close(s);
 const f=reopen(s).history[0];
 assert.equal(Q.maintenanceState(f.records).cost,175);
});
test("Contrôle reporté après minuit, sans décaler les rappels radio ni fausser le dossier archivé",()=>{
 let s=start();assert(Q.decide(s,2));
 assert.equal(Q.maintenanceState(Q.outcome(s).records,1300).state,"working");
 for(let i=0;i<10&&Q.dossier(s)?.task!=="verify";i++)assert(Q.decide(s,Q.dossier(s).task==="radio"?2:1));
 s=reopen(s);assert.equal(Q.dossier(s).time,"01:00");assert(!Q.advance(s));
 assert.equal(Q.maintenanceState(Q.outcome(s).records,1500).state,"due");
 assert(Q.decide(s,1));close(s);s=reopen(s);
 const t=Q.maintenanceState(s.history[0].records);
 assert.equal(t.end,1515);assert.equal(t.cost,65);
 assert(s.history[0].records.some(r=>r.task==="support"));
 assert(Q.launch(s,true));assert(!Q.schedule(s).some(Q.technical));
 t.check.time="01:20";assert(!Q.valid(s));
});
test("La reprise d’une ancienne partie n’ajoute pas de panne au quart en cours",()=>{
 let s=start({maintenance:false});delete s.desk.maintenance;
 s=reopen(s);assert.equal(Q.dossier(s).time,"21:40");
 assert(!Q.schedule(s).some(Q.technical));close(s);
 assert(!reopen(s).history[0].records.some(Q.technical));
});
test("Une campagne complète avec les huit incidents, pauses, pointages et contrôles",()=>{
 let s=start({attendance:false,pauseMode:false});s.freeBudget=true;close(s);
 Object.assign(s.desk,{attendance:true,pauseMode:true});
 const issues=new Set();
 while(!s.finish){
  assert(Q.launch(s,true));let time=0;
  while(Q.nextCheckpoint(s)||Q.dossier(s)){
   if(Q.nextRoll(s)){
    const h=Q.rollCall(s);
    for(const r of h.lines){if(r.delay<0)r.who=Q.TEMP;if(r.delay>0)r.relay=true;}
    assert(Q.confirmRoll(s,h.lines));continue;
   }
   if(Q.nextBreak(s)){assert(Q.confirmBreaks(s,Q.suggestBreaks(s)));continue;}
   const m=Q.dossier(s);
   assert(Q.serviceMinute(m.time)>=time);time=Q.serviceMinute(m.time);
   if(m.task==="fault"){issues.add(m.issue);assert(Q.decide(s,s.day%4?2:1));s=reopen(s);}
   else if(m.task==="radio"||m.task==="finding"&&m.choices[2]?.pending)assert(Q.decide(s,2));
   else assert(Q.decide(s,1));
  }
  assert(Q.advance(s));assert(Q.valid(s));
 }
 assert.equal(issues.size,8);assert.equal(s.history.length,31);
 s.history.forEach((f,d)=>assert.equal(f.records.filter(Q.technical).length,d%2?0:2));
});
