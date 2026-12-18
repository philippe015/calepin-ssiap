"use strict";
const {test}=require("node:test"),A=require("node:assert/strict"),Q=require("../presentation/gestion/direction.js"),S=require("../presentation/gestion/sauvegarde.js");
const month="2026-12",seed=84;
const create=()=>Q.prepare(seed,month,Q.defaults({}));
test("Semaine et week-end indépendants par poste et vacation, dates réelles",()=>{
 const r=Q.defaults({});r.jobs[0].serviceDays=["weekday","weekend"];r.jobs[2].serviceDays=["weekend","both"];
 r.jobs[4].serviceDays=["both","weekday"];r.jobs[5].crew=[[0,0,0],[0,0,1]];r.jobs[5].serviceDays=["both","weekend"];
 Object.assign(r.jobs[0],{start:7,stop:17,from:19,to:5,flex:true});
 const s=Q.prepare(seed,month,r);A(s);A(Q.valid(s));
 const p=Q.autoDistribute(s);A(p);A(Q.valid({...s,plan:p.plan}));
 for(let d=0;d<s.plan.length;d++){
  const weekend=Q.weekday(month,d)>=5,keys=Q.slots(s,d);
  A.equal(keys.includes(0),!weekend);A.equal(keys.includes(1),weekend);
  A.equal(keys.includes(4),weekend);A(keys.includes(5));
  A(keys.includes(8));A.equal(keys.includes(9),!weekend);
  A(!keys.includes(10));A.equal(keys.includes(11),weekend);
  p.plan[d].forEach((i,k)=>{if(!keys.includes(k))A.equal(i,Q.EMPTY);});
 }
 A.deepEqual(Q.shift(s,0,0),{start:7,end:17,hours:10,role:0});
 A.deepEqual(Q.shift(s,4,1),{start:19,end:29,hours:10,role:0});
 A.equal(Q.postLegend(s).find(x=>x.code==="J1").segments[0].schedule,"weekday");
});
test("Modifier les jours libère les affectations fermées mais garde l'historique",()=>{
 const s=create();s.freeBudget=true;A(Q.advance(s));const old=s.plan[0].slice(),r=structuredClone(s.rules);
 r.jobs[0].serviceDays=["weekend","weekday"];
 A(Q.configure(s,r));A.deepEqual(s.plan[0],old);A(Q.valid(s));
 const p=Q.autoDistribute(s);A(p);A(Q.valid({...s,plan:p.plan}));
 for(let d=1;d<s.plan.length;d++){
  const k=Q.weekday(month,d)>=5?1:0;A(!Q.slots(s,d).includes(k));A.equal(p.plan[d][k],Q.EMPTY);
 }
 const segments=Q.postLegend(s).find(x=>x.code==="J1").segments;
 A.deepEqual(segments.map(x=>x.schedule),["both","weekend"]);
});
test("En cours de service : calendrier différé à la prochaine journée",()=>{
 const s=create();s.freeBudget=true;A(Q.launch(s,false));const old=s.plan[0].slice();
 const r=structuredClone(s.rules);r.jobs[0].serviceDays=["weekend","both"];A(Q.scheduleRules(s,r));
 A.deepEqual(s.plan[0],old);A(Q.slots(s,0).includes(0));A(!Q.slots(s,1).includes(0));A(Q.valid(s));
 const copy=S.read(JSON.stringify(S.capture({setup:false,game:s,tab:"month",day:s.day})));
 A(copy);A.deepEqual(copy.game.pendingRules.jobs[0].serviceDays,["weekend","both"]);
});
test("Compatibilité des anciens postes variables et validation des nouveaux calendriers",()=>{
 const r=Q.defaults({});A.equal(Q.serviceDays(r.jobs[4],0),"activity");r.jobs[4].daily=true;
 A.equal(Q.serviceDays(r.jobs[4],1),"both");r.jobs[4].serviceDays=["weekday","activity"];A(Q.rulesOK(r));
 r.jobs[0].serviceDays=["activity","both"];A(!Q.rulesOK(r));
 r.jobs[0].serviceDays=["weekday"];A(!Q.rulesOK(r));
 r.jobs[0].serviceDays=["weekend","weekday"];A(Q.rulesOK(r));
 const saved=S.read(JSON.stringify(S.capture({setup:true,month,seed,autoStart:false,rules:r})));
 A(saved);A.deepEqual(saved.rules.jobs[0].serviceDays,["weekend","weekday"]);
});
