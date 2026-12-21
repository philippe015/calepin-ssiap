"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js"),Archive=require("../presentation/gestion/sauvegarde.js");
function start(){
 const s=Q.prepare(94,"2027-01",Q.defaults({}));
 Object.assign(s.desk,{dual:true,ssi:true,chief:true,double:true,video:true,extendedVideo:true,radio:true,visits:true,maintenance:true});
 s.freeBudget=true;assert(Q.launch(s,true));return s;
}
function reopen(s){
 return Archive.read(JSON.stringify(Archive.capture({setup:false,game:s,day:s.day,tab:s.finish?"history":"desk"}))).game;
}
function pass(s){
 const m=Q.dossier(s);
 if(m.task==="ssi")assert(Q.locate(s,m.area));
 assert(Q.decide(s,1));
}
function reach(s,task){
 while(Q.dossier(s)&&Q.dossier(s).task!==task)pass(s);
 assert.equal(Q.dossier(s)?.task,task);return Q.dossier(s);
}
function finish(s){
 while(Q.dossier(s))pass(s);
 assert(Q.advance(s));assert(Q.valid(s));
}
test("Deux agents distincts et disponibles, ni poste fixe ni cumul de missions",()=>{
 let s=start();
 const m=reach(s,"dispatch"),crew=Q.mobile(s,3).filter(a=>a.ready),[a,b]=crew;
 const fixed=Q.fieldCrew(s).find(x=>x.reason==="Poste fixe");
 assert(!Q.decide(s,3,a.i));assert(!Q.decide(s,3,a.i,"",0,a.i));
 assert(!Q.decide(s,3,a.i,"",0,fixed.i));assert(!Q.decide(s,0,a.i,"",0,b.i));
 assert(Q.decide(s,3,a.i,"Contrôle à deux",0,b.i));s=reopen(s);
 assert.equal(Q.dossier(s).time,"00:45");
 for(const x of crew){
  assert(!Q.decide(s,0,x.i));assert(!Q.borrowers(s).some(y=>y.i===x.i));
  assert.match(Q.mobile(s).find(y=>y.i===x.i).reason,/01:10/);
 }
 assert(Q.decide(s,2));assert.equal(Q.dossier(s).time,"01:10");
 assert(Q.mobile(s).filter(x=>x.ready).length>=2);finish(s);
 for(const x of crew)assert.equal(s.energy[x.i],x.left-m.choices[3].effort);
 const rec=s.history[0].records.find(r=>r.option===3);assert.equal(rec.partner,b.i);assert.equal(rec.note,"Contrôle à deux");
 rec.partner=fixed.i;assert(!Q.valid(s));
});
test("Renforts séparés par qualification, tarif et interdiction de chevauchement",()=>{
 let s=start();assert(!Q.decide(s,5));const m=reach(s,"entry");
 assert.equal(m.choices.filter(Boolean).length,6);assert.equal(m.choices[5].fee,180);
 const before=Q.outcome(s).fees;
 assert(Q.decide(s,5));s=reopen(s);assert.equal(Q.dossier(s).choices[5].fee,20);
 assert(Q.decide(s,5));assert(Q.decide(s,5));assert.equal(Q.outcome(s).fees,before+220);
 assert.equal(Q.dossier(s).task,"round");assert.equal(Q.dossier(s).choices[5].fee,180);
 assert(Q.decide(s,5));s=reopen(s);assert.equal(Q.dossier(s).task,"radio");
 assert.equal(Q.clockAt(Q.reserveState(s,0).until),"22:25");assert(!Q.decide(s,5));
 assert.equal(Q.outcome(s).fees,before+400);finish(s);
 assert(!Q.reserveState(s,0));assert(!Q.reserveState(s,1));
 const r=s.history[0].records.find(r=>r.reuse);r.reuse=false;assert(!Q.valid(s));
});
test("Dépannage prioritaire puis patrouille vidéo rapide, avec échéances sauvegardées",()=>{
 let s=start();reach(s,"fault");assert(Q.decide(s,4));s=reopen(s);
 assert.equal(Q.dossier(s).time,"20:55");assert.equal(Q.dossier(s).task,"verify");
 reach(s,"camera");assert(Q.decide(s,4,null,"Contrôle rapide",1));s=reopen(s);
 assert.equal(Q.dossier(s).time,"03:50");assert.equal(Q.dossier(s).task,"field");
 assert.equal(Q.videoWall(s)[0].cases[0].cost,145);finish(s);
});
test("Aucun raccourci SSI avant localisation ou confirmation de fin",()=>{
 const s=start(),m=reach(s,"ssi");
 assert(!Q.decide(s,4));assert(!Q.decide(s,5));assert(Q.locate(s,m.area));
 assert(Q.decide(s,4));assert.equal(Q.dossier(s).task,"checkSSI");
 assert(Q.decide(s,4));assert.equal(Q.dossier(s).task,"closeSSI");
 assert(!Q.decide(s,5));assert(!Q.decide(s,3));assert(Q.decide(s,4));finish(s);
 const last=reopen(s).history[0].records.find(r=>r.task==="closeSSI");
 assert.equal(Q.describe(last).choices[last.option].fee,35);
});
test("Campagne complète, coût de chaque décision et reprise de chaque fin de journée",()=>{
 let s=start();const counts=[0,0,0,0,0,0];
 while(!s.finish){
  if(!s.desk.active)assert(Q.launch(s,true));
  while(Q.dossier(s)){
   const m=Q.dossier(s);
   if(m.task==="ssi")assert(Q.locate(s,m.area));
   const team=Q.mobile(s,3).filter(a=>a.ready);
   const j=team.length>=2&&s.day%2===0?3:m.choices[5]&&s.day%3===1&&!(Q.reserveState(s,m.r)?.until>Q.timeNow(s))?5:4;
   assert(Q.decide(s,j,j===3?team[0].i:null,"",0,j===3?team[1].i:null));counts[j]++;
  }
  const f=Q.outcome(s);
  assert.equal(f.fees,f.records.reduce((total,r)=>total+Q.describe(r).choices[r.option].fee,0));
  finish(s);s=reopen(s);
 }
 assert(counts.slice(3).every(n=>n>0));assert.equal(s.history.length,31);
 assert.equal(s.cash,4500+s.history.reduce((sum,h)=>sum+h.net-h.spent,0));
});
