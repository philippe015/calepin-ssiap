"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../../presentation/gestion/direction.js"),A=require("../../presentation/gestion/sauvegarde.js"),N=require("../../presentation/gestion/navigation-mois.js"),C=require("./career-archive.js");
function storage(initial=[]){
  const values=new Map(initial);let fail=null;
  return {get length(){return values.size},key:i=>[...values.keys()][i]??null,getItem:k=>values.get(k)??null,
    setItem(k,v){if(fail===k){fail=null;throw Error("quota")}values.set(k,String(v));},
    removeItem:k=>values.delete(k),failOnce:k=>fail=k,entries:()=>[...values].sort()};
}
function sample(){
  const jan=Q.prepare(94,"2027-01",Q.defaults({}));
  assert(Q.careerAct47(jan,2,"stage",0));assert(Q.advance(jan));
  const feb=Q.prepare(123,"2027-02",Q.defaults({}));
  assert(Q.valid(jan));assert(Q.valid(feb));
  const db=storage();N.save(db,jan);N.save(db,feb);
  db.setItem(N.key+".manuel.1",JSON.stringify(A.capture({setup:false,game:jan,day:jan.day,tab:"desk"},"Janvier")));
  db.setItem(N.key+".noms",JSON.stringify(Q.defaults({})));
  return {db,jan,feb};
}
test("Archive complète, mois actif, copies et carrière conservés",()=>{
  const {db,jan,feb}=sample(),raw=C.capture(db),v=C.read(raw);
  assert(v);assert.equal(C.summary(v).months.length,2);assert.equal(C.summary(v).slots,1);
  const target=storage([["other-mode","préservé"]]);
  C.restore(target,raw);
  assert.deepEqual(JSON.parse(target.getItem(N.monthKey(jan.month))),jan);
  assert.deepEqual(JSON.parse(target.getItem(N.key)),feb);
  assert.equal(Q.career47(JSON.parse(target.getItem(N.monthKey(jan.month))),2).xp,15);
  assert.equal(target.getItem("other-mode"),"préservé");
  assert.deepEqual(target.entries().filter(e=>e[0]!="other-mode"),db.entries());
  C.resume(target,jan.month);assert.equal(JSON.parse(target.getItem(N.key)).month,jan.month);
  assert.deepEqual(JSON.parse(target.getItem(N.monthKey(feb.month))),feb);
});
test("Refus d'archive malformée, clé hors périmètre, mois incohérent et doublon",()=>{
  const {db}=sample(),raw=C.capture(db),before=db.entries();
  assert.throws(()=>C.restore(db,"{"));assert.deepEqual(db.entries(),before);
  for(const entry of [["quart-de-nuit.audio.1","{}"],[N.monthKey("2027-03"),db.getItem(N.key)],[N.key,db.getItem(N.key)]]){
    const v=C.read(raw);v.entries.push(entry);assert.equal(C.read(JSON.stringify(v)),null);
    assert.throws(()=>C.restore(db,JSON.stringify(v)));assert.deepEqual(db.entries(),before);
  }
  assert.equal(C.read(JSON.stringify({format:"quart-de-nuit/1",at:Date.now(),entries:[]})),null);
});
test("Échec d'écriture : restauration des anciennes valeurs",()=>{
  const {db}=sample(),raw=C.capture(db),old=Q.prepare(55,"2026-12",Q.defaults({}));
  const target=storage([["other-mode","intact"]]);N.save(target,old);
  const before=target.entries();
  target.failOnce(N.monthKey("2027-02"));
  assert.throws(()=>C.restore(target,raw),/précédente est conservée/);
  assert.deepEqual(target.entries(),before);
});
test("Import complet remplace seulement les entrées de la carrière",()=>{
  const {db}=sample(),target=storage([["quart-de-nuit.audio.1","{ réglage }"],["autre","ok"]]);
  N.save(target,Q.prepare(55,"2026-12",Q.defaults({})));
  C.restore(target,C.capture(db));
  assert.equal(target.getItem(N.monthKey("2026-12")),null);
  assert.equal(target.getItem("autre"),"ok");
  assert.equal(target.getItem("quart-de-nuit.audio.1"),"{ réglage }");
});
