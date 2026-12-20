"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js"),Archive=require("../presentation/gestion/sauvegarde.js");
function start(extra={}){
 const s=Q.prepare(94,"2027-01",Q.defaults({}));
 Object.assign(s.desk,{chief:true,double:true,video:true,extendedVideo:true,radio:true,visits:true,maintenance:true,dual:true},extra);
 s.freeBudget=true;assert(Q.launch(s,true));return s;
}
function reopen(s){
 return Archive.read(JSON.stringify(Archive.capture({setup:false,game:s,day:s.day,tab:s.finish?"history":"desk"}))).game;
}
function reach(s){
 while(Q.dossier(s)&&Q.dossier(s).task!=="dispatch")assert(Q.decide(s,1));
 assert.equal(Q.dossier(s)?.time,"00:40");
}
function finish(s){
 while(Q.dossier(s))assert(Q.decide(s,1));
 assert(Q.advance(s));assert(Q.valid(s));
}
test("Double appel, indisponibilité, rappel au retour du même agent sans frais",()=>{
 let s=start();
 assert(!Q.pickCall(s,0));reach(s);assert(!Q.pickCall(s,2));
 assert(Q.pickCall(s,1));assert(Q.pickCall(s,0));s=reopen(s);
 const a=Q.mobile(s).find(x=>x.ready),net=Q.outcome(s).net;
 assert(!Q.decide(s,2));assert(Q.decide(s,0,a.i,"Portillon"));
 assert(!Q.pickCall(s,1));assert.equal(Q.dossier(s).time,"00:45");
 assert(!Q.decide(s,0,a.i));assert.match(Q.mobile(s).find(x=>x.i===a.i).reason,/01:10/);
 const saved=structuredClone(s);
 assert(Q.callbackCrew(s).find(x=>x.i===a.i).ready);assert.deepEqual(s,saved);
 assert(Q.decide(s,2,null,"Chauffeur prévenu"));s=reopen(s);
 assert(!Q.advance(s));assert.equal(Q.dossier(s).time,"01:10");assert(!Q.decide(s,2));
 assert(Q.decide(s,0,a.i));assert.equal(Q.outcome(s).net,net);
 finish(s);assert.equal(s.desk.firstCall,undefined);
 const logs=reopen(s).history[0].records.filter(x=>x.task==="dispatch");
 assert.deepEqual(logs.map(x=>x.step),[0,1,2]);assert.equal(logs[1].note,"Chauffeur prévenu");
});
test("Deux renforts facturés une seule fois et conséquence d’une priorité tardive",()=>{
 let s=start({chief:false,visits:false,maintenance:false,video:false});reach(s);
 assert(Q.pickCall(s,1));s=reopen(s);
 const before=Q.outcome(s);
 assert(Q.decide(s,1));const m=Q.dossier(s);
 assert(m.urgent&&m.late);assert(!Q.decide(s,2));assert(Q.decide(s,1));
 const after=Q.outcome(s);
 assert.equal(after.fees-before.fees,195);assert.equal(before.net-after.net,195);
 assert.equal(after.client,before.client-3);finish(s);
});
test("Pause future prise en compte dans la prévision de rappel",()=>{
 const s=start();reach(s);assert(Q.pickCall(s,0));assert(Q.decide(s,1));
 const a=Q.mobile(s).find(x=>x.ready);
 s.desk.pauses=[{i:a.i,k:a.k,at:1515,by:Q.TEMP}];
 const x=Q.callbackCrew(s).find(x=>x.i===a.i);assert(!x.ready);assert.match(x.reason,/Pause/);
 assert(Q.decide(s,2));assert(!Q.decide(s,0,a.i));
});
test("Sauvegardes altérées, sélection incohérente ou rappel absent",()=>{
 const s=start();reach(s);assert(Q.pickCall(s,0));assert(Q.decide(s,1));assert(Q.decide(s,2));
 const bad=structuredClone(s);bad.desk.firstCall=1;assert(!Q.valid(bad));
 finish(s);
 for(const edit of [{code:4},{step:0},{time:"02:10"},{option:2}]){
  const copy=structuredClone(s);Object.assign(copy.history[0].records.find(r=>r.step===2),edit);
  assert(!Q.valid(copy));
 }
 s.history[0].records=s.history[0].records.filter(r=>r.step!==2);assert(!Q.valid(s));
});
test("Aucun appel introduit dans une vacation ancienne ou désactivée",()=>{
 for(const dual of [undefined,false]){
  const s=reopen(start({dual}));finish(s);assert(!s.history[0].records.some(r=>r.task==="dispatch"));
 }
});
test("Mois complet, 16 scènes, alertes vidéo, rondes, délais et caisse",()=>{
 const s=start(),scenes=new Set();let pairs=0;
 while(!s.finish){
  if(!s.desk.active)assert(Q.launch(s,true));
  let minute=0;
  while(Q.dossier(s)){
   let m=Q.dossier(s);
   if(m.task==="dispatch"&&!m.step){
    assert(Q.pickCall(s,Q.dispatchPair(s).find(x=>x.urgent).code));pairs++;
    m=Q.dossier(s);
   }
   if(m.task==="dispatch")scenes.add(Q.sceneFor(m));
   assert(Q.serviceMinute(m.time)>=minute);minute=Q.serviceMinute(m.time);
   assert(Q.decide(s,m.task==="radio"||m.choices[2]&&["dispatch","field","finding","exit"].includes(m.task)?2:1));
  }
  finish(s);
 }
 assert.equal(pairs,16);assert.equal(scenes.size,16);
 for(const {records} of reopen(s).history){
  assert.equal(records.filter(m=>m.task==="camera").length,1);
  assert.equal(records.filter(m=>m.task==="round").length,2);
 }
 assert.equal(s.cash,4500+s.history.reduce((sum,h)=>sum+h.net-h.spent,0));
});
