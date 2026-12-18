"use strict";
const {test}=require("node:test"),A=require("node:assert/strict"),Q=require("../presentation/gestion/direction.js");
const create=()=>Q.prepare(83,"2026-12",Q.defaults({}));
test("Codes de poste indépendants de l’agent, du renfort et de la qualification",()=>{
 const s=create(),r=Q.settings(s,0);
 A.equal(Q.postCode(s,0,0),"J1");A.equal(Q.postCode(s,0,1),"N1");
 A.equal(Q.postCode(s,0,4),"J3");A.equal(Q.postCode(s,0,5),"N3");
 A.equal(Q.postCode(s,0,Q.span(r)+4),"J3");
 A.equal(Q.postCode(s,0,Q.span(r)+5),"N3");
 for(let d=0;d<s.plan.length;d++)for(const k of Q.slots(s,d)){
  const key=Q.postCode(s,d,k);
  A(Q.postLegend(s).some(x=>x.code===key&&x.segments.some(p=>p.from<=d&&p.to>=d)));
 }
 A(Q.valid(s));
});
test("Poste supprimé et nuit désactivée : aucun code fantôme, matricules conservés",()=>{
 const s=create(),r=structuredClone(s.rules);
 r.jobs.splice(1,1);r.jobs[1].crew=[[0,0,1],[0,0,0]];
 A(Q.configure(s,r));
 A.equal(Q.postCode(s,0,2),"J3");
 const legend=Q.postLegend(s);
 A(legend.some(x=>x.code==="J3"&&x.segments[0].name==="Poste de garde"));
 A(!legend.some(x=>["J2","N2","N3"].includes(x.code)));
 A(Q.valid(s));
});
test("Historique et modifications : un code garde sa signification par période",()=>{
 const s=create();s.freeBudget=true;
 A(Q.advance(s));A.equal(s.day,1);
 const r=structuredClone(s.rules);r.jobs[0].name="PC principal";
 A(Q.configure(s,r));
 const entry=Q.postLegend(s).find(x=>x.code==="J1");
 A.deepEqual(entry.segments.map(({name,from,to})=>({name,from,to})),[{name:"PC incendie",from:0,to:0},{name:"PC principal",from:1,to:30}]);
 A.equal(Q.postCode(s,0,0),"J1");A.equal(Q.postCode(s,1,0),"J1");A(Q.valid(s));
});
