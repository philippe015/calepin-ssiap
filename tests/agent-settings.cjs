"use strict";
const {test}=require("node:test"),A=require("node:assert/strict"),Q=require("../presentation/gestion/direction.js"),S=require("../presentation/gestion/sauvegarde.js");
const create=()=>Q.prepare(42,"2026-12",Q.defaults({}));
const prefs=(qualifications=[2],availability="day",weekend="weekday",hours="0618")=>({qualifications,availability,weekend,hours});
const verify=(s,i,from=0)=>{for(let d=from;d<s.plan.length;d++){const k=s.plan[d].indexOf(i);if(k<0)continue;const p=Q.agentPrefs(s,i,d),{start,end}=Q.shift(s,d,k);A(p.qualifications.includes(Q.grade(k,s,d)));if(p.availability==="day")A.equal(k%2,0);if(p.availability==="night")A.equal(k%2,1);if(p.weekend==="weekday"){A(Q.weekday(s.month,d)<5);if(end>24)A(Q.weekday(s.month,d+1)<5);}if(p.weekend==="weekend"){A(Q.weekday(s.month,d)>=5);if(end>24)A(Q.weekday(s.month,d+1)>=5);}if(p.hours==="0618"){A(start>=6);A(end<=18);}} A(Q.valid(JSON.parse(JSON.stringify(s))));};
test("Paramètres de chaque agent dès la préparation et sauvegarde du brouillon",()=>{
 const r=Q.defaults({});r.agentSettings={7:prefs([2,1]),8:prefs([2],"night","weekend","any")};
 const s=Q.prepare(42,"2026-12",r);verify(s,7);verify(s,8);
 A(Q.totals(s,7).hours>0);A(Q.totals(s,8).hours>0);
 A.deepEqual(Q.agentPrefs(s,7),r.agentSettings[7]);
 const a=S.capture({setup:true,seed:42,month:s.month,autoStart:false,rules:r});A.deepEqual(S.read(JSON.stringify(a)).rules.agentSettings,r.agentSettings);
});
test("Qualification APS + SSIAP, heure de début et week-end, refus manuel",()=>{
 const s=create(),r=structuredClone(s.rules);r.jobs[2].start=5;r.jobs[2].stop=17;r.jobs[2].to=5;r.jobs[2].flex=true;
 A(Q.configure(s,r));A(Q.updateAgentPrefs(s,7,prefs([1,2]),false));
 A(Q.compatible(7,2,s,0));A(!Q.availableShift(7,4,s,0));A(!Q.availableShift(7,5,s,0));A(!Q.availableShift(7,6,s,4));A.equal(Q.assign(s,0,4,7),false);
 s.plan=Q.balance(s,true).plan;verify(s,7);
});
test("Week-end interdit : une nuit du vendredi est également interdite",()=>{
 const s=create();A(Q.updateAgentPrefs(s,7,prefs([2],"night","weekday","any")));
 A.equal(Q.weekday(s.month,3),4);A(!Q.availableShift(7,5,s,3));A(!Q.availableShift(7,5,s,4));verify(s,7);
});
test("Modification en service : préserve les vacations passées et les règles historiques",()=>{
 const s=create();s.freeBudget=true;A(Q.advance(s));A(Q.launch(s,false));
 const before=s.plan.slice(0,2).map(r=>r.slice());const info=Q.updateAgentPrefs(s,7,prefs([1],"day","weekday","0618"));
 A.equal(info.from,2);A.deepEqual(s.plan.slice(0,2),before);A(Q.agentPrefs(s,7,0).qualifications.includes(2));A.deepEqual(Q.agentPrefs(s,7,2).qualifications,[1]);verify(s,7,2);
 const a=S.capture({setup:false,game:s,tab:"month",day:s.day});A(S.read(JSON.stringify(a)));
});
test("Recrue manuelle restreinte puis équilibrage et suppression",()=>{
 const s=create();s.freeBudget=true;
 const i=Q.addAgent(s,{name:"Essai",grade:2,quota:75,availability:"both",aps:false,options:prefs([2,1],"day","weekday","0618")});
 A.notEqual(i,false);verify(s,i);A(Q.updateAgentPrefs(s,i,prefs([2],"night","both","any")));verify(s,i);
 const removed=Q.removalPreview(s,[i]);A(Q.valid(removed.game));A(!Q.updateAgentPrefs(s,7,prefs([])));
});
