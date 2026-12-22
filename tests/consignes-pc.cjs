"use strict";
const test=require("node:test"),A=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js"),S=require("../presentation/gestion/sauvegarde.js");
const start=()=>Q.prepare(94,"2027-02",Q.defaults({}));
function reopen(g){
  return S.read(JSON.stringify(S.capture({setup:false,game:g,tab:g.finish?"history":"desk",day:g.day})))?.game;
}
test("L’horloge s’arrête à la minute du rappel et ne le répète pas après reprise",()=>{
  let s=start();
  A(Q.addTask49(s,"Portail sud","Vérifier l’accès",361));
  A(Q.launch(s,true));A(Q.beginTransit(s,345));
  const next=Q.targetTime(s);
  A(!Q.tick(s,15,60));A.equal(Q.timeNow(s),360);
  A(!Q.tick(s,15,3600));A.equal(Q.timeNow(s),361);A(s.desk.paused);
  A(!Q.tick(s,20,3600));A(!Q.decide(s,1));A(!Q.advance(s));
  A.deepEqual(reopen(s),s);s=reopen(s);
  A(Q.tasks49(s)[0].late);
  s.desk.paused=false;
  A(Q.tick(s,20,3600));A.equal(Q.timeNow(s),next);
  A.equal(s.desk.records.length,0);A.equal(Q.dossier(s).time,"08:15");
  A(Q.finishTask49(s,0,"Fermé"));A(!Q.finishTask49(s,0,"Double saisie"));
  A.deepEqual(reopen(s),s);
});
test("Avance instantanée, rappels simultanés et report de quinze minutes",()=>{
  const s=start();
  for(const [place,time] of [["Parking",400],["Quai nord",370],["Entrepôt",370]])A(Q.addTask49(s,place,"Appel",time));
  A(Q.launch(s,true));A(Q.beginTransit(s,345));
  A(!Q.skip49(s));A.equal(Q.timeNow(s),370);
  A.deepEqual(Q.tasks49(s).filter(r=>r.late).map(r=>r.id),[1,2]);
  A(Q.finishTask49(s,1));A(Q.deferTask49(s,2));A(!Q.deferTask49(s,2));A(!Q.deferTask49(s,0));
  A(!Q.skip49(s));A.equal(Q.timeNow(s),385);A(!Q.skip49(s));A.equal(Q.timeNow(s),400);
  A(Q.skip49(s));A.equal(Q.timeNow(s),495);A(!s.desk.paused);A(Q.valid(s));
});
test("Rappel à la même minute qu’un appel ou un pointage, sans masquer la décision",()=>{
  for(const attendance of [false,true]){
    const s=start();s.desk.attendance=attendance;
    A(Q.launch(s,true));const at=Q.targetTime(s);
    A(Q.beginTransit(s,at-2));A(Q.addTask49(s,"PC","Lire le registre",at));
    A(Q.tick(s,1,3600));A.equal(Q.timeNow(s),at);
    A(Q.tasks49(s)[0].late);A.equal(s.desk.transit,undefined);
    if(attendance)A(Q.nextRoll(s));else A(Q.decide(s,1));
    A.deepEqual(reopen(s),s);
  }
});
test("Après minuit, arrêt à 02 h 15 et report plafonné à la relève de 05 h 45",()=>{
  const s=start();A(Q.launch(s,true));const at=Q.timeNow(s);
  A(Q.addTask49(s,"Parking","Contrôle vidéo",Q.serviceMinute("02:15")));
  A(Q.addTask49(s,"Bureaux","Vérifier le badge",Q.serviceMinute("05:40")));
  A(Q.decide(s,1));A(Q.beginTransit(s,at));A(!Q.skip49(s));
  A.equal(Q.timeNow(s),1575);A(Q.finishTask49(s,0,"RAS"));A(!Q.skip49(s));
  A(Q.deferTask49(s,1));A.equal(Q.tasks49(s)[0].due.at,1785);
  A(Q.skip49(s));A.equal(Q.timeNow(s),1785);A(!Q.deferTask49(s,1));A(Q.valid(s));
});
test("Passation sur plusieurs jours, rapport figé et absence d’impact sur les comptes",()=>{
  let s=start(),plain=structuredClone(s);
  A(Q.addTask49(s,"Parking","Contrôler la clôture",1785));
  for(const g of [s,plain]){A(Q.launch(g,true));A(Q.decide(g,1));A(Q.advance(g));}
  A.deepEqual(s.history,plain.history);A.deepEqual(s.plan,plain.plan);
  const old=Q.tasks49(s,0);
  A.equal(old.length,1);A(Q.tasks49(s)[0].late);
  s=reopen(s);A(Q.deferTask49(s,0));A.deepEqual(Q.tasks49(s)[0].due,{day:1,at:360});
  A.deepEqual(Q.tasks49(s,0),old);A(Q.launch(s,true));A(Q.finishTask49(s,0,"Accès sécurisé"));
  A(Q.decide(s,1));A(Q.advance(s));s=reopen(s);
  A.deepEqual(Q.tasks49(s,0),old);A.equal(Q.tasks49(s,1)[0].done.note,"Accès sécurisé");
  A.deepEqual(Q.tasks49(s),[]);
});
test("Sauvegardes historiques, doublons et registres invalides",()=>{
  const s=start();A.deepEqual(reopen(s),s);A.deepEqual(Q.tasks49(s),[]);
  for(const due of [0,344,345.5,NaN,1786])A(!Q.addTask49(s,"PC","Test",due));
  A(!Q.addTask49(s,"PC"," ",500));A(!Q.addTask49(s,"PC","a".repeat(201),500));
  A(Q.addTask49(s,"PC","  Test ",500));A(!Q.addTask49(s,"PC","Test",500));
  A(!Q.finishTask49(s,0,"a".repeat(201)));A(!Q.deferTask49(s,-1));
  for(const change of [{day:2},{text:42},{due:2000},{at:510},{delays:null},{delays:[{day:0,at:350}]},
     {done:{day:0,at:15,note:"RAS"}},{done:{day:0,at:510,note:{}}}]){
    const t=structuredClone(s);Object.assign(t.tasks49[0],change);
    A(!Q.valid(t));A(!reopen(t));
  }
  A(Q.valid(s));
});
test("Vingt-huit jours, rappels et archive de fin de campagne en lecture seule",()=>{
  let s=start();s.freeBudget=true;
  for(let n=0;n<28;n++){
    A(Q.addTask49(s,"PC","Relève du jour",1785));A(Q.launch(s,true));
    while(Q.dossier(s))A(Q.decide(s,1));
    A(Q.advance(s));s=reopen(s);A(s);
  }
  A(s.finish);A.equal(Q.tasks49(s).length,28);
  A(!Q.addTask49(s,"PC","Suite",1785));A(!Q.finishTask49(s,0));A(!Q.deferTask49(s,0));
});
