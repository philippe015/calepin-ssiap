"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js"),E=require("../presentation/gestion/effectifs.js");
const Nav=require("../presentation/gestion/navigation-mois.js");
const Archive=require("../presentation/gestion/sauvegarde.js");
function game(active=false){
  const s=Q.prepare(94,"2027-02",Q.defaults({}));
  Object.assign(s.desk,{chief:true,double:true,dual:true,visits:true});
  if(active)assert(Q.launch(s,true));
  return s;
}
const p={name:"Alex Dupré",grade:2,availability:"night",aps:false,quota:100};
function reload(s){
  const map=new Map(),storage={getItem:k=>map.get(k)??null,setItem:(k,v)=>map.set(k,v)};
  Nav.save(storage,s);
  const loaded=Nav.get(storage,Q,s.month);
  assert.deepEqual(JSON.parse(map.get(Nav.key)),loaded);
  return Archive.read(JSON.stringify(Archive.capture({setup:false,game:loaded,day:loaded.day,tab:"desk"}))).game;
}
for(const active of [false,true])test("Simulation puis confirmation unique, sauvegarde et reprise "+(active?"en service":"avant le départ"),()=>{
  const s=game(active),before=structuredClone(s),trial=E.trial(s,p);
  assert.deepEqual(s,before);
  const {game:next,i}=E.recruitment(s,{...p,options:Q.defaultPrefs(2,false,"night")});
  assert.deepEqual(s,before);assert.equal(next.cash,s.cash-trial.fee);
  assert.equal(next.staff.length,s.staff.length+1);
  assert.equal(next.joined[i],next.day+Number(active));
  if(active)assert.deepEqual(next.plan[0],s.plan[0]);
  const saved=reload(next),record=E.roster(saved)[0];
  assert.equal(record.name,p.name);assert.equal(record.i,i);
  assert.deepEqual(record.totals,trial.totals);assert.deepEqual(record.duties,trial.duties);
  assert(record.next&&record.next.d>=Number(active));assert(record.duties.every(x=>x.k%2===1));
  assert.deepEqual(E.assessment(saved).vacancies,trial.vacancies);
  assert.equal(E.assessment(saved).extra,trial.extra);
  assert.equal(E.assessment(saved).net-trial.fee,trial.net);
  const after=structuredClone(saved);
  E.roster(saved);E.baseline(saved);E.trial(saved,p);
  assert.deepEqual(saved,after);
});
test("Reprise d’une fiche V42, homonyme et absence de double facturation",()=>{
  const s=game(),i=Q.addAgent(s,p);
  const saved=reload(s),before=structuredClone(saved);
  assert.equal(E.roster(saved)[0].i,i);
  assert.equal(E.sameName(saved,"  ALEX  DUPRÉ "),i);
  assert.equal(E.recruitment(saved,{...p,name:"alex dupré"}),null);
  assert.deepEqual(saved,before);
  const other=E.recruitment(saved,p,{homonym:true});
  assert.notEqual(other.i,i);assert.equal(E.roster(other.game).filter(x=>x.name===p.name).length,2);
});
test("Agent inscrit sans répartition et budget classique insuffisant",()=>{
  const s=game(),{game:next,i}=E.recruitment(s,p,{redistribute:false});
  assert.deepEqual(s.plan,next.plan);
  const x=E.roster(reload(next)).find(a=>a.i===i);
  assert.equal(x.totals.hours,0);assert.equal(x.next,undefined);
  s.cash=1;s.freeBudget=false;
  assert(E.trial(s,p));assert.equal(E.recruitment(s,p),null);assert.equal(s.cash,1);
});
