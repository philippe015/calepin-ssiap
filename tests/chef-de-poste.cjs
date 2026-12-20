"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js"),Archive=require("../presentation/gestion/sauvegarde.js");
function start(month="2027-01",seed=94){
 const s=Q.prepare(seed,month,Q.defaults({}));
 Object.assign(s.desk,{chief:true,double:true});
 assert(Q.launch(s,true));
 return s;
}
function reopen(s){
 const data=Archive.capture({setup:false,game:s,day:s.day,tab:"desk"});
 const parsed=Archive.read(JSON.stringify(data));
 assert(parsed,"reprise refusée à J"+(s.day+1));
 return parsed.game;
}
test("Le rondier est indisponible jusqu’au retour, puis peut reprendre l’écart",()=>{
 let s=start();
 assert(Q.decide(s,2));
 const m=Q.dossier(s),a=Q.mobile(s).find(x=>x.ready);
 assert.equal(m.time,"21:40");assert.equal(m.task,"round");
 assert.equal(m.points.length,3);
 const fixed=Q.fieldCrew(s).find(x=>x.reason==="Poste fixe");
 assert(fixed);assert(!Q.decide(s,0,fixed.i));
 assert(!Q.schedule(s).some(m=>m.task==="finding"));
 assert(Q.decide(s,0,a.i));
 s=reopen(s);
 assert.equal(Q.dossier(s).time,"22:10");
 assert.match(Q.mobile(s).find(x=>x.i===a.i).reason,/22:25/);
 assert(!Q.decide(s,0,a.i));
 const bad=structuredClone(s);
 bad.desk.records.push({option:0,agent:a.i});assert(!Q.valid(bad));
 assert(Q.decide(s,2));
 assert.equal(Q.dossier(s).task,"finding");assert.equal(Q.dossier(s).time,"22:25");
 assert(Q.decide(s,0,a.i));assert(!Q.advance(s));
 assert(Q.decide(s,1));
 const outcome=Q.outcome(s);
 assert.equal(outcome.fees,45+95+135);
 assert(Q.advance(s));assert.equal(s.energy[a.i],a.left-8-6);
 assert(Q.valid(s));
});
test("Pas de sortie si la vacation finit avant le retour, pas d’écart inventé pour une ronde manquée",()=>{
 const rules=Q.defaults({});
 Object.assign(rules.jobs[1],{start:10,stop:22,from:22,flex:true});
 assert(Q.rulesOK(rules));
 const s=Q.prepare(94,"2027-01",rules);
 s.desk.chief=s.desk.double=true;
 assert(Q.launch(s,true));assert(Q.decide(s,2));
 const unit=Q.mobile(s)[0];
 assert(Q.valid(s));
 assert.match(Q.mobile(s).find(x=>x.i===unit.i).reason,/Fin de vacation/);
 assert(!Q.decide(s,0,unit.i));
 assert(Q.decide(s,2));assert(!Q.schedule(s).some(m=>m.task==="finding"));
});
test("Deux contrôles de reprise distincts subsistent après désactivation du mode",()=>{
 let s=start();
 for(const option of [2,1,2,2,2])assert(Q.decide(s,option));
 s.desk.note="PC à rappeler\nRonde en attente";s=reopen(s);
 assert(Q.advance(s));assert.equal(s.history[0].note,"PC à rappeler\nRonde en attente");
 assert.equal(s.desk.note,"");assert.equal(s.desk.pending.length,2);
 s.desk.chief=false;assert(Q.launch(s,true));
 for(const time of ["06:35","07:05"]){
  const m=Q.dossier(s);assert.equal(m.time,time);assert.equal(m.task,"review");
  assert(!Q.decide(s,2));assert(Q.decide(s,1));s=reopen(s);
 }
 while(Q.dossier(s))assert(Q.decide(s,1));
 assert(Q.advance(s));assert.deepEqual(s.desk.pending,[]);
 assert.equal(Q.schedule(s).length,2);
});
test("Les archives V27 en cours de journée et les saisies invalides sont distinguées",()=>{
 const s=Q.prepare(94,"2027-02",Q.defaults({}));
 s.desk.double=true;Q.launch(s,true);Q.decide(s,1);
 assert.equal(reopen(s).desk.chief,undefined);
 assert.equal(Q.dossier(s).time,"22:10");
 for(const bad of [{chief:"true"},{note:"x".repeat(401)},{pending:[{route:9,alert:true}]},{pending:42}]){
   assert(!Q.valid({...s,desk:{...s.desk,...bad}}));
 }
});
for(const month of ["2027-02","2028-02","2027-04","2027-12"])test("Cycle chef de poste, sauvegardes et suivi des missions "+month,()=>{
 let s=start(month);
 s.freeBudget=true;
 const routes=new Set();
 while(!s.finish){
  let time=0,count=0;
  if(!s.desk.active)assert(Q.launch(s,true));
  while(Q.dossier(s)){
   const m=Q.dossier(s),minute=Q.serviceMinute(m.time);
   assert(minute>=time);time=minute;
   assert(minute+m.duration<=1785);
   if(m.task==="round"){routes.add(m.route);count++}
   const a=Q.mobile(s).find(x=>x.ready);
   const prefer=m.task==="round"||m.task==="review"||s.ratings[m.r]>=89;
   if(m.choices[2]?.delay||m.choices[2]?.pending&&m.task==="finding")assert(Q.decide(s,2));
   else if(a&&prefer)assert(Q.decide(s,0,a.i));
   else assert(Q.decide(s,1));
   s=reopen(s);
  }
  assert.equal(count,2);const f=Q.advance(s);assert(f);assert(Q.valid(s));
  for(const rec of f.records)assert(Q.describe(rec).choices[rec.option]);
  assert(s.energy.every(e=>e>=0));
 }
 assert.equal(s.history.length,Q.lengthOf(month));
 assert.equal(s.desk.pending.length,0);
 assert.equal(s.cash,4500+s.history.reduce((total,h)=>total+h.net-h.spent,0));
 assert.equal(routes.size,8);
});
