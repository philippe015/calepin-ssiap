"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js"),Archive=require("../presentation/gestion/sauvegarde.js");
function start(extra={}){
 const s=Q.prepare(94,"2027-01",Q.defaults({}));
 Object.assign(s.desk,{chief:true,double:true},extra);
 assert(Q.launch(s,true));return s;
}
function reopen(s){
 const data=Archive.capture({setup:false,game:s,day:s.day,tab:"desk"});
 const saved=Archive.read(JSON.stringify(data));assert(saved);
 return saved.game;
}
function finish(s){
 while(Q.dossier(s))assert(Q.decide(s,1));
 assert(Q.advance(s));assert(Q.valid(s));
}
test("62 appels distincts, 12 activités, 8 circuits et toutes les scènes du PC",()=>{
 const scenes=Q.cases.map((c,id)=>{
   const scene=Q.sceneFor({id});
   assert.equal(scene>=32,+c[0].slice(0,2)<6||+c[0].slice(0,2)>=18);
   assert.equal(Q.sceneFor({id,follow:true}),scene);
   return scene;
 });
 assert.equal(new Set(scenes).size,62);
 for(let event=0;event<Q.events.length;event++)scenes.push(Q.sceneFor({task:"activity",event}));
 for(let route=0;route<8;route++)scenes.push(Q.sceneFor({task:"round",route}));
 for(const task of ["finding","review","radio","support","break","book","equipment","report","briefing"])scenes.push(Q.sceneFor({task}));
 for(const data of [{period:0},{period:1},{delay:15},{delay:-1},{relief:true}])scenes.push(Q.sceneFor({task:"attendance",...data}));
 assert.deepEqual(new Set(scenes),new Set(Array.from({length:96},(_,i)=>i)));
});
test("Deux rondes reportées, priorité inversée et reprise sans réécriture du passé",()=>{
 let s=start();
 for(let i=0;i<4;i++)assert(Q.decide(s,2,null,"Observation "+i));
 const initial=Q.followups(s);
 assert.equal(initial.length,2);assert(initial.every(x=>x.status==="sending"));
 assert(Q.advance(s));const before=JSON.stringify(s.history);
 assert(!Q.prioritize(s,99));assert(Q.prioritize(s,initial[1].m.route));
 assert.equal(JSON.stringify(s.history),before);
 s=reopen(s);
 assert.deepEqual(Q.followups(s).map(x=>x.due),["07:05","06:35"]);
 assert(Q.launch(s,true));assert(!Q.prioritize(s,initial[0].m.route));
 assert.equal(Q.dossier(s).route,initial[1].m.route);
 assert(Q.decide(s,1,null,"Vérifié"));
 const items=Q.followups(reopen(s));
 assert.equal(items[1].status,"closed");assert.equal(items[1].end,420);
 assert.equal(items[1].source.note,"Observation 3");assert.equal(items[1].response.note,"Vérifié");
 assert.equal(items[0].status,"waiting");
 finish(s);assert(Q.followups(s).every(x=>x.status==="closed"));
});
test("Le dossier client reste en cours tant que la mission de reprise n’est pas finie",()=>{
 let s=start();
 const j=s.desk.deck.indexOf(2);[s.desk.deck[0],s.desk.deck[j]]=[2,0];
 while(Q.dossier(s))assert(Q.decide(s,2));
 assert(Q.advance(s));s=reopen(s);assert(Q.launch(s,true));
 assert.equal(Q.dossier(s).time,"06:20");assert(Q.decide(s,1));
 const item=Q.followups(s).find(x=>x.carry);
 assert.equal(item.end,405);assert.equal(item.status,"assigned");assert.equal(item.source.id,2);
 assert(Q.decide(s,1));assert.equal(Q.followups(s).find(x=>x.carry).status,"closed");
});
test("Un prêt unique passe à la relève et conserve les horodatages",()=>{
 let s=start(),i=Q.borrowers(s)[0].i;
 assert(!Q.lend(s,-1,i));assert(!Q.lend(s,0,-1));assert(Q.lend(s,0,i));
 assert(!Q.lend(s,0,Q.borrowers(s)[1].i));assert.equal(s.loans[0].at,495);
 finish(s);s=reopen(s);assert(!Q.returnLoan(s,0));
 assert(Q.launch(s,true));assert(Q.returnLoan(s,0));assert(!Q.returnLoan(s,0));
 assert.equal(reopen(s).loans[0].back.d,1);
 const bad=structuredClone(s);bad.loans[0].back={d:0,at:400};assert(!Q.valid(bad));
});
test("Pas de remise pendant le pointage ou une sortie en ronde",()=>{
 const s=start({attendance:true});
 assert.deepEqual(Q.borrowers(s),[]);
 assert(Q.confirmRoll(s,Q.rollCall(s).lines));assert(Q.decide(s,1));
 const h=Q.rollCall(s);for(const r of h.lines)if(r.delay)r.relay=true;
 assert(Q.confirmRoll(s,h.lines));
 const a=Q.mobile(s).find(x=>x.ready);
 assert(Q.decide(s,0,a.i));assert(!Q.lend(s,3,a.i));
 assert(Q.decide(s,1));assert(Q.lend(s,3,a.i));assert(Q.valid(s));
});
test("Après minuit le prêt conserve le jour de vacation et la minute civile du lendemain",()=>{
 const s=start();
 while(Q.dossier(s).time!=="02:10")assert(Q.decide(s,1));
 assert(Q.lend(s,2,Q.borrowers(s)[0].i));assert.equal(s.loans[0].at,1570);
 assert.equal(s.loans[0].d,0);finish(s);assert(reopen(s));
});
