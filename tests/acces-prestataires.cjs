"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js"),Archive=require("../presentation/gestion/sauvegarde.js");
function start(extra={}){
 const s=Q.prepare(94,"2027-01",Q.defaults({}));
 Object.assign(s.desk,{chief:true,double:true,radio:true,maintenance:true,visits:true},extra);
 s.freeBudget=true;assert(Q.launch(s,true));return s;
}
function reopen(s){
 const data=Archive.capture({setup:false,game:s,day:s.day,tab:"desk"});
 const saved=Archive.read(JSON.stringify(data));assert(saved);
 return saved.game;
}
function until(s,task){
 for(let i=0;i<16&&Q.dossier(s)?.task!==task;i++)assert(Q.decide(s,1));
 const m=Q.dossier(s);assert.equal(m?.task,task);return m;
}
function close(s){
 while(Q.dossier(s))assert(Q.decide(s,1));
 assert(Q.advance(s));assert(Q.valid(s));
}
test("48 nouvelles scènes distinctes, radio, appui, accueil, départ, perte et relève",()=>{
 const scenes=[];
 for(let visit=0;visit<8;visit++){
  for(const task of ["radio","support"])scenes.push(Q.sceneFor({task,route:visit}));
  for(const task of ["entry","exit","badge"])scenes.push(Q.sceneFor({task,visit}));
  scenes.push(Q.sceneFor({task:"exit",visit,missing:true}));
 }
 assert.deepEqual(new Set(scenes),new Set(Array.from({length:48},(_,i)=>128+i)));
});
test("Visite reportée, sans création de badge, de frais ni de sortie",()=>{
 const s=start();until(s,"entry");const base=Q.outcome(s).net;
 assert(Q.decide(s,2));assert.equal(Q.outcome(s).net,base);
 assert(!Q.schedule(s).some(m=>m.task==="exit"));close(s);
 const [v]=Q.visitRegister(reopen(s));assert.equal(v.badge,null);
 assert.equal(v.state,"refused");assert.equal(v.cost,0);assert.equal(v.exit,undefined);
});
test("Visite et déclaration suspendue jusqu’à la relève, même après désactivation des accès",()=>{
 let s=start();assert.equal(until(s,"entry").time,"19:35");
 const a=Q.mobile(s).find(x=>x.ready);
 assert(!Q.decide(s,0));assert(Q.decide(s,0,a.i,"Quai nord"));s=reopen(s);
 let [v]=Q.visitRegister(s);assert.equal(v.badge,"V-001");assert.equal(v.state,"inside");
 const m=until(s,"exit");assert(m.missing);assert.equal(m.time,"00:10");
 assert(!Q.advance(s));assert(Q.decide(s,2,null,"Référent prévenu"));
 assert.equal(Q.followups(s).find(x=>x.m.task==="exit").status,"sending");
 close(s);s.desk.visits=false;s.desk.chief=false;s.desk.maintenance=false;
 s=reopen(s);assert.equal(Q.visitRegister(s)[0].state,"pending");assert(!Q.advance(s));
 assert(Q.launch(s,true));assert.equal(until(s,"badge").time,"07:40");
 assert(!Q.decide(s,2));assert(!Q.advance(s));assert(Q.decide(s,1,null,"Perte confirmée"));
 assert(!Q.schedule(s).some(e=>e.task==="entry"));close(s);
 s=reopen(s);[v]=Q.visitRegister(s);assert.equal(v.state,"lost");assert.equal(v.cost,45);
 assert.equal(v.entry.note,"Quai nord");assert.equal(v.exit.note,"Référent prévenu");assert.equal(v.audit.note,"Perte confirmée");
 const item=Q.followups(s).find(x=>x.m.task==="exit");assert.equal(item.end,480);assert.equal(item.status,"closed");
 for(const bad of [{time:"07:45"},{visit:2},{missing:false},{follow:false}]){
  const copy=structuredClone(s);Object.assign(copy.history[1].records.find(r=>r.task==="badge"),bad);assert(!Q.valid(copy));
 }
 s.history[1].records=s.history[1].records.filter(r=>r.task!=="badge");assert(!Q.valid(s));
});
test("Aucun changement des missions d’une partie sans l’option visites",()=>{
 let s=start();delete s.desk.visits;s=reopen(s);
 assert(!Q.schedule(s).some(Q.access));close(s);assert.deepEqual(Q.visitRegister(s),[]);
});
test("Déclaration sur place, restitution normale et facturation unique de la permanence",()=>{
 const s=start({chief:false,maintenance:false,double:false});
 until(s,"entry");assert(Q.decide(s,1));until(s,"exit");assert(Q.decide(s,1));close(s);
 assert.equal(Q.visitRegister(s)[0].cost,130);
 assert.equal(Q.visitRegister(s)[0].state,"lost");assert(!Q.badgeDue(s));
 for(let d=1;d<6;d++){
  assert(Q.launch(s,true));until(s,"entry");assert(Q.decide(s,1));
  const m=until(s,"exit");
  if(!m.missing)assert(!Q.decide(s,2));
  assert(Q.decide(s,1));close(s);
  if(!m.missing){assert.equal(Q.visitRegister(s).at(-1).state,"returned");return;}
 }
 assert.fail("Aucune restitution simulée");
});
test("Fin de campagne, pas de suivi au-delà du dernier jour, chronologie et caisse",()=>{
 let s=start(),total=0;
 const deck=s.desk.deck,k=deck.indexOf(8);[deck[k],deck[30]]=[deck[30],deck[k]];
 while(!s.finish){
  if(!s.desk.active)assert(Q.launch(s,true));
  let minute=0;
  while(Q.dossier(s)){
   const m=Q.dossier(s);assert(Q.serviceMinute(m.time)>=minute);minute=Q.serviceMinute(m.time);
   if(m.task==="exit"&&s.day===30){assert(m.missing);assert(!Q.decide(s,2));}
   if(m.task==="entry")total++;
   assert(Q.decide(s,m.task==="radio"||m.task==="exit"&&m.choices[2]||m.task==="finding"&&m.choices[2]?2:1));
   if(Q.access(m))s=reopen(s);
  }
  assert(Q.advance(s));assert(Q.valid(s));
 }
 assert.equal(total,31);assert.equal(Q.visitRegister(s).length,31);
 assert(Q.visitRegister(s).every(v=>["lost","returned"].includes(v.state)));
 assert.equal(s.cash,4500+s.history.reduce((sum,h)=>sum+h.net-h.spent,0));
});
