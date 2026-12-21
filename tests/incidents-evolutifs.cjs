"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js"),Archive=require("../presentation/gestion/sauvegarde.js");
const C=require("../presentation/gestion/centre.js")(Q);
function start(options={}){
  const s=Q.prepare(94,"2027-02",Q.defaults({}));s.freeBudget=true;
  Object.assign(s.desk,{incidents46:true,chief:true,dual:true,visits:true,ssi:true,video:true,extendedVideo:true,radio:true,maintenance:true,double:true},options);
  assert(Q.launch(s,true));return s;
}
function reopen(s){
  const file=Archive.capture({setup:false,game:s,day:s.day,tab:s.finish?"history":"desk"});
  const parsed=Archive.read(JSON.stringify(file));assert(parsed,"Sauvegarde J"+(s.day+1));return parsed.game;
}
function act(s,option){
  const l=Q.responses(s);
  if(option==null&&!l.allowed.length){
    if(l.swaps.length){
      const {lead,cover}=l.swaps[0];
      assert(Q.order(s,{option:0,agent:lead.i,cover:cover.i}));return;
    }
    assert(l.shifts.length,"Pas de décision disponible pour "+Q.dossier(s).title);
    const i=l.shifts[0].i;Object.assign(s,Q.moveBreak(s,i).game);
    assert(Q.order(s,{option:0,agent:i}));return;
  }
  option??=l.solo.length?0:l.pc.length?6:l.allowed.includes(2)?2:l.allowed[0];
  const a=option===6?l.pc:option===3?l.pair:l.solo;
  const agent=[0,3,6].includes(option)?a[0]?.i:null;
  assert(Q.order(s,{option,agent,partner:option===3?a[1]?.i:null,approved:true}),Q.dossier(s)?.title+" / "+option);
}
function first(s=start()){
  act(s);assert(Q.isIncident(Q.dossier(s)));return s;
}
test("Priorité explicite, modifiable avant départ seulement, sans déplacement de la chronologie",()=>{
  let s=first();assert.equal(Q.timeNow(s),1090);
  assert(!Q.order(s,{option:2}));assert(!Q.prioritizeIncident(s,3));
  assert(Q.prioritizeIncident(s,1));assert(Q.prioritizeIncident(s,0));s=reopen(s);
  assert.equal(Q.dossier(s).slot,0);act(s,0);assert(!Q.prioritizeIncident(s,1));
  assert.equal(Q.dossier(s).slot,1);assert.equal(Q.timeNow(s),1095);
  assert(!Q.responses(s).solo.some(x=>x.i===s.desk.records.at(-1).agent));
  assert(!Q.order(s,{option:1,approved:true}));s=reopen(s);act(s,0);
  assert.equal(Q.timeNow(s),1115);assert.equal(Q.dossier(s).level,0);
  assert.equal(Q.outcome(s).fees,0);assert.equal(Q.responses(s).solo.length,2);
});
test("Les ordres et le délai déterminent la charge du contrôle final",()=>{
  for(const [priority,a,b,level] of [[0,0,0,0],[0,3,2,0],[0,2,0,1],[0,0,2,1],[1,0,0,1],[1,0,2,2],[0,2,2,2]]){
    const s=first();assert(Q.prioritizeIncident(s,priority));act(s,a);act(s,b);
    const m=Q.dossier(reopen(s));assert.equal(m.step,2);assert.equal(m.level,level);
    assert.equal(m.duration,15+10*level);act(s,0);
    const records=Q.outcome(s).records,agent=records.at(-1).agent,end=1115+m.duration;
    assert.equal(C.teams(s,records,end-1).find(x=>x.i===agent).kind,"Mission");
    assert.equal(C.teams(s,records,end).find(x=>x.i===agent).kind,"Mobile");
  }
});
test("Les deux équipes sont mobilisées en même temps et le bilan radio ne fuit pas en avance",()=>{
  let s=first();assert(Q.prioritizeIncident(s,0));act(s,0);act(s,0);
  assert(Q.beginTransit(s,1095));s=reopen(s);
  const records=Q.outcome(s).records,now=Q.timeNow(s),team=C.teams(s,records,now);
  assert.equal(team.filter(x=>x.point).length,2);
  assert(!C.transmissions(s,records,null).some(x=>x.at>now||x.text.includes("stabilisée")));
  delete s.desk.transit;assert.match(C.transmissions(s,records,Q.dossier(s)).at(-1).text,/stabilisée/);
});
test("Rejet d’une priorité, d’un résultat ou d’une durée altérés dans une sauvegarde",()=>{
  const s=first();assert(Q.prioritizeIncident(s,1));act(s,0);
  const copy=structuredClone(s);copy.desk.first46=0;assert(!Q.valid(copy));
  while(Q.dossier(s)){
    const m=Q.dossier(s);if(m.task==="ssi")assert(Q.locate(s,m.area));act(s);
  }
  assert(Q.advance(s));assert(Q.valid(reopen(s)));
  for(const [key,value] of [["first",0],["level",9],["duration",1],["case46",5],["step",0]]){
    const g=structuredClone(s),last=g.history[0].records.filter(Q.isIncident).at(-1);last[key]=value;assert(!Q.valid(g),key);
  }
});
test("Campagne de février, six scénarios, pointages, pauses, SSI et suivis de nuit",()=>{
  let s=start({attendance:true,pauseMode:true});const cases=new Set(),tiles=new Set();
  for(let d=0;d<28;d++){
    if(d)assert(Q.launch(s,true));
    for(let i=0;i<40&&(Q.dossier(s)||Q.nextCheckpoint(s));i++){
      if(Q.nextRoll(s)){
        const p=Q.internalRelief(s);
        for(const r of p.lines){if(r.delay>0&&r.relay==null)r.relay=true;if(r.who==null)r.who=Q.TEMP;}
        assert(Q.confirmRoll(s,p.lines));continue;
      }
      if(Q.nextBreak(s)){assert(Q.confirmBreaks(s,Q.suggestBreaks(s)));continue;}
      const m=Q.dossier(s);
      if(m.task==="ssi")assert(Q.locate(s,m.area));
      if(Q.isIncident(m)){
        if(!m.step)assert(Q.prioritizeIncident(s,d%3===0?0:1));
        const active=Q.dossier(s);cases.add(active.case46);tiles.add(Q.sceneFor(active));
      }
      act(s);
    }
    const items=Q.outcome(s).records.filter(Q.isIncident);
    assert.equal(items.length,Q.incidentDay(d)?3:0);
    for(const r of items)assert.equal(Q.describe(r).duration,r.duration);
    assert(Q.advance(s));assert.equal(s.desk.first46,undefined);
    assert(Q.valid(s),"J"+(d+1));if(d%7===6)s=reopen(s);
  }
  assert.equal(cases.size,6);assert(tiles.size>=13);assert.equal(s.history.length,28);
});
test("Désactivation et sauvegardes V45 sans insertion rétroactive",()=>{
  for(const legacy of [false,true]){
    let s=start({incidents46:false});
    if(legacy)delete s.desk.incidents46;
    s=reopen(s);assert(!Q.schedule(s).some(Q.isIncident));
    assert(!Q.prioritizeIncident(s,0));assert.equal(Q.dossier(s).time,"08:15");
  }
});
