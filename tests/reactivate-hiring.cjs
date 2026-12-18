"use strict";
const {test}=require("node:test"),A=require("node:assert/strict"),Q=require("../presentation/gestion/direction.js"),S=require("../presentation/gestion/sauvegarde.js");
const create=()=>Q.prepare(84,"2026-12",Q.defaults({}));
test("Réactivation d'un agent parti : identité, heures, intervalle hors effectif et sauvegarde",()=>{
 let s=create();s.freeBudget=true;const i=s.plan[0].find(i=>i>=0);
 A(Q.advance(s));const done=Q.totals(s,i).done,history=JSON.stringify(s.history),old=s.plan[0].slice();
 s=Q.removalPreview(s,i).game;A(Q.advance(s));A(Q.advance(s));
 A.equal(Q.mark(s,1,i),"–");const p=Q.reactivate(s,i);A(p);A.equal(p.from,3);
 A(s.staff.includes(i));A(!s.departures.some(r=>r.i===i));A.equal(Q.mark(s,1,i),"–");A.equal(Q.mark(s,2,i),"–");
 A.equal(Q.totals(s,i).done,done);A.deepEqual(s.plan[0],old);A.equal(JSON.stringify(s.history.slice(0,1)),history);
 A(Q.valid(s));A(S.read(JSON.stringify(S.capture({setup:false,game:s,tab:"month",day:s.day}))));
 s=Q.removalPreview(s,i).game;A(Q.advance(s));A(Q.reactivate(s,i));A(Q.valid(s));A.equal(s.employmentGaps.filter(r=>r.i===i).length,2);
});
test("Annuler un départ prévu en service et réactiver un agent exclu",()=>{
 const r=Q.defaults({});r.excluded=[7];r.agentSettings={7:{qualifications:[2],availability:"day",weekend:"weekday",hours:"0618"}};
 let s=Q.prepare(84,"2026-12",r);A(Q.valid(s));A(Q.launch(s,false));
 const old=s.plan[0].slice(),i=s.staff[0];s=Q.removalPreview(s,i).game;A(Q.leaving(s,i));A(Q.reactivate(s,i));A(!Q.leaving(s,i));
 A(Q.reactivate(s,7));A(s.staff.includes(7));A.equal(Q.mark(s,0,7),"–");A.deepEqual(s.plan[0],old);A.equal(Q.agentPrefs(s,7).hours,"0618");A(Q.valid(s));
});
test("Compléter avec embauches à temps plein sans altérer la source ni rouvrir les postes",()=>{
 const r=Q.defaults({});r.excluded=Q.initialStaff().slice(0,16);r.jobs[0].serviceDays=["weekday","weekend"];r.jobs[2].crew=[[0,0,2],[0,0,0]];
 const s=Q.prepare(84,"2026-12",r),old=JSON.stringify(s),p=Q.completeWithHiring(s);
 A(p.recruits.length>0);A.equal(p.report.open,0);A.equal(p.report.excess,0);A.equal(JSON.stringify(s),old);A(Q.valid(p.game));
 for(let d=0;d<s.plan.length;d++){A.equal(p.game.plan[d][5],Q.EMPTY);A.equal(p.game.plan[d][Q.weekday(s.month,d)>=5?0:1],Q.EMPTY);}
 A.equal(Q.completeWithHiring(p.game).recruits.length,0);
});
test("En service : compléter à partir de demain, préserver renfort, repos et journée engagée",()=>{
 let s=create();s.freeBudget=true;A(Q.advance(s));A(Q.assign(s,2,Q.slots(s,2)[0],Q.TEMP));A(Q.block(s,3,5,7,"C"));A(Q.launch(s,false));
 s=Q.removalPreview(s,s.staff.slice(0,10)).game;
 const p=Q.completeWithHiring(s);A(p);A(p.recruits.length>0);A(Q.valid(p.game));A.deepEqual(p.game.plan.slice(0,2),s.plan.slice(0,2));
 A.equal(p.game.plan[2][Q.slots(s,2)[0]],Q.TEMP);A.deepEqual(p.game.calendar,s.calendar);
 A(p.recruits.every(i=>p.game.joined[i]===2));
 for(let d=2;d<s.plan.length;d++)A.equal(Q.forecast(p.game,d).missing.length,0);
});
test("Recrue retirée du brouillon : sauvegarde sans la compter dans l'effectif",()=>{
 const r=Q.defaults({});r.inactiveRecruits=[{name:"Agent Test",grade:2,quota:100,availability:"both",aps:false}];
 const draft=S.read(JSON.stringify(S.capture({setup:true,month:"2026-12",seed:84,autoStart:false,rules:r})));
 A(draft);A.equal(draft.rules.inactiveRecruits[0].name,"Agent Test");A.equal(Q.prepare(84,"2026-12",draft.rules).staff.length,Q.initialStaff().length);
});
test("Comparer les méthodes pour limiter les embauches à couverture égale",()=>{
 const s=Q.prepare(1,"2026-12",Q.defaults({})),a=Q.staffingPlan(s),p=Q.completeWithHiring(s);
 A.equal(p.report.open,0);A.equal(p.report.excess,0);A(p.recruits.length<=a.recruits.length);A(Q.valid(p.game));
});
