"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js");
const Archive=require("../presentation/gestion/sauvegarde.js");
function reopen(game){
  const data=Archive.capture({setup:false,game,day:game.day,tab:"desk"});
  const parsed=Archive.read(JSON.stringify(data));
  assert(parsed);
  return parsed.game;
}
test("Sauvegarde classique en cours, passage au quart renforcé et retour",()=>{
  let s=Q.prepare(45,"2027-03",Q.defaults({}));
  Q.launch(s,true);
  s=reopen(s);
  Q.decide(s,1);
  assert(!Q.dossier(s));
  Q.advance(s);
  s.desk.double=true;
  Q.launch(s,true);
  Q.decide(s,1);
  s=reopen(s);
  assert(Q.dossier(s).night);
  assert(!Q.advance(s));
  Q.decide(s,1);
  assert(!Q.dossier(s));
  Q.advance(s);
  s.desk.double=false;
  Q.launch(s,true);
  Q.decide(s,1);
  assert(!Q.dossier(s));
  assert(Q.valid(s));
  s.desk.double="false";assert(!Q.valid(s));
  s.desk.double=true;s.desk.deck[2]=31;assert(!Q.valid(s));
});
for(const month of ["2027-02","2028-02","2027-04","2027-12"])test("Double vacation sans doublon avec reprises et frais, "+month,()=>{
  let s=Q.prepare(94,month,Q.defaults({}));
  s.desk.double=true;
  const seen=new Set(),length=s.calendar.length;
  let follow=false,returns=0;
  while(!s.finish){
    assert(Q.launch(s,true));
    const calls=[];
    let fees=0;
    for(let m;(m=Q.dossier(s));){
      assert(!Q.advance(s));
      if(m.follow){
        assert(follow);assert.equal(m.time,"06:20");assert(!Q.decide(s,2));returns++;
      }else{
        assert(!seen.has(m.id));seen.add(m.id);calls.push(m);
      }
      const option=m.choices[2]?.delay||m.choices[2]?.trust===1?2:1;
      assert(Q.decide(s,option));fees+=m.choices[option].fee;
      if(s.day===0||follow)s=reopen(s);
    }
    assert.equal(s.desk.records.length,2+Number(follow));
    assert.deepEqual(calls.map(x=>x.night),[false,true]);
    assert.notEqual(calls[0].r,calls[1].r);
    const f=Q.advance(s);
    assert.equal(f.fees,fees);
    follow=f.carry!==null;
    assert(Q.valid(s));
  }
  assert(returns>0);assert(!follow);
  assert.equal(s.history.length,length);
  assert.equal(seen.size,2*length);
  assert.equal(s.cash,4500+s.history.reduce((t,h)=>t+h.net-h.spent,0));
  assert.equal(s.finish,"Contrat renouvelé");
});
test("Appels internes, disponibilité et dépense d’énergie sur les deux vacations",()=>{
  const s=Q.prepare(9,"2027-03",Q.defaults({}));
  s.desk.double=true;
  Q.launch(s,true);
  const energy=new Map();
  for(let m;(m=Q.dossier(s));){
    const who=Q.mobile(s).find(x=>x.ready);
    assert(who);
    assert(!Q.decide(s,0,-1));
    assert(Q.decide(s,0,who.i));
    energy.set(who.i,who.left-m.choices[0].effort);
  }
  assert.equal(energy.size,2);Q.advance(s);
  for(const [i,left] of energy)assert.equal(s.energy[i],left);
  assert(Q.valid(s));
});
test("Un découvert en fin de double vacation interrompt le contrat",()=>{
  const s=Q.prepare(94,"2027-12",Q.defaults({}));
  s.desk.double=true;
  s.cash=0;
  assert(Q.launch(s,true));
  assert(Q.decide(s,1));
  assert(Q.decide(s,1));
  const result=Q.outcome(s);
  assert(result.net<0);
  assert(Q.advance(s));
  assert.equal(s.cash,result.net);
  assert.equal(s.finish,"Budget épuisé");
  assert(Q.valid(s));
});
