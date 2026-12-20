"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js"),Archive=require("../presentation/gestion/sauvegarde.js");
function reopen(s){
 const data=Archive.capture({setup:false,game:s,day:s.day,tab:"desk"});
 const saved=Archive.read(JSON.stringify(data));assert(saved);
 return saved.game;
}
function start(seed=0){
 const s=Q.prepare(94,"2027-01",Q.defaults({}));
 Object.assign(s.desk,{chief:true,double:true,radio:true});
 const deck=s.desk.deck,index=deck.indexOf(seed);
 [deck[0],deck[index]]=[seed,deck[0]];
 assert(Q.launch(s,true));
 return s;
}
function until(s,task){
 for(let j=0;j<12&&Q.dossier(s)?.task!==task;j++)assert(Q.decide(s,1));
 assert.equal(Q.dossier(s).task,task);
 return Q.dossier(s);
}
function close(s){
 while(Q.dossier(s))assert(Q.decide(s,1));
 const f=Q.advance(s);assert(f);assert(Q.valid(s));
 return f;
}
test("Liaison manquée, rappel sans réponse et appui obligatoire avant la suite",()=>{
 let s=start();
 until(s,"round");const a=Q.mobile(s).find(x=>x.ready).i;
 assert(Q.decide(s,0,a));s=reopen(s);
 let m=Q.dossier(s);
 assert.equal(m.task,"radio");assert.equal(m.time,"22:00");assert.equal(m.patrol,a);
 assert(!Q.decide(s,0,a));assert(!Q.advance(s));
 assert(Q.decide(s,2,null,"  Relance PC  "));s=reopen(s);
 m=Q.dossier(s);assert.equal(m.task,"support");assert.equal(m.time,"22:05");
 assert(!Q.decide(s,2));assert(!Q.decide(s,0,a));assert(!Q.advance(s));
 const base=Q.outcome(s);
 assert.equal(base.records.at(-1).note,"Relance PC");
 assert.equal(Q.radioState(base.records.at(-1),1325).state,"failed");
 assert(Q.decide(s,1));const f=Q.outcome(s);
 assert.equal(f.net,base.net-85);
 assert.equal(Q.radioState(f.records.at(-1),1330).state,"waiting");
 assert.deepEqual(Q.radioState(f.records.at(-1),1335),{state:"clear",at:1335});
 assert(!Q.decide(s,0,a));assert(Q.decide(s,1));
 assert.equal(Q.dossier(s).time,"22:25");assert.equal(Q.dossier(s).task,"finding");
 assert(Q.mobile(s).find(x=>x.i===a).ready);
 close(s);s=reopen(s);assert.equal(s.history[0].records.filter(Q.isRadio).length,2);
 const bad=structuredClone(s);bad.history[0].records.find(r=>r.task==="support").time="22:20";assert(!Q.valid(bad));
});
test("Appui interne mobilisé jusqu’au retour et dépense d’énergie unique",()=>{
 const s=start();until(s,"round");assert(Q.decide(s,1));
 const m=Q.dossier(s);assert.equal(m.patrol,null);
 const a=Q.mobile(s).find(x=>x.ready),base=Q.outcome(s);
 assert(Q.decide(s,0,a.i));
 assert.equal(Q.outcome(s).net,base.net);assert.equal(Q.dossier(s).time,"22:10");
 assert(!Q.decide(s,0,a.i));assert(Q.decide(s,1));
 assert.equal(Q.mobile(s).find(x=>x.i===a.i).left,a.left-5);
 assert.equal(Q.dossier(s).time,"22:25");
 close(s);assert.equal(s.energy[a.i],a.left-5);
});
test("Canal de secours après minuit, sans frais ni intervention si le contact revient",()=>{
 const s=start(4),alert=until(s,"radio");
 assert(Q.serviceMinute(alert.time)>1440);const net=Q.outcome(s).net;
 assert(Q.decide(s,2));assert.equal(Q.outcome(s).net,net);
 assert.equal(Q.radioState(Q.outcome(s).records.at(-1)).state,"clear");
 assert(!Q.schedule(s).some(m=>m.task==="support"));
 assert.equal(close(s).records.filter(Q.isRadio).length,1);
});
test("Ni faux appel sur circuit non assuré, ni nouvel incident dans une partie V30",()=>{
 for(const old of [true,false]){
  const s=start();if(old)delete s.desk.radio;
  until(s,"round");assert(Q.decide(s,old?1:2));
  assert(!Q.schedule(s).some(Q.isRadio));assert(!close(reopen(s)).records.some(Q.isRadio));
 }
});
test("Les observations restent facultatives, bornées et distinctes de la consigne de relève",()=>{
 let s=start();assert(!Q.decide(s,1,null,"x".repeat(241)));
 assert(!Q.decide(s,1,null,42));assert(!s.desk.records.length);
 assert(Q.decide(s,1,null,"Ligne 1\nLigne 2"));s=reopen(s);
 assert.equal(Q.outcome(s).records[0].note,"Ligne 1\nLigne 2");
 const f=close(s);assert.equal(f.note,"");
 assert.equal(reopen(s).history[0].records[0].note,"Ligne 1\nLigne 2");
 s.history[0].records[0].note={};assert(!Q.valid(s));
});
test("Mois complet avec pointages, pauses, rondes, appels radio et reprises, sauvegardé à chaque incident",()=>{
 let s=start();s.freeBudget=true;let alerts=0,support=0;
 while(!s.finish){
  if(!s.desk.active)assert(Q.launch(s,true));
  let time=0;
  while(Q.nextCheckpoint(s)||Q.dossier(s)){
   if(Q.nextRoll(s)){
    const h=Q.rollCall(s);
    for(const r of h.lines){if(r.delay<0)r.who=Q.TEMP;if(r.delay>0)r.relay=true;}
    assert(Q.confirmRoll(s,h.lines));continue;
   }
   if(Q.nextBreak(s)){assert(Q.confirmBreaks(s,Q.suggestBreaks(s)));continue;}
   const m=Q.dossier(s);
   assert(Q.serviceMinute(m.time)>=time);time=Q.serviceMinute(m.time);
   if(m.task==="radio"){alerts++;assert(Q.decide(s,2));s=reopen(s);}
   else if(m.task==="support"){support++;assert(Q.decide(s,1));s=reopen(s);}
   else if(m.task==="finding"&&m.choices[2]?.pending)assert(Q.decide(s,2));
   else assert(Q.decide(s,1));
  }
  assert(Q.advance(s));assert(Q.valid(s));
 }
 assert.equal(s.history.length,31);assert(alerts>0&&support>0&&support<alerts);
 assert.equal(s.cash,4500+s.history.reduce((total,h)=>total+h.net-h.spent,0));
});
