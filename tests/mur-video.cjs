"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js"),Archive=require("../presentation/gestion/sauvegarde.js");
function start(seed=3,extra={}){
 const s=Q.prepare(94,"2027-01",Q.defaults({}));
 Object.assign(s.desk,{chief:true,double:true,video:true,extendedVideo:true,radio:true,visits:true,maintenance:true},extra);
 s.freeBudget=true;
 const deck=s.desk.deck,k=deck.indexOf(seed);assert(k>=0);
 [deck[k],deck[0]]=[deck[0],deck[k]];
 assert(Q.launch(s,true));return s;
}
function reopen(s){
 return Archive.read(JSON.stringify(Archive.capture({setup:false,game:s,day:s.day,tab:s.finish?"history":"desk"}))).game;
}
function until(s,task){
 while(Q.dossier(s)&&Q.dossier(s).task!==task)assert(Q.decide(s,1));
 assert.equal(Q.dossier(s)?.task,task);return Q.dossier(s);
}
function close(s){
 while(Q.dossier(s))assert(Q.decide(s,1));
 assert(Q.advance(s));assert(Q.valid(s));
}
const cam10=s=>Q.videoWall(s)[9].cases[0];
test("Les 16 caméras disposent de 64 images distinctes",()=>{
 const scenes=new Set(),wall=Q.videoWall(start());
 assert.equal(wall.length,16);
 for(const {sector} of wall)for(const task of ["reference","camera","field","inspection"])scenes.add(Q.sceneFor({task,sector}));
 assert.deepEqual(scenes,new Set(Array.from({length:64},(_,i)=>176+i)));
});
test("Aucun signal anticipé, observation, frais et transmission à la relève",()=>{
 let s=start();
 const before=structuredClone(s);
 assert(Q.videoWall(s).every(x=>!x.cases.length));assert.deepEqual(s,before);
 assert.equal(until(s,"camera").time,"01:15");
 assert.equal(cam10(s).state,"alert");assert(cam10(s).ready);assert(!cam10(s).received);
 assert(Q.decide(s,1,null,"Cartons",2));s=reopen(s);
 assert.equal(cam10(s).state,"report");assert.equal(cam10(s).cost,80);
 assert.equal(Q.observation(cam10(s).alert).status,"Observation confirmée");
 assert(Q.decide(s,2,null,"Accès à vérifier"));assert.equal(cam10(s).state,"pending");
 close(s);s.desk.video=false;assert(Q.launch(s,true));
 assert.equal(until(s,"inspection").time,"08:05");assert(cam10(s).ready);
 assert(Q.decide(s,1,null,"Dégagé"));close(s);
 const entry=cam10(reopen(s));
 assert.equal(entry.state,"closed");assert.equal(entry.cost,120);
 assert.deepEqual([entry.alert.note,entry.field.note,entry.morning.note],["Cartons","Accès à vérifier","Dégagé"]);
});
test("Une autre mission peut intervenir avant le retour vidéo sans révéler le résultat",()=>{
 let s=start(19);until(s,"camera");assert(Q.decide(s,1));s=reopen(s);
 assert.equal(cam10(s).state,"sent");assert(!cam10(s).received);assert(!cam10(s).ready);
 assert.equal(until(s,"field").time,"01:40");assert(cam10(s).received);assert(cam10(s).ready);
 close(s);assert.equal(cam10(s).state,"closed");
});
test("Compatibilité du mode huit caméras et reprise V36",()=>{
 for(const extendedVideo of [undefined,false]){
  const s=reopen(start(3,{extendedVideo}));close(s);assert(!s.history[0].records.some(Q.video));
 }
 const bad=start();bad.desk.extendedVideo="1";assert(!Q.valid(bad));
});
test("Veille étendue sans chef de poste ni ronde",()=>{
 const s=start(15,{chief:false});assert.equal(until(s,"camera").sector,15);
 assert(Q.decide(s,1));until(s,"field");close(s);
 assert.equal(Q.videoWall(s)[15].cases[0].state,"closed");
});
test("Un mois de veille quotidienne, historique du plus récent au plus ancien et deux rondes par nuit",()=>{
 const s=start();
 while(!s.finish){
  if(!s.desk.active)assert(Q.launch(s,true));
  let minute=0;
  while(Q.dossier(s)){
   const m=Q.dossier(s);
   assert(Q.serviceMinute(m.time)>=minute);minute=Q.serviceMinute(m.time);
   assert(Q.decide(s,m.task==="radio"?2:1));
  }
  close(s);
 }
 const wall=Q.videoWall(reopen(s));
 assert.equal(wall.flatMap(x=>x.cases).length,31);
 for(const {cases} of wall)assert(cases.every((x,i)=>x.state==="closed"&&(!i||x.d<cases[i-1].d)));
 for(const {records} of s.history){
  assert.equal(records.filter(x=>x.task==="round").length,2);
  assert.equal(records.filter(x=>x.task==="camera").length,1);
 }
});
