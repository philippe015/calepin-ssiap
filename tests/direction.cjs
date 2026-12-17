"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js");
test("Qualification, doublons, absence, repos et recalcul des journées futures",()=>{
 const s=Q.create(7);
 assert(Q.valid(s));assert.equal(s.staff.length,14);
 assert(!Q.assign(s,0,0,3));assert(!Q.assign(s,0,4,0));assert(!Q.assign(s,0,8,0));
 assert(!Q.assign(s,0,10,2));assert(Q.assign(s,7,0,2));assert(!Q.assign(s,30,0,2));assert(!Q.assign(s,0,1,-9));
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
test("Reprise d’une ancienne partie, délégation, verrouillage et reprise en cours de service",()=>{
 const s=Q.create(17);Q.fill(s,0);Q.advance(s);
 delete s.desk;delete s.history[0].records;delete s.history[0].client;
 assert(Q.valid(s));Q.initDesk(s);
 const snapshot=JSON.stringify(s),p=Q.proposal(s);
 assert.equal(JSON.stringify(s),snapshot);assert(Q.launch(s,true));
 assert.deepEqual(p.plan,s.plan);assert.equal(s.day,1);
 assert(!Q.fill(s,1));assert(!Q.hire(s,16));assert(!Q.train(s,4));assert(!Q.advance(s));
 assert(!Q.decide(s,0,0));assert(!Q.decide(s,1.5));
 assert(Q.decide(s,1));assert(!Q.decide(s,1));assert(Q.valid(JSON.parse(JSON.stringify(s))));
 const f=Q.outcome(s),balance=s.cash;assert(Q.advance(s));assert.equal(s.cash,balance+f.net);
 assert.equal(s.history[1].fees,f.fees);assert(Q.valid(s));
});
test("Reprise du dossier le lendemain et dépense d’énergie de l’agent mobile",()=>{
 const s=Q.create(3);s.desk.deck=s.plan.map((_,i)=>i);
 Q.launch(s,true);const a=Q.mobile(s)[0];assert(a.ready);assert(Q.decide(s,0,a.i));
 const projected=a.left-Q.dossier(s,0).choices[0].effort;
 Q.advance(s);assert.equal(s.energy[a.i],projected);assert.equal(s.desk.client,82);
 Q.launch(s,true);assert(Q.decide(s,2));Q.advance(s);assert.equal(s.desk.carry,1);
 Q.launch(s,true);assert(Q.dossier(s).follow);assert(!Q.decide(s,2));assert(Q.decide(s,1));
 assert.equal(Q.dossier(s).id,2);assert(!Q.advance(s));assert(Q.valid(s));
 assert(Q.decide(s,0,Q.mobile(s).find(x=>x.ready)?.i)||Q.decide(s,1));
 Q.advance(s);assert.equal(s.history[2].records.length,2);assert.equal(s.desk.carry,null);
});
test("La fatigue supplémentaire libère les affectations futures devenues impossibles",()=>{
 const s=Q.create(33);s.energy[9]=66;s.calendar[1].absent=[];
 assert(Q.assign(s,1,6,9));Q.launch(s,true);assert(Q.decide(s,0,9));Q.advance(s);
 assert.equal(s.plan[1][6],-1);assert.equal(s.history[0].removed[0].i,9);assert(Q.valid(s));
});
test("Les 30 situations, les dossiers transmis et les deux conditions de renouvellement",()=>{
 for(let z=0;z<80;z++){
   const s=Q.create(z);
   const seen=new Set();
   while(!s.finish){
     assert(Q.launch(s,true));assert(Q.valid(s));
     while(Q.dossier(s)){
       const m=Q.dossier(s);seen.add(m.id);
       const i=Q.mobile(s).find(x=>x.ready)?.i;
       const option=z%2?2:s.ratings[m.r]<84?1:0;
       assert(Q.decide(s,option,i)||Q.decide(s,1));assert(Q.valid(s));
     }
     Q.advance(s);assert(Q.valid(s));
   }
   assert.equal(seen.size,30);assert.equal(s.history.length,30);
   assert.equal(s.finish,z%2?"Contrat non renouvelé":"Contrat renouvelé");
   assert.equal(s.cash,4500+s.history.reduce((n,f)=>n+f.net-f.spent,0));
 }
});
test("Mois civil, fin de contrat et historique sur 28, 29, 30 et 31 jours",()=>{
 for(const [month,len] of [["2027-02",28],["2028-02",29],["2026-11",30],["2026-12",31]]){
  assert.equal(Q.lengthOf(month),len);
  for(let seed=0;seed<8;seed++){
   const s=Q.create(seed,month);assert.equal(s.staff.length,22);
   assert.equal(Q.lastDay(s),len-1);assert.equal(s.desk.deck.at(-1),29);
   assert.equal(Q.cases[s.desk.deck.at(-1)][3],"Visite de fin de contrat");
   const p=Q.buildMonth(s);s.plan=p.plan;assert(Q.valid(s));
   const hours=s.staff.reduce((n,i)=>n+Q.totals(s,i).hours,0);
   assert.equal(hours,s.plan.flat().filter(i=>i>=0).length*12);
   while(!s.finish){
    Q.launch(s,true);assert(!Q.buildMonth(s));
    const m=Q.dossier(s);
    if(s.ratings[m.r]<84||!Q.decide(s,0,Q.mobile(s).find(x=>x.ready)?.i))assert(Q.decide(s,1));
    Q.advance(s);assert(Q.valid(s));
   }
   assert.equal(s.finish,"Contrat renouvelé");assert.equal(s.history.length,len);
   for(const i of s.staff)assert.equal(Q.totals(s,i).done,s.worked[i]*12);
  }
 }
 assert.equal(Q.weekday("2026-12",0),1);assert.equal(Q.lengthOf("2027-13"),0);
});
test("Repos, congés, heures de nuit et préservation des postes du mois",()=>{
 const s=Q.create(2,"2026-12");s.calendar[30].absent=[];
 assert(Q.assign(s,30,0,2));assert(Q.assign(s,30,1,1));
 assert(Q.block(s,3,7,0,"C"));assert(Q.block(s,0,0,1,"R"));assert.equal(Q.mark(s,0,1),"R");
 assert(!Q.assign(s,0,1,1));assert(Q.block(s,0,0,1,""));assert(Q.place(s,0,1,1));
 const before=JSON.stringify(s);
 const p=Q.buildMonth(s);assert.equal(JSON.stringify(s),before);
 s.plan.forEach((row,n)=>row.forEach((i,k)=>{if(i!==-1)assert.equal(p.plan[n][k],i);}));
 s.plan=p.plan;assert(Q.valid(s));
 for(let d=3;d<=7;d++)assert(["A","C"].includes(Q.mark(s,d,0)));
 assert.equal(Q.mark(s,30,1),"N");assert(Q.totals(s,1).night>=2);
 assert(Q.hire(s,16));assert(!Q.block(s,30,31,16,"C"));
 Q.advance(s);assert(!Q.block(s,0,2,1,"C"));assert(Q.hire(s,17));assert.equal(Q.mark(s,0,17),"–");
});
test("Migration des sauvegardes historiques à 20 profils et 30 jours",()=>{
 const s=Q.create(17);Q.launch(s,true);Q.decide(s,1);Q.advance(s);
 const before=JSON.stringify(s.plan);delete s.month;delete s.joined;delete s.legacy;
 s.calendar.forEach(c=>{delete c.rest;delete c.leave});
 s.energy.length=s.worked.length=20;
 assert(Q.valid(s));assert.equal(s.month,"2026-11");assert.equal(s.plan.length,30);
 assert.equal(JSON.stringify(s.plan),before);assert.equal(s.day,1);assert(Q.valid(JSON.parse(JSON.stringify(s))));
});
test("Horaires, compétences par vacation et conservation des journées passées",()=>{
 const s=Q.create(3,"2026-12");
 assert(Q.assign(s,0,8,6));assert(Q.assign(s,0,11,11));
 const r=Q.defaults(s);r.jobs[4].stop=14;r.jobs[4].day=0;r.jobs[5].from=22;
 assert(!Q.rulesOK({...r,jobs:[]}));assert.equal(Q.configure(s,r).length,1);
 assert.equal(s.plan[0][8],-1);assert(!Q.assign(s,0,8,6));assert(Q.assign(s,0,8,2));
 assert.equal(Q.totals(s,2).hours,8);assert.equal(Q.totals(s,11).hours,8);
 assert.equal(Q.price(s,2,8),20);assert(Q.valid(s));
 Q.launch(s,false);assert(!Q.configure(s,Q.defaults(s)));assert(Q.decide(s,1));Q.advance(s);
 assert(Q.configure(s,Q.defaults(s)));assert.equal(Q.totals(s,2).done,8);
 assert.equal(Q.grade(8,s,0),0);assert.equal(Q.grade(8,s,1),1);assert(Q.valid(s));
});
test("Recrutement à temps partiel et rééquilibrage sans poste perdu",()=>{
 const s=Q.create(16,"2026-12");s.plan=Q.buildMonth(s).plan;
 const before=Q.loadReport(s),old=JSON.stringify(s),p=Q.hiringPreview(s,16,75);
 assert.equal(JSON.stringify(s),old);assert(p.hours>0);assert(p.report.excess<before.excess);
 assert(!Q.hire(s,16,90));assert(Q.hire(s,16,75,true));assert.deepEqual(s.plan,p.plan);
 assert.equal(Q.wage(s,16),59);assert.equal(Q.target(s,16),117);assert(Q.valid(s));
 assert(Q.loadReport(s).open<=before.open);assert(!Q.hire(s,16));
 assert(Q.valid(JSON.parse(JSON.stringify(s))));
});
test("Seuil automatique, dérogation manuelle et facturation marginale",()=>{
 const s=Q.create(2,"2026-12");
 const r=Q.defaults(s);r.target=50;r.rate=12;r.strict=true;
 Q.configure(s,r);s.calendar.forEach(c=>{c.absent=[];});s.plan.forEach(row=>row.fill(-1));
 const auto=Q.buildMonth(s);s.plan=auto.plan;assert(auto.missing>0);
 assert.equal(Q.loadReport(s).excess,0);assert(Q.valid(s));
 s.plan.forEach(row=>row.fill(-1));
 for(let d=0;d<=10;d+=2)assert(Q.assign(s,d,0,0));
 assert.equal(Q.totals(s,0).extra,22);
 assert.equal(Q.forecast(s,8).overtime,120);assert.equal(Q.forecast(s,10).overtime,144);
 assert.equal(Q.loadReport(s).cost,264);
 const rebalanced=Q.balance(s);assert(rebalanced.moves>=2);assert.equal(rebalanced.report.excess,0);
});
test("Ancienne sauvegarde sans paramètres de contrats",()=>{
 const s=Q.create(2,"2026-12");Q.fill(s,0);Q.advance(s);
 delete s.rules;delete s.quotas;delete s.history[0].rules;
 assert(Q.valid(s));assert.equal(Q.totals(s,0).done,12);
 assert.equal(Q.target(s,0),156);assert.equal(Q.wage(s,0),105);
});
test("Préparation du mois avec plusieurs profils sur le même poste, horaires et nuits fermées",()=>{
 const r=Q.defaults({});
 Object.assign(r.jobs[2],{crew:[[0,1,2],[0,0,0]],start:7,stop:16,from:20,to:6,flex:true});
 Object.assign(r.jobs[5],{daily:true,crew:[[0,0,1],[1,1,1]]});
 const s=Q.prepare(1337,"2028-02",r);
 assert.equal(s.plan.length,29);
 assert(Q.valid(s));
 for(const [d,row] of s.plan.entries()){
   const keys=Q.slots(s,d),ids=row.filter(i=>i>=0);
   assert.equal(ids.length,new Set(ids).size);
   assert.deepEqual(keys.filter(k=>k%12===4).map(k=>Q.grade(k,s,d)),[1,2,2]);
   assert(!keys.includes(5));assert(keys.includes(35));assert(keys.includes(10));
   for(const k of keys)if(row[k]>=0)assert(Q.compatible(row[k],k,s,d));
   assert.equal(Q.forecast(s,d).count,keys.length);
 }
 assert.equal(Q.shift(s,0,28).hours,9);
 assert.equal(Q.forecast(s,0).count,14);
 assert.equal(Q.assign(s,0,5,Q.TEMP),false);
 assert(Q.launch(s,true));assert(Q.valid(JSON.parse(JSON.stringify(s))));
 while(Q.dossier(s))assert(Q.decide(s,1));
 const past=s.plan[0].slice();Q.advance(s);
 assert(Q.configure(s,Q.defaults(s)));
 assert.deepEqual(past,s.plan[0]);assert.equal(s.plan[1].length,12);
 assert.equal(Q.grade(28,s,0),2);assert.equal(Q.shift(s,0,28).hours,9);
 assert(Q.valid(JSON.parse(JSON.stringify(s))));
});
test("Rejet des effectifs vides, négatifs, fractionnaires et des horaires incompatibles",()=>{
 const r=Q.defaults({});
 for(const bad of [-1,0.5,11,"1",null]){
   r.jobs[0].crew=[[1,0,bad],[0,0,1]];assert(!Q.prepare(12,"2027-01",r));
 }
 for(const j of r.jobs)j.crew=[[0,0,0],[0,0,0]];
 assert(!Q.rulesOK(r));r.jobs[0].crew[0][1]=1;assert(Q.rulesOK(r));
 r.jobs[0].flex=true;r.jobs[0].stop=19;assert(!Q.rulesOK(r));
});
test("Reconfiguration en cours de campagne et renforts sur les places supplémentaires",()=>{
 const s=Q.create(55,"2026-12"),r=Q.defaults(s);
 r.jobs[2].crew=[[1,0,2],[0,0,1]];
 assert(Q.configure(s,r));assert.equal(s.plan[0][16],7);
 assert(Q.assign(s,0,28,Q.TEMP));assert(Q.valid(s));assert.equal(Q.forecast(s,0).temp,Q.fees[2]);
 assert(Q.configure(s,Q.defaults(s)));assert.equal(s.plan[0][4],7);assert(Q.valid(s));
 r.jobs[0].crew=[[10,0,0],[10,0,0]];
 const g=Q.prepare(45,"2026-12",r);
 assert(Q.loadReport(g).open>0);assert(Q.proposal(g).paid.some(k=>k>=12));assert(Q.valid(g));
});

test("Renouveler les trois profils sans plafond, même au-delà de 20 000 € de dépenses",()=>{
 const s=Q.create(17,"2027-01");s.freeBudget=true;
 const seen=new Set(s.staff.map(Q.nameOf));
 for(let n=0;n<65;n++){
   const grade=n<35?2:n%3,i=Q.candidates(s)[grade],q=[50,75,100][n%3];
   assert.equal(Q.rankOf(i),grade);assert(!seen.has(Q.nameOf(i)));seen.add(Q.nameOf(i));
   const preview=Q.hiringPreview(s,i,q);
   assert(Q.hire(s,i,q,true));assert.deepEqual(s.plan,preview.plan);
   assert.equal(s.quotas[i],q);assert(!Q.hire(s,i));
   assert(Q.valid(JSON.parse(JSON.stringify(s))));
 }
 assert.equal(s.staff.length,87);assert(s.spent>20000);assert(s.cash<0);
 assert(Q.advance(s));assert.equal(s.finish,"");assert(Q.valid(s));
 const next=Q.candidates(s)[2];assert(Q.hire(s,next));assert.equal(Q.mark(s,0,next),"–");
 assert(Q.assign(s,1,4,next));assert(Q.valid(s));
 s.freeBudget=false;assert(!Q.hire(s,Q.candidates(s)[0]));Q.advance(s);
 assert.equal(s.finish,"Budget épuisé");
});
test("Embauches pour couvrir un mois chargé sans heures supplémentaires ni mutation de la simulation",()=>{
 for(const q of [50,75,100]){
   const r=Q.defaults({});r.strict=q===75;
   r.jobs[2].crew=[[0,1,4],[1,0,3]];r.jobs[1].crew=[[1,1,0],[1,2,0]];
   const s=Q.prepare(58,"2027-01",r),before=JSON.stringify(s),a=Q.loadReport(s);
   assert(a.open>0);if(!r.strict)assert(a.excess>0);
   const p=Q.staffingPlan(s,q),g=p.game;
   assert.equal(JSON.stringify(s),before);
   assert.equal(p.report.open,0);assert.equal(p.report.excess,0);
   assert(p.recruits.length>6);assert(p.counts.every(n=>n>0));
   assert.equal(p.cost,s.cash-g.cash);assert.equal(g.spent,p.cost);
   for(const i of p.recruits){assert.equal(g.quotas[i],q);assert(Q.totals(g,i).hours>0);}
   assert.equal(Q.staffingPlan(g,q).recruits.length,0);
   g.freeBudget=true;
   while(!g.finish){
     assert(Q.valid(g));assert.equal(Q.forecast(g,g.day).extraHours,0);
     assert(Q.launch(g,true));assert(!Q.staffingPlan(g));assert(!Q.hire(g,Q.candidates(g)[2]));
     while(Q.dossier(g))assert(Q.decide(g,1));
     assert(Q.advance(g));
   }
   assert.equal(g.history.length,31);assert(Q.valid(JSON.parse(JSON.stringify(g))));
 }
});
test("Les journées closes et les dépassements réalisés restent inchangés",()=>{
 const r=Q.defaults({});r.target=48;
 const s=Q.prepare(8,"2026-12",r);s.freeBudget=true;
 for(let d=0;d<15;d++)Q.advance(s);
 const history=JSON.stringify(s.history),past=JSON.stringify(s.plan.slice(0,s.day));
 const worked=Q.loadReport(s).people.reduce((n,t)=>n+Math.max(0,t.done-t.limit),0);
 assert(worked>0);
 const p=Q.staffingPlan(s),g=p.game;
 assert.equal(JSON.stringify(g.history),history);assert.equal(JSON.stringify(g.plan.slice(0,s.day)),past);
 assert.equal(p.report.excess,worked);assert.equal(p.report.open,0);
 assert(p.recruits.every(i=>g.joined[i]===s.day));assert(Q.valid(g));
});
test("Répartir sur tout le mois pour éviter les contrats superflus",()=>{
 const s=Q.prepare(301,"2026-12",Q.defaults({}));
 const a=Q.loadReport(s),p=Q.staffingPlan(s);
 assert.equal(a.excess,336);assert.equal(p.recruits.length,3);
 assert.equal(p.report.excess,0);assert.equal(p.report.open,0);assert(Q.valid(p.game));
});

test("Retrait simulé, transfert ciblé, salaire et respect des repos sans dépassement",()=>{
 const s=Q.create(11,"2027-02");
 s.plan.forEach(r=>r.fill(Q.EMPTY));
 assert(Q.assign(s,0,4,7));assert(Q.assign(s,1,5,7));
 assert(Q.block(s,0,1,8,"C"));assert(Q.block(s,0,1,9,"R"));
 const before=JSON.stringify(s),p=Q.removalPreview(s,7),g=p.game;
 assert.equal(JSON.stringify(s),before);
 assert.equal(p.changes.length,2);assert.equal(p.vacant,0);
 assert.equal(p.savings,28*Q.wage(s,7));assert.equal(g.cash,s.cash);
 assert.equal(Q.forecast(g,0).payroll,Q.forecast(s,0).payroll-Q.wage(s,7));
 assert(!g.staff.includes(7));assert(!Q.assign(g,0,4,7));assert(!Q.hire(g,7));
 for(const {d,k,dest} of p.changes){
   assert(![7,8,9].includes(dest));assert.equal(g.plan[d][k],dest);assert(Q.compatible(dest,k,g,d));
 }
 assert.equal(Q.loadReport(g).excess,0);assert(Q.valid(g));
 assert(!Q.removalPreview(g,7));assert(!Q.removalPreview(g,-1));
});
test("Aucun remplaçant possible, sans création d’heures supplémentaires ni de renforts",()=>{
 const s=Q.create(7,"2027-03");
 for(const i of s.staff.filter(i=>i!==7&&Q.rankOf(i)===2)){
   s.plan[0]=s.plan[0].map(x=>x===i?Q.EMPTY:x);
   assert(Q.block(s,0,0,i,"R"));
 }
 const p=Q.removalPreview(s,7);
 assert.equal(p.vacant,1);assert.equal(p.game.plan[0][4],Q.EMPTY);
 assert.equal(Q.forecast(p.game,0).temp,0);assert(Q.valid(p.game));
 const g=Q.prepare(45,"2027-03",{...Q.defaults({}),target:48});
 const q=Q.removalPreview(g,7);
 assert(q.vacant>0);assert(Q.valid(q.game));
 for(const i of q.game.staff)assert(Q.totals(q.game,i).extra<=Q.totals(g,i).extra);
});
test("Les vacations, les interventions et les heures passées restent consultables après un départ",()=>{
 const s=Q.create(3,"2027-03");s.desk.deck=s.plan.map((_,i)=>i);
 Q.launch(s,true);const a=Q.mobile(s)[0];assert(a.ready);assert.equal(Q.removalPreview(s,a.i).from,1);
 assert(Q.decide(s,0,a.i));Q.advance(s);
 const p=Q.removalPreview(s,a.i),g=JSON.parse(JSON.stringify(p.game));
 assert.deepEqual(g.history,s.history);assert.deepEqual(g.plan[0],s.plan[0]);
 assert.equal(Q.totals(g,a.i).done,12);assert.equal(Q.mark(g,1,a.i),"–");
 assert.equal(Q.forecast(g,0).payroll,s.history[0].payroll);
 assert(Q.valid(g));assert(Q.launch(g,true));assert(Q.valid(g));
 g.departures[0].day=0;assert(!Q.valid(g));
});
test("Retrait de recrues à temps partiel, sauvegarde et renouvellement des candidatures",()=>{
 let s=Q.create(15,"2027-03");s.freeBudget=true;
 for(let n=0;n<12;n++){
   const i=Q.candidates(s)[2];assert(Q.hire(s,i,50));
   assert(Q.train(s,i));const p=Q.removalPreview(s,i);assert.equal(p.t.limit,78);assert.equal(p.t.hours,0);
   s=JSON.parse(JSON.stringify(p.game));assert(!s.course.includes(i));assert(Q.valid(s));
   assert(!Q.hire(s,i));assert.notEqual(Q.candidates(s)[2],i);
 }
 for(const i of s.staff.slice(0,12))s=Q.removalPreview(s,i).game;
 assert.equal(s.staff.length,10);assert(Q.valid(s));
 const next=Q.staffingPlan(s);assert(Q.valid(next.game));assert.equal(next.report.open,0);
 assert(next.recruits.every(i=>!s.departures.some(r=>r.i===i)));
});

test("Renommer les six postes conserve chaque place et le bilan des journées closes",()=>{
 const rules=Q.defaults({});
 rules.jobs.forEach((job,j)=>job.name="Secteur "+(j+1));
 rules.jobs[2].crew=[[0,0,3],[0,0,1]];
 const g=Q.prepare(115,"2027-01",rules);
 assert(Q.valid(g));assert.equal(Q.postName(g,0,2),"Secteur 3");
 Q.advance(g);
 const k=4+Q.stride*2;
 assert(Q.assign(g,1,4,Q.EMPTY));assert(Q.assign(g,1,k,Q.TEMP));
 const before=JSON.stringify(g.plan),ledger=Q.forecast(g,1),rules2=structuredClone(rules);
 rules2.jobs.forEach((job,j)=>job.name="Porte "+(j+1));
 assert.deepEqual(Q.configure(g,rules2),[]);
 assert.equal(JSON.stringify(g.plan),before);assert.deepEqual(Q.forecast(g,1),ledger);
 for(let j=0;j<6;j++){
   assert.equal(Q.postName(g,0,j),"Secteur "+(j+1));
   assert.equal(Q.postName(g,1,j),"Porte "+(j+1));
   assert.equal(Q.postName(g,30,j),"Porte "+(j+1));
 }
 assert(Q.valid(JSON.parse(JSON.stringify(g))));
 assert.equal(Q.postName(g,1,Q.jobIndex(k)),"Porte 3");
});
test("Noms de poste distincts, prise en charge des anciens plannings et caractères spéciaux",()=>{
 const s=Q.create(30,"2026-12");
 assert(Q.valid(s));assert.equal(Q.postName(s,0,4),"Atelier");
 const r=Q.defaults(s),before=JSON.stringify(s);
 for(const name of ["","   ",null,12,"X".repeat(Q.nameLimit+1),"Nom\nTrop","POSTE   DE GARDE"]){
   r.jobs[0].name=name;assert(!Q.configure(s,r));assert.equal(JSON.stringify(s),before);
 }
 r.jobs[0].name=Q.cleanName('  Entrée   "A" & B <Est>  ');
 assert(Q.configure(s,r));assert.equal(Q.postName(s,0,0),'Entrée "A" & B <Est>');
 Q.advance(s);assert(Q.configure(s,Q.defaults(s)));assert.equal(Q.postName(s,1,0),"PC incendie");
 assert.equal(Q.postName(s,0,0),'Entrée "A" & B <Est>');
 assert(Q.valid(s));
});
test("Renommage direct en service, sans toucher aux affectations ni aux vacations précédentes",()=>{
 const s=Q.prepare(51,"2027-03",Q.defaults({}));
 assert(Q.launch(s,true));while(Q.dossier(s))assert(Q.decide(s,1));Q.advance(s);
 assert(Q.launch(s,true));const state=JSON.stringify(s);
 const labels=Q.posts.map((_,j)=>"Unité "+(j+1));
 for(const bad of [[],[1,2,3],null,labels.map(()=>""),labels.map(()=>"Identique"),labels.map(()=>"x".repeat(41))]){
   assert.equal(Q.renamePosts(s,bad),false);assert.equal(JSON.stringify(s),state);
 }
 assert(Q.renamePosts(s,labels));
 const old=JSON.parse(state);
 assert.deepEqual(s.plan,old.plan);assert.deepEqual(s.history,old.history);
 assert.deepEqual(s.desk,old.desk);assert.deepEqual(Q.forecast(s,s.day),Q.forecast(old,old.day));
 assert(Q.valid(JSON.parse(JSON.stringify(s))));
 assert.equal(Q.postName(s,0,0),"PC incendie");
 assert.equal(Q.postName(s,1,0),"Unité 1");assert.equal(Q.postName(s,30,5),"Unité 6");
 while(Q.dossier(s))assert(Q.decide(s,1));Q.advance(s);
 assert(Q.renamePosts(s,Q.posts));assert.equal(Q.postName(s,1,0),"Unité 1");assert(Q.valid(s));
 s.finish="Budget épuisé";assert(!Q.renamePosts(s,labels));
});

test("Ajout et retrait au milieu du planning, avec trous, renforts et sauvegarde ancienne",()=>{
 const g=Q.create(17,"2026-12");
 g.rules.jobs.forEach(j=>delete j.id);
 assert(Q.valid(g));
 const r=Q.defaults(g);
 r.jobs[2].crew=[[0,0,3],[0,0,1]];
 assert(Q.configure(g,r));
 assert(Q.assign(g,0,28,Q.TEMP));
 const before=structuredClone(g);
 const next=structuredClone(r);
 next.jobs.splice(1,1);
 next.jobs.push(Q.newJob(next));
 const removed=Q.configure(g,next);
 assert.deepEqual(removed.map(x=>x.k),[2,3]);
 assert.equal(g.plan[0][2],before.plan[0][4]);
 assert.equal(g.plan[0][14],Q.EMPTY);
 assert.equal(g.plan[0][26],Q.TEMP);
 assert.equal(Q.idAt(g.rules,26),2);
 assert.equal(Q.grade(10,g,0),2);
 assert(!Q.need(g,0,11));
 assert.deepEqual(g.staff,before.staff);
 assert(Q.valid(g));
 const plus=structuredClone(next);
 plus.jobs.push(Q.newJob(plus));
 assert.deepEqual(Q.configure(g,plus),[]);
 assert.equal(g.plan[0][30],Q.TEMP);
 assert(Q.slots(g,0).includes(12));
 assert(Q.valid(JSON.parse(JSON.stringify(g))));
 assert.deepEqual(Q.configure(g,next),[]);
 assert.equal(g.plan[0][26],Q.TEMP);
});
test("Un seul poste mobile personnalisé, renommage, recrutement et bilan",()=>{
 const r=Q.defaults({});
 const custom=Q.newJob(r);
 custom.crew=[[1,1,1],[0,0,1]];
 r.jobs=[custom];
 const g=Q.prepare(27,"2027-02",r);
 assert(g);assert(Q.valid(g));
 assert.deepEqual(Q.slots(g,0),[0,1,2,4]);
 assert(Q.renamePosts(g,["Portail ouest"]));
 const before=structuredClone(g.plan[0]);
 assert(Q.launch(g,true));assert(Q.decide(g,1));Q.advance(g);
 assert(Q.configure(g,Q.defaults(g)));
 assert.deepEqual(g.plan[0],before);assert.equal(Q.postName(g,0,0),"Portail ouest");
 assert.equal(Q.grade(4,g,0),2);
 assert.equal(Q.forecast(g,0).count,4);
 assert.equal(Q.postName(g,1,0),"PC incendie");
 assert(Q.valid(g));assert(Q.valid(Q.staffingPlan(g).game));
});
test("Relève différée, sauvegarde et préservation de la journée en cours",()=>{
 let g=Q.prepare(37,"2027-03",Q.defaults({}));
 assert(Q.launch(g,true));
 const old=structuredClone(g);
 const r=structuredClone(g.rules);
 r.jobs.splice(0,2);r.jobs.push(Q.newJob(r));
 assert(Q.scheduleRules(g,r));
 assert.deepEqual(old.plan[0],g.plan[0]);assert.equal(g.plan[1].length,10);assert.equal(g.pendingFrom,1);
 assert.deepEqual(old.desk,g.desk);
 assert.deepEqual(old.rules,g.rules);
 assert(Q.valid(g));g=JSON.parse(JSON.stringify(g));
 assert(Q.renamePosts(g,["PC","Ronde","Accueil","Patrouille","Atelier","Quais"]));
 assert(Q.decide(g,1));assert(Q.advance(g));
 assert.equal(g.pendingRules,undefined);
 assert.equal(g.plan[0].length,12);assert.equal(g.plan[1].length,10);
 assert.equal(Q.postName(g,0,0),"PC");assert.equal(Q.postName(g,1,0),"Accueil");
 assert.deepEqual(g.plan[0],old.plan[0]);
 assert(Q.valid(g));
});
test("Aucun poste, doublons et calendriers après retrait",()=>{
 const r=Q.defaults({});
 assert(!Q.rulesOK({...r,jobs:[]}));
 assert(!Q.rulesOK({...r,jobs:[r.jobs[1],{...r.jobs[1],name:"Bis"}]}));
 r.jobs=r.jobs.slice(4);
 const g=Q.prepare(42,"2026-12",r);
 assert.deepEqual(Q.slots(g,0),[0,3]);
 g.calendar[1].event=6;
 assert.deepEqual(Q.slots(g,1),[]);
 assert.equal(Q.forecast(g,1).count,0);
});

const archive=require("../presentation/gestion/sauvegarde.js");
test("Préparation portable avec mois, seed, recrutement automatique et postes personnalisés",()=>{
 const rules=Q.defaults({});rules.jobs.push(Q.newJob(rules));rules.jobs[6].name="Porte <Est>";
 const input={setup:true,month:"2028-02",seed:4711,autoStart:true,rules};
 const copy=archive.read(JSON.stringify(archive.capture(input,"  Février  ")));
 assert.equal(copy.name,"Février");assert.equal(copy.kind,"preparation");assert(copy.autoStart);
 assert.equal(copy.game,undefined);assert.deepEqual(copy.rules,rules);
 assert.deepEqual(Q.prepare(copy.seed,copy.month,copy.rules),Q.prepare(4711,"2028-02",rules));
});
test("Copie de campagne indépendante, avec intervention, postes à la relève et réglages non appliqués",()=>{
 const game=Q.prepare(52,"2027-01",Q.defaults({}));
 assert(Q.launch(game,true));assert(Q.decide(game,1));
 const pending=Q.defaults({});pending.jobs.pop();
 assert(Q.scheduleRules(game,pending));
 const rules=structuredClone(pending);rules.jobs[0].name="PC central";
 const raw=JSON.stringify(archive.capture({game,rules,tab:"config",day:0}));
 const restored=archive.read(raw);
 assert.deepEqual(restored.game,game);assert.deepEqual(restored.rules,rules);
 Q.advance(game);
 assert.equal(game.rules.jobs.length,5);assert.equal(restored.game.rules.jobs.length,6);
 assert(Q.advance(restored.game));assert.deepEqual(restored.game,game);
 const next=archive.read(JSON.stringify(archive.capture({game,tab:"desk",day:1})));
 assert.deepEqual(next.game,game);
});
test("Les imports tronqués, incohérents ou d’un autre jeu sont refusés",()=>{
 const good=archive.capture({game:Q.create(19,"2027-01"),day:0,tab:"desk"});
 assert(archive.read(JSON.stringify(good)));
 for(const raw of ["","{","null","[]","false",JSON.stringify(good.game)])assert.equal(archive.read(raw),null);
 for(const edit of [
  a=>a.format="autre",a=>a.day=99,a=>a.tab="constructor",a=>a.at=null,
  a=>a.game.plan[0][0]=212,a=>a.game.desk=null,a=>a.game.rules.jobs=[],
  a=>a.game.finish="inconnu",a=>a.game.month="2027-20",a=>a.game.desk.deck=null,a=>a.rules={jobs:{}},
  a=>a.game.rules.jobs[1].name="PC incendie",a=>a.tab="config"
 ]){
  const copy=structuredClone(good);edit(copy);
  assert.equal(archive.read(JSON.stringify(copy)),null);
 }
});

test("Jour seul ou nuit seule, sans contrainte de chevauchement avec une vacation fermée",()=>{
 const r=Q.defaults({});
 Object.assign(r.jobs[0],{start:9,stop:21,from:18,to:6,crew:[[1,0,0],[0,0,0]],savedCrew:[[0,0,0],[2,1,1]]});
 Object.assign(r.jobs[1],{start:6,stop:18,from:21,to:9,crew:[[0,0,0],[0,1,0]]});
 assert(Q.rulesOK(r));
 const g=Q.prepare(94,"2027-02",r);
 assert(Q.valid(g));
 for(let d=0;d<g.plan.length;d++){
   const keys=Q.slots(g,d);
   assert(keys.includes(0)&&keys.includes(3));
   assert(!keys.includes(1)&&!keys.includes(2));
   assert(!Q.forecast(g,d).missing.some(k=>k===1||k===2));
   assert(!Q.assign(g,d,1,Q.TEMP));
 }
 const game=Q.staffingPlan(g).game;
 assert(Q.valid(game));
 assert(game.plan.every(row=>row[1]===Q.EMPTY&&row[2]===Q.EMPTY));
 const copy=archive.read(JSON.stringify(archive.capture({game,tab:"month",day:0})));
 assert.deepEqual(copy.game.rules.jobs[0].savedCrew,r.jobs[0].savedCrew);
 r.jobs[0].crew[1]=[1,0,0];
 assert.equal(Q.timeProblem(r.jobs[0]),"overlap");assert(!Q.rulesOK(r));
 r.jobs[0].crew[1]=[0,0,0];r.jobs[1].to=0;
 assert.equal(Q.timeProblem(r.jobs[1]),"night");assert(!Q.rulesOK(r));
 r.jobs[1].to=9;r.jobs[0].savedCrew[1]=[100,0,0];assert(!Q.rulesOK(r));
});
test("Retirer seulement les nuits libère les agents et les renforts, sans toucher au jour ni au passé",()=>{
 const g=Q.prepare(86,"2028-02",Q.defaults({}));
 assert(Q.launch(g,true));assert(Q.decide(g,1));Q.advance(g);
 assert(Q.assign(g,1,5,Q.TEMP));
 const before=structuredClone(g),next=structuredClone(g.rules);
 next.jobs[2].crew=[[0,0,1],[0,0,0]];
 const gone=Q.configure(g,next);
 assert(gone.some(x=>x.d===1&&x.k===5&&x.i===Q.TEMP));
 assert(gone.every(x=>x.k===5));
 assert.deepEqual(g.staff,before.staff);assert.deepEqual(g.history,before.history);
 assert.deepEqual(g.plan[0],before.plan[0]);
 assert.equal(Q.forecast(g,1).temp,0);
 for(let d=1;d<g.plan.length;d++){
   const row=before.plan[d].slice();row[5]=Q.EMPTY;
   assert.deepEqual(g.plan[d],row);
   assert.equal(Q.forecast(g,d).count,Q.forecast(before,d).count-1);
 }
 assert(Q.valid(g));assert(Q.configure(g,before.rules));assert(Q.need(g,1,5));
 assert.equal(g.plan[1][5],Q.EMPTY);
});
test("En service, retirer le jour modifie seulement les dates suivantes",()=>{
 const g=Q.prepare(10,"2027-02",Q.defaults({}));Q.launch(g,true);
 const next=structuredClone(g.rules);
 next.jobs[5].crew=[[0,0,0],[0,0,1]];next.jobs[5].daily=true;
 next.jobs[2].crew=[[0,0,0],[0,0,1]];
 assert(Q.scheduleRules(g,next));assert(Q.need(g,0,4));assert(Q.need(g,0,5));
 assert(!Q.need(g,1,4)&&Q.need(g,1,5));
 Q.decide(g,1);Q.advance(g);
 assert(Q.need(g,0,4));
 assert(!Q.need(g,1,4)&&Q.need(g,1,5));
 assert(!Q.need(g,1,10)&&Q.need(g,1,11));
 assert(Q.valid(g));
});

test("Retrait de nuit en service, reprise des anciennes sauvegardes et recalcul du mois",()=>{
 const g=Q.prepare(52,"2027-01",Q.defaults({}));
 assert(Q.launch(g,true));
 const next=structuredClone(g.rules);
 next.jobs[2].crew=[[0,0,1],[0,0,0]];
 assert(g.plan.slice(1).every(row=>row[5]!==Q.EMPTY));
 g.plan[7][5]=Q.TEMP;
 const old=structuredClone(g),report=Q.loadReport(g);
 const restore=game=>archive.read(JSON.stringify(archive.capture({game,tab:"month",day:0}))).game;
 const removed=Q.scheduleRules(g,next);
 assert.equal(removed.length,30);
 assert(removed.some(r=>r.i===Q.TEMP));
 assert.deepEqual(g.plan[0],old.plan[0]);
 assert.deepEqual(g.desk,old.desk);
 for(let d=1;d<31;d++){
   const row=old.plan[d].slice();row[5]=Q.EMPTY;
   assert.deepEqual(g.plan[d],row);
   assert(!Q.slots(g,d).includes(5));assert(!Q.forecast(g,d).missing.includes(5));
 }
 const hours=r=>r.people.reduce((sum,t)=>sum+t.hours,0);
 assert(hours(Q.loadReport(g))<hours(report));
 assert.deepEqual(restore(g),g);
 const migrated=restore({...old,pendingRules:next});
 assert.deepEqual(migrated,g);
 assert(Q.decide(migrated,1));assert(Q.advance(migrated));
 assert(Q.valid(migrated));assert.deepEqual(migrated.plan[0],old.plan[0]);
 for(const rows of [migrated.plan,Q.buildMonth(migrated).plan,Q.staffingPlan(migrated).game.plan]){
   assert(rows.slice(1).every(row=>row[5]===Q.EMPTY));
 }
});
test("Deux corrections avant la relève conservent les postes restants et retirent tous les rangs de nuit",()=>{
 const rules=Q.defaults({});rules.jobs[2].crew=[[0,0,1],[0,1,2]];
 const g=Q.prepare(19,"2027-04",rules);
 assert(Q.launch(g,true));
 const changed=structuredClone(rules);changed.jobs.splice(1,1);
 assert(Q.scheduleRules(g,changed));assert(Q.valid(g));
 const before=structuredClone(g.plan);
 const next=structuredClone(changed);next.jobs[1].crew[1]=[0,0,0];
 assert(Q.scheduleRules(g,next));assert(Q.valid(g));
 assert.deepEqual(g.plan[0],before[0]);
 for(let d=1;d<g.plan.length;d++){
   assert.equal(g.plan[d][2],before[d][2]);assert.equal(g.plan[d][3],Q.EMPTY);
   assert.equal(g.plan[d][4],before[d][4]);assert(!Q.need(g,d,3));
 }
 const plan=structuredClone(g.plan);
 assert(Q.decide(g,1));assert(Q.advance(g));assert(Q.valid(g));
 assert.deepEqual(g.plan,plan);
});
test("Réduire l’effectif initial avant planification et sauvegarder la préparation",()=>{
 const rules={...Q.defaults({}),excluded:[0,4,7,9,25]};
 const data={setup:true,seed:91,month:"2027-01",autoStart:true,rules};
 const copy=archive.read(JSON.stringify(archive.capture(data)));
 const g=Q.prepare(copy.seed,copy.month,copy.rules);
 assert.equal(g.staff.length,17);assert(Q.valid(g));
 assert.equal(g.departures,undefined);
 for(const game of [g,Q.staffingPlan(g).game]){
   assert(Q.valid(game));assert(archive.read(JSON.stringify(archive.capture({game,day:0,tab:"desk"}))));
   for(const i of rules.excluded){
     assert(!game.staff.includes(i));assert(!game.plan.some(row=>row.includes(i)));
     assert(!Q.hire(game,i));
   }
 }
 assert(!Q.rulesOK({...rules,excluded:[0,0]}));assert(!Q.rulesOK({...rules,excluded:[500]}));
 const none=Q.prepare(51,"2027-02",{...rules,excluded:Q.initialStaff()});
 assert(Q.valid(none));assert.equal(none.staff.length,0);
 assert(Q.valid(Q.staffingPlan(none).game));
});
test("Retrait simultané APS et SSIAP sans remplacement entre sortants ni heures supplémentaires",()=>{
 const s=Q.prepare(25,"2027-04",Q.defaults({}));s.freeBudget=true;
 const recruit=Q.candidates(s)[1];assert(Q.hire(s,recruit,50,true));
 assert(Q.launch(s,true));assert(Q.decide(s,1));Q.advance(s);
 const ids=[0,5,8,9,recruit],before=structuredClone(s),p=Q.removalPreview(s,ids),g=p.game;
 assert.deepEqual(s,before);assert.deepEqual(g.plan[0],s.plan[0]);assert.deepEqual(g.history,s.history);
 assert.equal(g.staff.length,s.staff.length-ids.length);assert.equal(g.departures.length,ids.length);
 assert.equal(p.changes.length,s.plan.slice(1).flat().filter(i=>ids.includes(i)).length);
 assert.equal(p.vacant,p.changes.filter(x=>x.dest===Q.EMPTY).length);
 for(const {i,d,k,dest} of p.changes){
   assert(ids.includes(i)&&!ids.includes(dest));assert.equal(g.plan[d][k],dest);
   assert(dest===Q.EMPTY||Q.compatible(dest,k,g,d));
 }
 for(const i of g.staff)assert(Q.totals(g,i).extra<=Q.totals(s,i).extra);
 assert(Q.valid(g));assert(!Q.removalPreview(g,ids));assert(!Q.removalPreview(g,[]));assert(!Q.removalPreview(s,[0,0]));
 assert(!Q.buildMonth(g).plan.slice(1).flat().some(i=>ids.includes(i)));
 assert.deepEqual(archive.read(JSON.stringify(archive.capture({game:g,tab:"month",day:1}))).game,g);
});
test("Départs pendant une intervention, nouveau retrait, modification des postes et relève",()=>{
 let s=Q.prepare(7,"2027-03",Q.defaults({}));assert(Q.launch(s,true));
 const i=Q.mobile(s).find(x=>x.ready).i;assert(Q.decide(s,0,i));
 const first=Q.removalPreview(s,[i,0]),g=first.game;
 assert.deepEqual(g.plan[0],s.plan[0]);assert.deepEqual(Q.outcome(g),Q.outcome(s));
 assert.equal(Q.mark(g,1,i),"–");assert(!Q.removalPreview(g,i));
 const next=structuredClone(s.rules);next.jobs[2].crew=[[0,0,1],[0,0,0]];
 assert(Q.scheduleRules(g,next));assert(Q.valid(g));
 const j=g.staff.find(x=>!Q.leaving(g,x)&&x>7);
 const game=Q.removalPreview(g,j).game;assert(Q.valid(game));
 const ids=[i,0,j];
 assert.equal(Q.forecast(game,1).payroll,Q.forecast(s,1).payroll-ids.reduce((sum,id)=>sum+Q.wage(s,id),0));
 assert(!game.plan.slice(1).flat().some(x=>ids.includes(x)));
 assert(!Q.valid({...game,pendingDepartures:[j,j]}));assert(!Q.valid({...game,pendingDepartures:[500]}));
 const saved=archive.read(JSON.stringify(archive.capture({game,tab:"desk",day:0}))).game;
 assert.deepEqual(saved,game);assert(Q.advance(saved));assert(Q.valid(saved));
 assert.equal(saved.pendingDepartures,undefined);assert.equal(saved.history[0].records[0].agent,i);
 assert.equal(saved.departures.length,3);assert.equal(saved.staff.length,19);
 assert(saved.plan.slice(1).every(row=>row[5]===Q.EMPTY));
 assert(!Q.staffingPlan(saved).game.plan.slice(1).flat().some(x=>ids.includes(x)));
});
test("Un temps plein peut reprendre une nuit grâce à un échange sur une autre date",()=>{
 const r=Q.defaults({});r.strict=true;
 const s=Q.prepare(6,"2027-02",r);
 assert.equal(Q.loadReport(s).open,0);assert.equal(Q.loadReport(s).excess,0);
 assert(s.staff.filter(i=>Q.rankOf(i)===2).every(i=>Q.totals(s,i).hours===156));
 // Isoler deux APS. Le premier est à sa cible et le second est absent le dernier jour.
 const rules=Q.defaults({});rules.strict=true;rules.target=48;
 rules.excluded=Q.initialStaff().filter(i=>![7,8].includes(i));
 rules.jobs=[rules.jobs[2]];rules.jobs[0].crew=[[0,0,1],[0,0,0]];
 const g=Q.prepare(31,"2027-02",rules);
 g.calendar.forEach(c=>c.absent=[]);g.plan.forEach(row=>row[0]=Q.TEMP);
 for(const d of [0,2,4,6])g.plan[d][0]=7;
 for(const d of [1,3,5])g.plan[d][0]=8;
 g.plan[27][0]=Q.EMPTY;g.calendar[27].absent=[8];
 assert(Q.valid(g));assert.equal(Q.buildMonth(g).missing,1);
 const before=structuredClone(g),p=Q.balance(g,true),game={...g,plan:p.plan};
 assert.deepEqual(g,before);assert.equal(p.added,1);assert.equal(p.moves,1);
 assert.equal(p.report.open,0);assert.equal(p.report.excess,0);assert.equal(p.plan[27][0],7);
 for(const i of [7,8])assert.equal(Q.totals(game,i).hours,48);
 assert(Q.valid(game));assert.equal(p.plan[20][0],Q.TEMP);
});
test("Libérer un SSIAP 2 pour le PC sans déclasser la qualification exigée",()=>{
 const rules=Q.defaults({});rules.jobs=rules.jobs.slice(0,2);
 rules.excluded=Q.initialStaff().filter(i=>![0,3,7].includes(i));
 const s=Q.prepare(48,"2027-01",rules);
 s.plan.forEach(row=>row.fill(Q.TEMP));s.plan[0]=[Q.EMPTY,Q.TEMP,0,Q.TEMP];
 const p=Q.balance(s,true);assert.deepEqual(p.plan[0],[0,Q.TEMP,3,Q.TEMP]);
 assert(Q.valid({...s,plan:p.plan}));assert.equal(p.report.open,0);
 assert(Q.block(s,0,0,3,"C"));assert.equal(Q.balance(s,true).report.open,1);
 assert.deepEqual(Q.gapReport(s)[0].reasons,{"Déjà en poste":1});
});
test("Partager les heures avec une nouvelle recrue même sans dépassement",()=>{
 const r=Q.defaults({});r.jobs=[r.jobs[2]];r.jobs[0].crew=[[0,0,1],[0,0,0]];
 const s=Q.prepare(51,"2027-01",r),i=Q.candidates(s)[2];
 assert.equal(Q.loadReport(s).excess,0);assert(Q.hire(s,i,100,true));
 const hours=s.staff.filter(j=>Q.rankOf(j)===2).map(j=>Q.totals(s,j).hours);
 assert(Math.min(...hours)>0);assert(Math.max(...hours)-Math.min(...hours)<=12);
 assert.equal(Q.loadReport(s).open,0);assert(Q.valid(s));
});
test("Répartition en service après un départ, sans modifier la journée ni rouvrir les nuits",()=>{
 const g=Q.prepare(99,"2027-01",Q.defaults({}));assert(Q.launch(g,true));
 const s=Q.removalPreview(g,[7,8]).game;
 const jobs=structuredClone(g.rules);jobs.jobs[2].crew=[[0,0,1],[0,0,0]];
 assert(Q.scheduleRules(s,jobs));s.plan[1][4]=Q.EMPTY;
 const p=Q.balance(s,true);
 assert.deepEqual(p.plan[0],s.plan[0]);assert(p.plan.slice(1).every(row=>row[5]===Q.EMPTY&&!row.includes(7)&&!row.includes(8)));
 assert(Q.valid({...s,plan:p.plan}));assert(p.report.excess<=Q.loadReport(s).excess);
});
