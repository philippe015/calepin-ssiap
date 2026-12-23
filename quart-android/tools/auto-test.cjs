"use strict";
const test=require("node:test"),assert=require("node:assert/strict"),Q=require("../../presentation/gestion/direction.js"),A=require("./auto-quart.js");
function prepare(seed=94){const s=Q.prepare(seed,"2027-02",Q.defaults({}));Object.assign(s.desk,{extendedVideo:false,dual:false,incidents46:false,ssi:false});return s;}
function next(s){const before=JSON.stringify(s),r=A.preview(Q,s);assert.equal(JSON.stringify(s),before,"preview must not mutate");if(r.game){assert(Q.valid(r.game));if(r.at!=null)Q.beginTransit(r.game,r.at)}return r}
test("Automatique : vingt vacations courantes closes, décisions internes sans frais",()=>{
 for(let seed=1;seed<=20;seed++){
  let s=prepare(seed),count=0,closed=false;
  for(let i=0;i<30;i++){
   const r=next(s);assert(r.game,r.reason);
   if(r.kind==="decision"){assert.equal(Q.outcome(r.game).fees,Q.outcome(s).fees);assert.equal(r.game.desk.records.at(-1).note,"Décision du mode automatique (simulation).");count++}
   s=r.game;
   if(r.kind==="close"){assert.equal(s.day,1);closed=true;break}
  }
  assert(closed);assert(count>0);
 }
});
test("Mode automatique s'arrête avant la gestion commerciale ou l'incident complexe",()=>{
 const prep=prepare();prep.desk.commercial48=true;assert.match(next(prep).reason,/commercial/);
 let s=prepare();Object.assign(s.desk,{chief:true,video:true,ssi:true,incidents46:true,double:true,maintenance:true,radio:true});assert(Q.launch(s,true));
 let stopped=false;
 for(let i=0;i<30;i++){
  const r=next(s);
  if(!r.game){assert.match(r.reason,/manuelle/);assert(Q.isIncident(Q.dossier(s)));stopped=true;break}
  s=r.game;
 }
 assert(stopped);
});
test("Rappel du PC : arrêt à l'heure prévue sans consommation du rappel",()=>{
 let s=prepare();assert(Q.launch(s,true));assert(Q.beginTransit(s,345));assert(Q.addTask49(s,"PC","Rappel test",360));
 const r=next(s);assert.equal(r.kind,"clock");assert.equal(r.game.desk.transit,360);assert(r.game.desk.paused);assert(!next(r.game).game);
});
test("Pas de lancement automatique en cas de renfort payant",()=>{
 const s=prepare();s.staff=[];s.plan=s.plan.map(row=>row.map(()=>Q.EMPTY));const r=next(s);assert(!r.game);
});
