"use strict";
const {test}=require("node:test"),A=require("node:assert/strict"),Q=require("../presentation/gestion/direction.js");
const create=()=>Q.prepare(84,"2026-12",Q.defaults({}));
const valid=(s,p)=>{A(p);A(Q.valid({...s,plan:p.plan}));A.equal(p.staffCount,s.staff.length);A.equal(p.plan.flat().filter(i=>i===Q.TEMP).length,s.plan.flat().filter(i=>i===Q.TEMP).length);A(p.plan.flat().every(i=>i<0||s.staff.includes(i)||s.departures?.some(x=>x.i===i)));};
test("Répartir à effectif constant, sans modifier l’original ni augmenter les heures supplémentaires",()=>{
 const s=create(),before=JSON.stringify(s),a=Q.loadReport(s),p=Q.autoDistribute(s);
 valid(s,p);A.equal(JSON.stringify(s),before);A(p.report.open<=a.open);A(p.report.excess<=a.excess);
 A.equal(p.used+p.unused.length,p.availableCount);
});
test("Répartir un planning vide : contrats, profils, week-ends, heures autorisées et postes fermés",()=>{
 const r=Q.defaults({});r.agentSettings={7:{qualifications:[2,1],availability:"day",weekend:"weekday",hours:"0618"}};
 r.jobs[2].crew=[[0,0,2],[0,0,0]];
 const s=Q.prepare(19,"2026-12",r);s.plan=s.plan.map(row=>row.map(()=>Q.EMPTY));
 const p=Q.autoDistribute(s,false,true);valid(s,p);A(p.report.open<Q.loadReport(s).open);A.equal(p.report.excess,0);
 for(let d=0;d<s.plan.length;d++){A.equal(p.plan[d][5],Q.EMPTY);const k=p.plan[d].indexOf(7);if(k>=0){A.equal(k%2,0);A(Q.weekday(s.month,d)<5);A(Q.shift(s,d,k).start>=6);A(Q.shift(s,d,k).end<=18);}}
});
test("En service : conserve la journée, le passé, les renforts et les absences",()=>{
 const s=create();s.freeBudget=true;A(Q.advance(s));A(Q.assign(s,2,Q.slots(s,2)[0],Q.TEMP));A(Q.launch(s,false));
 const p=Q.autoDistribute(s);valid(s,p);A.deepEqual(p.plan.slice(0,2),s.plan.slice(0,2));A.equal(p.plan[2][Q.slots(s,2)[0]],Q.TEMP);A.equal(p.from,2);
});
test("Option heures supplémentaires : davantage de couverture sans renfort, blocage strict prioritaire",()=>{
 const s=create();s.plan=s.plan.map(row=>row.map(()=>Q.EMPTY));s.rules.target=48;
 const normal=Q.autoDistribute(s,false,true),extra=Q.autoDistribute(s,true,true);valid(s,normal);valid(s,extra);A.equal(normal.report.excess,0);A(extra.report.open<normal.report.open);A(extra.report.excess>0);
 s.rules.strict=true;const strict=Q.autoDistribute(s,true,true);valid(s,strict);A.equal(strict.allowExtra,false);A.equal(strict.report.excess,0);
});
