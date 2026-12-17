"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js");
test("Qualification, doublons, absence, repos et recalcul des journées futures",()=>{
 const s=Q.create(7);
 assert(Q.valid(s));assert.equal(s.staff.length,14);
 assert(!Q.assign(s,0,0,3));assert(!Q.assign(s,0,4,0));assert(!Q.assign(s,0,8,0));
 assert(!Q.assign(s,0,10,2));assert(!Q.assign(s,7,0,2));assert(!Q.assign(s,0,1,-9));
 s.calendar[1].absent=[5];assert(!Q.assign(s,1,2,5));
 assert(!Q.assign(s,1,0,1));assert(Q.assign(s,1,0,2));
 assert.deepEqual(Q.assign(s,0,1,2),[{d:1,i:2,k:0}]);
 assert.equal(s.plan[1][0],-1);assert(Q.assign(s,0,8,5));
 assert(!Q.train(s,5));assert(Q.train(s,6));assert(!Q.assign(s,0,8,6));
 Q.fill(s,0);assert.equal(s.plan[0][8],5);assert(Q.valid(s));
 const projection=Q.view(s,1);Q.advance(s);
 assert.deepEqual(s.energy,projection.energy);assert.deepEqual(s.night,projection.night);
 assert.equal(Q.price(s,6,0),24);assert.equal(s.energy[2],65);
 assert(!Q.assign(s,0,8,-1));assert(!Q.train(s,6));
});
test("Paie, coûts, renforts, absence de double facturation",()=>{
 const s=Q.create(1);
 const f=Q.forecast(s,0);
 assert.equal(f.payroll,1209);assert.equal(f.count,10);assert.equal(f.hits,8);assert.equal(f.penalty,380);
 assert(Q.assign(s,0,8,-2));assert(Q.assign(s,0,11,-2));
 assert.equal(Q.forecast(s,0).temp,460);
 assert(Q.assign(s,0,8,-1));assert(Q.assign(s,0,11,-1));
 Q.fill(s,0);assert.equal(Q.forecast(s,0).net,416);
 assert(Q.hire(s,14));assert(!Q.hire(s,14));assert(!Q.hire(s,42));assert.equal(s.cash,3830);
 Q.advance(s);assert.equal(s.cash,4141);assert.equal(s.history[0].spent,670);
 assert(!Q.valid({...s,energy:[]}));assert(!Q.valid({...s,plan:[s.plan[0]]}));
});
test("Fin de partie sur déficit ou perte de couverture",()=>{
 const s=Q.create(12);s.cash=5;
 for(const k of Q.slots(s,0))Q.assign(s,0,k,-2);
 Q.advance(s);assert.equal(s.finish,"Budget épuisé");assert(Q.valid(s));
 assert(!Q.fill(s,0));assert(!Q.advance(s));assert(!Q.train(s,1));assert(!Q.hire(s,17));
 const b=Q.create(25);b.ratings=[1,1];Q.advance(b);assert.equal(b.finish,"Contrat interrompu");
});
test("100 campagnes de 30 jours avec préparation à sept jours, reprise et finances",()=>{
 for(let campaign=0;campaign<100;campaign++){
  let s=Q.create(campaign);Q.hire(s,15);Q.hire(s,16);Q.train(s,2);
  while(!s.finish){
    for(let d=s.day;d<=Q.lastDay(s);d++)Q.fill(s,d);
    for(const k of Q.forecast(s,s.day).missing)Q.assign(s,s.day,k,-2);
    const before=s.cash,v=Q.forecast(s,s.day),projection=Q.view(s,s.day+1);
    assert(Q.valid(s));s=JSON.parse(JSON.stringify(s));
    Q.advance(s);assert.equal(s.cash,before+v.net);assert.deepEqual(s.energy,projection.energy);
    assert(Q.valid(s));assert(s.energy.every(e=>e>=0&&e<=100));
  }
  assert.equal(s.history.length,30);assert.equal(s.finish,"Contrat renouvelé");
  assert.equal(s.cash,4500+s.history.reduce((n,f)=>n+f.net-f.spent,0));
 }
});
test("Permutation atomique et refus d’une permutation incompatible",()=>{
 const s=Q.create(0);
 assert(Q.swap(s,0,0,1));assert.deepEqual(s.plan[0].slice(0,2),[1,0]);
 assert(!Q.swap(s,0,2,1));assert(!Q.swap(s,0,4,0));assert(!Q.swap(s,0,1,8));
 assert(Q.valid(s));assert(Q.swap(s,0,0,1));assert(Q.valid(s));
 s.calendar[1].absent=[];
 assert(Q.assign(s,1,1,1));assert(Q.assign(s,1,0,0));
 assert(!Q.swap(s,1,1,0));assert.deepEqual(s.plan[1].slice(0,2),[0,1]);
});