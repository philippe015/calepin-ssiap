"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js"),Archive=require("../presentation/gestion/sauvegarde.js");
function start(options={},rules=Q.defaults({}),month="2027-01"){
  const s=Q.prepare(94,month,rules);
  Object.assign(s.desk,{chief:true,double:true,radio:true,dual:true},options);
  s.freeBudget=true;assert(Q.launch(s,true));return s;
}
function reopen(s){
  const file=Archive.capture({setup:false,game:s,day:s.day,tab:s.finish?"history":"desk"});
  const saved=Archive.read(JSON.stringify(file));
  assert(saved,"Sauvegarde refusée à J"+(s.day+1));return saved.game;
}
function reach(s,task){
  while(Q.dossier(s)?.task!==task)assert(Q.decide(s,1));
}
test("Le site passe avant toute commande payante et les deux équipiers sont réservés",()=>{
  let s=start();
  const list=Q.responses(s),a=list.solo[0];
  assert(!list.allowed.includes(1));assert(!list.allowed.includes(4));
  assert(!Q.order(s,{option:1,approved:true}));assert(!Q.order(s,{option:2}));
  assert(Q.order(s,{option:0,agent:a.i}));assert.equal(Q.outcome(s).fees,0);
  reach(s,"dispatch");
  const [x,y]=Q.responses(s).pair;
  assert(Q.order(s,{option:3,agent:x.i,partner:y.i}));
  s=reopen(s);assert(!Q.responses(s).local);
  assert(!Q.order(s,{option:1}));assert(!Q.order(s,{option:5}));
  assert(Q.order(s,{option:1,approved:true}));
  assert.equal(Q.outcome(s).fees,Q.outcome(s).records.reduce((n,r)=>n+Q.describe(r).choices[r.option].fee,0));
});
test("Agent fixe et relève mobile disponibles ensemble, protégés jusqu’au retour",()=>{
  let s=start();reach(s,"dispatch");
  const {lead,cover}=Q.responses(s).swaps[0],before=Q.outcome(s).fees;
  assert(!Q.order(s,{option:0,agent:lead.i}));
  assert(!Q.order(s,{option:0,agent:lead.i,cover:lead.i}));
  assert(Q.order(s,{option:0,agent:lead.i,cover:cover.i,note:"Garde assurée"}));
  s=reopen(s);
  for(const a of [lead,cover]){
    assert(!Q.borrowers(s).some(x=>x.i===a.i));
    assert(!Q.order(s,{option:0,agent:a.i}));
  }
  assert.equal(Q.outcome(s).fees,before);
  assert.equal(Q.fieldCrew(s).find(a=>a.i===cover.i).left,cover.left-Q.coverEffort);
  assert(Q.order(s,{option:2}));assert(Q.responses(s).solo.some(x=>x.i===cover.i));
  while(Q.dossier(s))assert(Q.decide(s,1));
  assert(Q.advance(s));s=reopen(s);
  const r=s.history[0].records.find(x=>x.cover!=null);
  assert.equal(r.note,"Garde assurée");r.cover=lead.i;assert(!Q.valid(s));
});
test("Double qualification, redéploiement et départ du chef uniquement si le PC est tenu",()=>{
  const rules=Q.defaults({});
  rules.agentSettings={3:Q.defaultPrefs(1,true)};
  const s=start({},rules);
  assert(Q.responses(s).solo.some(x=>x.i===3&&!x.home));
  assert(Q.order(s,{option:0,agent:3}));reopen(s);
  const other=Q.defaults({});other.agentSettings={4:Q.defaultPrefs(0)};
  const t=start({},other);reach(t,"round");
  const swap=Q.responses(t).swaps.find(x=>x.lead.k===1);
  assert(swap);assert(Q.order(t,{option:0,agent:swap.lead.i,cover:swap.cover.i}));
  assert(!Q.responses(t).local);reopen(t);
});
test("Coordination gratuite depuis le poste pendant que le mobile est en ronde",()=>{
  let s=start();reach(s,"round");assert(Q.order(s,{option:0,agent:Q.responses(s).solo[0].i}));
  assert(Q.order(s,{option:1,approved:true}));const before=Q.outcome(s).fees;
  const list=Q.responses(s);assert.deepEqual(list.allowed,[6]);
  assert(Q.order(s,{option:6,agent:list.pc[0].i}));s=reopen(s);
  assert.equal(Q.outcome(s).fees,before);
  while(Q.dossier(s))assert(Q.decide(s,1));
  assert(Q.advance(s));reopen(s);
});
test("Décaler une pause future avant de payer et préserver les pauses commencées",()=>{
  for(const at of [1320,1290]){
    const s=start({pauseMode:true});
    assert(Q.confirmBreaks(s,Q.suggestBreaks(s)));assert(Q.decide(s,0,Q.mobile(s)[0].i));
    const list=Q.suggestBreaks(s),p=list.find(x=>x.k===3);p.at=at;
    assert(Q.confirmBreaks(s,list));
    const replies=Q.responses(s);
    if(at===1320){
      assert(replies.shifts.some(a=>a.i===p.i));assert(!Q.order(s,{option:1,approved:true}));
      const moved=Q.moveBreak(s,p.i).game;assert(Q.order(moved,{option:0,agent:p.i}));reopen(moved);
    }else{
      assert(!replies.local);assert(!Q.moveBreak(s,p.i));assert(Q.order(s,{option:1,approved:true}));
    }
  }
});
test("Un retard peut être couvert à 0 € par un mobile qualifié, jamais deux fois",()=>{
  const rules=Q.defaults({});for(const j of [2,3])Object.assign(rules.jobs[j],{start:8,flex:true});
  let s=start({attendance:true},rules);
  const lines=Q.rollCall(s).lines,r=lines.find(x=>x.k===4);r.delay=30;
  const [i]=Q.delayCrew(s,0,r,lines);assert.equal(i,s.plan[0][6]);
  r.relay=s.plan[0][2];assert(!Q.confirmRoll(s,lines));r.relay=i;
  const before=Q.outcome(s).net;assert(Q.confirmRoll(s,lines));s=reopen(s);
  assert.equal(Q.outcome(s).net,before);assert.equal(Q.outcome(s).attendance.uncovered,0);
  assert(!Q.order(s,{option:0,agent:i}));assert.match(Q.fieldCrew(s).find(x=>x.i===i).reason,/08:30/);
  assert(!Q.borrowers(s).some(x=>x.i===i));
});
test("Février complet, incidents, reprises et frais autorisés uniquement en dernier recours",()=>{
  let s=start({visits:true,ssi:true,maintenance:true,attendance:true,pauseMode:true,video:true,extendedVideo:true},Q.defaults({}),"2027-02");
  while(!s.finish){
    if(!s.desk.active)assert(Q.launch(s,true));
    while(Q.dossier(s)||Q.nextCheckpoint(s)){
      if(Q.nextRoll(s)){
        const {lines}=Q.rollCall(s);
        for(const r of lines){
          if(r.delay<0||r.planned<0)r.who=Q.TEMP;
          if(r.delay>0)r.relay=Q.delayCrew(s,s.day,r,lines)[0]??true;
        }
        assert(Q.confirmRoll(s,lines));continue;
      }
      if(Q.nextBreak(s)){assert(Q.confirmBreaks(s,Q.suggestBreaks(s)));continue;}
      const m=Q.dossier(s);
      if(m.task==="ssi"){assert(!Q.responses(s));assert(Q.locate(s,m.area));}
      if(m.task==="dispatch"&&!m.step)assert(Q.pickCall(s,Q.dispatchPair(s).find(x=>x.urgent).code));
      const {allowed,local,solo,pair,pc,swaps,shifts}=Q.responses(s);
      if(!solo.length&&!pc.length&&!swaps.length&&shifts.length){s=Q.moveBreak(s,shifts[0].i).game;continue;}
      const swap=swaps[0],pick=pc[0]?{option:6,agent:pc[0].i}:swap?{option:0,agent:swap.lead.i,cover:swap.cover.i}:
        solo.length?{option:0,agent:solo[0].i}:pair.length>=2?{option:3,agent:pair[0].i,partner:pair[1].i}:
        {option:allowed.includes(1)?1:allowed[0]};
      if(local)assert.equal(Q.dossier(s).choices[pick.option].fee,0);
      assert(Q.order(s,{...pick,approved:!local}));
    }
    const result=Q.advance(s);assert(result);
    assert.equal(result.fees,result.records.reduce((n,r)=>n+Q.describe(r).choices[r.option].fee,0));s=reopen(s);
  }
  assert.equal(s.history.length,28);
});
test("Une intervention antérieure à la V41 conserve son barème et son coût",()=>{
  const s=start(),a=Q.responses(s).solo[0];
  assert(Q.order(s,{option:0,agent:a.i}));
  const current=Q.outcome(s).records[0];assert.equal(Q.describe(current).choices[0].quality,-1);
  delete s.desk.records[0].site;
  const old=reopen(s),event=Q.outcome(old).records[0];
  assert.equal(Q.describe(event).choices[0].quality,-6);
  assert.equal(Q.dossier(old,0).choices[0].quality,-6);assert.equal(Q.outcome(old).fees,0);
});
