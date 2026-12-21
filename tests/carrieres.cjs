"use strict";
const test=require("node:test"),A=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js"),P=require("../presentation/gestion/paie.js");
const M=require("../presentation/gestion/navigation-mois.js"),Archive=require("../presentation/gestion/sauvegarde.js");
const start=()=>Q.prepare(94,"2027-01",Q.defaults({}));
function reopen(game){
  const copy=Archive.read(JSON.stringify(Archive.capture({setup:false,game,day:game.day,tab:"desk"})));
  A(copy);return copy.game;
}
test("V47 · Anciennes parties, ancienneté et missions réellement clôturées",()=>{
  let s=start();A(Q.launch(s,true));
  const i=Q.responses(s).solo[0].i;
  A(Q.order(s,{option:0,agent:i}));A.equal(Q.career47(s,i).xp,0);
  A(!Q.careerAct47(s,i,"review",0));A(Q.advance(s));A(!s.hr47);
  s=reopen(s);
  const a=Q.career47(s,i);
  A.equal(a.tenure,1);A.equal(a.shifts,1);A.equal(a.missions,1);A.equal(a.xp,14);
  A.equal(a.skills.reduce((a,b)=>a+b),11);
  const g=Q.removalPreview(s,i).game;A(Q.advance(g));A(Q.reactivate(g,i,false));
  A.equal(Q.career47(reopen(g),i).tenure,1);
});
test("V47 · Module spécialisé, budget, disponibilité et distinction avec la fatigue",()=>{
  let s=start();const cash=s.cash,price=Q.price(s,2,2,0);
  A(!Q.careerAct47(s,0,"stage",0));A(!Q.careerAct47(s,2,"stage",9));
  A(!Q.careerAct47({...s,cash:0},2,"stage",0));
  A(Q.careerAct47(s,2,"stage",1));A(!Q.train(s,2));A(!Q.careerAct47(s,2,"stage",2));
  A.equal(s.cash,cash-Q.stageFee47);A.equal(s.spent,Q.stageFee47);
  A.equal(Q.mark(s,0,2),"F");A.equal(Q.career47(s,2).skills[1],0);
  A.equal(Q.price(s,2,2,0),price);
  const cancelled=Q.removalPreview(s,2).game;A(Q.valid(cancelled));
  A(!Q.career47(cancelled,2).current);
  s=reopen(s);A(Q.advance(s));
  A.equal(Q.career47(s,2).skills[1],30);A.equal(Q.career47(s,2).xp,15);
  A(!s.trained.includes(2));A(!Q.careerAct47(s,2,"stage",1));
  A(Q.train(s,2));A(Q.advance(s));A(s.trained.includes(2));A.equal(Q.price(s,2,2,0),price-6);
});
test("V47 · Entretien ciblé, moral temporaire, promotion et prime sans changement de qualification",()=>{
  let s=start();const wage=Q.wage(s,2),prefs=structuredClone(Q.agentPrefs(s,2));
  A(!Q.careerAct47(s,2,"lead"));A(Q.careerAct47(s,2,"review",2));
  A(!Q.careerAct47(s,2,"review",1));A(Q.careerAct47(s,0,"review",1));A(!Q.careerAct47(s,1,"review",2));
  A(Q.careerAct47(s,2,"stage",1));A.equal(Q.career47(s,2).boost,10);
  for(let n=0;n<4;n++)A(Q.advance(s));
  A.equal(Q.career47(s,2).skills[2],16);A.equal(Q.career47(s,2).boost,0);
  while(!Q.career47(s,2).eligible)A(Q.advance(s));
  const before=Q.forecast(s,s.day).payroll,old=Q.forecast(s,0).payroll;
  A(Q.careerAct47(s,2,"lead"));A(!Q.careerAct47(s,2,"lead"));s=reopen(s);
  A.equal(Q.wage(s,2),wage+Q.raise47);A.equal(Q.forecast(s,s.day).payroll,before+Q.raise47);
  A.equal(Q.forecast(s,0).payroll,old);A.deepEqual(Q.agentPrefs(s,2),prefs);
  A.equal(Q.career47(s,2).boost,5);
});
test("V47 · Arrêt maladie, remplacement qualifié ou vacation à pourvoir",()=>{
  let s=start();const snapshot=structuredClone(s);
  A(!Q.careerAct47(s,0,"sick",7));A(!Q.careerAct47(s,0,"sick",Q.TEMP));
  A.deepEqual(s,snapshot);const a=Q.standby(s,0)[0];A(a.peak<=48);
  A(Q.careerAct47(s,0,"sick",a.i));s=reopen(s);
  A.equal(Q.mark(s,0,0),"A");A.equal(s.plan[0][0],a.i);A.equal(s.cash,snapshot.cash);
  A(!Q.careerAct47(s,0,"sick",Q.EMPTY));A.deepEqual(s.plan.slice(1),snapshot.plan.slice(1));
  const g=start();g.calendar[0].absent=g.staff.filter(i=>!g.plan[0].includes(i));
  A.equal(Q.standby(g,0).length,0);A(Q.careerAct47(g,0,"sick",Q.EMPTY));
  A.equal(reopen(g).plan[0][0],Q.EMPTY);
});
test("V47 · Nouveau mois sans doublons, acquis conservés et mois précédent intact",()=>{
  const map=new Map(),storage={getItem:k=>map.get(k)??null,setItem:(k,v)=>map.set(k,v)};
  const s=start();A(Q.careerAct47(s,2,"review",2));A(Q.careerAct47(s,2,"stage",1));
  while(!Q.career47(s,2).eligible)A(Q.advance(s));
  A(Q.careerAct47(s,2,"lead"));const original=structuredClone(s);
  const next=M.switchTo(storage,Q,P,s,"2027-02").game;
  for(const field of ["skills","courses","tenure","lead","xp","shifts"])A.deepEqual(Q.career47(next,2)[field],Q.career47(s,2)[field]);
  A.equal(Q.wage(next,2),Q.wage(s,2));A(!Q.careerAct47(next,2,"stage",1));
  A.deepEqual(M.switchTo(storage,Q,P,next,s.month).game,original);
  A.deepEqual(M.switchTo(storage,Q,P,s,next.month).game,next);
});
test("V47 · Risque de départ réversible sans suppression automatique",()=>{
  const s=start(),i=0;
  for(let d=0;d<3;d++){
    if(!s.plan[d].includes(i))A(Q.assign(s,d,0,i));
    A(Q.advance(s));
  }
  A(Q.career47(s,i).risk);A(s.staff.includes(i));A(Q.removalPreview(s,i));
  A(Q.advance(s));A(!Q.career47(s,i).risk);
});
test("V47 · Les archives invalides sont refusées",()=>{
  for(const x of [{i:99,d:0,kind:"review",skill:1},{i:0,d:0,kind:"lead"},{i:0,d:0,kind:"stage",skill:0},{i:0,d:0,kind:"review",skill:4}]){
    const s=start();s.hr47=[x];A(!Q.valid(s));
  }
  const s=start();s.acquired47={0:{skills:[1,2,300]}};A(!Q.valid(s));
});
test("V47 · Les compétences départagent les mobiles sans contourner la réserve",()=>{
  const s=start();
  Object.assign(s.desk,{chief:true,double:true,radio:true,dual:true});
  s.freeBudget=true;A(Q.launch(s,true));A(Q.setReserve(s,[]));
  while(Q.dossier(s)?.task!=="dispatch")A(Q.decide(s,1));
  A.deepEqual(Q.responses(s).solo.map(a=>a.i),[10,11]);
  s.acquired47={11:{tenure:4,shifts:3,nights:3,missions:2,skills:[0,15,30],xp:53,courses:[2],lead:false}};
  A.deepEqual(Q.responses(s).solo.map(a=>a.i),[11,10]);
  A(Q.setReserve(s,[11]));A.deepEqual(Q.responses(reopen(s)).solo.map(a=>a.i),[10,11]);
});
