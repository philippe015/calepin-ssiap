"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js"),Archive=require("../presentation/gestion/sauvegarde.js");
function start(extra={},rules=Q.defaults({})){
 const s=Q.prepare(94,"2027-01",rules);
 Object.assign(s.desk,{chief:true,double:true,attendance:true,pauseMode:true},extra);
 assert(Q.launch(s,true));
 return s;
}
function reopen(s){
 const data=Archive.capture({setup:false,game:s,day:s.day,tab:"desk"});
 return Archive.read(JSON.stringify(data)).game;
}
function call(s){
 const h=Q.rollCall(s);
 for(const r of h.lines)if(r.delay>0)r.relay=true;
 assert(Q.confirmRoll(s,h.lines));
}
function night(){
 const s=start();
 call(s);assert(Q.confirmBreaks(s,Q.suggestBreaks(s)));
 assert(Q.decide(s,2));call(s);
 assert.equal(Q.nextBreak(s).period,1);
 return s;
}
test("Pointage puis pauses avant mission, compatibilité V29",()=>{
 const s=start();assert(!Q.nextBreak(s));call(s);
 assert.equal(Q.nextBreak(s).period,0);assert(!Q.decide(s,1));assert(!Q.advance(s));
 delete s.desk.pauseMode;const old=reopen(s);
 assert(!Q.nextCheckpoint(old));assert(Q.decide(old,1));assert.equal(Q.outcome(old).relief,0);
});
test("Aucun double emploi, trou de couverture ou relève non qualifiée",()=>{
 const s=start({attendance:false}),list=Q.suggestBreaks(s),copy=structuredClone(s);
 const fixed=list.find(p=>p.by>=0),other=list.find(p=>p.i===fixed.by),pc=list.find(p=>p.k===0);
 assert.equal(pc.by,Q.TEMP);
 const invalid=(k,mod)=>assert(!Q.confirmBreaks(s,list.map(p=>p.k===k?{...p,...mod}:p)));
 invalid(pc.k,{by:other.i});invalid(fixed.k,{by:fixed.i});invalid(fixed.k,{by:Q.EMPTY});
 invalid(other.k,{at:fixed.at});invalid(other.k,{at:fixed.at+15});invalid(pc.k,{at:121});
 assert(!Q.confirmBreaks(s,list.slice(1)));assert(!Q.confirmBreaks(s,list.concat(pc)));
 assert.deepEqual(s,copy);
 other.at=fixed.at+30;assert(Q.confirmBreaks(s,list));assert(!Q.confirmBreaks(s,list));
});
test("Brouillon de nuit, sauvegarde et report après une ronde de 45 min",()=>{
 let s=night();s.desk.breakDraft=Q.suggestBreaks(s);
 const p=s.desk.breakDraft.find(p=>p.k===3);p.at=1320;
 s=reopen(s);assert.deepEqual(s.desk.breakDraft.find(p=>p.k===3),p);
 assert(Q.confirmBreaks(s,s.desk.breakDraft));assert(!s.desk.breakDraft);
 assert.equal(Q.dossier(s).time,"21:40");assert(!Q.decide(s,0,p.i));
 const before=JSON.stringify(s),change=Q.moveBreak(s,p.i);
 assert.equal(JSON.stringify(s),before);
 assert.equal(change.moves[0].updated.at,1350);
 assert.equal(Q.outcome(s).relief,Q.outcome(change.game).relief);
 assert(Q.decide(change.game,0,p.i));assert(Q.valid(reopen(change.game)));
});
test("Une pause commencée ne peut être interrompue",()=>{
 const s=night(),list=Q.suggestBreaks(s),p=list.find(p=>p.k===3);
 p.at=1290;assert(Q.confirmBreaks(s,list));
 assert(!Q.moveBreak(s,p.i));assert(!Q.decide(s,0,p.i));
});
test("Énergie au retour de pause, coût déduit une seule fois et rapport conservé",()=>{
 const s=night(),lines=Q.suggestBreaks(s),p=lines.find(p=>p.k===3);
 const old=Q.outcome(s),preview=Q.breakPreview(s,lines);
 assert.equal(old.net-preview.f.net,Q.reliefFee);assert.equal(Q.outcome(s).net,old.net);
 p.at=1290;assert(Q.confirmBreaks(s,lines));
 const energy=()=>Q.fieldCrew(s).find(x=>x.i===p.i).left;
 const before=energy();assert(Q.decide(s,1));assert.equal(energy(),before+Q.restGain);
 while(Q.dossier(s))assert(Q.decide(s,1));
 const cash=s.cash,f=Q.advance(s);
 assert.equal(f.relief,90);assert.equal(f.pauses.length,10);
 assert.equal(s.cash,cash+f.net);assert.equal(s.energy[p.i],before+Q.restGain);
 assert(!s.desk.pauses);assert.deepEqual(reopen(s).history[0].pauses,f.pauses);
});
test("Vacations courtes et périodes fermées sans pause automatique",()=>{
 const rules=Q.defaults({});
 for(const j of rules.jobs){j.crew=[Q.counts(j,0),[0,0,0]];j.start=8;j.stop=12;}
 const s=start({attendance:false},rules);
 while(Q.dossier(s))assert(Q.decide(s,1));
 assert.equal(Q.nextBreak(s),null);assert.equal(Q.advance(s).pauses.length,0);
});
test("Les agents extérieurs prévus au pointage ne comptent pas deux fois",()=>{
 const s=start(),h=Q.rollCall(s);
 h.lines[0].delay=-1;h.lines[0].who=Q.TEMP;
 assert(Q.confirmRoll(s,h.lines));const lines=Q.suggestBreaks(s);
 assert(!lines.some(p=>p.k===h.lines[0].k));assert(Q.confirmBreaks(s,lines));
 assert.equal(Q.outcome(s).relief,0);
});
