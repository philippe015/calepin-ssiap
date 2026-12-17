"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/moteur.js");
test("Compétences, réservation, annulation et refus de cumul",()=>{
  const s=Q.create(1);
  assert(!Q.assign(s,2,0));assert(Q.assign(s,1,0));assert(!Q.assign(s,0,0));
  assert(!Q.reserve(s,0));assert(Q.reserve(s,2));assert(!Q.assign(s,3,2));
  assert(Q.reserve(s,2));assert(Q.assign(s,3,2));assert(Q.assign(s,0,3));
  assert.equal(Q.forecast(s).net,-15);assert.equal(Q.forecast(s).hits,2);
  assert.deepEqual(Q.forecast(s).health,[85,82]);
  assert(Q.assign(s,0,3));Q.advance(s);
  assert.deepEqual(s.energy,[3,2,3,2]);
  assert(!Q.buy(s,100));assert(Q.buy(s,1));assert(!Q.buy(s,1));assert(!Q.buy(s,0));
  assert(Q.valid(s));assert(!Q.valid({...s,orders:[1,1,-1,-1]}));
});
test("Perte de contrat, budget et fin de partie",()=>{
  const s=Q.create(8);for(let n=0;n<18&&!s.finish;n++){if(s.break)Q.nextNight(s);Q.advance(s);}
  assert(s.finish);const snapshot=JSON.stringify(s);
  Q.advance(s);Q.nextNight(s);assert(!Q.assign(s,0,0));assert(!Q.buy(s,1));assert(!Q.reserve(s,1));
  assert.equal(JSON.stringify(s),snapshot);
  const x=Q.create(5);x.coins=0;Q.advance(x);assert.equal(x.finish,"Budget épuisé");
  const y=Q.create(7);y.health[0]=1;Q.advance(y);assert.equal(y.finish,"Service interrompu");
});
test("100 campagnes, sauvegarde, pause, compte et reprise des 3 nuits",()=>{
  let wins=0;
  for(let seed=1;seed<=100;seed++){
    let s=Q.create(seed);
    for(let i=0;i<18&&!s.finish;i++){
      if(s.break){assert([6,12].includes(i));Q.nextNight(s);assert.deepEqual(s.energy,[3,3,3,3]);}
      assert.equal(s.turn,i);assert(Q.valid(s));
      for(const b of [2,0,1,3])Q.buy(s,b);
      for(const m of s.jobs){
        const [agent]=[0,1,2,3].filter(a=>s.orders[a]===-1&&!Q.reason(s,a,m.z)).sort((a,b)=>s.energy[b]-s.energy[a]);
        if(agent!==undefined)assert(Q.assign(s,agent,m.z));else if(s.coins>300)Q.reserve(s,m.z);
      }
      const f=Q.forecast(s),money=s.coins;
      const preview=Q.incoming(s);const copy=JSON.parse(JSON.stringify(s));assert(Q.valid(copy));
      Q.advance(copy);Q.advance(s);assert.deepEqual(s,copy);assert(Q.valid(s));
      assert.equal(s.coins,money+f.net);assert.deepEqual(s.health,f.health);if(preview.length&&!s.finish)assert.deepEqual(s.jobs,preview);
    }
    if(s.finish==="Contrat renouvelé"){wins++;assert.equal(s.total,57);assert(s.health.every(h=>h>=60));}
  }
  assert(wins>=60);
});
