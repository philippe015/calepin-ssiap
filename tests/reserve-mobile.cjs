"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js"),Archive=require("../presentation/gestion/sauvegarde.js");
function start(extra={},rules=Q.defaults({})){
  const s=Q.prepare(94,"2027-01",rules);
  Object.assign(s.desk,{chief:true,double:true,radio:true,dual:true},extra);
  s.freeBudget=true;assert(Q.launch(s,true));return s;
}
function reopen(s){
  const copy=Archive.read(JSON.stringify(Archive.capture({setup:false,game:s,day:s.day,tab:"desk"})));
  assert(copy);return copy.game;
}
function reach(s,task){
  while(Q.dossier(s)?.task!==task)assert(Q.decide(s,1));
}
test("Réserve par équipe, sans poste fixe, doublon, dépense ou création d’heures",()=>{
  const s=start(),before=structuredClone(s.plan),budget=Q.outcome(s).net;
  assert.deepEqual(s.desk.reserve44,[5,11]);
  assert(!Q.setReserve(s,[0]));assert(!Q.setReserve(s,[3,5]));
  assert(!Q.setReserve(s,[3,3]));assert(!Q.setReserve(s,[99]));
  assert(Q.setReserve(s,[3,9,4,10]));
  assert.deepEqual(reopen(s).desk.reserve44,[3,9,4,10]);
  assert.deepEqual(s.plan,before);assert.equal(Q.outcome(s).net,budget);
  assert(Q.setReserve(s,[]));delete s.desk.reserve44;
  assert(!Q.responses(reopen(s)).solo[0].reserved);
  s.desk.reserve44=[0];assert(!Q.valid(s));
});
test("Deux appels rapprochés, la réserve part sur le second puis revient",()=>{
  let s=start();reach(s,"dispatch");
  const [first,backup]=Q.responses(s).solo;
  assert(!first.reserved);assert(backup.reserved);
  const fees=Q.outcome(s).fees;
  assert(Q.order(s,{option:0,agent:first.i}));
  const list=Q.responses(s);assert.deepEqual(list.solo.map(x=>x.i),[backup.i]);
  assert(!list.allowed.includes(1));assert(!Q.order(s,{option:5,approved:true}));
  assert(Q.order(s,{option:0,agent:backup.i}));assert.equal(Q.outcome(s).fees,fees);
  assert(Q.setReserve(s,[]));s=reopen(s);
  assert.deepEqual(s.desk.records.at(-1).reservists,[backup.i]);
  assert(Q.responses(s).solo.some(x=>x.i===backup.i));
  while(Q.dossier(s))assert(Q.decide(s,1));
  assert(Q.advance(s));s=reopen(s);assert.equal(s.desk.reserve44,undefined);
  const old=s.history[0].records.find(r=>r.reservists);
  assert.deepEqual(old.reservists,[backup.i]);old.reservists=[first.i];assert(!Q.valid(s));
});
test("Un changement de réserve ne libère ni le binôme en mission ni sa relève",()=>{
  for(const swap of [false,true]){
    let s=start();reach(s,"dispatch");
    const list=Q.responses(s),pair=list.swaps.find(x=>x.cover.reserved);
    const order=swap?{option:0,agent:pair.lead.i,cover:pair.cover.i}:{option:3,agent:list.pair[0].i,partner:list.pair[1].i};
    const i=order.partner??order.cover,before=Q.condition(s,i);
    assert(Q.order(s,order));assert(Q.setReserve(s,[]));s=reopen(s);
    assert(!Q.responses(s).solo.some(a=>a.i===i));assert(!Q.order(s,{option:0,agent:i}));
    const after=Q.condition(s,i);
    assert(after.energy<before.energy);assert(after.morale<before.morale);
    assert.equal(after.calls,before.calls+1);
    assert.deepEqual(Q.outcome(s).records.at(-1).reservists,[i]);
  }
});
test("Redéploiement d’un réserviste polyvalent uniquement avec qualification",()=>{
  const rules=Q.defaults({});rules.agentSettings={3:Q.defaultPrefs(1,true)};
  const s=start({},rules);assert(Q.setReserve(s,[3]));
  const a=Q.responses(s).solo.find(a=>a.i===3);assert(a.reserved&&!a.home);
  assert(Q.order(s,{option:0,agent:3}));reopen(s);
  const other=start();assert(Q.setReserve(other,[3]));assert(!Q.order(other,{option:0,agent:3}));
});
test("Pointage simultané, deux absences et un retard, aperçu réversible et sans doublons",()=>{
  const s=start({attendance:true}),draft=Q.rollCall(s).lines;
  for(const r of draft)if([0,8].includes(r.k)){r.delay=-1;r.who=null;}else if(r.k===4)r.delay=30;
  s.desk.rollDraft=draft;
  const before=structuredClone(s),proposal=Q.internalRelief(s);
  assert.deepEqual(s,before);assert.equal(proposal.unresolved,0);assert.equal(proposal.changes.length,3);
  assert.equal(new Set(proposal.changes.map(x=>x.i)).size,3);
  for(const x of proposal.changes.filter(x=>x.delay<0))assert(Q.standby(s,x.k).some(a=>a.i===x.i&&a.peak<=48));
  s.desk.rollDraft=proposal.lines;
  assert.deepEqual(Q.internalRelief(s).changes,[]);
  assert(Q.confirmRoll(s,proposal.lines));assert(!Q.inReserve(s,5));
  assert.equal(Q.outcome(s).attendance.relay,0);assert.equal(Q.outcome(s).attendance.temp,0);
  assert.deepEqual(s.plan.slice(1),before.plan.slice(1));reopen(s);
});
test("Le pointage respecte un choix manuel et le réserviste couvre en priorité un retard",()=>{
  const s=start({attendance:true}),lines=Q.rollCall(s).lines;
  const r=lines.find(r=>r.k===2),a=lines.find(r=>r.k===4);
  r.delay=30;a.delay=-1;a.who=Q.standby(s,4).at(-1).i;
  s.desk.rollDraft=lines;
  const plan=Q.internalRelief(s);assert.equal(plan.changes.length,1);
  assert.equal(plan.changes[0].i,5);assert(Q.confirmRoll(s,plan.lines));reopen(s);
});
test("Sans SSIAP mobile disponible la relève de nuit reste à décider",()=>{
  const s=start({attendance:true});assert(Q.confirmRoll(s,Q.rollCall(s).lines));
  assert(Q.order(s,{option:0,agent:Q.responses(s).solo[0].i}));
  const p=Q.internalRelief(s);assert.equal(p.unresolved,1);assert.deepEqual(p.changes,[]);
  assert(!Q.confirmRoll(s,p.lines));assert.equal(Q.nextRoll(s).period,1);
});
test("Décaler une pause évite 45 € et la récupération attend la fin de la pause",()=>{
  const s=start({pauseMode:true}),lines=Q.suggestBreaks(s),fixed=lines.find(p=>p.k===4),agent=lines.find(p=>p.k===6);
  fixed.by=Q.TEMP;fixed.at=agent.at;
  const before=structuredClone(lines),p=Q.internalBreaks(s,lines);
  assert.deepEqual(lines,before);assert.equal(p.saving,45);assert.equal(p.moves[0].by,agent.i);
  assert(Q.confirmBreaks(s,p.lines));assert(!Q.internalBreaks(s,p.lines));
  const end=agent.at+Q.pauseLength,a=Q.condition(s,agent.i,end-1),b=Q.condition(s,agent.i,end);
  assert(!a.rested&&b.rested);assert.equal(b.energy-a.energy,Q.restGain);assert(b.morale>a.morale);reopen(s);
});
