"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/usine.js");

test("Continuité, relève obligatoire et repos par spécialité",()=>{
  const s=Q.create(17);
  assert(!Q.assign(s,3,0));assert(!Q.assign(s,0,1));
  assert(Q.assign(s,0,0));assert(Q.assign(s,3,1));
  assert(!Q.assign(s,1,0));assert(!Q.reserve(s,1));
  assert(Q.assign(s,1,3));assert(Q.assign(s,4,5));
  assert.deepEqual(Q.forecast(s).energy,[3,2,4,3,2,4]);
  assert.equal(Q.forecast(s).net,15);
  Q.advance(s);
  assert.deepEqual(s.orders,[0,-1,-1,1,-1,-1]);
  assert.equal(s.log[0].roster.length,6);
  Q.advance(s);
  assert(!Q.assign(s,0,0));assert(!Q.assign(s,3,1));
  assert.match(Q.reason(s,0,0),/Relève/);assert(Q.assign(s,1,0));
  assert(Q.reserve(s,1));assert(Q.valid(s));
  Q.advance(s);
  assert.equal(s.energy[0],4);assert.equal(s.stints[0],0);
  assert(Q.assign(s,1,0));assert(Q.assign(s,0,0));
});
test("Distances, véhicule, rondes, budget et réservations",()=>{
  const s=Q.create(12);
  assert.equal(Q.distance(s,0,3),173);assert.equal(Q.distance(s,0,0),0);
  assert.equal(Q.price(s,3,0),2);assert.equal(Q.price(s,2,0),1);
  assert(Q.reserve(s,0));assert(Q.reserve(s,1));assert(!Q.buy(s,1));
  assert(Q.reserve(s,0));assert(Q.reserve(s,1));assert(Q.buy(s,1));
  assert.equal(Q.price(s,3,0),1);assert(!Q.buy(s,1));
  assert(Q.assign(s,2,2));assert.equal(Q.forecast(s).points,25);
  assert(!Q.valid({...s,orders:[0,0,2,-1,-1,-1]}));
  assert(!Q.valid({...s,stints:[]}));
  assert(!Q.valid({...s,last:[0,0,6,1,1,1]}));
  assert(!Q.valid({...s,jobs:[]}));
});
test("Abandon des postes et fin de partie",()=>{
  const s=Q.create(5);
  assert.deepEqual(Q.forecast(s).health,[43,43]);
  while(!s.finish)Q.advance(s);
  assert(Q.valid(s));assert.equal(s.finish,"Service interrompu");
  assert(!Q.assign(s,1,0));assert(!Q.reserve(s,0));assert(!Q.buy(s,0));
});
test("Campagnes sur trois nuits, prévisions, sauvegardes et bilan",()=>{
  let wins=0;
  for(let seed=0;seed<150;seed++){
    let s=Q.create(seed);
    for(let i=0;i<18;i++){
      if(s.break){
        Q.nextNight(s);assert(s.energy.every(e=>e===4));
        assert(s.orders.every(z=>z===-1));assert(s.stints.every(n=>n===0));
      }
      assert.equal(s.turn,i);assert(Q.valid(s));
      for(const j of [1,2,0,3])if(s.coins>=Q.upgrades[j][2]+220)Q.buy(s,j);
      for(const j of s.jobs){
        if(Q.covered(s,j.z))continue;
        const k=s.orders.map((_,k)=>k).filter(k=>s.orders[k]<0&&!Q.reason(s,k,j.z)).sort((a,b)=>s.energy[b]-s.energy[a])[0];
        if(k>=0)assert(Q.assign(s,k,j.z));
        else Q.reserve(s,j.z);
      }
      s=JSON.parse(JSON.stringify(s));assert(Q.valid(s));
      const future=Q.incoming(s), f=Q.forecast(s);
      assert.deepEqual(Q.advance(s),f);
      assert.deepEqual(s.health,f.health);assert(Q.valid(s));
      if(future.length)assert.deepEqual(s.jobs,future);
    }
    assert.equal(s.total,86);assert.equal(s.finish,s.health.every(h=>h>=60)?"Contrat renouvelé":"Contrat non renouvelé");
    if(s.finish==="Contrat renouvelé")wins++;
  }
  assert(wins>=140);
});