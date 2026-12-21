"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js"),E=require("../presentation/gestion/effectifs.js");
const Archive=require("../presentation/gestion/sauvegarde.js");
function game(options={},rules=Q.defaults({})){
  const s=Q.prepare(94,"2027-01",rules);
  Object.assign(s.desk,{chief:true,double:true,radio:true,dual:true,visits:true},options);
  return s;
}
const profile=(grade,availability="both",quota=100,aps=false)=>({name:"Essai",grade,availability,quota,aps});
const watch=(s,at)=>E.watch(s,at,at+60,Q.outcome(s).records);
test("Prévision des retours, sans double comptage des polyvalents ni déplacement du planning",()=>{
  const rules=Q.defaults({});rules.agentSettings={3:Q.defaultPrefs(1,true)};
  const s=game({},rules);assert(Q.launch(s,true));
  const untouched=structuredClone(s);
  assert.deepEqual(watch(s,495),[{at:495,until:555,counts:[2,1]}]);
  assert.deepEqual(s,untouched);
  assert(Q.order(s,{option:0,agent:3}));
  assert.deepEqual(watch(s,495),[{at:495,until:525,counts:[1,1]},{at:525,until:555,counts:[2,1]}]);
});
test("Binôme ou départ seul, relève d’un poste fixe, retour à la minute exacte",()=>{
  const s=game();assert(Q.launch(s,true));
  const {lead,cover}=Q.responses(s).swaps[0];
  assert(Q.order(s,{option:0,agent:lead.i,cover:cover.i}));
  assert.deepEqual(watch(s,495)[0].counts,[2,0]);
  const [a,b]=Q.responses(s).pair,alone=structuredClone(s);
  assert(Q.order(s,{option:3,agent:a.i,partner:b.i}));
  assert(Q.order(alone,{option:0,agent:a.i}));
  assert.deepEqual(watch(s,1175),[{at:1175,until:1200,counts:[1,0]},{at:1200,until:1235,counts:[1,2]}]);
  assert.equal(watch(alone,1175)[0].counts[1],1);
  assert.equal(watch(s,1200)[0].counts[1],2);
});
test("Le relais d’un retard et les pauses bloquent les mobiles concernés",()=>{
  const s=game({attendance:true,pauseMode:true});
   assert(Q.launch(s,true));const {lines}=Q.rollCall(s),r=lines.find(x=>x.k===4);
  r.delay=30;r.relay=Q.delayCrew(s,0,r,lines)[0];assert(Q.confirmRoll(s,lines));
  assert.deepEqual(watch(s,360).map(x=>x.counts[1]),[0,1]);
  const pauses=Q.suggestBreaks(s);assert(Q.confirmBreaks(s,pauses));
  for(const p of pauses.filter(p=>p.k===4||p.k===6))assert.equal(watch(s,p.at)[0].counts[1],0);
});
test("Un appel après minuit conserve la bonne échelle de temps",()=>{
  const s=game();assert(Q.launch(s,true));
  while(Q.dossier(s)?.task!=="dispatch")assert(Q.decide(s,1));
  assert(Q.order(s,{option:0,agent:Q.responses(s).solo[0].i}));
  const rows=watch(s,1480);assert.equal(rows[0].until,1510);
  assert.equal(rows[1].counts[1],rows[0].counts[1]+1);
});
test("Simulation d’embauche à budget insuffisant, sans effet sur la campagne",()=>{
  const s=game();s.cash=1;const original=structuredClone(s),base=E.baseline(s);
  for(const p of [profile(2,"night",50),profile(0,"day",75,true),profile(1)]){
    const t=E.trial(s,p);assert(t);assert.equal(t.from,0);
    assert.equal(t.fee,Q.hiring[p.grade]);
    const copy=structuredClone(s);copy.freeBudget=true;const i=Q.addAgent(copy,p);
    assert.deepEqual(t.totals,Q.totals(copy,i));
    assert.equal(t.salary,Q.wage(copy,i)*31);
    assert.equal(t.net,copy.plan.reduce((n,row,d)=>n+Q.forecast(copy,d).net,-t.fee));
    assert.equal(t.extra,E.assessment(copy).extra);
    assert(t.duties.every(({d,k})=>copy.plan[d][k]===i&&(p.availability==="both"||k%2===Number(p.availability==="night"))));
    assert(t.extra<=base.extra);
  }
  assert.deepEqual(s,original);
});
test("En service, la simulation commence demain et préserve toute la sauvegarde",()=>{
  let s=game();assert(Q.launch(s,true));assert(Q.order(s,{option:0,agent:Q.responses(s).solo[0].i}));
  s=Archive.read(JSON.stringify(Archive.capture({game:s,day:0,tab:"desk",setup:false}))).game;
  const before=JSON.stringify(s),p=profile(1,"night",75,true),t=E.trial(s,p);
  assert.equal(t.from,1);assert.equal(E.baseline(s).from,1);
  assert(t.duties.every(x=>x.d>0));assert.equal(t.salary,Math.round(Q.salary[1]*.75)*30);
  assert.equal(JSON.stringify(s),before);
  s.finish="Contrat interrompu";assert.equal(E.trial(s,p),null);assert.equal(E.baseline(s),null);
});
test("Fermeture de nuit et postes fixes seuls, aucune heure fictive de couverture mobile",()=>{
  const rules=Q.defaults({});rules.jobs=rules.jobs.filter(j=>j.id===2);
  rules.jobs[0].crew=[[0,0,1],[0,0,0]];
  const s=game({},rules),a=E.assessment(s);
  assert.deepEqual(a.thin[0],[]);assert.equal(a.thin[1].length,31);
  assert(a.thin[1].every(x=>x.start===6&&x.end===18&&x.count===0));
  const t=E.trial(s,profile(2,"night"));assert.equal(t.totals.hours,0);
  assert.deepEqual(t.thin,a.thin);
});
test("Les vacations libres et les renforts réservés sont distingués",()=>{
  const s=game(),k=Q.slots(s,0)[0],j=Q.slots(s,0)[1];s.plan[0][k]=Q.TEMP;s.plan[0][j]=Q.EMPTY;
  const a=E.assessment(s),t=E.trial(s,profile(0));
  assert(a.vacancies.some(x=>x.d===0&&x.k===j));assert.equal(a.external,1);
  assert.equal(t.external,1);assert(!t.duties.some(x=>x.d===0&&x.k===k));
  assert.equal(E.trial(s,profile(4)),null);
});
