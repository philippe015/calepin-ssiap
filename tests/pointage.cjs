"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js"),Archive=require("../presentation/gestion/sauvegarde.js");
function start(month="2027-02",rules=Q.defaults({})){
 const s=Q.prepare(94,month,rules);
 Object.assign(s.desk,{chief:true,double:true,attendance:true});
 assert(Q.launch(s,true));
 return s;
}
function reopen(g){
 const data=Archive.capture({setup:false,game:g,day:g.day,tab:"desk"});
 const parsed=Archive.read(JSON.stringify(data));
 assert(parsed);return parsed.game;
}
function night(){
 const s=start();
 assert(Q.confirmRoll(s,Q.rollCall(s).lines));
 assert(Q.decide(s,2));assert.equal(Q.nextRoll(s).period,1);
 return s;
}
test("L’appel précède les interventions, sans effet sur une partie V28",()=>{
 const s=start(),before=JSON.stringify(s);
 assert.equal(Q.nextRoll(s).at,345);
 assert(!Q.decide(s,1));assert(!Q.advance(s));assert.equal(JSON.stringify(s),before);
 delete s.desk.attendance;assert.equal(Q.nextRoll(s),null);
 assert(Q.decide(s,1));assert.equal(Q.dossier(reopen(s)).time,"21:40");
});
test("Remplacement sans double affectation, avec conservation du planning suivant",()=>{
 const s=start(),lines=Q.rollCall(s).lines,from=lines.find(r=>r.k===4),other=lines.find(r=>r.k===6);
 const saved=structuredClone(s),i=Q.standby(s,from.k)[0].i;
 from.delay=-1;from.who=lines[0].planned;assert(!Q.confirmRoll(s,lines));
 from.who=i;other.delay=-1;other.who=i;assert(!Q.confirmRoll(s,lines));
 assert.deepEqual(s,saved);
 other.who=Q.TEMP;const preview=Q.rollPreview(s,lines);
 assert(preview);assert.deepEqual(s,saved);assert.equal(preview.costs.temp,Q.fees[2]);
 assert(Q.confirmRoll(s,lines));assert.deepEqual(s.plan.slice(1),saved.plan.slice(1));
 assert.equal(Q.mark(s,0,from.planned),"A");assert.equal(s.plan[0][4],i);
 assert.equal(s.plan[0][6],Q.TEMP);assert(!Q.confirmRoll(s,lines));assert(Q.valid(reopen(s)));
});
test("Renfort, poste vacant et pénalité comptés une seule fois",()=>{
 const s=start(),lines=Q.rollCall(s).lines,r=lines.find(r=>r.k===4);
 const base=Q.outcome(s);
 r.delay=-1;r.who=Q.TEMP;
 const temp=Q.rollPreview(s,lines);assert.equal(temp.f.net,base.net-Q.fees[2]);
 r.who=Q.EMPTY;const vacant=Q.rollPreview(s,lines);
 assert.equal(vacant.f.net,base.net-190);assert.equal(vacant.costs.uncovered,720);
 assert.equal(vacant.f.client,base.client-3);assert.equal(vacant.f.hits,base.hits-1);
 assert(Q.confirmRoll(s,lines));assert(Q.valid(reopen(s)));
});
test("Retard signalé, choix en attente, relais payant ou perte de couverture",()=>{
 const s=night(),lines=Q.rollCall(s).lines,r=lines.find(r=>r.signal);
 assert.equal(r.delay,30);assert(!Q.confirmRoll(s,lines));assert(!Q.decide(s,1));
 const base=Q.outcome(s);
 r.relay=false;const gap=Q.rollPreview(s,lines);
 assert.equal(gap.costs.uncovered,30);assert.equal(gap.f.client,base.client-1);
 assert.equal(gap.f.net,base.net-60);
 r.relay=true;s.desk.rollDraft=lines;const g=reopen(s);
 assert(Q.confirmRoll(g,Q.rollCall(g).lines));assert.equal(g.desk.rollDraft,undefined);
 assert.equal(Q.outcome(g).net,base.net-75);assert.equal(Q.outcome(g).attendance.uncovered,0);
 assert.equal(Q.dossier(g).time,"21:40");assert(Q.valid(g));
});
test("L’agent en retard ne part pas en intervention avant son arrivée",()=>{
 const rules=Q.defaults({});Object.assign(rules.jobs[1],{from:21,flex:true});
 const s=start("2027-02",rules);
 assert(Q.confirmRoll(s,Q.rollCall(s).lines));assert(Q.decide(s,2));
 const h=Q.rollCall(s),r=h.lines.find(x=>x.k===3);
 h.lines.find(x=>x.signal).relay=true;
 assert.equal(r.signal,0);
 r.delay=60;r.relay=false;
 assert(Q.confirmRoll(s,h.lines));
 assert.equal(Q.dossier(s).time,"21:40");
 assert.match(Q.mobile(s).find(x=>x.i===r.planned).reason,/22:00/);
 assert(!Q.decide(s,0,r.planned));
 assert(Q.decide(s,1));
 assert.equal(Q.dossier(s).time,"22:10");
 assert(Q.mobile(s).find(x=>x.i===r.planned).ready);
 assert(Q.decide(s,0,r.planned));assert(Q.valid(reopen(s)));
});
test("Les rappels respectent 48 h, les repos, les qualifications et les CP",()=>{
 const s=start(),i=12,k=4;
 const available=()=>Q.standby(s,k).some(x=>x.i===i);
 s.plan.forEach(row=>{const a=row.indexOf(i);if(a>=0)row[a]=Q.EMPTY});
 for(const d of [1,3,5])s.plan[d][k]=i;
 assert.equal(Q.standby(s,k).find(x=>x.i===i).peak,48);
 s.plan[6][k]=i;assert(!available());s.plan[6][k]=Q.EMPTY;
 assert(!Q.standby(s,0).some(x=>x.i===i));
 s.calendar[0].rest.push(i);assert(!available());s.calendar[0].rest=[];
 s.agentPrefs={...s.agentPrefs,[i]:[{from:0,prefs:{...Q.agentPrefs(s,i),paidLeave:[{start:"2027-02-01",end:"2027-02-02"}]}}]};
 assert(!available());
});
test("Feuilles altérées refusées et confirmation unique après rechargement",()=>{
 const s=night(),copy=structuredClone(s);
 copy.desk.sheets[0].lines[0].who=Q.TEMP;assert(!Q.valid(copy));
 const g=structuredClone(s);g.desk.sheets[0].lines.pop();assert(!Q.valid(g));
 const h=structuredClone(s);h.desk.sheets[0].at=0;assert(!Q.valid(h));
 const lines=Q.rollCall(s).lines;lines.find(x=>x.signal).relay=true;
 assert(Q.confirmRoll(s,lines));assert(!Q.confirmRoll(reopen(s),lines));
});
test("Campagne complète de 31 jours avec double pointage et vérification de la trésorerie",()=>{
 let s=start("2027-12");s.freeBudget=true;
 while(!s.finish){
  if(!s.desk.active)assert(Q.launch(s,true));
  while(Q.nextRoll(s)||Q.dossier(s)){
   if(Q.nextRoll(s)){
    const h=Q.rollCall(s);
    for(const r of h.lines){
     if(r.delay<0)r.who=Q.standby(s,r.k)[0]?.i??Q.TEMP;
     if(r.delay>0)r.relay=true;
    }
    assert(Q.confirmRoll(s,h.lines));s=reopen(s);
   }else assert(Q.decide(s,1));
  }
  const f=Q.advance(s);assert(f);assert.equal(f.sheets.length,2);
  assert.equal(f.net,f.income-f.penalty-f.payroll-f.premiums-f.temp-150-f.overtime-f.fees-f.attendance.relay-f.attendance.penalty);
  assert(Q.valid(s));
 }
 assert.equal(s.history.length,31);
 assert.equal(s.cash,4500+s.history.reduce((sum,h)=>sum+h.net-h.spent,0));
});
test("Un rappel de nuit exclut un repos trop court et tient compte du passage au lundi",()=>{
 const s=start();
 const i=12,k=5;
 s.plan.forEach(row=>{const a=row.indexOf(i);if(a>=0)row[a]=Q.EMPTY});
 const can=()=>Q.standby(s,k).some(x=>x.i===i);
 assert(can());
 s.plan[1][4]=i;assert(!can());
 s.plan[1][4]=Q.EMPTY;
 s.day=6;
 // La nuit du dimanche ajoute six heures à chaque semaine.
 for(const d of [0,2,4,8,10,12])s.plan[d][4]=i;
 assert.equal(Q.standby(s,k).find(x=>x.i===i).peak,42);
 s.plan[13][4]=i;assert(!can());
});
test("Aucune feuille pour une vacation fermée",()=>{
 const rules=Q.defaults({});
 for(const x of rules.jobs)x.crew=[Q.counts(x,0),[0,0,0]];
 assert(Q.rulesOK(rules));
 const s=start("2027-02",rules);
 const h=Q.rollCall(s);assert.equal(h.period,0);assert(Q.confirmRoll(s,h.lines));
 while(Q.dossier(s))assert(Q.decide(s,1));
 assert.equal(Q.nextRoll(s),null);
 assert.equal(Q.advance(s).sheets.length,1);
});
