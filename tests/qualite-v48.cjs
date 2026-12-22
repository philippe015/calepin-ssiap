"use strict";
const {test}=require("node:test"),A=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js"),P=require("../presentation/gestion/paie.js");
const M=require("../presentation/gestion/navigation-mois.js"),S=require("../presentation/gestion/sauvegarde.js");
const storage=()=>{const data=new Map();return {getItem:k=>data.get(k)??null,setItem:(k,v)=>data.set(k,v)};};
const prepare=(month="2027-02")=>Q.prepare(94,month,Q.defaults({}));
function blank(month){
  const g=prepare(month);
  g.calendar.forEach(c=>c.absent=[]);g.plan.forEach(row=>row.fill(Q.EMPTY));
  return g;
}
function reopen(g){
  const snapshot=S.capture({setup:false,game:g,tab:"desk",day:g.day});
  return S.read(JSON.stringify(snapshot))?.game;
}
// Vérification indépendante du moteur, heure par heure, en UTC pour ne pas
// introduire les changements d'heure de la machine exécutant les tests.
function checkWeeks(...months){
  const hours=new Map();
  for(const g of months){
    A(Q.valid(g));
    const first=Date.parse(g.month+"-01T00:00:00Z")/3600000;
    g.plan.forEach((row,d)=>row.forEach((i,k)=>{
      if(i<0)return;
      const z=Q.shift(g,d,k);
      for(let h=z.start;h<z.end;h++){
        const key=i+"/"+Math.floor((first+24*d+h+72)/168);
        const total=(hours.get(key)||0)+1;
        A(total<=48,g.month+" J"+(d+1)+" agent "+i+" atteint "+total+" h");
        hours.set(key,total);
      }
    }));
  }
}
test("Plafond hebdomadaire sur quatre mois auparavant en dépassement, sans poste vacant",()=>{
  for(const month of ["2026-12","2027-01","2027-02","2027-03"]){
    const s=prepare(month);
    checkWeeks(s);A.equal(Q.loadReport(s).open,0);
    const auto=Q.autoDistribute(s,true);
    checkWeeks({...s,plan:auto.plan});A.equal(auto.report.open,0);
  }
});
test("48 h autorisées, refus de la cinquième journée et de la nuit à cheval sur deux semaines",()=>{
  const s=blank();
  for(const d of [0,1,3,4])A(Q.assign(s,d,4,7));
  A.match(Q.status(s,6,Q.view(s,6),7,4),/48 h/);
  A.equal(Q.assign(s,6,4,7),false);A.equal(Q.assign(s,6,5,7),false);
  A(Q.assign(s,7,4,7));checkWeeks(s);
  const t=blank();
  for(const d of [8,9,11,12])A(Q.assign(t,d,4,7));
  A.equal(Q.assign(t,6,5,7),false);
  A(Q.assign(t,6,4,7));checkWeeks(t);
});
test("Une ancienne sauvegarde en dépassement reste lisible et réparable sans réécrire le passé",()=>{
  const s=blank();
  for(const d of [0,1,3,4,6])s.plan[d][4]=7;
  s.freeBudget=true;A(Q.advance(s));A(Q.launch(s,false));A.deepEqual(reopen(s),s);
  const old=structuredClone(s);
  const p=Q.autoDistribute(s,true);
  A.deepEqual(s,old);A.deepEqual(p.plan.slice(0,2),s.plan.slice(0,2));
  checkWeeks({...s,plan:p.plan});
  const h=Q.completeWithHiring(s);
  A(h);checkWeeks(h.game);A.deepEqual(s,old);
});
test("Une modification de durée libère uniquement la vacation qui ferait dépasser le plafond",()=>{
  const s=blank(),rules=structuredClone(s.rules);
  Object.assign(rules.jobs[2],{stop:15,flex:true});A(Q.configure(s,rules));
  for(const d of [0,1,3,4,6])A(Q.assign(s,d,4,7));
  const removed=Q.configure(s,Q.defaults({}));
  A.deepEqual(removed,[{i:7,d:6,k:4}]);checkWeeks(s);
});
test("Janvier vers février 2027, six heures du dimanche soir reportées sur le lundi 1er",()=>{
  const jan=blank("2027-01");A(Q.assign(jan,30,5,7));
  const feb=M.switchTo(storage(),Q,P,jan,"2027-02").game;
  A.equal(feb.weekStart[7],6);checkWeeks(jan,feb);A.deepEqual(reopen(feb),feb);
  feb.weekStart[7]=-1;A.equal(reopen(feb),undefined);
});
test("Les réglages actifs et désactivés suivent le nouveau mois, le service reste dans son mois",()=>{
  const modes={commercial48:true,attendance:true,pauseMode:false,incidents46:true,chief:true,dual:false,
    visits:true,ssi:false,video:true,extendedVideo:false,radio:true,maintenance:false,double:true};
  const store=storage(),s=prepare("2026-12");Object.assign(s.desk,modes);
  const g=Q.sign48(s,true,1);A(g);g.desk.note="Note de décembre";
  const jan=M.switchTo(store,Q,P,g,"2027-01").game;
  for(const [k,v] of Object.entries(modes))A.equal(jan.desk[k],v,k);
  A(!jan.desk.active);A(!jan.desk.deal48);A(!jan.desk.note);A.equal(jan.history.length,0);
  checkWeeks(g,jan);jan.desk.attendance=false;
  const back=M.switchTo(store,Q,P,jan,g.month).game;
  A.deepEqual(back,g);A.deepEqual(M.switchTo(store,Q,P,back,jan.month).game,jan);
});
test("Projection des douze mois de 2027, semaines et fins de nuit entre deux mois",async()=>{
  const months=await P.annual(Q,prepare("2026-12"),2027);
  A.equal(months.length,12);checkWeeks(...months);
});
test("Observation caméra en attente, reprise, refus d'un indice impossible et validation unique",()=>{
  const s=prepare();Object.assign(s.desk,{chief:true,radio:true,video:true});A(Q.launch(s,true));
  for(let n=0;n<20&&Q.dossier(s)?.task!=="camera";n++)A(Q.decide(s,1));
  A.equal(Q.dossier(s).task,"camera");s.desk.sightingDraft=2;
  const g=reopen(s);A.equal(g.desk.sightingDraft,2);
  s.desk.sightingDraft=3;A.equal(reopen(s),undefined);
  A.equal(Q.decide(g,99),false);A.equal(g.desk.sightingDraft,2);
  A(Q.decide(g,1,null,"",g.desk.sightingDraft));A.equal(g.desk.sightingDraft,undefined);
  A.equal(reopen(g).desk.records.at(-1).sighting,2);
  g.desk.sightingDraft=1;A.equal(reopen(g),undefined);
});
