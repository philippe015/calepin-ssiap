"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js"),C=require("../presentation/gestion/centre.js")(Q);
const Archive=require("../presentation/gestion/sauvegarde.js");
function start(extra={},rules=Q.defaults({})){
  const s=Q.prepare(94,"2027-01",rules);
  Object.assign(s.desk,{chief:true,radio:true,dual:true,visits:true,maintenance:true,video:true,extendedVideo:true},extra);
  assert(Q.launch(s,true));return s;
}
function reach(s,task){
  while(Q.dossier(s)?.task!==task)assert(Q.decide(s,1));
  return Q.dossier(s);
}
function reopen(s){
  const copy=Archive.read(JSON.stringify(Archive.capture({setup:false,game:s,day:s.day,tab:"desk"})));
  assert(copy);return copy.game;
}
const team=(s,now)=>C.teams(s,Q.outcome(s).records,now,s.desk.transit==null?Q.dossier(s):null);
const radio=s=>C.transmissions(s,Q.outcome(s).records,s.desk.transit==null?Q.dossier(s):null);
const monitor=s=>C.monitor(Q.videoWall(s),s.day);
test("La carte bascule à la prise de service et garde les réservistes de chaque équipe",()=>{
  const s=start(),before=structuredClone(s);
  assert.equal(team(s,345).length,0);
  assert.deepEqual(team(s,1079).map(a=>a.i),[0,3,7,9,5]);
  assert.deepEqual(team(s,1080).map(a=>a.i),[1,4,8,10,11]);
  assert.equal(team(s,1510).find(a=>a.reserve).i,11);
  assert.equal(team(s,1800).length,0);assert.deepEqual(s,before);
});
test("Postes à plusieurs titulaires, secteurs identiques et matricules distincts",()=>{
  const rules=Q.defaults({});rules.jobs[3].crew=[[0,0,2],[0,0,1]];
  const s=start({},rules),group=team(s,600).filter(a=>a.code==="J4");
  assert.equal(group.length,2);assert.notEqual(group[0].i,group[1].i);assert.equal(group[0].area,group[1].area);
});
test("La carte exclut un retardataire et affiche son relais pendant la durée exacte",()=>{
  const s=start({attendance:true}),lines=Q.rollCall(s).lines;
  const r=lines.find(x=>x.k===4);r.delay=30;r.relay=9;
  assert(Q.confirmRoll(s,lines));
  assert(!team(s,389).some(x=>x.i===7));
  const a=team(s,389).find(x=>x.i===9);
  assert.equal(a.kind,"Relève");assert.equal(a.area,10);assert.equal(a.until,390);
  assert(team(s,390).some(x=>x.i===7));assert.equal(team(s,390).find(x=>x.i===9).kind,"Mobile");
});
test("Pause et relève de poste fixe ne comptent pas parmi les mobiles libres",()=>{
  const s=start({pauseMode:true}),lines=Q.suggestBreaks(s),p=lines.find(x=>x.k===4);
  assert(Q.confirmBreaks(s,lines));const units=team(s,p.at);
  assert.equal(units.find(a=>a.i===p.i).kind,"Pause");
  assert.equal(units.find(a=>a.i===p.by).kind,"Relève");
  assert.equal(units.find(a=>a.i===p.by).area,10);
  assert.equal(team(s,p.at+30).find(a=>a.i===p.i).kind,"Fixe");
});
test("Le binôme suit le même trajet et la relève reste au poste",()=>{
  for(const swap of [true,false]){
    const s=start();reach(s,"entry");
    const options=Q.responses(s),{lead,cover}=options.swaps[0];
    const order=swap?{option:0,agent:lead.i,cover:cover.i}:{option:3,agent:options.pair[0].i,partner:options.pair[1].i};
    assert(Q.order(s,order));const units=team(s,1177),a=units.find(x=>x.i===order.agent),b=units.find(x=>x.i===(order.partner??order.cover));
    assert(a.point);assert.equal(a.kind,"Mission");
    if(swap){assert.equal(b.area,10);assert.equal(b.kind,"Relève");assert.equal(b.point,null);}
    else assert.deepEqual(b.point,a.point);
    assert(!team(s,a.until).some(x=>x.point));
  }
});
test("La radio ne révèle ni le résultat ni les pointages pendant une perte de contact",()=>{
  const s=start();reach(s,"round");const i=Q.responses(s).solo[0].i;
  assert(Q.order(s,{option:0,agent:i}));assert.equal(Q.dossier(s).task,"radio");
  const a=team(s,Q.timeNow(s)).find(x=>x.i===i);assert.equal(a.kind,"Contact perdu");
  assert(Q.decide(s,2));assert.equal(Q.dossier(s).task,"support");
  assert.deepEqual(team(s,Q.timeNow(s)).find(x=>x.i===i).point,a.point);
  assert(!radio(s).some(l=>l.text.includes("Point 2")||l.text.includes("rétabli")));
  assert(Q.decide(s,1));assert(radio(s).some(l=>l.text.includes("rétabli")));
  assert(!radio(s).some(l=>l.text.includes("Point 2")));
  assert.deepEqual(radio(s),radio(reopen(s)));
});
test("Caméra après minuit, aucune vue anticipée, reprise en trajet et retour différé",()=>{
  let s=start();assert.equal(monitor(s),null);
  const m=reach(s,"camera"),at=Q.timeNow(s);
  assert(at>=1440);assert.equal(C.frames(monitor(s).x).length,2);
  assert(Q.order(s,{option:0,agent:Q.responses(s).solo[0].i,sighting:1}));
  assert(Q.beginTransit(s,at));s=reopen(s);
  const x=monitor(s).x;assert.equal(x.state,"sent");assert.equal(C.frames(x).length,2);
  assert(!radio(s).some(a=>a.at>at));assert.equal(x.arrival,at+m.duration);
  delete s.desk.transit;assert.equal(monitor(s).x.state,"report");
  assert.equal(C.frames(monitor(s).x).at(-1).task,"field");assert.equal(radio(s).at(-1).text,Q.dossier(s).call);
  assert(Q.decide(s,2));assert.equal(monitor(s).x.state,"pending");
  while(Q.dossier(s))assert(Q.decide(s,1));
  assert(Q.advance(s));assert(Q.launch(s,true));reach(s,"inspection");
  assert.equal(C.frames(monitor(s).x).length,3);assert(Q.decide(s,1));
  assert.equal(C.frames(monitor(s).x).at(-1).task,"inspection");
});
test("La vidéo se clôture à la fin du contrôle même entre deux décisions",()=>{
  const s=start();reach(s,"camera");assert(Q.decide(s,1));
  const now=Q.timeNow(s);assert(Q.decide(s,0,Q.responses(s).solo[0].i));
  assert(Q.beginTransit(s,now));
  const x=monitor(s).x;
  assert.equal(C.videoProgress(x,now).remaining,20);
  assert.equal(C.videoProgress(x,now+19).state,"checking");
  assert.equal(C.videoProgress(x,now+20).state,"closed");
  assert.equal(C.videoProgress(x,now+100).remaining,undefined);
});
