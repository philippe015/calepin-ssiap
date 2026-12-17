"use strict";
// Un jour de jeu = deux vacations. Paramètres d’équilibrage fictifs.
const Direction=(()=>{
  const names=["Aïcha Benali","Malik Diallo","Jade Martin","Romain Petit","Nora Costa","Lucas Morel","Sarah Le Gall",
    "Linh Nguyen","Hugo Simon","Idriss Sow","Chloé Roy","Marc Bernard","Éva Garcia","Nabil Kaci",
    "Maya Durand","Thomas Leroy","Léa Robert","Samir Cohen","Lou Dubois","Karim Meyer"];
  const roles=["SSIAP 2","SSIAP 1","APS"];
  const grades=[0,0,0,1,1,1,1,2,2,2,2,2,2,2,0,1,2,2,1,0];
  const salary=[105,87,78],fees=[310,245,215],hiring=[670,530,460],training=280;
  const posts=["PC incendie","Ronde incendie","Poste de garde","Patrouille","Atelier","Quais"];
  const gradesNeeded=[0,1,2,2,1,2];
  const sector=["Chef d’équipe","Bâtiments et énergie","Accès principal","Périmètre et parking","Production","Flux logistiques"];
  const events=[
    ["Reprise de la production","La ligne 2 redémarre ce matin. Les expéditions se poursuivent cette nuit.",[8,11]],
    ["Arrêt de ligne","Les techniciens interviennent à l’atelier sur les deux vacations.",[8,9]],
    ["Livraisons en série","Deux convois supplémentaires sont annoncés aux quais en journée.",[10]],
    ["Chantier de nuit","Un prestataire intervient en production pendant la fermeture.",[9]],
    ["Inventaire général","Le comptage des stocks mobilise les quais de jour comme de nuit.",[10,11]],
    ["Production continue","L’usine passe en cadence maximale. L’atelier et les quais restent actifs 24 h.",[8,9,10,11]],
    ["Activité réduite","La ligne et les quais sont à l’arrêt. Profitez-en pour organiser les repos ou les formations.",[]],
    ["Extension des horaires","Les quais ouvrent plus tôt. Une seconde équipe est attendue à l’atelier ce soir.",[9,10]],
    ["Commande urgente","L’atelier tourne en continu. Un départ de marchandises est prévu cette nuit.",[8,9,11]],
    ["Visite du siège","La direction visite l’atelier et les quais ce matin.",[8,10]],
    ["Expéditions du soir","Le dernier transporteur attend un chargement après 18 h.",[11]],
    ["Montée en cadence","Deux équipes se relaient en production et un arrivage est prévu en journée.",[8,9,10]]
  ];
  const EMPTY=-1,TEMP=-2,days=30;
  const range=n=>Array.from({length:n},(_,i)=>i);
  const grade=k=>gradesNeeded[Math.floor(k/2)];
  const compatible=(i,k)=>grades[i]===grade(k)||(grades[i]===0&&grade(k)===1);
  const need=(s,d,k)=>k<8||events[s.calendar[d].event][2].includes(k);
  const slots=(s,d)=>range(12).filter(k=>need(s,d,k));
  const price=(s,i,k,d=s.day)=>(s.trained.includes(i)||d>s.day&&s.course.includes(i)?24:30)+5*(k%2);
  const lastDay=s=>Math.min(days-1,s.day+6);
  function create(seed=Date.now()){
    let t=seed>>>0;
    const random=n=>{t=(Math.imul(1664525,t)+1013904223)>>>0;return Math.floor(t*n/4294967296);};
    const calendar=range(days).map(d=>{
      const event=d===0?0:d===29||d%7===5?5:d%7===6?6:1+random(11);
      const absent=d===0?[]:range(d%5===3?2:d%3?1:0).map(()=>random(14));
      return {event,absent:[...new Set(absent)]};
    });
    const s={day:0,cash:4500,ratings:[85,85],staff:range(14),trained:[],course:[],spent:0,
      energy:names.map(()=>100),worked:names.map(()=>0),night:[],calendar,
      plan:range(days).map(()=>Array(12).fill(EMPTY)),history:[],finish:""};
    [0,1,3,4,7,8,9,10].forEach((i,k)=>s.plan[0][k]=i);
    return s;
  }
  function status(s,d,a,i,k){
    if(!s.staff.includes(i))return "À recruter";
    if(s.calendar[d].absent.includes(i))return "Absence";
    if(d===s.day&&s.course.includes(i))return "Formation";
    if(k!=null){
      if(!compatible(i,k))return "Autre spécialité";
      if(k%2===0&&a.night.includes(i))return "Repos après nuit";
      if(a.energy[i]<price(s,i,k,d))return "Fatigue";
    }
    return "";
  }
  function next(s,d,a,row){
    const night=[],energy=a.energy.map((v,i)=>{
      const k=row.indexOf(i);
      if(k<0)return Math.min(100,v+50);
      if(k%2)night.push(i);
      return v-price(s,i,k,d);
    });
    return {energy,night};
  }
  function view(s,d){
    let a={energy:s.energy,night:s.night};
    for(let n=s.day;n<d;n++)a=next(s,n,a,s.plan[n]);
    return a;
  }
  function legal(s,d){return !s.finish&&Number.isInteger(d)&&d>=s.day&&d<=lastDay(s);}
  // Une modification en amont peut rendre une vacation ultérieure impossible.
  function reconcile(s){
    let a=view(s,s.day),removed=[];
    for(let d=s.day;d<=lastDay(s);d++){
      const row=s.plan[d];
      row.forEach((i,k)=>{
        if(i>=0&&status(s,d,a,i,k)){removed.push({d,i,k});row[k]=EMPTY;}
      });
      a=next(s,d,a,row);
    }
    return removed;
  }
  function assign(s,d,k,i){
    if(!legal(s,d)||!slots(s,d).includes(k)||!Number.isInteger(i)||i<TEMP)return false;
    const row=s.plan[d];
    if(i>=0&&(status(s,d,view(s,d),i,k)||row.includes(i)&&row[k]!==i))return false;
    row[k]=i;
    return reconcile(s);
  }
  function swap(s,d,k,j){
    if(!legal(s,d)||k===j||![k,j].every(x=>slots(s,d).includes(x)&&s.plan[d][x]>=0))return false;
    const row=s.plan[d],a=view(s,d);
    if(status(s,d,a,row[k],j)||status(s,d,a,row[j],k))return false;
    [row[k],row[j]]=[row[j],row[k]];
    return reconcile(s);
  }
  function fill(s,d){
    if(!legal(s,d))return false;
    const row=s.plan[d],a=view(s,d);
    for(const k of slots(s,d)){
      if(row[k]!==EMPTY)continue;
      const rank=i=>a.energy[i]+(grades[i]===grade(k)?28:0)+(k%2&&a.night.includes(i)?10:0)-s.worked[i]*0.3;
      const i=s.staff.filter(i=>!row.includes(i)&&!status(s,d,a,i,k)).sort((i,j)=>rank(j)-rank(i))[0];
      if(i!=null)row[k]=i;
    }
    return reconcile(s);
  }
  function hire(s,i){
    if(s.finish||!Number.isInteger(i)||!names[i]||s.staff.includes(i)||s.cash<hiring[grades[i]])return false;
    s.staff.push(i);s.spent+=hiring[grades[i]];s.cash-=hiring[grades[i]];return true;
  }
  function train(s,i){
    if(s.finish||!s.staff.includes(i)||s.trained.includes(i)||s.plan[s.day].includes(i)||status(s,s.day,s,i)||s.cash<training)return false;
    s.course.push(i);s.spent+=training;s.cash-=training;return true;
  }
  function forecast(s,d){
    const keys=slots(s,d),row=s.plan[d],missing=[],loss=[0,0];
    const payroll=s.staff.reduce((n,i)=>n+salary[grades[i]],0);
    let premiums=0,temp=0;
    for(const k of keys){
      if(row[k]===EMPTY){missing.push(k);loss[grade(k)===2?1:0]+=k<2?14:8;}
      else if(row[k]===TEMP)temp+=fees[grade(k)];
      else if(k%2)premiums+=25;
    }
    const income=1630+(keys.length-8)*135,penalty=missing.length*190;
    const net=income-penalty-payroll-premiums-temp-150;
    return {income,penalty,payroll,premiums,temp,net,missing,loss,count:keys.length,hits:keys.length-missing.length};
  }
  function advance(s){
    if(s.finish)return false;
    const d=s.day,row=s.plan[d],f=forecast(s,d);
    s.cash+=f.net;
    s.ratings=s.ratings.map((v,r)=>Math.max(0,Math.min(100,v+(f.loss[r]?-f.loss[r]:2))));
    Object.assign(s,next(s,d,s,row));
    row.forEach(i=>{if(i>=0)s.worked[i]++;});
    s.trained.push(...s.course);
    s.history.push({...f,spent:s.spent,cash:s.cash,ratings:s.ratings.slice()});
    s.course=[];s.spent=0;
    if(s.cash<0)s.finish="Budget épuisé";
    else if(s.ratings.includes(0))s.finish="Contrat interrompu";
    else if(d===days-1)s.finish=s.ratings.every(v=>v>=75)?"Contrat renouvelé":"Contrat non renouvelé";
    else s.day++;
    return f;
  }
  function valid(s){
    const ints=(a,max)=>Array.isArray(a)&&a.every(n=>Number.isInteger(n)&&n>=0&&n<=max);
    const ids=a=>ints(a,names.length-1)&&new Set(a).size===a.length;
    if(!s||!ints([s.day],29)||typeof s.finish!=="string"||!Number.isSafeInteger(s.cash)||!ints([s.spent],20000)
      ||!ids(s.staff)||s.staff.length<14||!ids(s.night)||!ids(s.course)||!ids(s.trained)
      ||!ints(s.ratings,100)||s.ratings.length!==2||!ints(s.energy,100)||s.energy.length!==names.length
      ||!ints(s.worked,30)||s.worked.length!==names.length||!Array.isArray(s.history)||s.history.length!==s.day+Number(!!s.finish)
      ||!s.history.every(f=>f&&ints([f.hits,f.count],12)&&Number.isInteger(f.net)&&Number.isInteger(f.cash)&&ints(f.missing,11)&&ints(f.ratings,100))
      ||!Array.isArray(s.calendar)||s.calendar.length!==days||!s.calendar.every(c=>c&&ints([c.event],events.length-1)&&ids(c.absent))
      ||!Array.isArray(s.plan)||s.plan.length!==days)return false;
    let a=view(s,s.day);
    return s.plan.every((row,d)=>{
      if(!Array.isArray(row)||row.length!==12||!ids(row.filter(i=>i>=0))||!row.every((i,k)=>i===EMPTY||
        (need(s,d,k)&&(i===TEMP||s.staff.includes(i)&&compatible(i,k)&&(d<s.day||s.finish||!status(s,d,a,i,k))))))return false;
      if(d>=s.day&&!s.finish)a=next(s,d,a,row);
      return true;
    });
  }
  return {names,roles,grades,salary,fees,hiring,training,posts,sector,events,EMPTY,TEMP,days,grade,compatible,need,slots,price,lastDay,create,status,view,assign,swap,fill,hire,train,forecast,advance,valid};
})();
if(typeof module!=="undefined")module.exports=Direction;
