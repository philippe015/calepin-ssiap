"use strict";
const test=require("node:test"),A=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js"),Archive=require("../presentation/gestion/sauvegarde.js");
function start(month="2027-02"){
  const s=Q.prepare(94,month,Q.defaults({}));s.freeBudget=true;return s;
}
function reopen(game){
  const copy=Archive.read(JSON.stringify(Archive.capture({setup:false,game,day:game.day,tab:game.finish?"history":"desk"})));
  A(copy,"Reprise J"+(game.day+1));return copy.game;
}
function act(s,option){
  const l=Q.responses(s);
  if(option==null&&!l.allowed.length){
    if(l.swaps.length){
      const {lead,cover}=l.swaps[0];
      A(Q.order(s,{option:0,agent:lead.i,cover:cover.i}));return;
    }
    A(l.shifts.length,"Pas de décision disponible pour "+Q.dossier(s).title);
    const i=l.shifts[0].i;Object.assign(s,Q.moveBreak(s,i).game);
    A(Q.order(s,{option:0,agent:i}));return;
  }
  option??=l.solo.length?0:l.pc.length?6:l.allowed.includes(2)?2:l.allowed[0];
  const a=option===6?l.pc:option===3?l.pair:l.solo;
  const agent=[0,3,6].includes(option)?a[0]?.i:null;
  A(Q.order(s,{option,agent,partner:option===3?a[1]?.i:null,approved:true}),Q.dossier(s)?.title+" / "+option);
}
function finish(s){
  for(let i=0;i<48&&(Q.dossier(s)||Q.nextCheckpoint(s));i++){
    if(Q.nextRoll(s)){
      const p=Q.internalRelief(s);
      for(const r of p.lines){if(r.delay>0&&r.relay==null)r.relay=true;if(r.who==null)r.who=Q.TEMP;}
      A(Q.confirmRoll(s,p.lines));continue;
    }
    if(Q.nextBreak(s)){A(Q.confirmBreaks(s,Q.suggestBreaks(s)));continue;}
    const m=Q.dossier(s);
    if(m.task==="ssi")A(Q.locate(s,m.area));
    if(Q.isIncident(m)&&!m.step)A(Q.prioritizeIncident(s,0));
    if(m.task==="dispatch"&&!m.step)A(Q.pickCall(s,m.code));
    act(s);
  }
  const f=Q.outcome(s),cash=s.cash;
  A(Q.advance(s));A.equal(s.cash,cash+f.net);A(Q.valid(s),"Fin J"+s.history.length);
  return f;
}
test("Février 2027 · réunions, renforts, appels, pauses, audits et dernière relève",()=>{
  let s=start(),meetings=0,audits=0,orders=0;
  Object.assign(s.desk,{attendance:true,pauseMode:true,incidents46:true,chief:true,dual:true,visits:true,ssi:true,video:true,extendedVideo:true,radio:true,maintenance:true,double:true});
  for(let d=0;d<28;d++){
    const p=Q.commercial48(s,true);
    if(p.meeting)meetings++;
    if(p.options.length)orders++;
    s=Q.sign48(s,true,1,p.options[0]?.i??null);A(s);s=reopen(s);
    const f=finish(s);if(f.audit48)audits++;s=reopen(s);
  }
  A.equal(meetings,4);A.equal(audits,4);A(orders>0);A.equal(s.history.length,28);A(s.finish);
});
test("Devis sans effet de bord, tarif sans double facturation, retour au planning initial",()=>{
  const s=start(),before=structuredClone(s),p=Q.commercial48(s,true),i=p.options[0].i;
  A.equal(p.request.role,2);A.equal(p.request.k%2,1);
  const g=Q.sign48(s,true,2,i),base=Q.sign48(s,true,0);
  A.deepEqual(s,before);A(!Q.sign48(g,true,0));A(!Q.sign48(s,true,1,s.plan[0][0]));
  const f=Q.forecast(g,0),b=Q.forecast(base,0);A.equal(f.income-b.income,150+p.request.price);
  A.equal(f.count,b.count+1);A.equal(g.plan[0][p.request.slot],i);
  A.equal(Q.totals(g,i).hours-Q.totals(s,i).hours,12);A(p.options.every(a=>a.peak<=48));
  A.deepEqual(g.plan[1],s.plan[1]);A.equal(g.rules.jobs[3].crew,undefined);
  finish(g);A.equal(Q.forecast(g,0).income,f.income);
  A.equal(Q.mark(g,0,i),"N");A.equal(Q.settings(g,1).jobs[3].crew,undefined);
  A.equal(Q.period48(g).meeting,false);A(!Q.sign48(g,true,1));
  A(Q.sign48(g,true,2));A(Q.valid(reopen(g)));
});
test("Poste mixte · retenir le grade du siège supplémentaire et conserver les affectations",()=>{
  const rules=Q.defaults({});rules.jobs[3].crew=[[0,0,1],[0,1,1]];
  const s=Q.prepare(94,"2027-01",rules),p=Q.commercial48(s,true);
  A.equal(p.request.role,2);A.equal(Q.grade(p.request.k,s),1);A(p.options.length);
  for(const a of p.options){
    const g=Q.sign48(s,true,1,a.i);A(Q.valid(g));A.equal(Q.grade(p.request.slot,g),2);
    A(Q.agentPrefs(s,a.i).qualifications.includes(2));A.deepEqual(g.plan[0].slice(0,s.plan[0].length),p.plan[0]);
  }
});
test("Planning manuel incomplet et aucun mobile disponible · aucune dépense imposée",()=>{
  const s=start();s.plan[0][4]=Q.EMPTY;
  A.equal(Q.commercial48(s,false).options.length,0);
  const g=Q.sign48(s,false,2);A.equal(Q.forecast(g,0).sale48.rate,-180);A.equal(Q.forecast(g,0).temp,0);
  const t=start();t.calendar[0].absent=t.staff.filter(i=>!t.plan[0].includes(i));
  A.equal(Q.commercial48(t,true).options.length,0);A(!Q.sign48(t,true,0,t.calendar[0].absent[0]));
  A.equal(Q.forecast(Q.sign48(t,true,0),0).sale48.bill,0);
});
test("Le pointage modifie le montant et la confiance quand le renfort n’est plus interne",()=>{
  const s=start(),p=Q.commercial48(s,true),i=p.options[0].i;
  const g=Q.sign48(s,true,2,i);
  g.plan[0][p.request.slot]=Q.TEMP;
  const f=Q.outcome(g);
  A.equal(f.sale48.bill,0);A.equal(f.sale48.rate,-180);A.equal(f.sale48.trust,-5);
  A.equal(f.temp,Q.fees[2]);A.equal(f.client,75);
});
test("Contrat classique conservé, activation en cours de mois et échéances sur 28 à 31 jours",()=>{
  for(const month of ["2027-02","2028-02","2027-04","2027-01"]){
    let s=start(month);A(Q.launch(s,true));A(!finish(s).sale48);
    s=reopen(s);A(Q.period48(s).meeting);
    const audits=[];
    while(!s.finish){
      const p=Q.period48(s);s=Q.sign48(s,true,0);const f=finish(s);
      if(f.audit48)audits.push(p.to+1);
    }
    A.deepEqual(audits,[7,14,21,s.plan.length]);A.equal(s.finish,"Contrat renouvelé");reopen(s);
  }
});
test("Audit final insuffisant malgré des indicateurs de qualité élevés et contrôle des archives",()=>{
  let s=start();
  while(!s.finish){
    const d=s.day;
    if(d>=21){
      s.plan[d][2]=Q.EMPTY;
      s.plan[d][3]=Q.TEMP;
      s.ratings=[100,100];s.desk.client=100;
    }
    s=Q.sign48(s,false,2);finish(s);
  }
  const last=s.history.at(-1);A(last.audit48.score<3);A.equal(last.audit48.amount,-120);
  A(s.ratings.every(n=>n>=75)&&s.desk.client>=70);A.equal(s.finish,"Contrat non renouvelé");reopen(s);
  for(const [key,value] of [["score",4],["coverage",100],["amount",180]]){
    const g=structuredClone(s);g.history.at(-1).audit48[key]=value;A(!Q.valid(g));
  }
  const t=Q.sign48(start(),true,1);t.desk.deal48.extra=999;A(!Q.valid(t));
  const g=structuredClone(s);g.history[2].sale48.level=1;A(!Q.valid(g));
});
