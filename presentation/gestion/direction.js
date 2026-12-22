"use strict";
// Un jour de jeu = deux vacations. Paramètres d’équilibrage fictifs.
const Direction=(()=>{
  const names=["Aïcha Benali","Malik Diallo","Jade Martin","Romain Petit","Nora Costa","Lucas Morel","Sarah Le Gall",
    "Linh Nguyen","Hugo Simon","Idriss Sow","Chloé Roy","Marc Bernard","Éva Garcia","Nabil Kaci",
    "Maya Durand","Thomas Leroy","Léa Robert","Samir Cohen","Lou Dubois","Karim Meyer",
    "Éric Brun","Amel Hamdi","Victor Caron","Inès Lamy","Paul Chevalier","Fatou Ndiaye","Axel Henry","Yasmine André"];
  const roles=["SSIAP 2","SSIAP 1","APS"];
  const grades=[0,0,0,1,1,1,1,2,2,2,2,2,2,2,0,1,2,2,1,0,0,0,1,1,2,2,2,2];
  // Les identifiants historiques sont inchangés. Chaque série suivante
  // fournit un nouveau candidat par qualification, sans registre global mutable.
  const given=["Sofia","Kamel","Boris","Anna","Basile","Jules","Yanis","Océane","Cyril","Naïma","Claire","Rémi","Anne","Lila","Enzo","Diane","Ali","Luc","Rita","Léna","Noé","Farid","Camille","Lucie","Mehdi","Gabriel","Jérôme","Nina","Hakim","Elsa","Alain","Zoé"];
  const family=["Roux","Garnier","Guérin","Leroy","Saïdi","Perret","Lambert","Carrel","Gomes","Huet","Oumar","Julien","Lang","Lopez","Baron","Henry","Rossi"];
  function nameOf(i,s){
    if(s?.profiles?.[i])return s.profiles[i].name;
    if(i<names.length)return names[i];
    const x=i-names.length,cycle=Math.floor(x/given.length);
    return given[x%given.length]+(cycle?"-"+(cycle+1):"")+" "+family[(x+cycle)%family.length];
  }
  const rankOf=i=>i<grades.length?grades[i]:(i-grades.length)%roles.length;
  const departed=(s,i)=>s.departures?.find(r=>r.i===i);
  const known=(s,i)=>s.staff.includes(i)||!!departed(s,i);
  const leaving=(s,i)=>s.pendingDepartures?.includes(i)===true;
  const employed=(s,i,d)=>known(s,i)&&d>=s.joined[i]&&d<(departed(s,i)?.day??Infinity)&&!(d>s.day&&leaving(s,i))&&!(s.employmentGaps||[]).some(r=>r.i===i&&d>=r.from&&d<r.to);
  function candidate(s,g){
    const fixed=[[14,19],[15,18],[16,17]][g].find(i=>!known(s,i));
    if(fixed!==undefined)return fixed;
    // Un matricule déjà associé à une journée clôturée reste réservé.
    let next=names.length+g;
    for(const i of s.staff)if(i>=next&&rankOf(i)===g)next=i+roles.length;
    for(const {i} of s.departures||[])if(i>=next&&rankOf(i)===g)next=i+roles.length;
    return next;
  }
  const candidates=s=>roles.map((_,g)=>candidate(s,g));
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
  // Paramètres du jeu, sans valeur réglementaire.
  const defaults=s=>({target:156,strict:false,rate:s.legacy?0:10,
    jobs:gradesNeeded.map((r,id)=>({id,day:r,night:r,start:6,stop:18,from:18,to:6}))});
  const initialStaff=()=>[...range(14),...range(8).map(i=>i+20)];
  const exclusionsOK=a=>Array.isArray(a)&&new Set(a).size===a.length&&a.every(i=>initialStaff().includes(i));
  function initRules(s){
    s.rules??=defaults(s);
    s.quotas??=s.energy.map(()=>100);
  }
  // L'identifiant suit le poste, même si sa colonne change. Les anciennes
  // sauvegardes sans identifiant ont toujours les six postes dans l'ordre.
  const jobId=(job,j)=>job.id??j;
  const indexOfId=(r,id)=>r.jobs.findIndex((job,j)=>jobId(job,j)===id);
  const eventJob=id=>id===4||id===5;
  // Calendrier indépendant pour chaque vacation. Les anciennes sauvegardes
  // gardent leur couverture fixe ou leur activité variable historique.
  const serviceDays=(job,t,id=job.id)=>job.serviceDays?.[t]??(eventJob(id)&&!job.daily?"activity":"both");
  const serviceDayLabel=mode=>({both:"Tous les jours",weekday:"Lundi–vendredi",weekend:"Samedi–dimanche",activity:"Selon activité"})[mode];
  const date=(month,d)=>new Date(Date.parse(month+"-01T00:00:00Z")+d*86400000);
  const iso=d=>d.toISOString().slice(0,10);
  function easter(y){
    const a=y%19,b=Math.floor(y/100),c=y%100,d=Math.floor(b/4),e=b%4,f=Math.floor((b+8)/25),g=Math.floor((b-f+1)/3),h=(19*a+b-d-g+15)%30,i=Math.floor(c/4),k=c%4,l=(32+2*e+2*i-h-k)%7,m=Math.floor((a+11*h+22*l)/451),n=h+l-7*m+114;
    return new Date(Date.UTC(y,Math.floor(n/31)-1,n%31+1));
  }
  const cache=new Map();
  function holidays(y){
    if(cache.has(y))return cache.get(y);
    const result=new Map(Object.entries({"01-01":"Jour de l’an","05-01":"Fête du Travail","05-08":"Victoire 1945","07-14":"Fête nationale","08-15":"Assomption","11-01":"Toussaint","11-11":"Armistice","12-25":"Noël"}).map(([k,v])=>[y+"-"+k,v]));
    for(const [offset,name] of [[1,"Lundi de Pâques"],[39,"Ascension"],[50,"Lundi de Pentecôte"]])result.set(iso(new Date(+easter(y)+offset*86400000)),name);
    cache.set(y,result);return result;
  }
  const holiday=(month,d)=>{const t=date(month,d);return holidays(t.getUTCFullYear()).get(iso(t))||"";};
  // Les jours fériés suivent la date de début de vacation.
  const holidayMode=(job,t)=>job.holidayMode?.[t]??"normal";
  const holidayLabel=mode=>({normal:"Fériés selon jours habituels",yes:"Fériés planifiés",no:"Fériés non planifiés"})[mode];
  function serviceOn(s,d,job,id,t){
    const festive=holidayMode(job,t);
    if(festive!=="normal"&&holiday(s.month,d))return festive==="yes";
    const mode=serviceDays(job,t,id);
    if(mode==="activity")return events[s.calendar[d].event][2].includes(2*id+t);
    const weekend=weekday(s.month,d)>=5;
    return mode==="both"||(mode==="weekday"?!weekend:mode==="weekend"&&weekend);
  }
  const span=r=>2*r.jobs.length;
  const stride=posts.length*2,maxCrew=10;
  const jobIndex=(k,r)=>Math.floor(k%(r?span(r):stride)/2);
  const idAt=(r,k)=>{const j=jobIndex(k,r);return jobId(r.jobs[j],j);};
  function newJob(r,minimum=posts.length){
    const used=new Set(r.jobs.map((job,j)=>cleanName(jobName(r,j)).toLocaleLowerCase("fr")));
    let n=r.jobs.length+1;
    while(used.has("poste "+n))n++;
    const id=r.jobs.reduce((next,job,j)=>Math.max(next,jobId(job,j)+1),minimum);
    return {id,name:"Poste "+n,day:2,night:2,crew:[[0,0,1],[0,0,0]],
      start:6,stop:18,from:18,to:6,flex:true};
  }
  const counts=(j,p)=>j.crew?.[p]||roles.map((_,g)=>Number(g===(p?j.night:j.day)));
  const total=a=>a.reduce((n,x)=>n+x,0);
  const width=r=>span(r)*Math.max(1,...r.jobs.flatMap(j=>[total(counts(j,0)),total(counts(j,1))]));
  function roleAt(j,k,stride){
    if(!j.crew)return k<stride?(k%2?j.night:j.day):-1;
    let rank=Math.floor(k/stride);
    return j.crew[k%2].findIndex(n=>(rank-=n)<0);
  }
  const nameLimit=40;
  const cleanName=v=>v.normalize("NFC").trim().replace(/\s+/gu," ");
  const jobName=(rules,j)=>rules.jobs[j].name??posts[jobId(rules.jobs[j],j)];
  function nameError(r){
    const used=new Set();
    for(let j=0;j<r.jobs.length;j++){
      const label=jobName(r,j);
      if(typeof label!=="string"||!cleanName(label)||label.length>nameLimit||/[\u0000-\u001f\u007f]/u.test(label))
        return {j,message:"Donnez un nom de 1 à "+nameLimit+" caractères au poste "+(j+1)+"."};
      const key=cleanName(label).toLocaleLowerCase("fr");
      if(used.has(key))return {j,message:"Ce nom est déjà utilisé. Choisissez un nom différent pour le poste "+(j+1)+"."};
      used.add(key);
    }
    return null;
  }
  const hasShift=(job,t)=>counts(job,t).some(n=>n>0);
  // Un horaire mémorisé sur une vacation retirée ne contraint pas la vacation active.
  function timeProblem(job){
    const day=hasShift(job,0),night=hasShift(job,1);
    const duration=h=>h>=4&&h<=12;
    if(day&&!duration(job.stop-job.start))return "day";
    if(night&&!duration(24+job.to-job.from))return "night";
    if(day&&night&&(job.stop>job.from||job.to>job.start))return "overlap";
    return null;
  }
  function rulesOK(r){
    const between=(v,l,h)=>Number.isInteger(v)&&v>=l&&v<=h;
    const crewOK=crew=>Array.isArray(crew)&&crew.length===2&&crew.every(a=>
      Array.isArray(a)&&a.length===roles.length&&a.every(x=>between(x,0,maxCrew)));
    return !!r&&(r.agentSettings===undefined||draftPrefsOK(r.agentSettings))&&(r.recruits===undefined||profileListOK(r.recruits))&&(r.inactiveRecruits===undefined||profileListOK(r.inactiveRecruits))&&(r.excluded===undefined||exclusionsOK(r.excluded))&&between(r.target,48,240)&&between(r.rate,0,40)&&typeof r.strict==="boolean"&&
      Array.isArray(r.jobs)&&r.jobs.length>0&&r.jobs.every((j,n)=>j&&
      (j.id!==undefined||r.jobs.length===posts.length)&&between(jobId(j,n),0,Number.MAX_SAFE_INTEGER-1)&&between(j.day,0,2)&&between(j.night,0,2)&&
      between(j.start,5,10)&&between(j.stop,12,22)&&between(j.from,16,23)&&between(j.to,0,10)&&
      (j.name===undefined||typeof j.name==="string")&&
      (j.daily===undefined||typeof j.daily==="boolean")&&
      (j.serviceDays===undefined||Array.isArray(j.serviceDays)&&j.serviceDays.length===2&&j.serviceDays.every(m=>["both","weekday","weekend"].includes(m)||m==="activity"&&eventJob(jobId(j,n))))&&
      (j.holidayMode===undefined||Array.isArray(j.holidayMode)&&j.holidayMode.length===2&&j.holidayMode.every(m=>["normal","yes","no"].includes(m)))&&
      (j.crew===undefined||crewOK(j.crew))&&(j.savedCrew===undefined||crewOK(j.savedCrew))&&
      !timeProblem(j)&&(!hasShift(j,0)||!hasShift(j,1)||eventJob(jobId(j,n))||j.flex===true||j.stop===j.from&&j.to===j.start))&&
      new Set(r.jobs.map(jobId)).size===r.jobs.length&&
      !nameError(r)&&r.jobs.some(j=>total(counts(j,0))+total(counts(j,1))>0);
  }
  // En service, seule la ligne de la journée engagée reste figée. Les lignes
  // suivantes utilisent déjà les postes et les horaires de la prochaine relève.
  function settings(s,d){
    if(d<s.history.length)return s.history[d]?.rules||defaults(s);
    if(d===s.day&&s.desk?.deal48?.extra>=0)return extraRules48(s.rules,s.desk.deal48.extra);
    return s.pendingFrom!==undefined&&d>=s.pendingFrom?s.pendingRules:s.rules;
  }
  const postName=(s,d,j)=>jobName(settings(s,d),j);
  // Les codes suivent le matricule du poste, pas sa position dans la grille :
  // un retrait ou renumérotage de colonnes ne change pas les autres codes.
  const postCode=(s,d,k)=>(k%2?"N":"J")+(idAt(settings(s,d),k)+1);
  function postLegend(s){
    const groups=new Map();
    for(let d=0;d<s.plan.length;d++){
      const rules=settings(s,d);
      rules.jobs.forEach((job,j)=>{
        for(const period of [0,1]){
          if(!hasShift(job,period))continue;
          const k=j*2+period,id=jobId(job,j),code=postCode(s,d,k);
          const {start,end}=shift(s,d,k),name=jobName(rules,j),schedule=serviceDays(job,period,id),festive=holidayMode(job,period);
          if(!groups.has(code))groups.set(code,{code,period,id,segments:[]});
          const segments=groups.get(code).segments,last=segments[segments.length-1];
          if(last&&last.to===d-1&&last.name===name&&last.start===start&&last.end===end&&last.schedule===schedule&&last.festive===festive)last.to=d;
          else segments.push({name,start,end,schedule,festive,from:d,to:d});
        }
      });
    }
    return [...groups.values()].sort((a,b)=>a.period-b.period||a.id-b.id);
  }
  function shift(s,d,k){
    const r=settings(s,d),j=r.jobs[jobIndex(k,r)];
    const start=k%2?j.from:j.start,end=k%2?j.to+24:j.stop;
    return {start,end,hours:end-start,role:roleAt(j,k,span(r))};
  }
  const grade=(k,s,d=s?.day)=>s?shift(s,d,k).role:gradesNeeded[jobIndex(k)];
  // Cycle calendaire : J/N imposent une vacation, T autorise jour ou nuit,
  // R interdit une nouvelle prise de poste. La phase ne redémarre pas au 1er du mois.
  function cycleOK(c){
    if(c===undefined)return true;
    if(!c||typeof c.pattern!=="string"||!/^[TJNR]{2,42}$/.test(c.pattern)||!/[TJN]/.test(c.pattern)||!/^20\d\d-\d\d-\d\d$/.test(c.anchor))return false;
    const date=new Date(c.anchor+"T00:00:00Z");
    return !isNaN(+date)&&date.toISOString().slice(0,10)===c.anchor;
  }
  function cycleDay(p,month,d){
    if(!p.cycle||!cycleOK(p.cycle)||!month)return "T";
    const delta=Math.round((Date.parse(month+"-01T00:00:00Z")-Date.parse(p.cycle.anchor+"T00:00:00Z"))/86400000)+d;
    const n=p.cycle.pattern.length;
    return p.cycle.pattern[(delta%n+n)%n];
  }
  const serviceOf=(s,d,k)=>grade(k,s,d)===2?"surete":"ssiap";
  const serviceMatches=(s,d,k,service)=>service==="all"||serviceOf(s,d,k)===service;
  function serviceReport(s,service="all"){
    const people={};
    const days=s.plan.map((row,d)=>{
      const r={count:0,hits:0,missing:[],hours:0,requiredHours:0,reliefHours:0};
      for(const k of slots(s,d)){
        if(!serviceMatches(s,d,k,service))continue;
        const duration=shift(s,d,k).hours,i=row[k];
        r.count++;r.requiredHours+=duration;
        if(i===EMPTY)r.missing.push(k);
        else {r.hits++;if(i===TEMP)r.reliefHours+=duration;
          else {r.hours+=duration;people[i]=(people[i]||0)+duration;}}
      }
      return r;
    });
    return {days,people,hours:days.reduce((n,r)=>n+r.hours,0),requiredHours:days.reduce((n,r)=>n+r.requiredHours,0),reliefHours:days.reduce((n,r)=>n+r.reliefHours,0)};
  }
  const defaultPrefs=(grade,aps=false,availability="both")=>({qualifications:grade===0?[0,1,...(aps?[2]:[])]:grade===1?[1,...(aps?[2]:[])]:[2],availability,weekend:"both",hours:"any"});
  const leaveDateOK=v=>typeof v==="string"&&/^20\d\d-\d\d-\d\d$/.test(v)&&!isNaN(Date.parse(v+"T00:00:00Z"))&&new Date(v+"T00:00:00Z").toISOString().slice(0,10)===v;
  const paidLeaveOK=a=>a===undefined||Array.isArray(a)&&a.length<=100&&a.every((r,n)=>r&&leaveDateOK(r.start)&&leaveDateOK(r.end)&&r.start<=r.end&&!a.slice(0,n).some(p=>p.start<=r.end&&r.start<=p.end));
  function paidLeave(p,month,d){
    if(!p.paidLeave?.length||!month)return false;
    const day=iso(date(month,d));
    return p.paidLeave.some(r=>r.start<=day&&day<=r.end);
  }
  const prefsOK=p=>!!p&&paidLeaveOK(p.paidLeave)&&cycleOK(p.cycle)&&Array.isArray(p.qualifications)&&p.qualifications.length>0&&p.qualifications.length<=3&&new Set(p.qualifications).size===p.qualifications.length&&p.qualifications.every(g=>[0,1,2].includes(g))&&["both","day","night"].includes(p.availability)&&["both","weekday","weekend"].includes(p.weekend)&&["any","0618"].includes(p.hours)&&(p.hours!=="0618"||p.availability==="day")&&(p.coefficient===undefined||/^(E(?:120|130|140|150|160|175|190|210|230|250)|AM(?:150|160|170|185|200|215|235|255|275))$/.test(p.coefficient));
  const draftPrefsOK=p=>!!p&&typeof p==="object"&&!Array.isArray(p)&&Object.entries(p).every(([key,value])=>String(Number(key))===key&&initialStaff().includes(Number(key))&&prefsOK(value));
  function agentPrefs(s,i,d=s?.day??0){
    const versions=s?.agentPrefs?.[i]||[];
    for(let n=versions.length-1;n>=0;n--)if(versions[n].from<=d)return versions[n].prefs;
    const profile=s?.profiles?.[i];
    return profile?.options||defaultPrefs(rankOf(i),profile?.aps,profile?.availability);
  }
  const qualified=(i,g,s,d=s?.day)=>agentPrefs(s,i,d).qualifications.includes(g);
  function shiftRestriction(i,k,s,d=s?.day){
    const p=agentPrefs(s,i,d),night=k%2===1;
    if(paidLeave(p,s.month,d)||p.paidLeave?.length&&shift(s,d,k).end>24&&paidLeave(p,s.month,d+1))return "Congés payés";
    if(p.availability!=="both"&&p.availability!==(night?"night":"day"))return "Indisponible sur cette vacation";
    const c=cycleDay(p,s.month,d);if(c==="R")return "Repos du cycle";if(c==="J"&&night||c==="N"&&!night)return "Vacation incompatible avec le cycle";
    if(p.weekend==="both"&&p.hours==="any")return "";
    const {start,end}=shift(s,d,k),weekend=p.weekend!=="both"&&weekday(s.month,d)>=5,nextWeekend=p.weekend!=="both"&&weekday(s.month,d+1)>=5;
    // Une nuit qui traverse minuit doit respecter les deux jours concernés.
    if(p.weekend==="weekday"&&(weekend||end>24&&nextWeekend))return "Week-end non travaillé";
    if(p.weekend==="weekend"&&(!weekend||end>24&&!nextWeekend))return "Travail le week-end uniquement";
    if(p.hours==="0618"&&(start<6||end>18))return "Horaires autorisés : 06 h–18 h";
    return "";
  }
  const availableShift=(i,k,s,d=s?.day)=>!shiftRestriction(i,k,s,d);
  const compatible=(i,k,s,d=s?.day)=>qualified(i,grade(k,s,d),s,d);
  function updateAgentPrefs(s,i,p,redistribute=true){
    if(!canAdd(s)||!s.staff.includes(i)||leaving(s,i)||!prefsOK(p))return false;
    const from=Math.max(s.joined[i],s.day+Number(!!s.desk?.active));
    if(from>lastDay(s))return false;
    const history=(s.agentPrefs?.[i]||[]).filter(v=>v.from<from);
    s.agentPrefs={...s.agentPrefs,[i]:[...history,{from,prefs:{...p,qualifications:p.qualifications.slice()}}]};
    const removed=reconcile(s,from);
    if(redistribute)s.plan=balance(s,true).plan;
    return {from,removed};
  }
  const profileOK=p=>!!p&&typeof p.name==="string"&&p.name===cleanName(p.name)&&p.name.length>0&&p.name.length<=60&&!/[\u0000-\u001f\u007f]/u.test(p.name)&&[0,1,2].includes(p.grade)&&[50,75,100].includes(p.quota)&&["both","day","night"].includes(p.availability)&&typeof p.aps==="boolean"&&(p.grade!==2||!p.aps)&&(p.options===undefined||prefsOK(p.options));
  const profileListOK=a=>Array.isArray(a)&&a.every(profileOK);
  const canAdd=s=>!s.finish&&s.day+Number(!!s.desk?.active)<=lastDay(s);
  function addAgent(s,p,redistribute=true){
    if(!canAdd(s)||!profileOK(p)||(!s.freeBudget&&s.cash<hiring[p.grade]))return false;
    const i=candidate(s,p.grade);
    enroll(s,i,p.quota);
    s.joined[i]=s.day+Number(!!s.desk?.active);
    s.profiles={...s.profiles,[i]:{...p}};
    if(redistribute)s.plan=balance(s,true).plan;
    return i;
  }
  const target=(s,i,rules=s.pendingRules||s.rules)=>departed(s,i)?.limit??Math.round(rules.target*s.quotas[i]/100);
  const wage=(s,i)=>Math.round(salary[rankOf(i)]*s.quotas[i]/100)+(s.acquired47?.[i]?.lead||s.hr47?.some(x=>x.i===i&&x.kind==="lead")?raise47:0);
  const hoursBefore=(s,i,until)=>s.plan.slice(0,until).reduce((sum,row,n)=>{
    const k=row.indexOf(i);return k<0?sum:sum+shift(s,n,k).hours;
  },0);
  function loadReport(s){
    let excess=0,count=0,open=0,cost=0,vacantHours=0;
    const people=s.staff.map(i=>{
      const t=totals(s,i);
      if(t.extra)count++;
      excess+=t.extra;
      return {i,...t};
    });
    for(const {i} of s.departures||[]){
      const t=totals(s,i);
      if(t.extra)count++;
      excess+=t.extra;
    }
    for(let n=s.history.length;n<s.plan.length;n++){
      const f=forecast(s,n);
      open+=f.missing.length;cost+=f.overtime;
      for(const k of f.missing)vacantHours+=shift(s,n,k).hours;
    }
    return {people,excess,count,open,cost,vacantHours};
  }
  // Les libellés peuvent changer en service. Les journées clôturées
  // conservent leurs propres règles, y compris les anciens noms.
  function renamePosts(s,labels){
    if(s.finish||!Array.isArray(labels)||labels.length!==s.rules.jobs.length||!labels.every(v=>typeof v==="string"))return false;
    const jobs=s.rules.jobs.map((job,j)=>({...job,name:cleanName(labels[j])}));
    if(nameError({jobs}))return false;
    if(s.pendingRules){
      const pending=s.pendingRules.jobs.map((job,j)=>{
        const i=indexOfId(s.rules,jobId(job,j));
        return i>=0&&jobName(s.rules,i)!==jobName({jobs},i)?{...job,name:jobs[i].name}:job;
      });
      if(nameError({jobs:pending}))return false;
      s.pendingRules={...s.pendingRules,jobs:pending};
    }
    s.rules={...s.rules,jobs};
    return true;
  }
  function scheduleRules(s,rules){
    if(!s.desk?.active||s.finish||s.day===lastDay(s)||!rulesOK(rules))return false;
    return revisePlan(s,rules,s.day+1);
  }
  function configure(s,rules){
    if(!legal(s,s.day)||!rulesOK(rules))return false;
    return revisePlan(s,rules,s.day);
  }
  function revisePlan(s,rules,from){
    const removed=[],size=width(rules),old={...s},previous=settings(s,from);
    if(from===s.day)s.rules=rules;
    else {s.pendingRules=rules;s.pendingFrom=from;}
    // Un changement de nom seul ne doit pas combler les trous entre deux agents.
    const unchanged=rules.jobs.length===previous.jobs.length&&rules.jobs.every((job,j)=>{
      const prev=previous.jobs[j];
      return jobId(job,j)===jobId(prev,j)&&[0,1].every(t=>{
        if(holidayMode(job,t)!==holidayMode(prev,t))return false;
        if(serviceDays(job,t,jobId(job,j))!==serviceDays(prev,t,jobId(prev,j)))return false;
        const before=counts(prev,t);
        return counts(job,t).every((v,g)=>v===before[g]);
      });
    });
    const retimed=rules.jobs.some((j,n)=>["start","stop","from","to"].some(key=>j[key]!==previous.jobs[n]?.[key]));
    const adjust=()=>reconcile(s,from).concat(retimed?trimWeeks(s,from):[]);
    if(unchanged)return adjust();
    const original=new Map();
    const positions=new Map(rules.jobs.map((job,j)=>[jobId(job,j),j]));
    for(let d=from;d<s.plan.length;d++){
      const row=Array(size).fill(EMPTY);
      const available=slots(s,d);
      s.plan[d].forEach((i,k)=>{
        if(i===EMPTY)return;
        // Préserver une affectation si son rang change dans le même poste.
        if(i>=0)original.set(d+':'+i,k);
        const j=positions.get(idAt(previous,k));
        if(j===undefined){removed.push({d,i,k});return;}
        const base=2*j+k%2;
        const group=available.filter(x=>x%span(rules)===base&&row[x]===EMPTY);
        // Conserver aussi les trous et la numérotation des places inchangées.
        const same=base+Math.floor(k/span(previous))*span(rules);
        if(group.includes(same)&&grade(same,s,d)===grade(k,old,d)){row[same]=i;return;}
        const dest=group.find(x=>grade(x,s,d)===grade(k,old,d))??
          group.find(x=>i>=0&&compatible(i,x,s,d));
        if(dest===undefined)removed.push({d,i,k});
        else row[dest]=i;
      });
      s.plan[d]=row;
    }
    const adjusted=adjust().map(x=>({...x,k:original.get(x.d+":"+x.i)}));
    return removed.concat(adjusted);
  }
  const need=(s,d,k)=>{
    const r=settings(s,d),j=r.jobs[jobIndex(k,r)];
    if(!j||roleAt(j,k,span(r))<0)return false;
    const id=idAt(r,k);
    return serviceOn(s,d,j,id,k%2);
  };
  function slots(s,d){
    const r=settings(s,d),keys=range(width(r)).filter(k=>need(s,d,k));
    // Réserver d’abord les chefs d’équipe, également éligibles aux places SSIAP 1.
    return r.jobs.some(j=>j.crew)?keys.sort((a,b)=>Number(grade(b,s,d)===0)-Number(grade(a,s,d)===0)):keys;
  }
  function prepare(seed,month,rules){
    if(!lengthOf(month)||!rulesOK(rules))return false;
    const game=create(seed,month);
    const {excluded=[],recruits=[],inactiveRecruits=[],agentSettings={},...jobs}=rules;
    game.rules=jobs;
    if(excluded.length){
      game.excluded=excluded.slice();
      game.staff=game.staff.filter(i=>!excluded.includes(i));
      for(const day of game.calendar)day.absent=day.absent.filter(i=>!excluded.includes(i));
    }
    game.agentPrefs=Object.fromEntries(Object.entries(agentSettings).filter(([i])=>initialStaff().includes(+i)).map(([i,prefs])=>[i,[{from:0,prefs:{...prefs,qualifications:prefs.qualifications.slice()}}]]));
    const size=width(rules);
    game.plan=game.calendar.map(()=>Array(size).fill(EMPTY));
    if(recruits.length){
      if(recruits.reduce((n,p)=>n+hiring[p.grade],0)>game.cash)game.freeBudget=true;
      for(const p of recruits)addAgent(game,p,false);
    }
    game.plan=buildMonth(game).plan;
    return game;
  }
  const price=(s,i,k,d=s.day)=>Math.ceil(((s.trained.includes(i)||d>s.day&&s.course.includes(i)&&!specialtyCourse(s,i,s.day)?24:30)+5*(k%2))*shift(s,d,k).hours/12);
  const lastDay=s=>s.calendar.length-1;
  function lengthOf(month){
    if(typeof month!=="string"||!/^20\d\d-(0[1-9]|1[0-2])$/.test(month))return 0;
    const [year,m]=month.split("-").map(Number);
    return new Date(Date.UTC(year,m,0)).getUTCDate();
  }
  function weekday(month,d){
    const [year,m]=month.split("-").map(Number);
    return (new Date(Date.UTC(year,m-1,d+1)).getUTCDay()+6)%7;
  }
  function restoreMonth(s){
    // Les campagnes historiques comptaient 30 journées sans dates calendaires.
    if(!s.month){s.month="2026-11";s.legacy=true;}
    if(s.legacy&&s.energy.length===20){
      while(s.energy.length<names.length){s.energy.push(100);s.worked.push(0);}
    }
    initRules(s);
    s.joined??=s.energy.map(()=>0);
    for(const c of s.calendar){c.rest??=[];c.leave??=[];}
  }
  // Dossiers de gestion fictifs. L’équipe mobile assure la coordination, les techniciens gardent leurs missions.
  // Heure, service (0 incendie, 1 sûreté), lieu, titre, appel, action interne, action externe, alternative, type.
  const cases=[
    ["08:15",1,"Poste de garde","Trois camions en avance","Le quai est encore occupé. Trois chauffeurs attendent à l’accueil et la production réclame ses pièces avant 10 h.","Mobiliser la patrouille pour coordonner les arrivées","Commander un agent de circulation au prestataire","Négocier un second créneau avec la logistique",1],
    ["21:40",0,"Atelier 2","Retour de chantier incomplet","Les travaux sont terminés. La maintenance a remis les lieux en service mais il manque le compte rendu de fin de chantier.","Faire compléter le relevé avec le chef d’atelier","Rappeler le coordinateur de chantier","Inscrire le dossier à la relève du matin",0],
    ["10:25",0,"Local énergie","Écart sur le registre","Deux références de matériel ont été inversées sur l’inventaire. Le technicien demande un rapprochement avant sa tournée.","Recouper le registre avec les repères sur place","Commander un inventaire au mainteneur","Reporter le rapprochement au lendemain",0],
    ["22:20",1,"Quai nord","Écart de livraison","Le magasinier a isolé un lot. Le transporteur conteste le décompte et demande un constat avant son départ.","Participer au constat avec le magasinier","Faire revenir le responsable logistique","Laisser le lot en attente du comptage de demain",0],
    ["14:10",0,"Bâtiment administratif","Accueil des nouveaux arrivants","Les ressources humaines souhaitent avancer une présentation du dispositif incendie à cet après-midi.","Accompagner la visite du groupe","Faire intervenir le formateur sous contrat","Conserver la date initiale de la visite",2],
    ["03:20",1,"Vestiaires","Clés non restituées","L’entreprise de nettoyage a quitté le site. Le responsable confirme que les clés sont dans son véhicule et propose un retour.","Organiser la restitution avec le responsable","Commander un retour par coursier habilité","Programmer une remise au PC demain matin",0],
    ["11:30",1,"Portail poids lourds","Barrière en maintenance","Le service technique a neutralisé la voie en panne. La direction veut limiter l’attente sur la seconde voie.","Affecter la patrouille à la coordination de la file","Financer un dépannage prioritaire","Étaler les rendez-vous de livraison",1],
    ["19:25",0,"Réserve","Matériel de prêt à contrôler","Un prestataire vient reprendre son matériel de démonstration. La liste de retour ne correspond pas au bon de prêt.","Vérifier la liste avec le prestataire","Mandater le gestionnaire du parc","Différer le retour jusqu’au rapprochement des listes",0],
    ["12:15",0,"Ligne de montage","Préparation d’un exercice","Le responsable de production libère exceptionnellement une équipe pour préparer le prochain exercice avec le service incendie.","Participer au repérage avec la production","Faire venir le coordinateur de l’exercice","Garder le créneau de préparation initial",2],
    ["16:45",1,"Accueil visiteurs","Visite client avancée","Une délégation attend son interlocuteur. L’accueil est occupé par les changements de badges.","Accompagner le groupe avec son référent","Solliciter une hôtesse supplémentaire","Maintenir le rendez-vous à l’heure prévue",2],
    ["02:05",0,"PC incendie","Ronde non synchronisée","La ronde a été réalisée. Deux pointages ne sont pas remontés au PC et le client attend son rapport.","Comparer les relevés locaux avec le journal","Faire intervenir le support de l’outil de ronde","Annoncer un rapport rectifié demain matin",0],
    ["23:15",1,"Parking ouest","Sortie d’équipe décalée","Un autocar tombe en panne. Deux équipes sortent en même temps et le responsable mobilité sollicite un appui.","Coordonner les points de rencontre avec le transporteur","Réserver une navette de remplacement","Rééchelonner les départs avec les chefs de ligne",1],
    ["09:35",0,"Entrepôt","Changement de rayonnage","Le magasinier a changé la numérotation des allées. Le plan de tournée interne doit être mis à jour.","Relever la nouvelle numérotation avec le magasinier","Commander la mise à jour au bureau d’études","Planifier les corrections à la relève",0],
    ["18:55",1,"Portail sud","Badges temporaires","Un lot de badges est indisponible. Des intervenants attendent auprès de leur référent pendant le traitement par l’accueil.","Renforcer l’accueil des intervenants","Faire livrer le stock de secours","Décaler la réunion avec l’entreprise extérieure",1],
    ["20:05",0,"Atelier 1","Visite technique décalée","Le mainteneur propose une visite d’inventaire supplémentaire ce soir. L’exploitation souhaite éviter une seconde venue.","Accompagner le technicien sur son circuit","Rappeler le coordinateur technique","Conserver la prochaine visite au calendrier",2],
    ["13:05",1,"Magasin d’outillage","Désaccord sur un retour","Le magasinier attend un témoin pour rapprocher un retour de matériel de la fiche du sous-traitant.","Participer au pointage contradictoire","Faire revenir le responsable des achats","Conserver le dossier pour le contrôle du matin",0],
    ["05:10",0,"Salle de réunion","Documentation en double","L’équipe de formation repère deux versions du support de visite. Elle attend l’inventaire des exemplaires à remplacer.","Faire le point sur les supports avec le formateur","Commander le contrôle au prestataire documentaire","Reporter la mise à jour des exemplaires",0],
    ["15:40",1,"Quai sud","Transport exceptionnel","Un convoi annoncé demain peut repartir cet après-midi si la logistique dispose d’un accompagnement supplémentaire.","Coordonner le départ avec le chef de quai","Faire appel au prestataire de manutention","Maintenir le départ prévu demain",2],
    ["07:35",0,"Bâtiment de production","Accueil des intérimaires","Le groupe arrivé ce matin est plus nombreux que prévu. La production demande une seconde visite d’accueil.","Organiser un deuxième groupe avec les RH","Financer une séance avec le formateur externe","Organiser deux groupes successifs avec délai",1],
    ["01:35",1,"PC sûreté","Journal de livraison incomplet","La panne d’une imprimante a décalé les éditions. Les bons papier sont disponibles mais les numéros restent à rapprocher.","Reconstituer la liste avec l’agent du quai","Demander une reprise par le support logistique","Réserver le rapprochement à la relève",0],
    ["17:10",1,"Réception","Réclamation d’un fournisseur","Le fournisseur conteste le temps d’attente facturé. Le client veut une chronologie documentée des arrivées.","Rassembler les relevés avec la réception","Confier le rapprochement au service transport","Reporter le retour au fournisseur au lendemain",0],
    ["22:35",0,"Local technique","Tournée du mainteneur","Un technicien a pris du retard et sollicite une modification du circuit d’accompagnement convenu.","Réorganiser l’accompagnement avec l’atelier","Commander un accompagnement technique dédié","Réduire le périmètre de la visite avec le client",1],
    ["11:15",0,"PC incendie","Audit anticipé","Le client propose d’avancer sa revue des comptes rendus de rondes. Il veut rencontrer le personnel de terrain.","Détacher un agent pour présenter les tournées","Faire venir le responsable qualité","Maintenir la revue à la date initiale",2],
    ["04:45",1,"Entrée du personnel","Arrivée d’une équipe de relève","Le prestataire a modifié la composition de son équipe. Le référent doit actualiser les listes avant l’accueil.","Aider le référent à rapprocher les listes","Mobiliser la permanence administrative","Échelonner les arrivées avec le prestataire",1],
    ["20:40",1,"Entrepôt","Transfert de pièces","Un transfert non prioritaire peut être réalisé ce soir si un agent accompagne le responsable du stock.","Accompagner le transfert interne","Faire intervenir le prestataire logistique","Conserver le créneau habituel de transfert",2],
    ["15:25",0,"Zone de travaux","Clôture administrative","Le coordinateur a terminé sa visite. Il manque le relevé des équipements de prêt utilisés par les intervenants.","Pointer les équipements avec le coordinateur","Demander un inventaire au loueur","Faire reprendre le dossier demain matin",0],
    ["09:15",1,"Parvis","Visites simultanées","Deux groupes d’auditeurs arrivent ensemble. Les responsables attendent un accompagnement pour leurs circuits respectifs.","Assurer l’accompagnement du second groupe","Commander une prestation d’accueil","Décaler le départ du second groupe",1],
    ["00:30",0,"Atelier d’essais","Essais reportés","Le chef de ligne souhaite utiliser le créneau libéré pour une visite de préparation des prochaines opérations.","Repérer les lieux avec le chef de ligne","Mobiliser le coordinateur de maintenance","Maintenir le programme initial de l’équipe",2],
    ["16:25",1,"Poste de garde","Retours de fin de mois","Les entreprises extérieures reviennent ensemble restituer leurs badges. L’accueil demande du soutien pour le comptage.","Renforcer le point de restitution","Commander un appui administratif","Étaler les restitutions sur plusieurs créneaux",1],
    ["17:30",0,"Direction de l’usine","Visite de fin de contrat","Le client souhaite revoir le parcours des rondes avec l’équipe avant la réunion de renouvellement.","Organiser la visite avec le responsable du site","Faire venir le responsable régional","Présenter uniquement le bilan écrit",2],
    ["14:40",1,"Accueil","Relève du prestataire","Deux entreprises se succèdent pour l’entretien du site. Le responsable demande un état des lieux contradictoire du matériel en prêt.","Accompagner le pointage avec les deux responsables","Faire venir le coordinateur du prestataire","Réserver le pointage à la relève du matin",0],
    // Chaque appel complète le dossier de même rang sur l’autre vacation.
    ["22:10",0,"Quai nord","Ronde après le déchargement","Le quai vient de fermer. Le responsable confirme que les circulations sont dégagées mais deux secteurs ont le même numéro sur le plan de ronde.","Faire relever les deux repères par le rondier","Commander un relevé au bureau d’études","Annoter le plan avec le chef de quai par radio",3],
    ["14:35",1,"Accueil visiteurs","Deux entreprises homonymes","Deux équipes de chantier portent le même nom. Les référents doivent rapprocher les convocations avant l’accueil.","Faire vérifier les références avec les deux responsables","Demander le renfort du service achats","Espacer les deux accueils",1],
    ["00:50",1,"Parking ouest","Navette introuvable","Les salariés attendent sous l’abri. Le transporteur vient d’annoncer un changement de point de départ.","Détacher une patrouille pour guider le groupe","Commander une navette dédiée","Coordonner un passage devant l’abri avec le régulateur",3],
    ["09:10",0,"Quai nord","Soucis de repérage","Un exercice sur plan est prévu au quai. Les participants ne trouvent pas les nouveaux numéros d’allées.","Recenser les repères avec les équipes","Faire intervenir le chargé de formation","Maintenir l’exercice en salle",2],
    ["20:45",1,"Poste de garde","Visiteurs encore inscrits","Les accompagnateurs confirment les départs. Deux lignes du registre restent ouvertes après une panne de tablette.","Faire rapprocher les bons papier et les signatures","Faire intervenir le support du registre","Recouper les horaires avec les référents au téléphone",3],
    ["11:20",0,"Vestiaires","Visite de sensibilisation","Les équipes de nettoyage demandent un passage supplémentaire pour découvrir les consignes affichées dans la nouvelle aile.","Organiser un parcours commenté","Commander une séance de formation","Inscrire le groupe à la prochaine session",2],
    ["02:25",0,"Atelier","Journal de maintenance","Un technicien a renseigné ses contrôles à l’heure de son siège. Le PC a besoin d’une chronologie en heure locale.","Faire recouper les heures avec le technicien","Faire éditer un relevé par la permanence technique","Reconstituer la chronologie avec l’astreinte au téléphone",3],
    ["13:40",1,"Magasin d’outillage","Retrait de matériel","Le magasin prépare quatre caisses. Deux bons de retrait portent le même numéro et le départ du transporteur approche.","Accompagner le pointage avec le magasinier","Faire venir le gestionnaire des stocks","Réserver un départ plus tardif",1],
    ["23:30",1,"Patrouille","Minibus de remplacement","Le transporteur remplace les deux minibus d’équipes par un seul car. Les salariés sont répartis sur deux points d’attente.","Guider les groupes vers le point convenu","Réserver un second véhicule","Fixer deux arrêts par radio avec le transporteur",3],
    ["19:55",0,"Bâtiment administratif","Réunion prolongée","La dernière délégation termine sa visite. Le client demande une présentation du rôle des équipes de nuit.","Mobiliser un rondier pour la présentation","Commander une intervention au formateur","Programmer la présentation à la visite suivante",2],
    ["15:15",1,"Entrepôt","Démonstration de pointage","Les responsables d’équipe demandent à voir le nouvel outil de suivi des tournées avant son déploiement.","Préparer une démonstration avec la patrouille","Inviter le prestataire à présenter son outil","Maintenir la démonstration prévue la semaine prochaine",2],
    ["08:55",0,"Bâtiment de production","Effectifs de l’exercice","Deux chefs de ligne ont transmis des listes de participants qui se recoupent. Le coordinateur prépare les groupes de l’exercice.","Rapprocher les deux listes avec les chefs de ligne","Confier le contrôle au coordinateur externe","Réunir les référents en conférence téléphonique",3],
    ["01:15",1,"Entrepôt","Étiquettes en double","Deux palettes portent le même identifiant. Le magasinier a suspendu leur sortie et souhaite faire constater l’écart.","Participer au constat sur le quai","Faire venir le contrôleur logistique","Reporter le chargement à la prochaine rotation",1],
    ["10:40",0,"Salle de formation","Support de visite","Le service formation demande une relecture des photos d’un parcours d’accueil avant impression.","Faire comparer les photos au parcours réel","Commander une validation au formateur","Reporter le tirage au prochain comité",2],
    ["16:10",1,"Accueil technique","Créneaux superposés","Deux mainteneurs sont convoqués en même temps avec le même accompagnateur. La production attend leurs interventions.","Rechercher un deuxième référent sur place","Commander un accompagnement supplémentaire","Faire valider un ordre de passage par les ateliers",3],
    ["04:15",0,"Réserve","Lot de chasubles","Les chasubles dédiées aux exercices ont été redistribuées. Le responsable veut un inventaire avant son arrivée.","Faire recompter les lots par secteur","Confier le comptage au magasinier d’astreinte","Conserver l’inventaire à la date initiale",2],
    ["09:45",1,"Accueil visiteurs","Groupe scolaire avancé","Le car du groupe de visiteurs est arrivé tôt. Les accompagnateurs attendent l’ouverture de la salle d’accueil.","Aider le référent à organiser les groupes","Réserver un espace d’accueil supplémentaire","Maintenir la visite à l’heure initiale",1],
    ["21:05",0,"Quais","Relevé de fin de travaux","La maintenance a clôturé ses contrôles. Les photos du dossier ne précisent pas à quel quai elles correspondent.","Refaire le relevé avec le chef de quai","Faire revenir le conducteur de travaux","Faire identifier les clichés à distance par la maintenance",3],
    ["03:35",1,"Entrée du personnel","Retour des badges de prêt","Les badges sont désactivés et rangés. Le client demande un décompte par société avant la relève.","Organiser le pointage avec le chef d’équipe","Faire éditer un rapport par le prestataire","Conserver le décompte global convenu",2],
    ["12:50",0,"Local technique","Tournée pédagogique","Un technicien propose de montrer les nouveaux repères du bâtiment aux agents de jour avant sa pause.","Envoyer le rondier relever les repères","Commander une séance supplémentaire","Maintenir la séance commune aux deux équipes",2],
    ["00:10",0,"Ronde incendie","Horloges décalées","Le PC reçoit deux rapports de ronde décalés de dix minutes. Le chef de poste veut retrouver l’heure exacte de chaque passage.","Recouper les relevés sur les deux terminaux","Solliciter le support de permanence","Comparer les horodatages avec le PC par radio",3],
    ["15:50",1,"Poste de garde","Permutation de véhicules","Un prestataire a changé de véhicule. La validation du nouveau dossier d’accueil est en attente chez son référent.","Faire coordonner les échanges avec le référent","Mobiliser la permanence administrative","Reprogrammer l’arrivée en fin de journée",1],
    ["22:55",1,"Quais","Retour de contenants","Le client souhaite faire compter les bacs vides avant le départ du dernier camion. Le chauffeur dispose déjà du bon de retour.","Faire constater le nombre de bacs au quai","Commander un contrôle au gestionnaire de parc","Conserver le comptage à réception",2],
    ["14:20",0,"Atelier","Changement de groupe","Le planning de production a changé. Deux groupes doivent permuter leur créneau de sensibilisation.","Organiser les groupes avec le chef de ligne","Réserver une séance complémentaire","Valider le nouvel ordre avec les encadrants par téléphone",3],
    ["10:05",0,"Entrepôt","Nouveau plan de visite","Le service formation prépare une visite de l’entrepôt. Il souhaite vérifier les légendes du plan pédagogique.","Faire relire le plan sur place par le rondier","Commander une révision au dessinateur","Conserver le parcours déjà validé",2],
    ["02:50",1,"Portail sud","Départ de chantier","Les intervenants doivent restituer leurs badges ensemble. Leur chef d’équipe vient de signaler deux horaires de départ distincts.","Créer deux points de collecte avec la patrouille","Faire venir un agent d’accueil supplémentaire","Organiser deux collectes successives au portail",1],
    ["18:40",0,"Salle de réunion","Maquette de l’exercice","Un formateur souhaite tester sa maquette de simulation avec un agent du site avant la séance de demain.","Détacher un agent pour participer au test","Faire intervenir le responsable pédagogique","Conserver le test prévu avant la séance",2],
    ["11:55",1,"Atelier d’essais","Liste des observateurs","L’équipe de recherche annonce des observateurs supplémentaires. Le référent doit confirmer leur rattachement avant l’accueil.","Aider le référent à rapprocher les invitations","Faire intervenir le secrétariat de permanence","Scinder les invitations en deux groupes",1],
    ["04:55",0,"PC incendie","Bilan des exercices","Le client demande les durées des derniers exercices. Deux fiches mentionnent seulement les heures de début et de fin.","Confier le rapprochement des journaux au rondier","Solliciter le responsable qualité","Reconstituer les durées au PC avec le coordinateur",3],
    ["23:50",1,"PC sûreté","Dernière transmission","La direction veut présenter les faits marquants du mois à l’équipe de nuit. Les notes des deux équipes sont prêtes.","Charger la patrouille de réunir les témoignages","Commander un bilan au coordinateur de nuit","Présenter uniquement la synthèse déjà validée",2],
    ["01:45",0,"Atelier 1","Passation entre prestataires","Les deux prestataires ont signé le relevé de fin de visite. Leurs exemplaires utilisent des noms de zones différents.","Faire confirmer les correspondances sur place","Mandater le coordinateur du chantier","Rapprocher les appellations par radio avec l’atelier",3]
  ];
  function initDesk(s){
    if(s.desk)return;
    const size=s.calendar.length,deck=range(size);
    // Garder le dossier de renouvellement (29) pour la fin de tous les mois.
    deck[size-1]=29;
    if(size===31)deck[29]=30;
    let seed=s.calendar.reduce((n,c)=>(Math.imul(n,31)+c.event+c.absent.length)>>>0,4787);
    for(let i=size-2;i>1;i--){
      seed=(Math.imul(seed,1664525)+1013904223)>>>0;
      const j=1+seed%i;
      [deck[i],deck[j]]=[deck[j],deck[i]];
    }
    s.desk={deck,client:80,active:false,records:[],carry:null};
  }
  const baseCount=31;
  const nightCase=id=>+cases[id][0].slice(0,2)>=18||+cases[id][0].slice(0,2)<6;
  function callAt(s,index){
    const t=s.desk,follow=t.carry!==null&&index===0;
    const slot=index-Number(t.carry!==null);
    if(slot>=(t.double?2:1))return null;
    // Le premier tableau garde ses identifiants historiques, même en cours de campagne.
    const base=t.deck[s.day];
    const id=follow?t.carry:base+(t.double&&nightCase(base)!==(slot===1)?baseCount:0);
    const [hour,r,place,title,call,internal,external,alternative,type]=cases[id];
    const time=follow?"06:20":hour;
    const night=+time.slice(0,2)>=18||+time.slice(0,2)<6;
    const effort=follow?10:12+id%3*3;
    const key=r?"Sûreté":"Incendie";
    const choices=[
      {label:follow?"Confier la reprise du dossier à l’équipe du matin":internal,fee:0,trust:follow?1:2,quality:-1,effort,
       result:follow?"La relève a terminé les vérifications et transmis le compte rendu au client.":"La demande est traitée sur place. L’équipe a réorganisé sa tournée de routine."},
      {label:follow?"Faire clôturer le dossier par le responsable de permanence":external,fee:(follow?165:175+id%4*30)+(night?65:0),trust:2,quality:1,effort:0,
       result:"La prestation est confirmée. L’équipe mobile conserve son programme initial."}
    ];
    if(!follow){
      if(type===0)choices.push({label:alternative,fee:0,trust:-1,quality:0,effort:0,delay:true,result:"Le client attend un retour. La relève devra reprendre ce dossier demain à 06 h 20."});
      if(type===1)choices.push({label:alternative,fee:45,trust:-3,quality:0,effort:0,result:"Le client accepte le décalage. Le retard entraîne une retenue sur la prestation."});
      if(type===3)choices.push({label:alternative,fee:night?95:70,trust:1,quality:-2,effort:0,result:"La coordination à distance a abouti. Le PC a consacré une partie de sa vacation au rapprochement des informations."});
      if(type===2)choices.push({label:alternative,fee:0,trust:-2,quality:1,effort:0,result:"L’équipe conserve sa tournée. Le client regrette que sa demande complémentaire n’ait pas été retenue."});
    }
    return {id,time,r,key,place,title,call:follow?"Le dossier de la veille reste ouvert. Le client attend un retour documenté avant la réunion du matin.":call,follow,night,choices};
  }
  function loadOf(s,i){
    return s.desk.records.reduce((n,rec,k)=>n+(rec.cover===i?coverEffort:(rec.agent===i||rec.partner===i)?dossier(s,k).choices[rec.option].effort:0),0);
  }
  // Temps de simulation en minutes depuis minuit du jour de prise de service.
  function serviceMinute(time){
    const [h,m]=time.split(":").map(Number);
    return (h<6?h+24:h)*60+m;
  }
  const clockAt=n=>[Math.floor(n/60)%24,n%60].map(v=>String(v).padStart(2,"0")).join(":");
  const circuits=[
    {r:0,place:"Atelier 2",points:["Accueil technique","Atelier 2","Local énergie"],finding:"Deux repères portent le même numéro sur le plan de ronde.",action:"Relever les références avec la maintenance",result:"La maintenance a confirmé les deux références. Le plan annoté est joint au rapport."},
    {r:1,place:"Quai nord",points:["Cour logistique","Quai nord","Réception"],finding:"Une remorque vide est encore inscrite au registre des départs.",action:"Recouper les bons avec le chef de quai",result:"Le chef de quai a confirmé le départ à vide. Le registre a été corrigé."},
    {r:0,place:"Entrepôt",points:["Réserve","Entrepôt","Galerie technique"],finding:"Le duplicata du relevé de maintenance manque dans le classeur de secteur.",action:"Rapprocher le relevé et le journal technique",result:"La référence du relevé a été retrouvée. Une copie est disponible au PC."},
    {r:1,place:"Parking ouest",points:["Accueil visiteurs","Parking ouest","Parvis"],finding:"Un véhicule de prêt a deux immatriculations différentes sur le bon et la fiche de stationnement.",action:"Vérifier le bon auprès du responsable du parc",result:"Le responsable a rapproché la fiche du bon de prêt et corrigé la saisie."},
    {r:0,place:"Bâtiment administratif",points:["Hall principal","Salle de réunion","Archives"],finding:"Le registre de l’exercice comporte deux heures de clôture différentes.",action:"Comparer les heures avec le responsable de l’exercice",result:"Le responsable a identifié l’heure de fin de l’exercice et celle du débriefing."},
    {r:1,place:"Magasin d’outillage",points:["Atelier 1","Magasin d’outillage","Cour fournisseurs"],finding:"Un lot de matériel restitué figure encore dans le tableau des prêts.",action:"Faire un pointage contradictoire avec le magasinier",result:"Le retour a été confirmé par le magasinier et la fiche de prêt clôturée."},
    {r:0,place:"Zone de travaux",points:["Base chantier","Zone de travaux","Local technique"],finding:"La fiche de fin de visite a été classée sous le nom de l’ancienne entreprise.",action:"Rapprocher les deux dossiers avec le référent",result:"La fiche est rattachée au bon dossier et le référent a confirmé le classement."},
    {r:1,place:"Entrée du personnel",points:["Portail sud","Entrée du personnel","Vestiaires"],finding:"Le décompte des badges désactivés ne correspond pas au bordereau de restitution.",action:"Recompter les badges avec le référent de nuit",result:"Un bordereau avait été enregistré deux fois. Le décompte est régularisé."}
  ];
  function fieldTask(task,route,time,alert=false,final=false){
    const {r,place,points,finding,action,result}=circuits[route];
    const key=r?"Sûreté":"Incendie",round=task==="round",resumed=task==="review";
    const duration=round?45:resumed?25:30,night=serviceMinute(time)>=1080;
    const choices=round?[
      {label:"Envoyer un agent en ronde",fee:0,trust:0,quality:2,effort:8,result:"Les trois points du circuit ont été contrôlés par l’équipe."},
      {label:"Réserver un rondier extérieur",fee:135,trust:0,quality:1,effort:0,result:"Le rondier extérieur a transmis ses trois pointages."},
      {label:"Déclarer la ronde non assurée",fee:0,trust:-4,quality:-8,effort:0,pending:!final,result:final?"Circuit non couvert, écart inscrit au bilan final.":"Circuit non couvert. Un contrôle de rattrapage est inscrit à la relève."}
    ]:[
      {label:resumed?"Confier le contrôle à l’équipe du matin":action,fee:0,trust:1,quality:1,effort:6,result:resumed?"L’équipe du matin a vérifié le secteur et clôturé la consigne.":result},
      {label:"Charger le responsable d’astreinte du suivi",fee:night?120:85,trust:1,quality:1,effort:0,result:"Le responsable a confirmé le contrôle et transmis son compte rendu au PC."}
    ];
    if(!round&&!resumed&&!final)choices.push({label:"Inscrire l’écart à la relève du matin",fee:0,trust:-1,quality:-2,effort:0,pending:true,result:"Le contrôle reste ouvert. Une reprise est prévue le matin suivant."});
    return {task,route,time,alert,final,night,place,r,key,points,duration,choices,follow:resumed,
      title:round?"Ronde "+(r?"de sûreté":"incendie"):resumed?"Contrôle de reprise":"Écart signalé en ronde",
      call:round?"Choisissez qui couvrira ce circuit de trois points. Le rondier sera indisponible pendant 45 minutes.":resumed?(alert?finding:"La ronde de nuit n’a pas été assurée. Le circuit reste à contrôler."):finding};
  }
  // Le contact radio est une étape de la ronde, avec la même heure de retour.
  const isRadio=m=>m.task==="radio"||m.task==="support";
  function radioTask(task,route,time,patrol,final){
    const {r,place,points}=circuits[route],retry=task==="support";
    const choices=[
      {label:"Envoyer un collègue disponible",fee:0,trust:1,quality:1,effort:5,result:"Le collègue a rejoint le rondier. Retour en binôme."},
      {label:"Mobiliser la permanence du site",fee:85,trust:1,quality:1,effort:0,result:"La permanence a retrouvé le rondier et confirmé sa situation au PC."}
    ];
    if(!retry)choices.push({label:"Rappeler sur le canal de secours",fee:0,trust:0,quality:0,effort:0,result:"Nouvel appel du PC sur le canal de secours."});
    return {task,route,time,patrol,final,r,key:r?"Sûreté":"Incendie",place,points,night:true,alert:true,follow:false,
      duration:retry?20:25,choices,title:retry?"Toujours sans réponse":"Contact radio manqué",
      call:retry?"Le deuxième appel est resté sans réponse. Choisissez un appui pour vérifier la situation sur place.":"Le PC attendait un appel du rondier. Aucun message reçu. Choisissez un appui ou essayez le canal de secours."};
  }
  function radioState(r,now=Infinity){
    if(!isRadio(r))return null;
    const at=serviceMinute(r.time)+(r.option===2?5:10);
    if(now<at)return {at,state:"waiting"};
    return {at,state:r.failed?"failed":"clear"};
  }
  // Les pannes et les délais de maintenance appartiennent à la simulation.
  const faults=[
    [1,"Parking ouest","Éclairage en panne","Deux candélabres sont éteints. Les piétons utilisent le chemin éclairé indiqué par le poste de garde.","Vérifier l’éclairage du cheminement et du fond du parking.","Les deux candélabres fonctionnent. Le chemin habituel est de nouveau accessible."],
    [0,"PC incendie","Chargeur radio hors service","Le socle de recharge ne répond plus. Les radios de service restent opérationnelles sur batterie.","Faire confirmer la charge de chaque emplacement du socle de remplacement.","Les témoins de charge ont été vérifiés. Le nouveau socle est disponible au PC."],
    [0,"Bâtiment administratif","Infiltration dans le couloir","La zone est balisée et isolée. L’accueil a dévié le passage vers l’autre couloir.","Confirmer avec les services techniques que la fuite est arrêtée et le sol sec.","Les services techniques ont confirmé la fin de la fuite. Le passage est rouvert."],
    [1,"Accueil visiteurs","Lecteur de badges en défaut","Le lecteur visiteurs rejette les badges valides. Les entrées sont dirigées vers le second accueil.","Demander un test avec le badge de contrôle et vérifier la remontée au PC.","Le test est concluant. La lecture du badge apparaît dans le journal du PC."],
    [1,"Portail poids lourds","Barrière immobilisée","La voie est fermée et les véhicules sont orientés vers la seconde entrée. La maintenance attend un interlocuteur.","Faire confirmer le cycle complet par le technicien avant la réouverture de la voie.","Le technicien confirme le bon fonctionnement de la barrière. La circulation reprend."],
    [0,"Entrepôt","Palettes sur le cheminement","La logistique a neutralisé une allée encombrée. Un autre passage est disponible pour les équipes.","Vérifier que le cheminement est dégagé sur toute sa longueur.","Le cariste a rangé les palettes. Le cheminement est entièrement dégagé."],
    [1,"PC sûreté","Image vidéo figée","Le moniteur du portail affiche une image fixe. Le poste de garde maintient une présence sur place.","Faire confirmer le retour du direct et la cohérence de l’heure de la caméra.","Le flux vidéo est de nouveau en direct. L’horodatage concorde avec le PC."],
    [0,"Parvis","Signalétique renversée","Le vent a renversé un panneau de direction. Le secteur est balisé et les visiteurs sont guidés par l’accueil.","Faire vérifier la fixation du panneau et la lisibilité de la direction indiquée.","Le panneau a été refixé et son orientation contrôlée avec l’accueil."]
  ];
  const technical=m=>m.task==="fault"||m.task==="verify";
  const faultTime=d=>1235+5*(d%5);
  const faultIndex=d=>Math.floor(d/2)%faults.length;
  const verifyTime=(at,option)=>option===2?1500:at+(option===4?20:option===1?30:45);
  function maintenanceTask(task,issue,time,option=null){
    const [r,place,name,report,test,result]=faults[issue],check=task==="verify";
    const choices=check?[
      {label:"Faire contrôler sur place par un agent",fee:0,quality:2,trust:1,effort:4,result},
      {label:"Demander un contrôle contradictoire à la permanence",fee:65,quality:1,trust:1,effort:0,result}
    ]:[
      {label:"Détacher un agent pour accompagner le technicien du site",fee:0,quality:0,trust:0,effort:7,result:"Le technicien du site intervient avec un agent. Le contrôle final reste à faire."},
      {label:"Mobiliser l’astreinte technique",fee:110,quality:1,trust:1,effort:0,result:"L’astreinte assure l’intervention. La remise en service reste à confirmer."},
      {label:"Maintenir les mesures provisoires jusqu’au passage de nuit",fee:0,quality:-2,trust:-1,effort:0,result:"Le secteur reste en fonctionnement réduit. L’équipe technique de nuit prend le relais."}
    ];
    return {task,issue,time,place,r,key:r?"Sûreté":"Incendie",night:true,follow:false,duration:check?15:option===4?20:option===1?30:35,
      title:check?"Contrôle · "+name:name,call:check?"La maintenance annonce la fin de son intervention. "+test:report,choices};
  }
  function maintenanceState(records,now=Infinity){
    const source=records.find(r=>r.task==="fault");
    if(!source)return null;
    const check=records.find(r=>r.task==="verify"),start=serviceMinute(source.time),due=verifyTime(start,source.option);
    const end=check?serviceMinute(check.time)+check.duration:null;
    const state=check?(end<=now?"closed":"checking"):now>=due?"due":"working";
    const cost=[source,check].reduce((sum,r)=>sum+(r?describe(r).choices[r.option].fee:0),0);
    return {source,check,start,due,end,state,cost};
  }
  function maintenanceHistory(records,d){
    const work=records.filter(technical);
    if(!work.length)return true;
    if(d%2!==0||work.length!==2)return false;
    const [a,b]=work;
    return a.task==="fault"&&b.task==="verify"&&a.issue===faultIndex(d)&&a.issue===b.issue&&
      a.time===clockAt(faultTime(d))&&b.time===clockAt(verifyTime(faultTime(d),a.option));
  }
  // Scénarios fictifs. L'identifiant de visite est la journée de service d'origine.
  const trades=[
    ["Froid industriel","Quai nord","Le frigoriste vient contrôler le groupe froid du quai. Le responsable logistique attend le technicien."],
    ["Nettoyage","Bâtiment administratif","L’équipe de nettoyage intervient dans les bureaux. La responsable des locaux confirme le créneau."],
    ["Électricité","Atelier 2","L’électricien doit faire un relevé avec le responsable de l’atelier. L’intervention est inscrite au registre."],
    ["Topographie","Zone de travaux","La géomètre rejoint le chef de chantier pour relever les limites de la zone de travaux."],
    ["Informatique","Bâtiment administratif","Le technicien informatique vient remplacer un poste de travail avec son référent sur place."],
    ["Transport","Portail poids lourds","Le chauffeur annonce un enlèvement de nuit. Le quai confirme la réservation du camion."],
    ["Entretien des sols","Entrepôt","Un prestataire apporte une autolaveuse. Le magasinier a réservé une allée pour son intervention."],
    ["Métrologie","Atelier 1","La technicienne vient contrôler les appareils de mesure avec le responsable qualité."]
  ];
  const access=m=>["entry","exit","badge"].includes(m.task);
  const badgeNumber=d=>"V-"+String(d+1).padStart(3,"0");
  const exitTime=d=>1450+10*(d%4);
  const badgeDue=(s,d=s.day)=>s.history[d-1]?.records?.find(r=>r.task==="exit"&&r.option===2);
  const missingPass=(s,d)=>s.desk.deck[d]%8===0;
  function visitTask(task,visit,final,missing=task==="badge"){
    const trade=visit%trades.length,[name,zone,reason]=trades[trade],badge=badgeNumber(visit);
    const start=task==="entry",audit=task==="badge",night=!audit;
    const time=clockAt(start?1175+5*(visit%4):audit?460:exitTime(visit));
    const base={task,visit,trade,final,time,r:1,key:"Sûreté",zone,night,follow:audit,missing,
      place:audit?"PC sûreté":"Accueil visiteurs",duration:start?25:audit?20:15};
    if(start){
      const result="Accès validé par le référent. Badge "+badge+" remis pour le secteur "+zone+". Sortie prévue à "+clockAt(exitTime(visit))+" le lendemain.";
      return {...base,title:"Arrivée · "+name,call:reason+" Vérifiez l’autorisation avec le référent avant toute remise de badge.",
        choices:[
          {label:"Confier le contrôle et l’accompagnement à un APS",fee:0,trust:1,quality:1,effort:6,result},
          {label:"Faire intervenir la permanence pour l’accueil et l’accompagnement",fee:75,trust:1,quality:1,effort:0,result},
          {label:"Reporter la visite et prévenir le référent",fee:0,trust:-2,quality:0,effort:0,result:"Visite reportée. Le prestataire reste hors site. Aucun badge délivré."}
        ]};
    }
    if(audit){
      const result="Le référent a confirmé le départ. Perte enregistrée et badge "+badge+" définitivement invalidé.";
      return {...base,title:"Suivi du badge "+badge+" · "+name,call:"Le prestataire est sorti sans rendre son badge. Le PC de nuit a suspendu les droits. Vérifiez le registre et faites confirmer la déclaration de perte.",
        choices:[
          {label:"Confier le rapprochement du registre à un APS",fee:0,trust:1,quality:1,effort:4,result},
          {label:"Demander la clôture au responsable de permanence",fee:45,trust:1,quality:1,effort:0,result}
        ]};
    }
    const result=missing?"Départ confirmé. Badge "+badge+" invalidé et perte consignée avec le référent.":"Départ enregistré. Badge "+badge+" restitué et désactivé.";
    const choices=[
      {label:missing?"Faire vérifier le départ et consigner la perte par un APS":"Faire enregistrer la restitution par un APS",fee:0,trust:1,quality:1,effort:4,result},
      {label:"Confier la clôture à la permanence",fee:55,trust:1,quality:1,effort:0,result}
    ];
    if(missing&&!final)choices.push({label:"Suspendre le badge et transmettre le suivi à 07:40",fee:0,trust:0,quality:-1,effort:0,handover:true,
      result:"Sortie enregistrée. Badge "+badge+" suspendu immédiatement. La relève doit clôturer la déclaration à partir de 07:40."});
    return {...base,title:(missing?"Badge manquant":"Départ")+" · "+name,
      call:"Le prestataire se présente à la sortie après son intervention. "+(missing?"Le badge "+badge+" manque à la sortie. Les droits sont suspendus dès le signalement. Il reste à traiter la déclaration de perte.":"Le badge "+badge+" est présenté à l’accueil. Vérifiez sa restitution et confirmez la sortie."),choices};
  }
  function visitHistory(s,records,d){
    const list=records.filter(access),due=badgeDue(s,d);
    if(due){
      const a=list.shift();
      if(a?.task!=="badge"||a.visit!==d-1)return false;
    }
    if(!list.length)return true;
    const [a,b]=list;
    return a.task==="entry"&&a.visit===d&&(a.option===2?list.length===1:list.length===2&&b.task==="exit"&&b.visit===d);
  }
  function visitRegister(s){
    const days=s.history.slice();
    if(s.desk.active)days.push(outcome(s));
    const now=s.desk.active?timeNow(s):Infinity;
    return days.flatMap(({records=[]},d)=>{
      const entry=records.find(r=>r.task==="entry");
      if(!entry)return [];
      const exit=records.find(r=>r.task==="exit"),audit=days[d+1]?.records?.find(r=>r.task==="badge");
      const last=audit||exit||entry,end=serviceMinute(last.time)+last.duration;
      const active=s.desk.active&&d+Number(!!audit)===s.day&&now<end;
      const state=entry.option===2?"refused":audit?(active?"checking":"lost"):exit?
        (exit.option===2?"pending":active?"checking":exit.missing?"lost":"returned"):active?"entering":"inside";
      const cost=[entry,exit,audit].reduce((total,r)=>total+(r?describe(r).choices[r.option].fee:0),0);
      return [{d,entry,exit,audit,state,cost,badge:entry.option===2?null:badgeNumber(d),due:clockAt(exitTime(d))}];
    });
  }
  // Scènes illustrées du PC. Les heures de nuit restent dans la journée de service.
  const sectors=[
    [1,"Parking ouest","Un fourgon occupe deux places","La clôture est ouverte",
      "Le fourgon de maintenance est autorisé. Il occupe deux emplacements, sans bloquer la circulation. Le conducteur est prévenu.",
      "Faire confirmer le déplacement par le conducteur","Le fourgon est garé sur une seule place."],
    [0,"Entrepôt","Un rayon est renversé","Un chariot empiète sur le passage",
      "Un chariot vide gêne le passage. Le magasinier l’a retiré et l’allée est libre.",
      "Vérifier le rangement du chariot avec le magasinier","Le chariot est immobilisé dans la zone de rangement."],
    [1,"Quai nord","Le rideau est partiellement levé","Un camion stationne devant le quai",
      "Le chef de quai confirme la fin du déchargement. Le rideau est resté entrouvert. L’accès est surveillé et le responsable fait fermer le quai.",
      "Vérifier la fermeture avec le chef de quai","La fermeture du rideau est confirmée et consignée."],
    [0,"Hall administratif","Une vitre est brisée","Un carton maintient la porte ouverte",
      "Un carton de livraison retenait la porte. L’accueil l’a déplacé et a dégagé le passage.",
      "Faire contrôler le retour en fermeture avec l’accueil","La porte se referme normalement et le passage reste libre."],
    [1,"Clôture périphérique","Une personne longe la clôture","Un animal passe devant le grillage",
      "Un renard a traversé le champ de la caméra. Aucune personne aperçue et aucun dommage visible.",
      "Faire confirmer l’état de la clôture","Le grillage est intact. Le passage de l’animal est consigné."],
    [0,"Atelier 2","De l’eau s’accumule sous une conduite","Une caisse bloque l’établi",
      "La maintenance confirme une fuite. Le passage est condamné et le technicien a isolé la conduite. La réouverture dépend du contrôle de la maintenance.",
      "Recueillir le bilan de la maintenance","La conduite est réparée. La maintenance confirme que le sol est sec et rend le passage disponible."],
    [1,"Entrée des véhicules","La barrière est levée","Des cônes sont renversés sur le passage",
      "Deux cônes ont basculé sur le passage piéton. Le poste de garde a dévié le passage et fait rétablir le balisage.",
      "Faire vérifier le cheminement par le poste de garde","Le balisage est en place et le passage piéton dégagé."],
    [0,"Zone de travaux","La bâche se détache","Du matériel est déposé devant la clôture",
      "Une bâche s’est détachée derrière la clôture. L’accès est neutralisé. L’entreprise de travaux a été avertie et doit confirmer la remise en état.",
      "Obtenir la confirmation de l’entreprise de travaux","Le responsable du chantier confirme la fixation de la bâche et la levée de la restriction."],
    [1,"Interphone visiteurs","Une personne attend à la borne","La porte vitrée est ouverte",
      "Un technicien se présente hors créneau. L’accueil l’a orienté vers la zone d’attente extérieure. Aucun accès n’a été délivré.",
      "Vérifier le rendez-vous avec l’accueil","L’accueil a confirmé le nouveau créneau et le départ du technicien."],
    [0,"Couloir logistique","Le dévidoir est absent","Des cartons gênent l’accès au dévidoir",
      "Des cartons masquaient le bas du robinet d’incendie armé. La logistique les a retirés. L’accès est libre.",
      "Contrôler le dégagement avec la logistique","Le responsable confirme que le marquage au sol est dégagé et le dévidoir accessible."],
    [1,"Parc à vélos","Un vélo est couché au sol","Le portillon est ouvert",
      "Le portillon n’était pas refermé. L’équipe a contrôlé le parc et refermé le portillon. Aucune dégradation visible.",
      "Faire vérifier le verrouillage du portillon","La fermeture a été testée et le verrouillage confirmé."],
    [0,"Cour de service","Un bac est renversé","Une palette bloque la voie",
      "Un bac a basculé. Le passage est balisé et le nettoyage a été demandé au service de propreté.",
      "Faire confirmer le nettoyage de la cour","Le service de propreté a remis le bac en place et libéré le passage."],
    [1,"Portail logistique","Une voiture stationne dans la cour","Un poids lourd attend devant le portail",
      "Le chauffeur d’un camion frigorifique est en avance. La réception confirme la livraison et lui indique l’aire d’attente. Le portail reste fermé.",
      "Rapprocher le bon de livraison du registre","Le quai a validé le créneau du camion et consigné sa prise en charge."],
    [0,"Escalier extérieur","Les deux appliques sont éteintes","Une marche est encombrée",
      "L’escalier est privé d’éclairage. Le secteur est balisé et les passages sont déviés vers l’accès éclairé. La maintenance est avertie.",
      "Obtenir le résultat du test d’éclairage","La maintenance confirme le rétablissement des deux éclairages et la réouverture de l’escalier."],
    [1,"Terrasse du restaurant","Une table a été renversée","Un chien est présent près des tables",
      "Un chien circule près des tables. Le responsable de la terrasse a isolé la zone et prévenu le propriétaire.",
      "Confirmer le départ de l’animal avec le responsable","Le propriétaire a repris son chien en laisse et la terrasse est disponible."],
    [0,"Allée des platanes","Une branche obstrue le cheminement","Un véhicule est garé sur l’allée",
      "Une branche barre le passage. Le cheminement est fermé, un itinéraire de remplacement est indiqué et les espaces verts sont prévenus.",
      "Faire confirmer le dégagement de l’allée","Les espaces verts ont enlevé la branche et autorisé la réouverture de l’allée."]
  ];
  const video=m=>["camera","field","inspection"].includes(m.task);
  const videoDue=(s,d=s.day)=>s.history[d-1]?.records?.find(r=>r.task==="field"&&r.option===2);
  const cameraTag=sector=>"CAM "+String(sector+1).padStart(2,"0");
  const cameraAt=(d,seed)=>(seed%2?1515:1660)+5*(d%5);
  const cameraSector=seed=>8*(seed%2)+Math.floor(seed/2)%8;
  const cameraAnswer=[1,2,1,2,2,1,2,1,1,2,2,1,2,1,2,1];
  function cameraTask(task,sector,time,final,option){
    const [r,place,a,b,report,check,result]=sectors[sector],night=task!=="inspection";
    const tag=cameraTag(sector),role=r?"APS":"SSIAP";
    const common={task,sector,time,final,place,tag,r,night,follow:!night,key:r?"Sûreté":"Incendie"};
    if(task==="camera"){
      return {...common,title:"Alerte vidéo · "+tag,call:"Comparez les deux vues et indiquez ce que vous distinguez. Le contrôle sur place reste nécessaire.",
        duration:option===4?10:option===1?25:15,observations:["Image incertaine",a,b],
        choices:[
          {label:"Envoyer un agent "+role+" disponible",fee:0,trust:0,quality:1,effort:5,result:"Contrôle confié à l’équipe du site."},
          {label:"Faire intervenir la permanence",fee:80,trust:0,quality:1,effort:0,result:"Contrôle confié à la permanence."}
        ]};
    }
    const choices=[
      {label:check,fee:0,trust:1,quality:1,effort:4,result},
      {label:"Confier le suivi au responsable de permanence",fee:night?60:40,trust:1,quality:1,effort:0,result}
    ];
    if(night&&!final)choices.push({label:"Transmettre le contrôle final à 08:05",fee:0,trust:0,quality:0,effort:0,
      handover:true,result:"Le constat et les mesures prises sont transmis. Le contrôle final reste dû à 08:05."});
    return {...common,title:(night?"Retour du terrain · ":"Contrôle du matin · ")+tag,
      call:night?report:check+". Reprenez la consigne de nuit avant de clôturer le dossier.",duration:20,choices};
  }
  function videoHistory(s,records,d){
    const list=records.filter(video),due=videoDue(s,d);
    if(due){
      const m=list.shift();
      if(m?.task!=="inspection"||m.time!=="08:05"||m.sector!==due.sector)return false;
    }
    if(!list.length)return true;
    const [a,b]=list,seed=s.desk.deck[d];
    return list.length===2&&a.task==="camera"&&a.sector===cameraSector(seed)&&
      a.time===clockAt(cameraAt(d,seed))&&b.task==="field"&&b.sector===a.sector&&b.time===clockAt(cameraAt(d,seed)+a.duration);
  }
  // Chaque dossier est rattaché à la journée de service de l’alerte, même après minuit.
  function videoWall(s){
    const t=s.desk,active=t.active&&!s.finish;
    const point=active?nextCheckpoint(s):null;
    const current=active&&!point&&t.transit==null?dossier(s):null;
    const now=t.transit??point?.at??(current?serviceMinute(current.time):1785);
    const feeds=sectors.map(([r,place],sector)=>({sector,r,place,tag:cameraTag(sector),cases:[]}));
    const days=s.history.slice();
    if(active)days.push(outcome(s));
    days.forEach(({records=[]},d)=>{
      const alert=records.find(r=>r.task==="camera");
      const fresh=active&&d===s.day&&current?.task==="camera";
      if(!alert&&!fresh)return;
      const sector=fresh?current.sector:alert.sector;
      const field=records.find(r=>r.task==="field");
      const morning=days[d+1]?.records?.find(r=>r.task==="inspection"&&r.sector===sector);
      const time=fresh?current.time:alert.time,arrival=alert?serviceMinute(time)+alert.duration:null;
      const follow=field?.option===2;
      const last=follow?morning:field,close=last?serviceMinute(last.time)+last.duration:null;
      const received=!!field||(!fresh&&arrival<=now);
      const ready=!!current&&video(current)&&current.sector===sector&&d===s.day-Number(current.task==="inspection");
      const state=fresh?"alert":!received?"sent":!field?"report":!last?(s.finish?"unfinished":"pending"):
        active&&s.day===d+Number(follow)&&now<close?"checking":"closed";
      const cost=[alert,field,morning].reduce((sum,r)=>sum+(r?describe(r).choices[r.option].fee:0),0);
      feeds[sector].cases.unshift({d,sector,time,alert,field,morning,state,arrival,close,ready,received,follow,cost});
    });
    return feeds;
  }
  function observation(r){
    const m=describe(r),given=r.sighting;
    return {text:m.observations[given],answer:m.observations[cameraAnswer[m.sector]],
      status:given===0?"Doute signalé":given===cameraAnswer[m.sector]?"Observation confirmée":"Observation rectifiée"};
  }
  // Un double appel mobilise le même métier. Les délais et coûts sont ceux du jeu.
  const calls38=[
    ["Accueil","Portillon bloqué ouvert","Le portillon ne se referme plus. Des entrées restent possibles sans contrôle.","Le passage a été placé sous contrôle et la maintenance avisée."],
    ["Aire de livraison","Chauffeur en attente","Un chauffeur est stationné sur l’aire d’attente. Il demande une confirmation de son quai.","Le numéro de quai a été confirmé avec la logistique."],
    ["Entrepôt","Sortie encombrée","Des cartons gênent l’ouverture de la sortie de secours. Le magasinier est encore sur place.","Le magasinier a dégagé la sortie. L’ouverture a été vérifiée."],
    ["Atelier 1","Classeur de maintenance","Un technicien souhaite rapprocher deux fiches avant son départ à 02 h.","Les fiches ont été rapprochées avec le technicien."],
    ["Portail poids lourds","Deux véhicules pour un passage","Une voiture suit un camion au portail. Une seule autorisation figure au registre.","L’accueil a contrôlé séparément les deux accès et consigné l’écart."],
    ["Expédition","Colis à identifier","Un colis est conservé au comptoir sécurisé. Le magasinier demande une vérification du bordereau.","Le destinataire a été confirmé auprès du magasinier."],
    ["Atelier 2","Porte coupe-feu calée","La porte coupe-feu entre les ateliers est maintenue ouverte par une cale.","La fermeture de la porte a été vérifiée après retrait de la cale."],
    ["Réserve","Inventaire des tuyaux","L’équipe de maintenance veut compter les tuyaux de réserve avant 02 h.","Le comptage a été rapproché de la fiche de stock."],
    ["Clôture est","Accès piéton ouvert","Un portillon de la clôture reste ouvert en dehors des heures de passage.","L’accès a été contrôlé puis refermé. Le défaut a été signalé."],
    ["Poste de garde","Retour de trousseau","Le chef de l’équipe de nettoyage garde les clés avec lui en attendant la remise contradictoire.","La remise a été vérifiée et notée au registre des clés."],
    ["Galerie technique","Extincteur inaccessible","Un chariot chargé masque l’extincteur mural. L’équipe logistique est disponible.","La logistique a déplacé le chariot. Le moyen de secours est accessible."],
    ["Bureau technique","Révision du plan","Un responsable souhaite vérifier la référence du plan de travail de demain.","La référence a été rapprochée du dossier de l’atelier."],
    ["Quai nord","Piéton dans la zone de manœuvre","Un visiteur se trouve sur la rampe. Le quai annonce avoir suspendu les manœuvres et attend un accompagnement.","Le visiteur a rejoint l’accueil. Le responsable du quai a été informé."],
    ["Accueil visiteurs","Coursier en salle d’attente","Un coursier attend à l’accueil, hors de la zone contrôlée. Son contact doit être retrouvé.","Le référent a été joint et la prise en charge confirmée."],
    ["Escalier sud","Palier obstrué","Un chariot renversé et des bacs encombrent le palier de l’escalier d’évacuation.","Le palier a été dégagé avec l’équipe logistique. Le cheminement est libre."],
    ["Local matériel","Stock de réserve","La maintenance attend la liste des numéros de série des extincteurs en réserve pour demain.","La liste de réserve a été vérifiée avec le technicien."]
  ];
  const dispatchBase=(s,d)=>2*((Math.floor(d/2)+s.desk.deck[0])%8);
  const dispatchDay=(s,d=s.day)=>s.desk.dual&&d%2===0;
  function dispatchTask(code,step){
    const [place,title,call,result]=calls38[code],urgent=code%2===0,r=1-Math.floor(code/2)%2;
    const time=["00:40","00:45","01:10"][step],late=urgent&&step===1;
    const trust=late?-3:urgent?1:0,quality=late?-2:urgent?2:1;
    const choices=[
      {label:urgent?"Envoyer un agent sur place":"Confier la demande à un agent",fee:0,trust,quality,effort:urgent?7:4,result},
      {label:"Mobiliser le renfort "+(r?"APS":"SSIAP")+" du site",fee:urgent?125:70,trust,quality,effort:0,result}
    ];
    if(step===1&&!urgent)choices.push({label:"Prévenir le demandeur et rappeler à 01 h 10",fee:0,trust:0,quality:0,effort:0,
      result:"Délai convenu avec le demandeur. Le PC doit reprendre l’appel à 01 h 10."});
    return {task:"dispatch",code,step,time,urgent,late,place,title,call,r,key:r?"Sûreté":"Incendie",night:true,follow:false,
      duration:urgent?30:20,choices};
  }
  function dispatchPair(s){
    const base=dispatchBase(s,s.day),a=base+(s.desk.deck[s.day]+Math.floor(s.day/4))%2;
    return [dispatchTask(a,0),dispatchTask(a^1,0)];
  }
  function pickCall(s,code){
    const t=s.desk,m=dossier(s);
    if(!t.active||s.finish||t.transit!=null||nextCheckpoint(s)||m?.task!=="dispatch"||m.step!==0||
      !dispatchPair(s).some(x=>x.code===code))return false;
    t.firstCall=code;return true;
  }
  function dispatchHistory(s,h,d){
    const rows=(h.records||[]).filter(r=>r.task==="dispatch");
    if(!rows.length)return h.doubleCall===undefined;
    const [a,b,c]=rows;
    return h.doubleCall===true&&d%2===0&&rows.length===(b?.option===2?3:2)&&
      a.code-a.code%2===dispatchBase(s,d)&&b.code===(a.code^1)&&(!c||c.code===b.code)&&
      rows.every((r,i)=>r.step===i);
  }
  // Plan schématique de 250 × 200 m. Distances sur les voies du jeu.
  const site=[
    ["Chantier",[7]],["Entrepôt",[1,9]],["Quai nord",[2,12]],["Énergie",[11]],
    ["Restaurant",[14]],["Bureaux",[3,8]],["Atelier 2",[5]],["Escalier",[13]],
    ["Parking",[0,10]],["PC sécurité",[]],["Portail sud",[6]],["Allée est",[4,15]]
  ];
  function sitePath(from,to){
    const pos=i=>[112+192*(i%4),104+200*Math.floor(i/4)];
    const [x,y]=pos(from),[u,v]=pos(to);
    if(from===to)return [[x,y]];
    const a=y===104?204:404,b=v===104?204:404;
    return [[x,y],[x,a],...(a===b?[]:[[400,a],[400,b]]),[u,b],[u,v]].filter((p,i,l)=>!i||p[0]!==l[i-1][0]||p[1]!==l[i-1][1]);
  }
  const lengths=path=>path.slice(1).map(([x,y],i)=>Math.hypot(x-path[i][0],y-path[i][1]));
  function travel(zone){
    const path=sitePath(9,zone),metres=Math.round(lengths(path).reduce((a,b)=>a+b,0)*.3125);
    return {path,metres,minutes:2+Math.ceil(metres/55)};
  }
  function along(path,fraction){
    const segments=lengths(path);
    let left=Math.max(0,fraction)*segments.reduce((a,b)=>a+b,0);
    for(const [i,n] of segments.entries()){
      if(left<n)return path[i].map((v,k)=>v+(path[i+1][k]-v)*left/n);
      left-=n;
    }
    return path.at(-1);
  }
  const fireAreas=[1,2,3,5,6,7,0,4];
  const ssiCases=[
    ["Détecteur automatique","Des fumées et des flammes sont visibles derrière la baie du stockage.",true],
    ["Déclencheur manuel","Le quai signale un choc accidentel sur le boîtier. Aucun signe de feu constaté.",false],
    ["Dérangement","La maintenance confirme un défaut de liaison au local énergie. Une surveillance compensatoire est en place.",false],
    ["Détecteur automatique","Aucun signe de feu dans les bureaux. Le technicien est demandé pour contrôler le détecteur.",false],
    ["Détecteur automatique","Un foyer est visible dans l’atelier. L’équipe rend compte depuis le secteur protégé.",true],
    ["Déclencheur manuel","Le responsable des travaux confirme une manipulation accidentelle. L’équipe ne constate aucun signe de feu.",false],
    ["Dérangement","Le technicien localise un défaut sur le chantier. La surveillance compensatoire est maintenue.",false],
    ["Détecteur automatique","Le personnel signale un feu en cuisine. Le restaurant est en cours d’évacuation.",true]
  ];
  const isSSI=m=>["ssi","checkSSI","closeSSI"].includes(m?.task);
  const fireDay=d=>d%3===0;
  function firePlan(s,d){
    const zone=Math.floor(d/3)%8,at=1390+5*(s.desk.deck[d]%5),check=at+travel(fireAreas[zone]).minutes;
    return [fireTask("ssi",zone,at),fireTask("checkSSI",zone,check),fireTask("closeSSI",zone,check+(ssiCases[zone][2]?35:20))];
  }
  function fireTask(task,zone,at){
    const [sensor,report,fire]=ssiCases[zone],fault=sensor==="Dérangement",area=fireAreas[zone];
    const base={task,zone,area,sensor,fault,place:site[area][0],time:clockAt(at),night:true,follow:false,r:0,key:"Incendie"};
    const opt=(label,fee,effort,result)=>({label,fee,effort,trust:1,quality:1,result});
    if(task==="ssi")return {...base,title:fault?"Dérangement SSI":"Alarme incendie",duration:travel(area).minutes,
      call:sensor+" · "+base.place+". Localisez la zone sur le plan et organisez la vérification.",
      choices:[opt("Envoyer un agent SSIAP",0,5,"Agent en route pour la vérification."),
        opt("Mobiliser l’équipe SSIAP de réserve",95,0,"Équipe de réserve en route.")]};
    if(task==="checkSSI"){
      const result=fire?"Accueil des secours assuré. Le PC attend la fin de l’intervention.":"Vérification technique engagée. Le PC attend la confirmation du responsable.";
      return {...base,fire,r:fire?1:0,key:fire?"Sûreté":"Incendie",duration:fire?35:20,
        title:fire?"Feu confirmé":fault?"Défaut confirmé":"Levée de doute négative",
        call:report+(fire?" L’alerte des secours et l’évacuation sont simulées automatiquement. Organisez l’accueil au portail sud.":" Coordonnez le suivi avec la maintenance."),
        choices:[opt(fire?"Affecter un APS à l’accueil des secours":"Confier le suivi à un SSIAP",0,6,result),
          opt(fire?"Demander un APS de réserve au portail":"Mobiliser la permanence SSIAP",fire?110:70,0,result)]};
    }
    return {...base,fire,title:"Fin d’intervention SSI",call:(fire?"Secours accueillis, évacuation terminée et fin d’intervention confirmée. ":"Contrôle technique terminé et anomalie levée. ")+
      "Le responsable du site confirme le retour à la normale. Clôturez le dossier au PC.",
      choices:[null,opt("Consigner le retour à la veille",0,0,"Retour à la veille confirmé par le PC.")]};
  }
  function locate(s,area){
    if(!s.desk.active||s.finish||s.desk.transit!=null||nextCheckpoint(s))return false;
    const m=dossier(s);
    if(m?.task!=="ssi"||m.area!==area)return false;
    s.desk.located=true;return true;
  }
  function fireHistory(s,h,d){
    const rows=(h.records||[]).filter(isSSI);
    if(!rows.length)return h.ssi===undefined;
    if(!fireDay(d)||h.ssi!==true||rows.length!==3)return false;
    return firePlan(s,d).every((m,i)=>{
      const r=rows[i];
      return r.zone===m.zone&&r.task===m.task&&r.time===m.time&&r.duration===m.duration&&!r.follow&&!!tactics(m).choices[r.option];
    });
  }
  // Une avance s'arrête toujours à la prochaine décision, y compris un pointage.
  function targetTime(s){
    if(!s.desk.active)return 345;
    const p=nextCheckpoint(s);
    if(p)return p.at;
    const m=dossier(s);
    return m?serviceMinute(m.time):1785;
  }
  function timeNow(s){return s.desk.transit??targetTime(s)}
  function beginTransit(s,from){
    if(!s.desk.active||s.finish||s.desk.transit!=null||!Number.isFinite(from)||from<0||from>=targetTime(s))return false;
    s.desk.transit=from;return true;
  }
  // Les rappels du PC ne remplacent jamais un événement du scénario.
  // Une échéance appartient à la vacation, même après minuit (jusqu'à 05 h 45).
  const end49=1785;
  function stamp49(s){
    return {day:s.day,at:s.finish?end49:Math.floor(timeNow(s))};
  }
  const before49=(a,b)=>a.day<b.day||a.day===b.day&&a.at<=b.at;
  const text49=(v,n)=>typeof v==="string"&&v.length<=n&&!!v.trim();
  function deadline49(r,day){
    const delay=r.delays.findLast(d=>d.day<=day);
    return delay?{day:delay.day,at:Math.min(end49,delay.at+15)}:{day:r.day,at:r.due};
  }
  // Reconstituer la situation à la relève demandée, sans modifier les anciens rapports.
  function tasks49(s,day=s.day){
    const now=day===s.day?stamp49(s):{day,at:end49};
    const list=[];
    (s.tasks49||[]).forEach((r,id)=>{
      if(r.day>day||r.done?.day<day)return;
      const due=deadline49(r,day);
      list.push({id,text:r.text,place:r.place,day:r.day,at:r.at,due,late:before49(due,now),
        done:r.done?.day===day?r.done:null});
    });
    return list.sort((a,b)=>Number(!!a.done)-Number(!!b.done)||a.due.day-b.due.day||a.due.at-b.due.at||a.id-b.id);
  }
  function tasksOK49(s){
    if(s.tasks49===undefined)return true;
    if(!s.desk||!Array.isArray(s.tasks49)||s.tasks49.length>500)return false;
    const validStamp=v=>v&&Number.isInteger(v.day)&&v.day>=0&&v.day<=s.day&&Number.isInteger(v.at)&&v.at>=0&&v.at<=end49;
    return s.tasks49.every(r=>{
      if(!validStamp(r)||!text49(r.text,200)||!text49(r.place,90)||!Number.isInteger(r.due)||
        r.due<r.at||r.due>end49||!Array.isArray(r.delays)||r.delays.length>100)return false;
      let due={day:r.day,at:r.due};
      for(const d of r.delays){
        if(!validStamp(d)||!before49(due,d)||d.at>=end49)return false;
        due={day:d.day,at:Math.min(end49,d.at+15)};
      }
      return r.done===undefined||validStamp(r.done)&&before49(r,r.done)&&
        (!r.delays.length||before49(r.delays.at(-1),r.done))&&typeof r.done.note==="string"&&r.done.note.length<=200;
    });
  }
  function addTask49(s,place,text,due){
    if(s.finish||!text49(place,90)||!text49(text,200)||!Number.isInteger(due)||(s.tasks49?.length||0)>=500)return false;
    const now=stamp49(s);
    if(due<now.at||due>end49)return false;
    place=place.trim();text=text.trim();
    const rows=s.tasks49??=[];
    if(rows.some(r=>!r.done&&r.place===place&&r.text===text&&r.day===s.day&&r.due===due))return false;
    rows.push({...now,place,text,due,delays:[]});
    return true;
  }
  function finishTask49(s,id,note=""){
    const r=Number.isInteger(id)&&s.tasks49?.[id];
    if(!r||s.finish||r.done||typeof note!=="string"||note.length>200)return false;
    const now=stamp49(s);
    if(!before49(r.delays.at(-1)||r,now))return false;
    r.done={...now,note:note.trim()};
    return true;
  }
  function deferTask49(s,id){
    const r=Number.isInteger(id)&&s.tasks49?.[id];
    if(!r||s.finish||r.done||r.delays.length>=100)return false;
    const now=stamp49(s);
    if(now.at>=end49||!before49(deadline49(r,s.day),now))return false;
    r.delays.push(now);
    return true;
  }
  // Même arrêt horodaté pour les vitesses normales, l'avance rapide et le mode instantané.
  function moveClock49(s,until){
    const t=s.desk,target=targetTime(s);
    let next=target;
    for(const r of s.tasks49||[]){
      if(r.done)continue;
      const due=deadline49(r,s.day);
      if(due.day===s.day&&due.at>t.transit&&due.at<next)next=due.at;
    }
    if(until<next){t.transit=until;return false;}
    if(next<target){t.transit=next;t.paused=true;return false;}
    delete t.transit;delete t.paused;return true;
  }
  function skip49(s){
    return s.desk.transit!=null&&moveClock49(s,Infinity);
  }
  function tick(s,seconds,speed){
    const t=s.desk;
    if(t.transit==null||t.paused||!Number.isFinite(seconds)||seconds<0||![1,60,600,3600].includes(speed))return false;
    return moveClock49(s,t.transit+seconds*speed/60);
  }
  // Les indices 0 à 2 restent ceux des sauvegardes antérieures. Les autres
  // stratégies s'appliquent à la mission et respectent ses contrôles obligatoires.
  const extra40={
    round:["Ronde extérieure avec contre-visite du chef de secteur",195,2,2,"Le chef de secteur a recoupé les trois pointages du rondier."],
    finding:["Faire constater l’écart avec le responsable du secteur",55,0,0],
    review:["Organiser une reprise conjointe avec le client",115,3,1],
    radio:["Dépêcher une patrouille de soutien en binôme",135,2,2,"La patrouille a retrouvé le rondier et confirmé sa situation par radio."],
    support:["Engager le chef de secteur et sa patrouille",145,2,2,"Le chef de secteur a confirmé le contact et le retour accompagné."],
    fault:["Demander le dépannage prioritaire",185,2,2,"L’équipe de dépannage prioritaire intervient. Le contrôle reste à effectuer."],
    verify:["Obtenir un essai documenté du mainteneur",95,2,2],
    camera:["Envoyer la patrouille rapide du secteur",145,1,2,"Levée de doute confiée à la patrouille rapide."],
    field:["Faire vérifier les mesures par le référent du secteur",35,0,0],
    inspection:["Organiser un contrôle contradictoire avec le client",85,3,2],
    entry:["Faire accompagner le visiteur par son référent après contrôle à l’accueil",30,0,0],
    exit:["Faire rapprocher le registre et les accès par le superviseur",80,2,2],
    badge:["Faire vérifier l’historique du badge par le gestionnaire des accès",80,2,2],
    ssi:["Mobiliser le binôme SSIAP de l’astreinte",160,2,3,"Le binôme SSIAP rejoint la zone indiquée."],
    closeSSI:["Clôturer avec un rapport circonstancié au client",35,3,1,"Retour à la veille consigné. Rapport circonstancié transmis au client simulé."]
  };
  function tactics(m,repeat=false,record=null){
    if(!m)return m;
    const opts=m.choices,first=opts[0],role=m.r?"APS":"SSIAP";
    // Respecter le barème des appels déjà enregistrés avant la V41.
    if(record&&!record.site&&!m.task&&[0,3].includes(record.option)){
      first.quality=m.night?-7:-6;
      if(!m.follow)first.result="La demande est traitée sur place. L’équipe a dû raccourcir sa tournée de routine.";
    }
    if(first&&m.duration){
      opts[3]={label:"Engager deux agents "+role,fee:0,effort:Math.ceil(first.effort*.65),
        trust:first.trust+(m.late?0:1),quality:first.quality+(m.late?0:2),
        result:m.task?"Intervention en binôme. "+first.result:"Le binôme a traité la demande en se répartissant le travail."};
    }
    if(!m.task&&!m.follow&&m.duration&&cases[m.id][8]===3){
      opts[6]={label:opts[2].label,fee:0,trust:1,quality:0,effort:4,
        result:"Le responsable de permanence a traité la demande depuis son poste et consigné les vérifications."};
    }
    let alt=extra40[m.task];
    if(m.task==="dispatch")alt=m.urgent?
      ["Engager le chef de secteur et un "+role,175,m.late?-3:2,m.late?-2:3]:
      ["Faire traiter la demande par le référent local",30,-1,0];
    if(m.task==="checkSSI")alt=m.fire?
      ["Déployer deux APS de réserve au portail et au point de regroupement",165,2,3]:
      ["Faire intervenir le mainteneur avec son responsable SSIAP",125,2,2];
    if(!m.task)alt=m.follow?
      ["Réunir le référent du site et le client pour clôturer",95,1,0,"Le référent et le client ont validé la reprise du dossier."]:
      cases[m.id][8]===3?
      ["Confier le dossier au cadre d’astreinte",135,0,1,"Le cadre d’astreinte a coordonné la réponse avec le demandeur."]:
      ["Coordonner depuis le PC avec le référent du secteur",55,0,-1,"Le référent a pris en charge la demande avec le PC. La patrouille reste disponible."];
    if(alt){
      const [label,fee,trust,quality,result]=alt;
      opts[4]={label,fee,trust,quality,effort:0,result:result||first.result};
    }
    if(first&&m.duration&&m.night&&serviceMinute(m.time)+m.duration<=1785){
      opts[5]={label:(repeat?"Réutiliser le renfort ":"Réserver un renfort ")+role+(repeat?"":" pour la nuit"),
        fee:repeat?20:180,trust:m.late?-3:1,quality:m.late?-2:1,effort:0,
        result:m.task==="round"?"Le renfort a transmis les trois pointages.":m.task==="camera"?"Le renfort effectue la levée de doute.":m.task==="ssi"?"Le renfort SSIAP rejoint la zone.":m.task==="fault"?"Le renfort accompagne le technicien. Le contrôle final reste à faire.":m.task?first.result:"Le renfort a pris en charge la demande. L’équipe du site conserve son programme."};
    }
    return m;
  }
  function reserveState(s,role){
    const index=s.desk.records.findLastIndex(r=>r.option===5&&r.pool===role);
    if(index<0)return null;
    const m=dossier(s,index);
    return {until:serviceMinute(m.time)+m.duration,role};
  }
  function teamsOK(s,d,{records,pauses,sheets}){
    const ends=new Map(),pools=[0,0];
    for(const r of records){
      if(r.option!==3&&r.option!==5&&r.agent==null)continue;
      const m=describe(r),at=serviceMinute(m.time),end=at+(r.duration||0);
      if(r.option===5){
        if(!m.choices[5]||!r.duration||r.pool!==m.r||r.reuse!==!!pools[m.r]||pools[m.r]>at)return false;
        pools[m.r]=end;
      }
      for(const i of [r.agent,r.partner,r.cover]){
        if(i==null)continue;
        if(r.option===3||r.option===6||r.cover!=null){
          const k=s.plan[d].indexOf(i),fixed=r.option===6||r.cover!=null&&i===r.agent;
          if(k<0||fixedSlot(s,d,k)!==fixed||!r.duration||!Array.isArray(pauses||[])||pauseAt(pauses,i,at,end))return false;
          const job=shift(s,d,k),delay=(sheets||[]).flatMap(x=>x.lines).find(line=>line.k===k)?.delay||0;
          if(at<job.start*60+Math.max(0,delay)||end>job.end*60)return false;
          if(i===r.cover?!compatible(i,s.plan[d].indexOf(r.agent),s,d):
             r.option===6?Number(job.role===2)!==m.r:!missionQualified(s,d,i,m))return false;
        }
        if((ends.get(i)||0)>at||relayEnd(s,d,sheets,i)>at)return false;
        ends.set(i,end);
      }
    }
    return true;
  }
  function describe(r){
    const m=describeBase(r);
    if(!r.task&&r.duration)m.duration=r.duration;
    return tactics(m,r.reuse,r);
  }
  function describeBase(r){
    if(isIncident(r))return incidentTask(r.case46,r.step,r.first,r.level);
    if(isSSI(r))return fireTask(r.task,r.zone,serviceMinute(r.time));
    if(r.task==="dispatch")return dispatchTask(r.code,r.step);
    if(video(r))return cameraTask(r.task,r.sector,r.time,r.final,r.option);
    if(access(r))return visitTask(r.task,r.visit,r.final,r.missing);
    if(technical(r))return maintenanceTask(r.task,r.issue,r.time,r.option);
    if(isRadio(r))return radioTask(r.task,r.route,r.time,r.patrol,r.final);
    if(r.task)return fieldTask(r.task,r.route,r.time,r.alert,r.final);
    return callAt({day:0,desk:{deck:[r.id],carry:r.follow?r.id:null}},0);
  }
  // Chaque appel possède une case dans les planches d’illustrations de jour et de nuit.
  const sceneOrder=[
    0,2,4,6,8,9,12,15,17,18,20,22,25,26,28,29,
    30,32,34,36,38,41,42,44,45,47,50,52,54,55,58,null,
    1,3,5,7,10,11,13,14,16,19,21,23,24,27,31,33,
    35,37,39,40,43,46,48,49,51,53,56,57,59,60,61,null
  ];
  function sceneFor(m){
    if(isIncident(m))return 272+(m.step===2?[14,12,13][m.level]:2*m.case46+m.slot);
    if(isSSI(m))return 256+m.zone+(m.task==="ssi"?0:8);
    if(m.task==="dispatch")return 240+m.code;
    if(m.task==="reference"||video(m)){
      const base=m.sector<8?176:208;
      return base+({reference:0,camera:8,field:16,inspection:24})[m.task]+m.sector%8;
    }
    if(m.task==="activity")return 80+m.event;
    if(m.task==="attendance")return m.delay<0?92:m.delay>0?93:m.relief?94:m.period?63:31;
    if(m.task==="round")return 64+m.route;
    if(access(m)){
      const trade=m.visit%trades.length;
      return (m.task==="entry"?144:m.task==="badge"?168:m.missing?160:152)+trade;
    }
    if(Number.isInteger(m.route)&&circuits[m.route]&&isRadio(m))return (m.task==="radio"?128:136)+m.route;
    if(technical(m))return 96+m.issue+(m.task==="verify"?8:0);
    if(Number.isInteger(m.route)&&circuits[m.route]){
      if(m.task==="finding")return 112+m.route;
      if(m.task==="review")return 120+m.route;
    }
    if(m.task==="finding")return 74;
    if(m.task==="review")return 75;
    if(m.task==="radio")return 72;
    if(m.task==="support")return 73;
    if(m.task==="break")return 76;
    if(m.task==="briefing")return 95;
    if(m.task==="book")return 77;
    if(m.task==="equipment")return 78;
    if(m.task==="report")return 79;
    const index=Number.isInteger(m.id)?sceneOrder.indexOf(m.id):-1;
    return index<0?77:index;
  }
  // Le journal reste la source de vérité, y compris pour les parties antérieures.
  function followups(s){
    const t=s.desk,days=s.history.slice(),items=[];
    if(t.active)days.push(outcome(s));
    const current=t.active?dossier(s):null;
    const now=t.active?timeNow(s):0;
    for(const [d,f] of days.entries()){
      const records=f.records||[],next=days[d+1]?.records||[];
      const pending=d+1===s.day&&!s.finish?t.pending:f.pending;
      for(const [j,source] of records.entries()){
        const m=describe(source),choice=m.choices[source.option];
        if(!choice?.delay&&!choice?.pending&&!choice?.handover)continue;
        const carry=!!choice.delay;
        const isMatch=r=>m.task==="field"?r.task==="inspection"&&r.sector===m.sector:choice.handover?r.task==="badge"&&r.visit===d:carry?r.follow&&!r.task&&r.id===m.id:r.task==="review"&&r.route===m.route&&r.alert===(m.task==="finding");
        const response=next.find(isMatch);
        const position=(pending||[]).findIndex(p=>p.route===m.route&&p.alert===(m.task==="finding"));
        const due=response?describe(response).time:m.task==="field"?"08:05":choice.handover?"07:40":carry?"06:20":position===1?"07:05":"06:35";
        const end=response?serviceMinute(due)+(response.duration||0):null;
        const status=response?(d+1<s.history.length||now>=end?"closed":"assigned"):
          s.finish||d+1<s.history.length?"open":d===s.day?"sending":"waiting";
        items.push({id:"J"+(d+1)+"-"+String(j+1).padStart(2,"0"),d,source,response,m,due,end,status,carry});
      }
    }
    return items;
  }
  // Un changement de priorité modifie l'ordre de la prochaine équipe uniquement.
  function prioritize(s,route){
    const t=s.desk;
    if(s.finish||t.active||t.pending?.length!==2||t.pending[1].route!==route)return false;
    t.pending=t.pending.slice().reverse();
    return true;
  }
  const equipment=["Trousseau technique","Trousseau logistique","Badge de dépannage","Radio de réserve 01","Radio de réserve 02"];
  function deskTime(s){
    if(!s.desk?.active||s.finish||s.desk.transit!=null||nextCheckpoint(s))return null;
    const m=dossier(s);
    return {d:s.day,at:m?serviceMinute(m.time):1785};
  }
  function borrowers(s){
    const time=deskTime(s);
    if(!time||!dossier(s))return [];
    const {at,d}=time;
    return fieldCrew(s).filter(({i,k})=>{
      const late=s.desk.sheets?.find(sheet=>sheet.period===k%2)?.lines.find(r=>r.k===k&&r.delay>0);
      if(relayEnd(s,d,s.desk.sheets,i)>at||shift(s,d,k).start*60+(late?.delay||0)>at||pauseAt(s.desk.pauses,i,at,at+1))return false;
      return !s.desk.records.some((r,j)=>{
        if(r.agent!==i&&r.partner!==i&&r.cover!==i)return false;
        const task=dossier(s,j);
        return serviceMinute(task.time)+(task.duration||0)>at;
      });
    });
  }
  function lend(s,asset,i){
    if(!Number.isInteger(asset)||!equipment[asset]||!borrowers(s).some(x=>x.i===i))return false;
    const time=deskTime(s),loans=s.loans||[];
    if(loans.some(x=>x.asset===asset&&(!x.back||x.d===time.d&&x.at===time.at)))return false;
    s.loans=[...loans,{asset,i,...time}];
    return true;
  }
  function returnLoan(s,index){
    const time=deskTime(s);
    if(!time||!Number.isInteger(index)||!s.loans?.[index]||s.loans[index].back)return false;
    s.loans=s.loans.map((x,j)=>j===index?{...x,back:time}:x);
    return true;
  }
  function loansOK(s){
    if(s.loans===undefined)return true;
    if(!Array.isArray(s.loans)||s.loans.length>equipment.length*s.calendar.length*12)return false;
    const previous=new Map(),value=x=>1440*x.d+x.at;
    const validTime=x=>x&&Number.isInteger(x.d)&&x.d>=0&&x.d<s.history.length+Number(!!s.desk?.active)&&
      Number.isInteger(x.at)&&x.at>=360&&x.at<=1785;
    return s.loans.every(x=>{
      if(!validTime(x)||!Number.isInteger(x.asset)||!equipment[x.asset]||!Number.isInteger(x.i)||x.i<0)return false;
      const k=s.plan[x.d].indexOf(x.i),last=previous.get(x.asset);
      if(k<0||last&&(!last.back||value(last.back)>value(x)||value(last)>=value(x)))return false;
      const job=shift(s,x.d,k);
      if(job.start*60>x.at||job.end*60<=x.at||x.back!==undefined&&(!validTime(x.back)||value(x.back)<value(x)))return false;
      previous.set(x.asset,x);
      return true;
    });
  }
  // Épisodes fictifs. L’alerte et les mesures de protection sont déjà engagées.
  // Le joueur répartit les équipes puis vérifie les suites au point de situation.
  const scenarios46=[
    {
      protection:"Le PC a prévenu les forces de l’ordre. Le personnel reste à l’abri, sans confrontation.",
      alerts:[
        [1,11,"Intrusion au périmètre","Une silhouette franchit la clôture. Le témoin a perdu le contact visuel à hauteur de l’allée.","Sécuriser les accès depuis un point protégé","Suivre le secteur par caméra depuis le PC"],
        [1,10,"Fourgon sans rendez-vous","Le poste de garde signale un véhicule non annoncé. La barrière reste fermée.","Renforcer le filtrage au portail","Faire patienter le véhicule et appeler le référent"]
      ],
      outcomes:["Les accès sont sous contrôle. Le fourgon était attendu par la maintenance.","La silhouette a quitté le champ de la caméra. Un accès reste à vérifier.","Le contrôle de la zone doit être élargi. Les livraisons restent suspendues."],
      check:"Vérifier les accès avec le responsable de site",done:"Le responsable confirme le contrôle des accès et la remise des images aux autorités."
    },{
      protection:"Les expéditions concernées sont suspendues. Le PC a prévenu le responsable et les autorités.",
      alerts:[
        [1,1,"Tentative de vol","Un témoin signale un départ avec du matériel sans bon de sortie. Aucun contact avec la personne.","Recueillir le signalement au point d’accueil sécurisé","Préserver les images et appeler le magasinier"],
        [1,2,"Palette sans bordereau","Le quai signale un écart sur un chargement en attente.","Rapprocher les références avec le chef de quai","Demander le gel du lot depuis le PC"]
      ],
      outcomes:["Le magasinier a identifié le lot. La sortie a été empêchée.","Les références sont incomplètes. Le quai demande un inventaire ciblé.","Plusieurs lots doivent être recomptés. Les expéditions restent interrompues."],
      check:"Accompagner l’inventaire du magasinier",done:"Le magasinier a terminé le rapprochement. Le dossier est transmis à la direction."
    },{
      protection:"L’alarme, l’évacuation et l’appel des secours sont simulés automatiquement. La zone reste interdite.",
      alerts:[
        [0,6,"Départ de feu","Un témoin signale des flammes dans une benne à proximité de l’atelier. L’évacuation est en cours.","Coordonner le recensement au point de rassemblement","Centraliser les effectifs par radio au PC"],
        [1,10,"Accès des secours","Des véhicules de livraison attendent à proximité de l’accès réservé aux secours.","Guider les secours depuis le portail","Faire réserver l’accès par le poste de garde"]
      ],
      outcomes:["Les secours sont accueillis et le personnel est comptabilisé.","Une équipe manque sur la liste de rassemblement. Le chef d’atelier vérifie le registre.","Le recensement reste incomplet sur deux secteurs. La production reste à l’arrêt."],
      check:"Recouper les listes avec les responsables d’évacuation",done:"Les chefs d’équipe confirment les effectifs. L’accès reste soumis à l’autorisation des secours."
    },{
      protection:"Le secteur est isolé et les secours sont prévenus. L’arrêt des équipements est géré par l’exploitant.",
      alerts:[
        [0,1,"Accident industriel","Des caisses ont chuté près d’un chariot. Le responsable de l’entrepôt demande un appui hors de la zone isolée.","Tenir le point de liaison avec les secours","Assurer la liaison avec l’exploitant depuis le PC"],
        [1,2,"Quai nord saturé","La fermeture de l’allée a immobilisé plusieurs poids lourds. Le chef de quai demande un appui.","Organiser l’attente dans la zone prévue","Suspendre les arrivées par téléphone"]
      ],
      outcomes:["Le responsable a confirmé le périmètre et les secours sont accueillis.","Un transporteur reste sans consigne. Il faut vérifier le circuit d’attente.","La circulation est suspendue autour du quai. Les accès doivent être revus avec l’exploitant."],
      check:"Vérifier le périmètre avec l’exploitant",done:"L’exploitant confirme le périmètre. La zone sinistrée reste isolée."
    },{
      protection:"L’appel des secours et la prise en charge par les secouristes sont déjà engagés. Aucune donnée médicale à consigner.",
      alerts:[
        [0,4,"Malaise d’un salarié","Les secouristes sont dans la salle de pause. Ils demandent un relais pour préserver la tranquillité des lieux.","Tenir les abords à la demande des secouristes","Faire réserver la salle par le responsable"],
        [1,10,"Ambulance attendue","Le conducteur demande un point de rendez-vous au portail du site.","Dédier un agent à l’accueil de l’ambulance","Confirmer le rendez-vous avec le poste de garde"]
      ],
      outcomes:["La liaison avec les secours est établie. La salle est réservée.","L’accueil a dû être réorganisé. Un accompagnement reste à confirmer.","L’accès à la salle reste encombré. Le responsable maintient une restriction de circulation."],
      check:"Confirmer la fin de l’accompagnement logistique",done:"Les secours confirment la fin de l’accompagnement. Seuls les horaires sont consignés."
    },{
      protection:"L’exploitant a suspendu les activités concernées. L’astreinte électrique est prévenue et les équipements restent sous sa responsabilité.",
      alerts:[
        [0,3,"Panne électrique générale","Les bâtiments sont privés d’alimentation. La maintenance demande un relevé des anomalies visibles sur les cheminements.","Organiser une ronde des cheminements autorisés","Centraliser les retours des responsables de zone"],
        [1,10,"Badges indisponibles","Le contrôle d’accès ne répond plus. Des salariés attendent au portail.","Renforcer le contrôle manuel avec le poste de garde","Suspendre les entrées non prioritaires au PC"]
      ],
      outcomes:["Les cheminements sont contrôlés et les entrées sont tracées.","Deux secteurs attendent une confirmation de l’éclairage. Les accès restent filtrés.","Le fonctionnement dégradé se prolonge. Un contrôle complémentaire des cheminements est demandé."],
      check:"Recouper le relevé avec le retour de l’astreinte",done:"La maintenance confirme ses contrôles. L’exploitant décide de la reprise des activités."
    }
  ];
  const incidentDay=d=>d===0||d>=3&&d%2===1;
  const incidentNumber=d=>Math.floor(d/2)%scenarios46.length;
  const incidentOn=s=>s.desk.incidents46===true&&incidentDay(s.day);
  const isIncident=m=>m?.task==="incident";
  function incidentLevel(first,orders){
    const main=orders[first],other=orders[1-first];
    // Un délai sur l’alerte prioritaire et une réponse à distance augmentent la charge.
    return Math.min(2,first+Number(main===2)+Number(other===2&&main!==3));
  }
  function incidentTask(case46,step,first,level=0){
    const data=scenarios46[case46],review=step===2,slot=review?0:first^step;
    const [r,area,title,call,action,remote]=data.alerts[slot],late=step===1&&!slot;
    const time=["18:10","18:15","18:35"][step],duration=review?15+level*10:25-step*5;
    const role=r?"APS":"SSIAP",impact=review?level:late?2:0;
    const status=["Situation stabilisée","Contrôle complémentaire","Situation aggravée"][level];
    const result=review?data.done:"L’équipe rendra compte au PC à 18 h 35.";
    const choices=[
      {label:review?data.check:action,fee:0,trust:1-impact,quality:1-impact,effort:review?4+2*level:6,result},
      {label:"Confier l’appui à la permanence "+role,fee:100+impact*20,trust:1-impact,quality:1-impact,effort:0,result},
      {label:review?"Maintenir les restrictions et transmettre à la direction":remote,fee:0,trust:-impact,quality:-impact,effort:0,
       result:review?"La direction reprend le dossier. Les restrictions sont maintenues dans l’attente de son accord.":"Le PC coordonne à distance. Le bilan reste attendu à 18 h 35."}
    ];
    return {task:"incident",case46,step,first,level,area,slot,r,late,night:true,follow:false,place:site[area][0],key:r?"Sûreté":"Incendie",
      time,duration,choices,protection:data.protection,urgent:!slot,title:review?status+" · "+title:title,call:review?data.outcomes[level]:call};
  }
  function incidentPair(s){
    const id=incidentNumber(s.day),side=s.desk.deck[s.day]%2;
    return [incidentTask(id,0,side),incidentTask(id,0,1-side)];
  }
  function prioritizeIncident(s,first){
    if(![0,1].includes(first)||!s.desk.active||s.finish||s.desk.transit!=null||nextCheckpoint(s))return false;
    const m=dossier(s);
    if(!isIncident(m)||m.step!==0)return false;
    s.desk.first46=first;return true;
  }
  function incidentHistory(h,d){
    const items=h.records.filter(isIncident);
    if(!items.length)return h.episode46===undefined;
    if(items.length!==3||!incidentDay(d)||h.episode46!==true)return false;
    const first=items[0].first,level=incidentLevel(first,items.map(x=>x.option));
    return items.every((r,j)=>r.step===j&&r.first===first&&r.case46===incidentNumber(d)&&r.level===(j===2?level:0));
  }
  function schedule(s){
    const t=s.desk,list=[];
    for(let i=0,m;(m=callAt(s,i));i++)list.push(m);
    const due=badgeDue(s),inspection=videoDue(s);
    if(!incidentOn(s)&&!t.ssi&&!t.dual&&!t.chief&&!t.pending?.length&&!t.pauseMode&&!t.maintenance&&!t.visits&&!due&&!t.video&&!inspection)return list;
    for(const m of list)m.duration=Math.min(1785-serviceMinute(m.time),m.follow?25:30+10*(m.id%3));
    const final=s.day===lastDay(s);
    for(const [i,p] of (t.pending||[]).entries())list.push(fieldTask("review",p.route,i?"07:05":"06:35",p.alert,final));
    if(inspection)list.push(cameraTask("inspection",inspection.sector,"08:05",final));
    if(due)list.push(visitTask("badge",s.day-1,false));
    if(incidentOn(s)){
      const first=t.first46??0,id=incidentNumber(s.day);
      // Ces deux interventions précèdent les premiers autres appels de nuit à 18 h 40.
      const offset=list.filter(m=>serviceMinute(m.time)<1090).length;
      const orders=t.records.slice(offset,offset+2).map(r=>r?.option);
      list.push(incidentTask(id,0,first),incidentTask(id,1,first));
      if(orders.length===2)list.push(incidentTask(id,2,first,incidentLevel(first,orders)));
    }
    // L’accueil a lieu avant la panne et les rondes. Seule une admission crée une sortie.
    if(t.visits){
      const arrival=visitTask("entry",s.day,final);
      list.push(arrival);list.sort((a,b)=>serviceMinute(a.time)-serviceMinute(b.time));
      const rec=t.records[list.indexOf(arrival)];
      if(rec&&rec.option!==2)list.push(visitTask("exit",s.day,final,missingPass(s,s.day)));
    }
    // Le signalement précède les rondes. Son suivi est ajouté après la décision, avant
    // de calculer les indices des rondes et de leurs éventuels rappels radio.
    if(t.maintenance&&s.day%2===0){
      const at=faultTime(s.day),issue=faultIndex(s.day);
      const event=maintenanceTask("fault",issue,clockAt(at));
      list.push(event);list.sort((a,b)=>serviceMinute(a.time)-serviceMinute(b.time));
      const rec=t.records[list.indexOf(event)];
      if(rec){
        event.duration=maintenanceTask("fault",issue,event.time,rec.option).duration;
        list.push(maintenanceTask("verify",issue,clockAt(verifyTime(at,rec.option))));
      }
    }
    if(t.ssi&&fireDay(s.day))list.push(...firePlan(s,s.day));
    const seed=t.deck[s.day];
    // Insérer les nouvelles alertes après la première ronde et avant le calcul des
    // rappels de la seconde. Les enregistrements V36 gardent leurs indices.
    function insertCamera(){
      if(!t.video||seed%2&&!t.extendedVideo)return;
      const at=cameraAt(s.day,seed),sector=cameraSector(seed);
      const index=list.filter(m=>serviceMinute(m.time)<=at).length,rec=t.records[index];
      const alert=cameraTask("camera",sector,clockAt(at),final,rec?.option);
      list.splice(index,0,alert);
      if(rec){
        list.push(cameraTask("field",sector,clockAt(at+alert.duration),final));
        list.sort((a,b)=>serviceMinute(a.time)-serviceMinute(b.time));
      }
    }
    // Après les retours de première ronde et avant les alertes vidéo. Les deux
    // appels arrivent ensemble. Une demande différée génère une reprise obligatoire.
    function insertDispatch(){
      if(!dispatchDay(s))return;
      const code=t.firstCall??dispatchPair(s)[0].code;
      const second=dispatchTask(code^1,1);
      list.push(dispatchTask(code,0),second);
      list.sort((a,b)=>serviceMinute(a.time)-serviceMinute(b.time));
      if(t.records[list.indexOf(second)]?.option===2){
        list.push(dispatchTask(second.code,2));
        list.sort((a,b)=>serviceMinute(a.time)-serviceMinute(b.time));
      }
    }
    if(t.chief){
      const first=seed%2;
      for(let j=0;j<2;j++){
        const route=2*((seed+s.day+j)%4)+(first+j)%2;
        const minute=(j?1570:1300)+10*((seed+2*s.day)%5);
        list.push(fieldTask("round",route,clockAt(minute),false,final));
      }
      const sort=()=>list.sort((a,b)=>serviceMinute(a.time)-serviceMinute(b.time));
      sort();
      // Insérer les événements dans l’ordre pour ne jamais décaler une décision passée.
      for(const [j,round] of list.filter(m=>m.task==="round").entries()){
        if(j===1){insertDispatch();if(seed%2)insertCamera();}
        const rec=t.records[list.indexOf(round)];
        if(!rec||rec.option===2)continue;
        const start=serviceMinute(round.time);
        if(t.radio&&(seed%4===0||seed%8===3)&&j===Math.floor(seed/4)%2){
          const alert=radioTask("radio",round.route,clockAt(start+20),rec.agent,final);
          list.push(alert);sort();
          if(t.records[list.indexOf(alert)]?.option===2&&seed%3===0){
            list.push(radioTask("support",round.route,clockAt(start+25),rec.agent,final));
            sort();
          }
        }
        if(seed%4!==3&&j===seed%2){
          list.push(fieldTask("finding",round.route,clockAt(start+round.duration),true,final));
          sort();
        }
      }
    }else list.sort((a,b)=>serviceMinute(a.time)-serviceMinute(b.time));
    if(!t.chief)insertDispatch();
    if(!t.chief||seed%2===0)insertCamera();
    return list;
  }
  function choicesAt(s,m,index){
    return m?tactics(m,s.desk.records.some((r,k)=>k<index&&r.option===5&&r.pool===m.r),s.desk.records[index]):null;
  }
  function scheduleWithChoices(s){return schedule(s).map((m,index)=>choicesAt(s,m,index))}
  function dossier(s,index=s.desk.records.length){
    const m=incidentOn(s)||s.desk.ssi||s.desk.dual||s.desk.chief||s.desk.pending?.length||s.desk.pauseMode||s.desk.maintenance||s.desk.visits||badgeDue(s)||s.desk.video||videoDue(s)?schedule(s)[index]||null:callAt(s,index);
    return choicesAt(s,m,index);
  }
  // Appel des équipes. La journée et la nuit ont chacune leur propre validation.
  function rollTime(s,d,p){
    const keys=slots(s,d).filter(k=>k%2===p);
    return keys.length?Math.min(...keys.map(k=>shift(s,d,k).start))*60-15:null;
  }
  // Pauses simulées. Les heures de nuit restent sur l'axe de la journée de service.
  const pauseLength=30,reliefFee=45,restGain=6;
  const fixedSlot=(s,d,k)=>[0,2].includes(idAt(settings(s,d),k));
  const overlaps=(a,b,c,d)=>a<d&&c<b;
  const involved=(p,i)=>p.i===i||p.by===i;
  function breakSlots(s,d,period){
    return slots(s,d).filter(k=>k%2===period&&s.plan[d][k]>=0&&shift(s,d,k).hours>=6);
  }
  function breakWindow(s,d,k){
    const j=shift(s,d,k);
    return {from:j.start*60+120,last:Math.min(1740,j.end*60-60),mid:(j.start+j.end)*30-15};
  }
  function breakCost(lines=[]){return lines.filter(p=>p.by===TEMP).length*reliefFee}
  function pauseAt(lines,i,from,to){
    return lines?.find(p=>involved(p,i)&&overlaps(from,to,p.at,p.at+pauseLength));
  }
  function reliefOptions(s,d,k,at,lines,sheets){
    if(!fixedSlot(s,d,k))return [EMPTY];
    const available=[];
    for(const j of slots(s,d)){
      const i=s.plan[d][j];
      if(i<0||j%2!==k%2||fixedSlot(s,d,j)||!compatible(i,k,s,d))continue;
      const shiftOf=shift(s,d,j),late=sheets?.find(h=>h.period===j%2)?.lines.find(x=>x.k===j&&x.delay>0);
      if(shiftOf.start*60+(late?.delay||0)>at||shiftOf.end*60<at+pauseLength)continue;
      if(!pauseAt(lines,i,at,at+pauseLength))available.push(i);
    }
    return [...available,TEMP];
  }
  function pauseProblem(s,d,p,lines,sheets){
    if(!p||!Number.isInteger(p.k)||!Number.isInteger(p.i)||p.i<0||s.plan[d][p.k]!==p.i)return "Agent non affecté";
    const win=breakWindow(s,d,p.k);
    if(!Number.isInteger(p.at)||p.at%15||p.at<win.from||p.at>win.last)return "Créneau hors vacation";
    if(pauseAt(lines,p.i,p.at,p.at+pauseLength))return "Agent déjà en relève";
    if(!reliefOptions(s,d,p.k,p.at,lines,sheets).includes(p.by))return "Relève absente, indisponible ou non qualifiée";
    return "";
  }
  function pausesOK(s,d,lines,sheets){
    if(lines===undefined)return true;
    if(!Array.isArray(lines)||lines.length>s.plan[d].length)return false;
    const seen=new Set(),previous=[];
    for(const p of lines){
      if(!p||seen.has(p.k)||pauseProblem(s,d,p,previous,sheets)||shift(s,d,p.k).hours<6)return false;
      seen.add(p.k);previous.push(p);
    }
    for(const period of [0,1]){
      const group=lines.filter(p=>p.k%2===period);
      if(group.length&&group.length!==breakSlots(s,d,period).length)return false;
    }
    return true;
  }
  function nextCheckpoint(s){
    const t=s.desk;
    if(!t?.active||s.finish||!t.attendance&&!t.pauseMode)return null;
    const m=dossier(s),now=m?serviceMinute(m.time):1785;
    for(const period of [0,1]){
      const at=rollTime(s,s.day,period);
      if(at===null||at>now)continue;
      if(t.attendance&&!t.sheets?.some(h=>h.period===period))return {period,at,kind:"roll"};
      if(t.pauseMode&&!t.pauses?.some(p=>p.k%2===period)&&breakSlots(s,s.day,period).length)return {period,at,kind:"break"};
    }
    return null;
  }
  function nextRoll(s){
    if(s.desk?.transit!=null)return null;
    const x=nextCheckpoint(s);
    return x?.kind==="roll"?{period:x.period,at:x.at}:null;
  }
  function nextBreak(s){
    if(s.desk?.transit!=null)return null;
    const x=nextCheckpoint(s);
    return x?.kind==="break"?x:null;
  }
  function suggestBreaks(s){
    const due=nextBreak(s);
    if(!due)return [];
    const d=s.day,placed=[],rounds=schedule(s).filter(m=>m.task==="round");
    // Les postes fixes réservent d’abord leur relève. Échelonner ensuite les équipes mobiles.
    const keys=breakSlots(s,d,due.period).sort((a,b)=>Number(fixedSlot(s,d,b))-Number(fixedSlot(s,d,a))||a-b);
    for(const k of keys){
      const i=s.plan[d][k],win=breakWindow(s,d,k);
      let best,score=Infinity;
      for(let at=win.from;at<=win.last;at+=15){
        if(pauseAt(placed,i,at,at+pauseLength))continue;
        const by=reliefOptions(s,d,k,at,placed,s.desk.sheets)[0];
        const concurrent=placed.filter(p=>overlaps(at,at+pauseLength,p.at,p.at+pauseLength)).length;
        const patrol=rounds.some(m=>m.r===Number(grade(k,s,d)===2)&&overlaps(at,at+pauseLength,serviceMinute(m.time),serviceMinute(m.time)+m.duration));
        const cost=(by===TEMP?100000:0)+concurrent*105+Number(patrol)*220+Math.abs(at-win.mid);
        if(cost<score){best={k,i,at,by};score=cost}
      }
      // Sur les grands sites un même agent mobile peut être réservé toute la plage.
      if(!best){
        const at=Math.round(win.mid/15)*15;
        for(const p of placed)if(p.by===i&&overlaps(at,at+pauseLength,p.at,p.at+pauseLength))p.by=TEMP;
        best={k,i,at,by:EMPTY};
      }
      placed.push(best);
    }
    return placed;
  }
  function breakPreview(s,entries){
    const due=nextBreak(s);
    if(!due||!Array.isArray(entries))return null;
    const expected=breakSlots(s,s.day,due.period);
    if(entries.length!==expected.length||entries.some(p=>!p||!expected.includes(p.k)))return null;
    const lines=entries.map(({k,i,at,by})=>({k,i,at,by})),pauses=[...(s.desk.pauses||[]),...lines];
    if(!pausesOK(s,s.day,pauses,s.desk.sheets))return null;
    const game={...s,desk:{...s.desk,pauses}};
    delete game.desk.breakDraft;
    return {game,fee:breakCost(lines),f:outcome(game)};
  }
  function confirmBreaks(s,lines){
    const preview=breakPreview(s,lines);
    if(!preview||!valid(preview.game))return false;
    s.desk=preview.game.desk;
    return true;
  }
  // Décaler les engagements futurs sans changer de remplaçant ni de budget.
  function moveBreak(s,i){
    if(!s.desk.active||nextCheckpoint(s)||!s.desk.pauses?.length)return null;
    const m=dossier(s);
    if(!m)return null;
    const start=serviceMinute(m.time),end=start+m.duration;
    const changed=s.desk.pauses.filter(p=>involved(p,i)&&overlaps(start,end,p.at,p.at+pauseLength));
    if(!changed.length||changed.some(p=>p.at<=start))return null;
    const pauses=s.desk.pauses.filter(p=>!changed.includes(p)),moves=[];
    for(const old of changed.slice().sort((a,b)=>a.at-b.at)){
      const win=breakWindow(s,s.day,old.k);
      let found;
      for(let at=Math.ceil(end/15)*15;at<=win.last;at+=15){
        const p={...old,at};
        if(pauseProblem(s,s.day,p,pauses,s.desk.sheets))continue;
        const busy=s.desk.records.some((r,j)=>{
          if(r.agent==null||!(involved(p,r.agent)||r.partner!=null&&involved(p,r.partner)||r.cover!=null&&involved(p,r.cover)))return false;
          const prev=dossier(s,j),a=serviceMinute(prev.time);
          return overlaps(a,a+prev.duration,at,at+pauseLength);
        });
        if(!busy){found=p;break}
      }
      if(!found)return null;
      moves.push({old,updated:found});pauses.push(found);
    }
    const game={...s,desk:{...s.desk,pauses}};
    if(!mobile(game).some(x=>x.i===i&&x.ready)||!valid(game))return null;
    return {game,moves};
  }
  // Heures du mois précédent situées dans la première semaine du nouveau
  // mois, y compris la fin d'une nuit du dimanche au lundi 1er.
  function nextWeekCarry(s){
    const n=s.plan.length,begin=(n-weekday(s.month,n))*24;
    return s.energy.map((_,i)=>{
      if(!s.staff.includes(i)||leaving(s,i))return 0;
      let hours=0;
      for(let d=Math.max(0,begin/24-1);d<n;d++){
        const k=s.plan[d].indexOf(i);
        if(k<0)continue;
        const z=shift(s,d,k);
        hours+=Math.max(0,d*24+z.end-Math.max(begin,d*24+z.start));
      }
      return hours;
    });
  }
  // Compter la vacation proposée une seule fois, même en cas d'échange.
  // Une nuit de dimanche touche deux semaines distinctes.
  function standbyHours(s,k,i,d=s.day,drop=-1,until=s.plan.length){
    const job=shift(s,d,k),start=d*24+job.start,end=d*24+job.end;
    const monday=(d-weekday(s.month,d))*24;
    let peak=0,rest=true;
    for(let w=monday;w<end;w+=168){
      let hours=w<=0?s.weekStart?.[i]||0:0;
      for(let n=Math.max(0,w/24-1);n<Math.min(until,w/24+8);n++){
        const slot=n===d?k:n===drop?-1:s.plan[n].indexOf(i);
        if(slot<0)continue;
        const z=shift(s,n,slot),a=n*24+z.start,b=n*24+z.end;
        if(n!==d&&a<end+11&&b>start-11)rest=false;
        hours+=Math.max(0,Math.min(w+168,b)-Math.max(w,a));
      }
      peak=Math.max(peak,hours);
    }
    return {peak,rest};
  }
  // À la répartition ou après modification des horaires, revoir seulement
  // les journées modifiables. Les sauvegardes antérieures restent lisibles.
  function trimWeeks(s,from){
    const removed=[];
    for(let d=from;d<s.plan.length;d++){
      s.plan[d].forEach((i,k)=>{
        if(i>=0&&standbyHours(s,k,i,d,-1,d+1).peak>48){
          removed.push({d,i,k});s.plan[d][k]=EMPTY;
        }
      });
    }
    return removed;
  }
  function standby(s,k){
    const d=s.day,job=shift(s,d,k);
    return s.staff.filter(i=>!s.plan[d].includes(i)&&!status(s,d,s,i,k)).flatMap(i=>{
      const {peak,rest}=standbyHours(s,k,i),total=totals(s,i),hours=total.hours+job.hours;
      if(!rest||peak>48||s.rules.strict&&hours>total.limit||!keepsFuture(s,d,s,i,k))return [];
      return [{i,peak,hours,extra:Math.max(0,hours-total.limit)-total.extra,energy:s.energy[i]-price(s,i,k)}];
    }).sort((a,b)=>a.extra-b.extra||a.peak-b.peak||b.energy-a.energy||a.i-b.i);
  }
  function rollCall(s){
    const due=nextRoll(s);
    if(!due)return null;
    const {period:p}=due,d=s.day,seed=s.desk.deck[d];
    const keys=slots(s,d).filter(k=>k%2===p).sort((a,b)=>shift(s,d,a).start-shift(s,d,b).start||a-b);
    const internal=keys.filter(k=>s.plan[d][k]>=0);
    // Les mêmes imprévus sont rejoués après rechargement d'une partie.
    const alert=p===1&&(d<2||seed%3===0)||p===0&&d>1&&seed%7===1;
    const problem=alert&&internal.length?internal[(seed+1)%internal.length]:-1;
    const lines=keys.map(k=>{
      const planned=s.plan[d][k],signal=k!==problem?0:d===0?30:d===1||seed%2?-1:[15,30,60][(seed+d)%3];
      const saved=s.desk.rollDraft?.find(r=>r.k===k);
      return {k,planned,signal,delay:saved?.delay??signal,who:saved?saved.who:(signal<0?null:planned),relay:saved?.relay??null};
    });
    return {...due,lines};
  }
  // Un collègue mobile de la même prise de service peut couvrir le retard.
  // Ces relais finissent avant le premier créneau de pause de l’équipe.
  function delayCrew(s,d,r,lines){
    const start=shift(s,d,r.k).start;
    return lines.filter(x=>x&&Number.isInteger(x.k)&&x.k>=0&&x.k<s.plan[d].length&&x.k!==r.k&&Number.isInteger(x.who)&&x.who>=0&&x.delay===0&&
      !fixedSlot(s,d,x.k)&&shift(s,d,x.k).start===start&&compatible(x.who,r.k,s,d)&&
      !lines.some(y=>y&&y.k!==r.k&&y.relay===x.who)).map(x=>x.who);
  }
  function relayEnd(s,d,sheets,i){
    const r=sheets?.flatMap(h=>h.lines).find(x=>x?.relay===i);
    return r?shift(s,d,r.k).start*60+r.delay:0;
  }
  function rollCosts(lines,s,d){
    const out={relay:0,penalty:0,uncovered:0,trust:0,loss:[0,0],absent:0,late:0,replaced:0,temp:0,vacancy:0};
    for(const r of lines){
      if(r.delay<0)out.absent++;
      if(r.who!==r.planned&&r.who!==EMPTY)out.replaced++;
      // Les coûts d’une vacation entière figurent déjà dans forecast.
      if(r.who===TEMP)out.temp+=fees[grade(r.k,s,d)];
      if(r.who===EMPTY){out.uncovered+=shift(s,d,r.k).hours*60;out.vacancy+=190;}
      if(r.delay<=0)continue;
      out.late++;
      if(Number.isInteger(r.relay))continue;
      if(r.relay)out.relay+=45+r.delay;
      else{
        out.uncovered+=r.delay;
        out.penalty+=2*r.delay;
        out.trust+=Math.ceil(r.delay/30);
        out.loss[grade(r.k,s,d)===2?1:0]+=Math.ceil(r.delay/15);
      }
    }
    return out;
  }
  function rollPreview(s,entries){
    const current=rollCall(s);
    if(!current||!Array.isArray(entries)||entries.length!==current.lines.length)return null;
    const {period,at}=current,d=s.day,row=s.plan[d].slice(),absent=s.calendar[d].absent.slice(),lines=[];
    for(const [j,item] of entries.entries()){
      const {k,planned,signal}=current.lines[j];
      if(!item||item.k!==k||item.planned!==planned)return null;
      const {delay,who,relay}=item;
      if(![-1,0,15,30,60].includes(delay)||planned<0&&delay!==0||signal&&signal!==delay)return null;
      if(delay>0&&typeof relay!=="boolean"&&!delayCrew(s,d,item,entries).includes(relay))return null;
      if(planned>=0&&delay>=0){
        if(who!==planned)return null;
      }else{
        if(delay<0)absent.push(planned);
        if(who!==TEMP&&who!==EMPTY&&(!Number.isInteger(who)||row.includes(who)||!standby(s,k).some(a=>a.i===who)))return null;
      }
      row[k]=who;
      lines.push({k,planned,delay,who,relay:delay>0&&relay});
    }
    const sheet={period,at,lines},sheets=[...(s.desk.sheets||[]),sheet];
    const copy={...s,plan:s.plan.slice(),calendar:s.calendar.slice(),desk:{...s.desk,sheets}};
    copy.plan[d]=row;copy.calendar[d]={...s.calendar[d],absent};
    delete copy.desk.rollDraft;
    if(s.desk.reserve44)copy.desk.reserve44=s.desk.reserve44.filter(i=>row.includes(i));
    const costs=rollCosts(lines,s,d),f=outcome(copy);
    return {game:copy,sheet,costs,f,delta:f.net-outcome(s).net};
  }
  function confirmRoll(s,entries){
    const preview=rollPreview(s,entries);
    if(!preview||!valid(preview.game))return false;
    Object.assign(s,preview.game);
    return true;
  }
  function sheetsOK(s,d,sheets){
    if(sheets===undefined)return true;
    if(!Array.isArray(sheets)||sheets.length>2)return false;
    return sheets.every((sheet,j)=>{
      if(!sheet||![0,1].includes(sheet.period)||j&&sheet.period<=sheets[j-1].period)return false;
      const keys=slots(s,d).filter(k=>k%2===sheet.period),original=new Set();
      if(!keys.length||rollTime(s,d,sheet.period)!==sheet.at||!Array.isArray(sheet.lines)||sheet.lines.length!==keys.length)return false;
      const left=new Set(keys);
      return sheet.lines.every(r=>{
        if(!r||!left.delete(r.k)||r.who!==s.plan[d][r.k]||(typeof r.relay!=="boolean"&&!(r.delay>0&&delayCrew(s,d,r,sheet.lines).includes(r.relay)))||r.relay===true&&r.delay<=0)return false;
        if(!Number.isInteger(r.planned)||![-1,0,15,30,60].includes(r.delay))return false;
        if(r.planned<0)return [EMPTY,TEMP].includes(r.planned)&&r.delay===0;
        if(original.has(r.planned)||!employed(s,r.planned,d))return false;
        original.add(r.planned);
        return r.delay<0?s.calendar[d].absent.includes(r.planned)&&r.who!==r.planned:r.who===r.planned;
      });
    });
  }
  // La réserve interne est un rôle sur un poste mobile déjà couvert. Elle ne
  // crée ni heures de présence ni deuxième affectation pour un polyvalent.
  const reserveGroup=(s,d,k)=>2*(k%2)+Number(grade(k,s,d)===2);
  function reserveOK(s,d,ids){
    if(!Array.isArray(ids)||ids.length>4)return false;
    const groups=new Set();
    for(const i of ids){
      const k=s.plan[d].indexOf(i);
      if(!Number.isInteger(i)||i<0||k<0||fixedSlot(s,d,k))return false;
      const group=reserveGroup(s,d,k);
      if(groups.has(group))return false;
      groups.add(group);
    }
    return true;
  }
  function setReserve(s,ids){
    if(!s.desk.active||s.finish||s.desk.transit!=null||!reserveOK(s,s.day,ids))return false;
    s.desk.reserve44=ids.slice();
    return true;
  }
  const inReserve=(s,i)=>s.desk.reserve44?.includes(i)===true;
  const engaged44=(r,i)=>r.agent===i||r.partner===i||r.cover===i;
  // Indicateur fictif, recalculé à partir de la charge réellement enregistrée.
  function condition(s,i,at=timeNow(s)){
    const k=s.plan[s.day].indexOf(i);
    if(k<0||i<0)return null;
    const rested=s.desk.pauses?.some(p=>p.i===i&&p.at+pauseLength<=at);
    const energy=s.energy[i]-price(s,i,k)-loadOf(s,i)+(rested?restGain:0);
    const calls=s.desk.records.filter(r=>engaged44(r,i)).length;
    let pressure=0;
    for(const h of s.history.slice(-3)){
      const n=(h.records||[]).filter(r=>engaged44(r,i)).length;
      pressure+=Math.max(0,n-1)*3;
    }
    const morale=Math.max(0,Math.min(100,85+support47(s,i)-pressure-7*calls-Math.ceil(Math.max(0,40-energy)/2)+(rested?8:0)));
    return {energy,calls,morale,rested:!!rested};
  }
  function reserveRoster(s){
    if(!s.desk.active||s.finish)return [];
    const m=dossier(s),now=timeNow(s),live=m&&!nextCheckpoint(s)&&s.desk.transit==null?fieldCrew(s):[];
    const rows=[];
    for(const k of slots(s,s.day)){
      const i=s.plan[s.day][k];
      if(i<0||fixedSlot(s,s.day,k))continue;
      const job=shift(s,s.day,k),a=live.find(x=>x.i===i);
      const status=now<job.start*60?"Début à "+clockAt(job.start*60):now>=job.end*60?"Vacation terminée":
        a?.blocked||(a?.ready?"Disponible":a&&!a.match?"Non qualifié " + (m.r?"APS":"SSIAP"):a?.reason||"En poste");
      rows.push({k,i,group:reserveGroup(s,s.day,k),status,selected:inReserve(s,i),...condition(s,i,now)});
    }
    return rows;
  }
  function reserveSuggestion(s){
    const rows=reserveRoster(s),ids=[];
    for(let g=0;g<4;g++){
      const group=rows.filter(a=>a.group===g&&a.energy>0&&a.status!=="Vacation terminée");
      // Garder au moins une patrouille ordinaire. Faire souffler l’agent
      // le plus sollicité tout en le gardant mobilisable si nécessaire.
      if(group.length>1){
        group.sort((a,b)=>a.morale-b.morale||a.energy-b.energy||b.i-a.i);
        ids.push(group[0].i);
      }
    }
    return ids;
  }
  // Apparier les personnes compatibles, en permettant une réaffectation
  // si elle ouvre une solution pour un poste plus difficile à pourvoir.
  function matchRelief(tasks,options){
    const owners=new Map(),choices=new Map(tasks.map(r=>[r,options(r)]));
    function place(r,seen){
      const free=choices.get(r).find(i=>!owners.has(i));
      if(free!=null){owners.set(free,r);return true;}
      for(const i of choices.get(r)){
        if(seen.has(i))continue;
        seen.add(i);
        if(place(owners.get(i),seen)){owners.set(i,r);return true;}
      }
      return false;
    }
    tasks.sort((a,b)=>choices.get(a).length-choices.get(b).length);
    for(const r of tasks)place(r,new Set());
    return owners;
  }
  function internalRelief(s){
    const h=rollCall(s);
    if(!h)return null;
    const lines=h.lines.map(r=>({...r})),changes=[];
    const gaps=lines.filter(r=>r.delay<0||r.planned<0);
    const keep=(i,a,b)=>Number(b===i)-Number(a===i);
    const cover=matchRelief(gaps,r=>standby(s,r.k).map(x=>x.i).sort((a,b)=>keep(r.who,a,b)));
    for(const r of gaps)r.who=null;
    for(const [i,r] of cover)r.who=i;
    const late=lines.filter(r=>r.delay>0);
    const previous=new Map(late.map(r=>[r,r.relay]));
    for(const r of late)r.relay=null;
    const relays=matchRelief(late,r=>delayCrew(s,s.day,r,lines).sort((a,b)=>
      keep(previous.get(r),a,b)||Number(inReserve(s,b))-Number(inReserve(s,a))||s.energy[b]-s.energy[a]));
    for(const [i,r] of relays)r.relay=i;
    for(const [j,r] of lines.entries()){
      const old=h.lines[j],delay=r.delay>0;
      if(!delay&&r.delay===0&&r.planned>=0)continue;
      const key=delay?"relay":"who";
      if(r[key]==null&&(!Number.isInteger(old[key])||old[key]<0))r[key]=old[key];
      if(r[key]!==old[key])changes.push({k:r.k,i:r[key],previous:old[key],delay:r.delay});
    }
    const external=r=>r.delay>0?!Number.isInteger(r.relay):r.who==null||r.who<0;
    // Un changement de nom seul ne justifie pas de défaire un choix manuel.
    if(lines.filter(external).length>=h.lines.filter(external).length)return {lines:h.lines,changes:[],unresolved:h.lines.filter(external).length};
    return {lines,changes,unresolved:lines.filter(external).length};
  }
  // Chercher un créneau voisin avant de financer la relève d’un poste fixe.
  function internalBreaks(s,entries){
    if(!breakCost(entries)||!breakPreview(s,entries))return null;
    const lines=entries.map(p=>({...p})),moves=[],d=s.day;
    const rounds=schedule(s).filter(m=>m.task==="round");
    for(const p of lines){
      if(p.by!==TEMP)continue;
      const others=lines.filter(x=>x!==p),win=breakWindow(s,d,p.k);
      let best,score=Infinity;
      for(let at=win.from;at<=win.last;at+=15){
        const by=reliefOptions(s,d,p.k,at,others,s.desk.sheets).find(i=>i>=0);
        if(by==null||pauseProblem(s,d,{...p,at,by},others,s.desk.sheets))continue;
        const patrol=rounds.some(m=>m.r===Number(grade(p.k,s,d)===2)&&overlaps(at,at+pauseLength,serviceMinute(m.time),serviceMinute(m.time)+m.duration));
        const cost=Number(patrol)*1000+Math.abs(at-p.at);
        if(cost<score){score=cost;best={at,by};}
      }
      if(best){
        moves.push({k:p.k,from:p.at,...best});
        Object.assign(p,best);
      }
    }
    return moves.length&&breakPreview(s,lines)?{lines,moves,saving:breakCost(entries)-breakCost(lines)}:null;
  }
  function fieldCrew(s){return crewFor(s,dossier(s))}
  // Projection à engagements constants, sans consulter les incidents à venir.
  function callbackCrew(s){
    if(!s.desk.active||s.finish||nextCheckpoint(s))return [];
    const m=dossier(s);
    if(m?.task!=="dispatch"||m.step!==1||m.urgent)return [];
    return crewFor(s,dispatchTask(m.code,2)).filter(x=>x.eligible);
  }
  const coverEffort=2;
  const missionQualified=(s,d,i,m)=>agentPrefs(s,i,d).qualifications.some(g=>Number(g===2)===m.r);
  function crewFor(s,m,option=0){
    if(!m||m.task==="closeSSI")return [];
    const start=serviceMinute(m.time),end=start+(m.duration||0);
    const booked=new Map();
    if(m.duration)s.desk.records.forEach((rec,k)=>{
      if(rec.agent==null)return;
      const prev=dossier(s,k);
      const until=serviceMinute(prev.time)+prev.duration;
      booked.set(rec.agent,until);
      if(rec.partner!=null)booked.set(rec.partner,until);
      if(rec.cover!=null)booked.set(rec.cover,until);
    });
    const result=[];
    for(const k of slots(s,s.day)){
      const job=shift(s,s.day,k),i=s.plan[s.day][k];
      if(i<0||start<job.start*60||start>=job.end*60)continue;
      const {energy:left,morale,calls}=condition(s,i,start),until=booked.get(i)||0;
      const pause=pauseAt(s.desk.pauses,i,start,end);
      const fixed=fixedSlot(s,s.day,k),home=Number(job.role===2)===m.r,match=missionQualified(s,s.day,i,m);
      const late=s.desk.sheets?.find(sheet=>sheet.period===k%2)?.lines.find(r=>r.k===k&&r.delay>0);
      const duty=pause?(pause.i===i?"Pause":"Relève "+postCode(s,s.day,pause.k))+" · "+clockAt(pause.at)+" – "+clockAt(pause.at+pauseLength):"";
      const relay=relayEnd(s,s.day,s.desk.sheets,i);
      const blocked=relay>start?"En relève jusqu’à "+clockAt(relay):late&&start<job.start*60+late.delay?"Arrivée à "+clockAt(job.start*60+late.delay):
        duty||(until>start?"En mission jusqu’à "+clockAt(until):end>job.end*60?"Fin de vacation à "+clockAt(job.end*60):"");
      const reason=blocked||(fixed?"Poste fixe":!match?"Qualification incompatible":left<m.choices[option].effort?"Énergie insuffisante":"");
      result.push({i,k,left,morale,calls,reserved:inReserve(s,i),ready:!reason,reason,pause,eligible:!fixed&&match,blocked,fixed,home,match});
    }
    return result;
  }
  function mobile(s,option=0){
    const m=dossier(s);
    if(!m?.choices[option]||![0,3].includes(option))return [];
    return crewFor(s,m,option).filter(x=>x.eligible);
  }
  // La relève garde le poste fixe pendant toute la sortie, trajet compris.
  function rotations(s,m,crew){
    const pairs=[];
    if(!m.duration||!m.choices[0])return pairs;
    for(const lead of crew){
      if(!lead.fixed||!lead.match||lead.blocked||lead.left<m.choices[0].effort)continue;
      for(const cover of crew){
        if(!cover.fixed&&!cover.blocked&&cover.left>=coverEffort&&compatible(cover.i,lead.k,s,s.day))pairs.push({lead,cover});
      }
    }
    return pairs;
  }
  const remoteCrew=(m,crew)=>m.choices[6]?crew.filter(a=>a.fixed&&a.home&&!a.blocked&&a.left>=m.choices[6].effort):[];
  function responses(s){
    const m=dossier(s);
    if(!m||s.finish||!s.desk.active||s.desk.transit!=null||nextCheckpoint(s)||m.task==="ssi"&&!s.desk.located)return null;
    const scores=new Map();
    function merit(a,skill){
      if(!scores.has(a.i))scores.set(a.i,career47(s,a.i).skills);
      return a.left+a.morale+scores.get(a.i)[skill]/5;
    }
    const crew=crewFor(s,m),compare=skill=>(a,b)=>Number(a.reserved)-Number(b.reserved)||
      Number(b.home)-Number(a.home)||merit(b,skill)-merit(a,skill)||a.i-b.i;
    const rank=compare(specialty47(m)),coordination=compare(2);
    const solo=crew.filter(a=>a.ready).sort(rank),pair=mobile(s,3).filter(a=>a.ready).sort(rank);
    const swaps=rotations(s,m,crew).sort((a,b)=>coordination(a.cover,b.cover)),pc=remoteCrew(m,crew).sort(coordination);
    const shifts=crew.filter(x=>x.eligible&&x.pause&&moveBreak(s,x.i));
    const local=!!(solo.length||pair.length>=2||swaps.length||pc.length||shifts.length||m.task==="closeSSI");
    const pool=reserveState(s,m.r),allowed=[];
    for(const j of [0,3,6,2,5,1,4]){
      const c=m.choices[j];
      if(!c||j===0&&!solo.length||j===3&&pair.length<2||j===6&&!pc.length)continue;
      if(j===5&&pool?.until>serviceMinute(m.time))continue;
      // Une retenue client en cas de report n’est pas une commande de renfort.
      if(local&&c.fee&&!(j===2&&!m.task&&cases[m.id][8]===1))continue;
      allowed.push(j);
    }
    allowed.sort((a,b)=>m.choices[a].fee-m.choices[b].fee);
    return {solo,pair,swaps,pc,shifts,local,allowed,crew};
  }
  // Point d’entrée des ordres du joueur. Le rejeu des archives garde les anciens choix.
  function order(s,{option,agent=null,partner=null,cover=null,note="",sighting=0,approved=false}){
    const list=responses(s);
    if(!list||!(list.allowed.includes(option)||option===0&&cover!=null&&list.swaps.length))return false;
    if(dossier(s).choices[option].fee&&approved!==true)return false;
    return decide(s,option,agent,note,sighting,partner,cover);
  }
  function proposal(s){
    const copy={...s,plan:s.plan.map(r=>r.slice())};
    const removed=fill(copy,s.day);
    const paid=forecast(copy,s.day).missing;
    paid.forEach(k=>copy.plan[s.day][k]=TEMP);
    return {plan:copy.plan,removed,paid,ledger:forecast(copy,s.day)};
  }
  // V48 · Engagements commerciaux du jeu. La dernière période se termine avec le mois.
  const offers48=[
    {name:"Contrat de base",share:0,gain:0,loss:0},
    {name:"Équipe mixte",share:80,gain:80,loss:100},
    {name:"Tout en interne",share:100,gain:150,loss:180}
  ];
  function period48(s,d=s.day){
    const from=Math.min(3,Math.floor(d/7))*7,to=from===21?lastDay(s):from+6;
    const previous=d>from?s.history[d-1]?.sale48:null;
    return {from,to,meeting:!previous,level:previous?.level??0,audit:d===to,final:d===lastDay(s)};
  }
  // Une demande porte sur une vacation déjà ouverte. Ajouter le dernier grade
  // de cette équipe conserve la qualification et l'index de toutes les autres places.
  function request48(s,d=s.day){
    const {from,to}=period48(s,d),offset=d-from;
    if(![0,3,7].includes(offset)||d===to)return null;
    const rules=s.rules,period=Number(offset!==3),aps=(Math.floor(from/7)+Number(offset===3))%2===0;
    const candidates=[];
    for(let k=0;k<span(rules);k++){
      if(!need(s,d,k))continue;
      const crew=counts(rules.jobs[jobIndex(k,rules)],k%2),role=crew.findLastIndex(n=>n>0);
      if(role<0||crew[role]>=maxCrew)continue;
      const slot=k+total(crew)*span(rules),price=(k%2?310:260)+(role===2?0:30);
      const rank=Number(k%2===period)*4+Number((role===2)===aps)*2+Number(!fixedSlot(s,d,k));
      candidates.push({k,slot,role,price,rank});
    }
    return candidates.sort((a,b)=>b.rank-a.rank||a.k-b.k)[0]||null;
  }
  const expanded48=new WeakMap();
  function extraRules48(r,k){
    if(!Number.isInteger(k)||k<0||k>=span(r))return r;
    if(expanded48.get(r)?.k===k)return expanded48.get(r).rules;
    const j=jobIndex(k,r),job=r.jobs[j],crew=[0,1].map(p=>counts(job,p).slice());
    const role=crew[k%2].findLastIndex(n=>n>0);
    if(role<0||crew[k%2][role]>=maxCrew)return r;
    crew[k%2][role]++;
    const jobs=r.jobs.slice();jobs[j]={...job,crew};
    const rules={...r,jobs};expanded48.set(r,{k,rules});return rules;
  }
  function commercial48(s,delegate){
    if(!s.desk||s.finish||s.desk.active)return null;
    const d=s.day,period=period48(s),request=request48(s);
    const prepared=delegate?proposal(s):{plan:s.plan,removed:[],ledger:forecast(s,d)};
    const base={...s,plan:prepared.plan},keys=slots(base,d);
    const internal=keys.filter(k=>base.plan[d][k]>=0).length;
    // Le rang précédent possède exactement la qualification demandée, même sur un poste mixte.
    const options=request&&prepared.ledger.hits===keys.length?standby(base,request.slot-span(s.rules)):[];
    const outlook=offers48.map(offer=>{
      const risks=[];
      for(let n=d;n<=period.to;n++){
        const needed=slots(base,n),row=base.plan[n];
        if(needed.some(k=>row[k]===EMPTY)||needed.filter(k=>row[k]>=0).length<Math.ceil(needed.length*offer.share/100))risks.push(n);
      }
      return risks;
    });
    return {...period,request,options,internal,outlook,ledger:prepared.ledger,removed:prepared.removed,plan:prepared.plan};
  }
  // Simulation sur une copie. La signature et la prise de service sont atomiques.
  function sign48(s,delegate,level,i=null){
    if(![0,1,2].includes(level))return null;
    const offer=commercial48(s,delegate);
    if(!offer||!offer.meeting&&offer.level!==level)return null;
    const {request,options,plan}=offer,d=s.day;
    if(i!==null&&!options.some(a=>a.i===i))return null;
    const deal48={level,extra:i===null?-1:request.k};
    const g={...s,plan:plan.slice(),desk:{...s.desk,commercial48:true,deal48,active:true}};
    g.plan[d]=plan[d].slice();
    if(i!==null){
      const size=width(settings(g,d));
      while(g.plan[d].length<size)g.plan[d].push(EMPTY);
      g.plan[d][request.slot]=i;
    }
    g.desk.reserve44=reserveSuggestion(g);
    return g;
  }
  function sale48(s,d,keys){
    if(d<s.history.length)return s.history[d].sale48;
    const deal=d===s.day&&s.desk?.deal48;
    if(!deal)return null;
    const {level,extra}=deal,offer=offers48[level],row=s.plan[d];
    const internal=keys.filter(k=>row[k]>=0).length,required=Math.ceil(keys.length*offer.share/100);
    const covered=keys.every(k=>row[k]!==EMPTY);
    const met=covered&&internal>=required;
    const rate=keys.length?(met?offer.gain:-offer.loss):0;
    const slot=extra<0?-1:extra+total(counts(s.rules.jobs[jobIndex(extra,s.rules)],extra%2))*span(s.rules);
    const delivered=slot>=0&&row[slot]>=0;
    const bill=delivered?(slot%2?310:260)+(grade(slot,s,d)===2?0:30):0;
    const trust=(keys.length&&level?(met?level:-level):0)+(slot<0?0:delivered?1:-3);
    return {level,slot,internal,required,met,rate,bill,trust};
  }
  function audit48(s,f,ratings,client){
    const {from,audit}=period48(s);
    if(!audit)return null;
    const days=[...s.history.slice(from),f].filter(h=>h.sale48);
    const count=days.reduce((a,h)=>a+h.count,0),hits=days.reduce((a,h)=>a+h.hits,0);
    const met=days.filter(h=>h.sale48.met&&(!(h.sale48.slot>=0)||h.sale48.bill>0)).length;
    const coverage=count?Math.floor(hits*100/count):100,compliance=Math.floor(met*100/days.length);
    const quality=Math.min(...ratings);
    return gradeAudit48(coverage,compliance,quality,client);
  }
  function gradeAudit48(coverage,compliance,quality,client){
    const score=[coverage>=98,compliance>=90,quality>=75,client>=70].filter(Boolean).length;
    return {coverage,compliance,quality,client,score,amount:score===4?180:score>=3?0:-120,trust:score===4?2:score>=3?0:-3};
  }
  function commercialOK48(s){
    const t=s.desk;
    if(!t)return true;
    if(t.commercial48!==undefined&&typeof t.commercial48!=="boolean")return false;
    const levelOK=(x,d)=>x&&[0,1,2].includes(x.level)&&(period48(s,d).meeting||x.level===period48(s,d).level);
    let begun=false;
    for(const [d,h] of s.history.entries()){
      const x=h.sale48;
      if(x===undefined){if(begun||h.audit48!==undefined)return false;continue;}
      begun=true;
      if(!t.commercial48||!levelOK(x,d)||!Array.isArray(s.plan[d])||!Number.isInteger(x.slot)||x.slot< -1||x.slot>=s.plan[d].length||
        typeof x.met!=="boolean"||![x.rate,x.trust,x.bill,x.internal,x.required].every(Number.isSafeInteger)||
        x.internal<0||x.internal>h.count||x.required!==Math.ceil(h.count*offers48[x.level].share/100))return false;
      const offer=offers48[x.level],delivered=x.slot>=0&&s.plan[d][x.slot]>=0;
      if(x.slot>=0&&(!h.rules||x.slot<span(h.rules)||!need(s,d,x.slot)))return false;
      if(x.internal!==s.plan[d].filter(i=>i>=0).length||x.met!==(h.hits===h.count&&x.internal>=x.required)||
        x.rate!==(h.count?(x.met?offer.gain:-offer.loss):0)||x.bill!==(delivered?(x.slot%2?310:260)+(grade(x.slot,s,d)===2?0:30):0)||
        x.trust!==((h.count&&x.level?(x.met?x.level:-x.level):0)+(x.slot<0?0:delivered?1:-3)))return false;
      const a=h.audit48;
      if(period48(s,d).audit){
        if(!a||!Number.isInteger(a.client)||a.client<0||a.client>100)return false;
        const expected=audit48({...s,day:d,history:s.history.slice(0,d)},h,h.ratings,a.client);
        if(!Object.entries(expected).every(([key,v])=>a[key]===v)||h.client!==Math.min(100,Math.max(0,a.client+a.trust)))return false;
      }else if(a!==undefined)return false;
    }
    if(t.deal48===undefined)return !t.active||!t.commercial48;
    if(!t.active||!t.commercial48||!levelOK(t.deal48,s.day))return false;
    const k=t.deal48.extra;
    if(k===-1)return true;
    if(!Number.isInteger(k)||k<0||k>=span(s.rules))return false;
    const r=request48({...s,desk:{...t,deal48:null}});
    return !!r&&r.k===k&&rulesOK(settings(s,s.day));
  }
  function launch(s,delegate){
    if(s.desk.commercial48)return false;
    if(s.finish||s.desk.active)return false;
    if(delegate)s.plan=proposal(s).plan;
    s.desk.active=true;
    s.desk.reserve44=reserveSuggestion(s);
    return true;
  }
  function decide(s,option,agent=null,note="",sighting=0,partner=null,cover=null){
    if(typeof note!=="string"||note.length>240)return false;
    if(s.finish||!s.desk.active||s.desk.transit!=null||nextCheckpoint(s)||!Number.isInteger(option))return false;
    const m=dossier(s);
    if(!m||!m.choices[option]||m.task==="ssi"&&!s.desk.located)return false;
    if(isIncident(m)&&s.desk.first46===undefined)return false;
    const internal=option===0||option===3||option===6;
    if(option!==3&&partner!=null)return false;
    if(cover!=null){
      if(option!==0||!rotations(s,m,crewFor(s,m)).some(x=>x.lead.i===agent&&x.cover.i===cover))return false;
    }else if(option===6){
      if(!remoteCrew(m,crewFor(s,m)).some(x=>x.i===agent))return false;
    }else if(internal){
      const ready=mobile(s,option).filter(x=>x.ready).map(x=>x.i);
      if(!ready.includes(agent)||option===3&&(agent===partner||!ready.includes(partner)))return false;
    }
    const pool=option===5?reserveState(s,m.r):null;
    if(pool&&pool.until>serviceMinute(m.time))return false;
    if(!Number.isInteger(sighting)||sighting<0||sighting>(m.task==="camera"?2:0))return false;
    delete s.desk.sightingDraft;
    const reservists=internal?[agent,partner,cover].filter(i=>i!=null&&inReserve(s,i)):[];
    s.desk.records.push({option,...(isIncident(m)?{order46:m.first*3+m.step}:{}),...(reservists.length?{reservists}:{}),...(!m.task&&internal?{site:true}:{}),...(isSSI(m)?{zone:m.zone}:{}),...(m.task==="dispatch"?{code:m.code}:{}),...(m.task==="camera"?{sighting}:{}),agent:internal?agent:null,...(cover!=null?{cover}:{}),...(option===3?{partner}:{}),...(option===5?{pool:m.r,reuse:!!pool}:{}),...(note.trim()?{note:note.trim()}:{})});
    return true;
  }
  function outcome(s){
    const f=forecast(s,s.day),q=[0,0],t=s.desk;
    let fees=0,trust=-3*f.missing.length,carry=null;
    const pending=[];
    const records=t.records.map((rec,k)=>{
      const m=dossier(s,k),choice=m.choices[rec.option];
      fees+=choice.fee;trust+=choice.trust;q[m.r]+=choice.quality;
      if(choice.delay)carry=m.id;
      if(choice.pending)pending.push({route:m.route,alert:m.task==="finding"});
      const ref=isIncident(m)?{task:m.task,step:m.step,first:m.first,case46:m.case46,level:m.level,time:m.time}:isSSI(m)?{task:m.task,zone:m.zone,time:m.time}:m.task==="dispatch"?{task:m.task,code:m.code,step:m.step,time:m.time}:video(m)?{task:m.task,sector:m.sector,time:m.time,final:m.final,...(m.task==="camera"?{sighting:rec.sighting}:{})}:access(m)?{task:m.task,visit:m.visit,time:m.time,final:m.final,missing:m.missing}:technical(m)?{task:m.task,issue:m.issue,time:m.time}:m.task?{task:m.task,route:m.route,time:m.time,alert:m.alert,final:m.final}:{id:m.id};
      if(isRadio(m)){
        ref.patrol=m.patrol;
        ref.failed=rec.option===2&&t.deck[s.day]%3===0;
      }
      return {...ref,follow:m.follow,option:rec.option,agent:rec.agent,...(rec.reservists?{reservists:rec.reservists.slice()}:{}),...(rec.site?{site:true}:{}),...(rec.cover!=null?{cover:rec.cover}:{}),...(rec.option===3?{partner:rec.partner}:{}),...(rec.option===5?{pool:rec.pool,reuse:rec.reuse}:{}),...(rec.note?{note:rec.note}:{}),...(m.duration?{duration:m.duration}:{})};
    });
    const sheets=t.sheets||[],attendance=rollCosts(sheets.flatMap(x=>x.lines),s,s.day);
    trust-=attendance.trust;
    q.forEach((v,r)=>q[r]-=attendance.loss[r]);
    const bounded=n=>Math.min(100,Math.max(0,n));
    const ratings=s.ratings.map((v,r)=>bounded(v+(f.loss[r]?-f.loss[r]:2)+q[r]));
    const pauses=t.pauses||[],relief=breakCost(pauses);
    const baseClient=bounded(t.client+trust+(f.sale48?.trust||0));
    const audit=f.sale48?audit48(s,f,ratings,baseClient):null;
    return {...f,...(audit?{audit48:audit}:{}),...(records.some(isIncident)?{episode46:true}:{}),...(records.some(isSSI)?{ssi:true}:{}),...(records.some(r=>r.task==="dispatch")?{doubleCall:true}:{}),net:f.net-fees-attendance.relay-attendance.penalty-relief+(audit?.amount||0),fees,sheets,attendance,pauses,relief,client:bounded(baseClient+(audit?.trust||0)),ratings,carry,records,pending,note:t.note||""};
  }
  function deskValid(s){
    const t=s.desk;
    if(!t)return true;
    const id=i=>Number.isInteger(i)&&i>=0&&i<cases.length;
    const route=p=>p&&Number.isInteger(p.route)&&!!circuits[p.route]&&typeof p.alert==="boolean";
    const handoff=o=>(o.note===undefined||typeof o.note==="string"&&o.note.length<=400)&&
      (o.pending===undefined||Array.isArray(o.pending)&&o.pending.length<=2&&o.pending.every(route));
    const validRecord=(r,d=s.day)=>r&&(r.note===undefined||typeof r.note==="string"&&r.note.length<=240)&&Number.isInteger(r.option)&&r.option>=0&&r.option<=6&&
      (r.reservists===undefined||reserveOK(s,d,r.reservists)&&r.reservists.every(i=>engaged44(r,i)))&&
      (r.site===undefined||r.site===true)&&
      (r.cover===undefined||r.option===0&&r.cover!==r.agent&&employed(s,r.cover,d))&&
      (r.option===0||r.option===3||r.option===6?employed(s,r.agent,d):r.agent===null)&&
      (r.option===3?r.agent!==r.partner&&employed(s,r.partner,d):r.partner===undefined)&&
      (r.option===5?[0,1].includes(r.pool)&&typeof r.reuse==="boolean":r.pool===undefined&&r.reuse===undefined);
    if(t.reserve44!==undefined&&(!t.active||!reserveOK(s,s.day,t.reserve44)))return false;
    if(t.incidents46!==undefined&&typeof t.incidents46!=="boolean")return false;
    if(t.first46!==undefined&&(!incidentOn(s)||!t.active||![0,1].includes(t.first46)))return false;
    if(t.ssi!==undefined&&typeof t.ssi!=="boolean")return false;
    if(t.dual!==undefined&&typeof t.dual!=="boolean")return false;
    if(t.firstCall!==undefined&&(!t.active||!dispatchDay(s)||!Number.isInteger(t.firstCall)||
      !Array.isArray(t.deck)||!Number.isInteger(t.deck[0])||t.firstCall-t.firstCall%2!==dispatchBase(s,s.day)))return false;
    if(t.attendance!==undefined&&typeof t.attendance!=="boolean"||!sheetsOK(s,s.day,t.sheets)||
      t.sheets?.length&&(!t.active||!t.attendance)||!s.history.every((h,d)=>sheetsOK(s,d,h.sheets)))return false;
    if(t.rollDraft!==undefined&&(!t.attendance||!t.active||!Array.isArray(t.rollDraft)||t.rollDraft.length>s.plan[s.day].length||
      !t.rollDraft.every(r=>r&&Number.isInteger(r.k)&&r.k>=0&&r.k<s.plan[s.day].length&&[-1,0,15,30,60].includes(r.delay)&&
        (r.who===null||Number.isInteger(r.who)&&r.who>=TEMP&&r.who<s.energy.length)&&(r.relay===null||typeof r.relay==="boolean"||Number.isInteger(r.relay)&&r.relay>=0&&r.relay<s.energy.length))))return false;
    if(!Array.isArray(t.deck)||t.deck.length!==s.calendar.length||!t.deck.every(i=>id(i)&&i<baseCount)||new Set(t.deck).size!==s.calendar.length||
       !Number.isInteger(t.client)||t.client<0||t.client>100||typeof t.active!=="boolean"||
       !handoff(t)||(t.extendedVideo!==undefined&&typeof t.extendedVideo!=="boolean")||(t.video!==undefined&&typeof t.video!=="boolean")||(t.visits!==undefined&&typeof t.visits!=="boolean")||(t.maintenance!==undefined&&typeof t.maintenance!=="boolean")||(t.radio!==undefined&&typeof t.radio!=="boolean")||(t.chief!==undefined&&typeof t.chief!=="boolean")||
       (t.double!==undefined&&typeof t.double!=="boolean")||
       !(t.carry===null||id(t.carry)&&t.carry<baseCount)||!Array.isArray(t.records)||t.records.length>(incidentOn(s)?3:0)+(t.ssi&&fireDay(s.day)?3:0)+(dispatchDay(s)?3:0)+(t.radio&&t.chief?10:8)+(t.maintenance?2:0)+(t.visits?2:0)+Number(!!badgeDue(s))+(t.video?2:0)+Number(!!videoDue(s))||
       (!t.active&&t.records.length)||(s.finish&&t.active))return false;
    if(!s.history.every(h=>(h.client==null||Number.isInteger(h.client)&&h.client>=0&&h.client<=100)&&
      (h.fees==null||Number.isInteger(h.fees)&&h.fees>=0)&&
      (h.removed==null||Array.isArray(h.removed)&&h.removed.every(r=>r&&Number.isInteger(r.d)&&r.d>=0&&r.d<s.calendar.length&&Number.isInteger(r.k)&&r.k>=0&&r.k<width(h.rules||defaults(s))))))return false;
    const historyRecord=(r,d)=>{
      if(!validRecord(r,d)||typeof r.follow!=="boolean"||r.duration!==undefined&&(!Number.isInteger(r.duration)||r.duration<1||r.duration>60))return false;
      if(isIncident(r)){
        if(![0,1,2].includes(r.step)||![0,1].includes(r.first)||r.case46!==incidentNumber(d)||![0,1,2].includes(r.level))return false;
        const m=describe(r);
        return !r.follow&&r.time===m.time&&r.duration===m.duration&&!!m.choices[r.option];
      }
      if(isSSI(r))return Number.isInteger(r.zone)&&!!ssiCases[r.zone];
      if(r.task==="dispatch"){
        if(!Number.isInteger(r.code)||!calls38[r.code]||![0,1,2].includes(r.step))return false;
        const m=describe(r);
        return !r.follow&&r.time===m.time&&r.duration===m.duration&&!!m.choices[r.option];
      }
      if(video(r)){
        if(!Number.isInteger(r.sector)||!sectors[r.sector]||r.final!==(d===lastDay(s)))return false;
        const m=describe(r);
        return (r.task==="camera"?[0,1,2].includes(r.sighting):r.sighting===undefined)&&
          m.follow===r.follow&&m.duration===r.duration&&!!m.choices[r.option];
      }
      if(access(r)){
        if(!Number.isInteger(r.visit)||r.visit<0||r.visit!==d-Number(r.task==="badge")||r.final!==(r.visit===lastDay(s)))return false;
        const m=describe(r);
        return r.missing===(r.task!=="entry"&&missingPass(s,r.visit))&&m.time===r.time&&m.follow===r.follow&&m.duration===r.duration&&!!m.choices[r.option];
      }
      if(technical(r))return Number.isInteger(r.issue)&&!!faults[r.issue]&&!r.follow&&typeof r.time==="string"&&
        r.duration===describe(r).duration&&!!describe(r).choices[r.option];
      if(r.task===undefined)return id(r.id)&&(!r.follow||r.option!==2)&&!!describe(r).choices[r.option];
      if(!route(r)||!["round","finding","review","radio","support"].includes(r.task)||r.follow!==(r.task==="review")||
         typeof r.final!=="boolean"||typeof r.time!=="string"||!/^([01]\d|2[0-3]):[0-5]\d$/.test(r.time))return false;
      return !!describe(r).choices[r.option];
    };
    function radioHistory(records,d){
      const alerts=records.filter(isRadio);
      if(!alerts.length)return records.length<=8;
      const [a,b]=alerts,round=records.find(r=>r.task==="round"&&r.route===a.route);
      if(!round||round.option===2||a.task!=="radio"||alerts.length>2||records.indexOf(round)>=records.indexOf(a)||
        a.failed!==(a.option===2&&t.deck[d]%3===0)||a.failed!==!!b||b&&(b.task!=="support"||b.failed!==false||b.route!==a.route))return false;
      return alerts.every((r,i)=>r.patrol===round.agent&&(r.agent===null||r.agent!==r.patrol)&&
        serviceMinute(r.time)===serviceMinute(round.time)+20+i*5&&r.duration===(i?20:25));
    }
    if(!s.history.every((h,d)=>handoff(h)&&((!h.records&&h.episode46===undefined&&h.ssi===undefined&&h.doubleCall===undefined&&!badgeDue(s,d)&&!videoDue(s,d))||Array.isArray(h.records)&&h.records.length<=18+(h.episode46?3:0)+(h.ssi?3:0)+(h.doubleCall?3:0)&&fireHistory(s,h,d)&&dispatchHistory(s,h,d)&&
      h.records.every(r=>historyRecord(r,d))&&incidentHistory(h,d)&&teamsOK(s,d,h)&&videoHistory(s,h.records,d)&&visitHistory(s,h.records,d)&&maintenanceHistory(h.records,d)&&radioHistory(h.records.filter(r=>!isIncident(r)&&!isSSI(r)&&r.task!=="dispatch"&&!video(r)&&!access(r)&&!technical(r)),d))))return false;
    if(t.pauseMode!==undefined&&typeof t.pauseMode!=="boolean"||
      !pausesOK(s,s.day,t.pauses,t.sheets)||t.pauses?.length&&(!t.active||!t.pauseMode)||
      !s.history.every((h,d)=>pausesOK(s,d,h.pauses,h.sheets)))return false;
    if(t.breakDraft!==undefined){
      const due=nextBreak(s);
      if(!due||!Array.isArray(t.breakDraft))return false;
      const keys=breakSlots(s,s.day,due.period);
      if(t.breakDraft.length!==keys.length||new Set(t.breakDraft.map(p=>p?.k)).size!==keys.length||
        t.breakDraft.some(p=>!p||!keys.includes(p.k)||p.i!==s.plan[s.day][p.k]||!Number.isInteger(p.at)||p.at%15||
          p.at<breakWindow(s,s.day,p.k).from||p.at>breakWindow(s,s.day,p.k).last||
          !Number.isInteger(p.by)||p.by<TEMP||p.by>=s.energy.length))return false;
    }
    if(t.located!==undefined&&(t.located!==true||!t.active||!t.ssi||!fireDay(s.day)||
      schedule(s).findIndex(m=>m.task==="ssi")>t.records.length))return false;
    if(t.first46!==undefined&&schedule(s).findIndex(isIncident)>t.records.length)return false;
    if(t.firstCall!==undefined&&schedule(s).findIndex(m=>m.task==="dispatch")>t.records.length)return false;
    if(t.paused!==undefined&&(typeof t.paused!=="boolean"||t.transit==null))return false;
    if(t.transit!==undefined&&(!t.active||!Number.isFinite(t.transit)||t.transit<0||t.transit>=targetTime(s)))return false;
    if(t.sightingDraft!==undefined&&(![0,1,2].includes(t.sightingDraft)||!t.active||t.transit!=null||
      nextCheckpoint(s)||dossier(s)?.task!=="camera"))return false;
    const replay={...s,desk:{...t,records:[]}};
    delete replay.desk.transit;delete replay.desk.paused;
    return t.records.every(r=>validRecord(r)&&decide(replay,r.option,r.agent,"",r.sighting,r.partner,r.cover)&&
      r.order46===replay.desk.records.at(-1).order46&&r.pool===replay.desk.records.at(-1).pool&&r.reuse===replay.desk.records.at(-1).reuse&&
      r.zone===replay.desk.records.at(-1).zone&&r.code===replay.desk.records.at(-1).code&&r.sighting===replay.desk.records.at(-1).sighting);
  }
  function create(seed=Date.now(),month=null){
    if(month!==null&&!lengthOf(month))throw Error("Mois de campagne invalide");
    const size=month?lengthOf(month):days;
    const staff=month?initialStaff():range(14);
    let t=seed>>>0;
    const random=n=>{t=(Math.imul(1664525,t)+1013904223)>>>0;return Math.floor(t*n/4294967296);};
    const calendar=range(size).map(d=>{
      const wd=month?weekday(month,d):d%7;
      const event=d===0?0:d===size-1||wd===5?5:wd===6?6:1+random(11);
      const absent=d===0?[]:range(d%5===3?2:d%3?1:0).map(()=>staff[random(staff.length)]);
      return {event,absent:[...new Set(absent)]};
    });
    const s={month,day:0,cash:4500,ratings:[85,85],staff,trained:[],course:[],spent:0,
      energy:names.map(()=>100),worked:names.map(()=>0),night:[],calendar,
      plan:range(size).map(()=>Array(12).fill(EMPTY)),history:[],finish:""};
    [0,1,3,4,7,8,9,10].forEach((i,k)=>s.plan[0][k]=i);
    restoreMonth(s);initDesk(s);
    return s;
  }
  function status(s,d,a,i,k){
    if(!s.staff.includes(i)||!employed(s,i,d))return "À recruter";
    if(paidLeave(agentPrefs(s,i,d),s.month,d))return "Congés payés";
    if(s.calendar[d].absent.includes(i))return "Absence";
    if(s.calendar[d].rest?.includes(i))return "Repos fixé";
    if(s.calendar[d].leave?.includes(i))return "Congé";
    if(d===s.day&&s.course.includes(i))return "Formation";
    if(k!=null){
      if(!compatible(i,k,s,d))return "Autre spécialité";
      const restriction=shiftRestriction(i,k,s,d);if(restriction)return restriction;
      if(k%2===0&&a.night.includes(i))return "Repos après nuit";
      if(a.energy[i]<price(s,i,k,d))return "Fatigue";
      // Le scénario historique de 30 jours n'a pas de semaines civiles.
      if(!s.legacy&&s.plan[d][k]!==i&&standbyHours(s,k,i,d).peak>48)return "Plus de 48 h dans la semaine";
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
  function legal(s,d){return !s.finish&&!s.desk?.active&&Number.isInteger(d)&&d>=s.day&&d<=lastDay(s);}
  // Une modification en amont peut rendre une vacation ultérieure impossible.
  function reconcile(s,from=s.day){
    let a=view(s,from),removed=[];
    for(let d=from;d<=lastDay(s);d++){
      const row=s.plan[d];
      row.forEach((i,k)=>{
        if(i!==EMPTY&&(!need(s,d,k)||i>=0&&status(s,d,a,i,k))){
          removed.push({d,i,k});row[k]=EMPTY;
        }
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
      const hours=s.rules.strict||!s.legacy?s.staff.reduce((arr,i)=>{arr[i]=totals(s,i).hours;return arr;},[]):null;
      const over=i=>hours&&hours[i]+shift(s,d,k).hours>target(s,i);
      const rank=i=>a.energy[i]+(rankOf(i)===grade(k,s,d)?28:0)+(k%2&&a.night.includes(i)?10:0)-s.worked[i]*0.3-(over(i)?150:0);
      const i=s.staff.filter(i=>!row.includes(i)&&!status(s,d,a,i,k)&&(!s.rules.strict||!over(i))).sort((i,j)=>rank(j)-rank(i))[0];
      if(i!=null)row[k]=i;
    }
    return reconcile(s);
  }
  // Une vacation est comptée à sa date de début, y compris pour les nuits.
  function totals(s,i){
    let day=0,night=0,weekend=0,done=0,hours=0;
    s.plan.forEach((row,d)=>{
      const k=row.indexOf(i);
      if(k<0)return;
      if(k%2)night++;else day++;
      if(weekday(s.month,d)>=5)weekend++;
      const duration=shift(s,d,k).hours;
      hours+=duration;if(d<s.history.length)done+=duration;
    });
    return {day,night,weekend,hours,done,limit:target(s,i),extra:Math.max(0,hours-target(s,i))};
  }
  function mark(s,d,i){
    const c=s.calendar[d],k=s.plan[d].indexOf(i);
    if(!employed(s,i,d))return "–";
    if(k>=0)return k%2?"N":"J";
    if(paidLeave(agentPrefs(s,i,d),s.month,d))return "CP";
    if(c.absent.includes(i))return "A";
    if(c.leave.includes(i))return "C";
    if(c.rest.includes(i))return "R";
    if((d===s.day&&!s.finish?s.course:s.history[d]?.course)?.includes(i))return "F";
    if(cycleDay(agentPrefs(s,i,d),s.month,d)==="R")return "R";
    return d<s.history.length||d===s.day&&s.desk.active?"R":"·";
  }
  function block(s,d,end,i,code){
    if(!legal(s,d)||!legal(s,end)||end<d||!s.staff.includes(i)||!["R","C",""].includes(code))return false;
    for(let n=d;n<=end;n++){
      const c=s.calendar[n];
      if(!employed(s,i,n)||c.absent.includes(i)||n===s.day&&s.course.includes(i))continue;
      c.rest=c.rest.filter(j=>j!==i);c.leave=c.leave.filter(j=>j!==i);
      if(!code)continue;
      (code==="C"?c.leave:c.rest).push(i);
      const k=s.plan[n].indexOf(i);
      if(k>=0)s.plan[n][k]=EMPTY;
    }
    return [];
  }
  function place(s,d,i,k){
    if(!legal(s,d)||!s.staff.includes(i)||!slots(s,d).includes(k))return false;
    const row=s.plan[d],other=row.indexOf(i);
    if(other>=0&&row[k]>=0)return swap(s,d,k,other);
    if(status(s,d,view(s,d),i,k))return false;
    if(other>=0)row[other]=EMPTY;
    return assign(s,d,k,i);
  }
  // Vérifier qu'un poste ajouté ne chasse aucune affectation déjà inscrite.
  function keepsFuture(s,d,a,i,k){
    let energy=a.energy[i]-price(s,i,k,d),night=k%2;
    for(let n=d+1;n<s.plan.length;n++){
      const p=s.plan[n].indexOf(i);
      if(p<0){
        energy=Math.min(100,energy+50);night=0;
        if(energy===100)break;
      }else{
        energy-=price(s,i,p,n);
        if(energy<0||night&&p%2===0)return false;
        night=p%2;
      }
    }
    return true;
  }
  function buildMonth(s){
    if(!legal(s,s.day))return false;
    const plan=s.plan.map(row=>row.slice());
    const copy={...s,plan},stats=s.energy.map((_,i)=>totals(s,i));
    let a=view(copy,s.day),added=0,missing=0;
    for(let n=s.day;n<plan.length;n++){
      const row=plan[n],we=weekday(s.month,n)>=5;
      for(const k of slots(copy,n)){
        if(row[k]!==EMPTY)continue;
        const score=i=>{
          const t=stats[i];
          // Privilégier deux vacations de même type suivies d’une récupération.
          const prev=plan[n-1]?.indexOf(i)??-1, twoBack=plan[n-2]?.includes(i);
          const rotation=prev<0?(twoBack?9:0):twoBack?65:prev%2===k%2?-36:25;
          return (t.hours+shift(s,n,k).hours>t.limit?160:0)+t.hours*100/s.quotas[i]+((k%2)?t.night:t.day)*7+(we?t.weekend*11:0)
            +rotation+(rankOf(i)===grade(k,s,n)?0:16)-a.energy[i]*.16;
        };
        const candidates=s.staff.filter(i=>!row.includes(i)&&(!s.rules.strict||stats[i].hours+shift(s,n,k).hours<=stats[i].limit)&&!status(copy,n,a,i,k)&&keepsFuture(copy,n,a,i,k));
        const i=candidates.sort((a,b)=>score(a)-score(b))[0];
        if(i===undefined){missing++;continue;}
        row[k]=i;added++;
        const t=stats[i];t.hours+=shift(s,n,k).hours;
        if(k%2)t.night++;else t.day++;
        if(we)t.weekend++;
      }
      a=next(copy,n,a,row);
    }
    const left=improvePlan(copy,s.plan,true,!s.rules.strict);
    return {plan,added:added+missing-left,missing:left};
  }
  // Compléter garde les affectations d'origine. Rééquilibrer peut aussi
  // transférer ces vacations, avec aperçu avant validation dans le tableau.
  function improvePlan(game,locked,includeGaps,allowExtra=false){
    const {plan,staff,day}=game,work=[],hours=[],limits=[],tasks=[];
    for(const i of staff){
      work[i]=Array(plan.length);hours[i]=totals(game,i).hours;limits[i]=target(game,i);
    }
    for(let d=day;d<plan.length;d++){
      for(const k of slots(game,d)){
        const owner=plan[d][k],job={d,k,h:shift(game,d,k).hours,g:grade(k,game,d),
          fixed:d===day&&game.desk?.active||owner===TEMP||!!locked&&locked[d][k]!==EMPTY};
        if(owner>=0)work[owner][d]=job;
        if(!job.fixed)tasks.push(job);
      }
    }
    const owner=t=>plan[t.d][t.k];
    const matches=(i,t)=>qualified(i,t.g,game,t.d)&&availableShift(i,t.k,game,t.d);
    const free=(i,t)=>matches(i,t)&&!status(game,t.d,null,i);
    // Rejouer le repos et la fatigue de cet agent, y compris après un échange
    // entre deux dates. Toutes ses autres vacations doivent rester possibles.
    function feasible(i,job,drop=null){
      if(work[i][job.d]&&work[i][job.d]!==drop)return false;
      if(standbyHours(game,job.k,i,job.d,drop?.d).peak>48)return false;
      let energy=game.energy[i],night=game.night.includes(i);
      for(let d=day;d<plan.length;d++){
        const t=d===job.d?job:work[i][d];
        if(!t||t===drop){energy=Math.min(100,energy+50);night=false;continue;}
        if(night&&t.k%2===0)return false;
        energy-=price(game,i,t.k,d);
        if(energy<0)return false;
        night=t.k%2===1;
      }
      return true;
    }
    function give(job,i){
      const old=owner(job);
      if(old>=0){work[old][job.d]=undefined;hours[old]-=job.h;}
      plan[job.d][job.k]=i;work[i][job.d]=job;hours[i]+=job.h;
    }
    const load=i=>hours[i]/limits[i];
    function direct(job,skip,extra=false){
      let best=-1,score=Infinity;
      for(const i of staff){
        if(i===skip||i===owner(job)||work[i][job.d]||!matches(i,job))continue;
        const over=Math.max(0,hours[i]+job.h-limits[i]);
        if(over&&!extra)continue;
        const value=over*10+load(i)+(job.g===rankOf(i)?0:0.03);
        if(value>=score||!free(i,job)||!feasible(i,job))continue;
        best=i;score=value;
      }
      return best;
    }
    function placeGap(job,extra=false){
      const dest=direct(job,-1,extra);
      if(dest>=0){give(job,dest);return true;}
      // Si A est pris ou à sa cible, B peut reprendre une de ses vacations
      // (y compris la veille) pour libérer A sur le créneau demandé.
      const pool=staff.filter(i=>i!==owner(job)&&free(i,job)).sort((a,b)=>load(a)-load(b));
      for(const i of pool){
        const sameDay=work[i][job.d];
        for(const other of sameDay?[sameDay]:work[i]){
          if(!other||other.fixed||!extra&&hours[i]+job.h-other.h>Math.max(limits[i],hours[i]))continue;
          if(!feasible(i,job,other))continue;
          const cover=direct(other,owner(job),extra);
          if(cover<0)continue;
          give(other,cover);give(job,i);return true;
        }
      }
      return false;
    }
    const related=(i,t)=>matches(i,t);
    const hasSpare=t=>staff.some(i=>related(i,t)&&limits[i]-hours[i]>=4);
    const gaps=includeGaps?tasks.filter(t=>owner(t)===EMPTY):[];
    function fillGaps(){
      for(const t of gaps)if(owner(t)===EMPTY&&hasSpare(t))placeGap(t);
    }
    fillGaps();
    for(const t of tasks){
      const i=owner(t);
      if(i>=0&&hours[i]>limits[i]&&hasSpare(t))placeGap(t);
    }
    // À qualification compatible, répartir les heures selon la quotité du
    // contrat, même sans heures supplémentaires (notamment après embauche).
    for(let pass=0;pass<3;pass++){
      let moved=false;
      for(const t of tasks){
        const i=owner(t);
        if(i<0)continue;
        let dest=-1,best=0;
        for(const j of staff){
          if(work[j][t.d]||hours[j]+t.h>limits[j]||!matches(j,t))continue;
          const gain=(2*hours[i]-t.h)/limits[i]-(2*hours[j]+t.h)/limits[j];
          if(gain<=best+1e-8||!free(j,t)||!feasible(j,t))continue;
          best=gain;dest=j;
        }
        if(dest>=0){give(t,dest);moved=true;}
      }
      if(!moved)break;
    }
    fillGaps();
    // Une permutation peut couvrir la vacation sans dépasser 48 h,
    // même lorsque les deux agents ont atteint leur cible mensuelle.
    if(allowExtra)for(const t of gaps)if(owner(t)===EMPTY)placeGap(t,true);
    return gaps.filter(t=>owner(t)===EMPTY).length;
  }
  // Afficher les obstacles à une affectation directe dans le planning proposé.
  function gapReport(s,withoutExtra=true){
    const hours=s.energy.map((_,i)=>totals(s,i).hours),gaps=[];
    let a=view(s,s.day);
    for(let d=s.day;d<s.plan.length;d++){
      const row=s.plan[d];
      for(const k of slots(s,d)){
        if(row[k]!==EMPTY)continue;
        const h=shift(s,d,k).hours,reasons={};
        const note=label=>reasons[label]=(reasons[label]||0)+1;
        if(d===s.day&&s.desk.active)note("Service déjà engagé");
        else for(const i of s.staff){
          if(!compatible(i,k,s,d)||leaving(s,i))continue;
          const why=status(s,d,a,i,k);
          if(row.includes(i))note("Déjà en poste");
          else if(why)note(why);
          else if(!keepsFuture(s,d,a,i,k))note("Repos ou fatigue ensuite");
          else if(withoutExtra&&hours[i]+h>target(s,i))note("Cible dépassée avec cette vacation");
          else note("Disponible");
        }
        gaps.push({d,k,h,g:grade(k,s,d),reasons});
      }
      a=next(s,d,a,row);
    }
    return gaps;
  }
  function balance(s,includeGaps=false){
    if(s.finish||s.desk?.active&&(!includeGaps||s.day===lastDay(s)))return false;
    const plan=s.plan.map(row=>row.slice()),copy={...s,plan};
    improvePlan(copy,null,includeGaps);
    let moves=0,added=0;
    plan.forEach((row,d)=>row.forEach((i,k)=>{
      if(i!==s.plan[d][k]){if(s.plan[d][k]===EMPTY)added++;else moves++;}
    }));
    return {plan,moves,added,report:loadReport(copy)};
  }
  // Reconstruction à effectif constant : appariement maximal quotidien, puis
  // échanges sur le mois. Aucun agent ou renfort n'est créé.
  function autoDistribute(s,allowExtra=false,rebuildOnly=false){
    if(s.finish||s.desk?.active&&s.day===lastDay(s))return false;
    const from=s.day+Number(!!s.desk?.active),strict=s.rules.strict||s.pendingRules?.strict;
    allowExtra=!!allowExtra&&!strict;
    const original=loadReport(s),maxExtra=original.excess,monthlySlots=s.plan.reduce((n,row,d)=>n+(d<from?0:slots(s,d).length),0);
    const effort=monthlySlots*Math.max(1,s.staff.length),variants=effort>50000?1:effort>20000?2:3;
    const base=s.plan.map(row=>row.slice());
    trimWeeks({...s,plan:base},from);
    const copyPlan=()=>base.map(row=>row.slice());
    const evaluate=plan=>{
      const copy={...s,plan},report=loadReport(copy);
      const eligible=report.people.filter(p=>!leaving(s,p.i));
      const assigned=new Set(plan.slice(from).flatMap(row=>row.filter(i=>i>=0)));
      const used=eligible.filter(p=>assigned.has(p.i)).length;
      const unused=eligible.filter(p=>!assigned.has(p.i)).map(p=>p.i);
      const fairness=eligible.reduce((n,p)=>n+Math.pow(p.hours/Math.max(1,p.limit),2),0);
      // Au moins autant de couverture, puis moins de dépassements et une
      // meilleure utilisation de l'effectif. Les horaires indisponibles priment.
      return {plan,report,used,unused,score:[report.open,report.vacantHours,report.excess,unused.length,fairness]};
    };
    const better=(a,b)=>{for(let n=0;n<a.score.length;n++){const delta=a.score[n]-b.score[n];if(Math.abs(delta)>1e-8)return delta<0;}return false;};
    let best=rebuildOnly?null:evaluate(copyPlan());
    const consider=plan=>{
      const p=evaluate(plan);
      if(!allowExtra&&p.report.excess>(rebuildOnly?0:maxExtra))return;
      if(!best||better(p,best))best=p;
    };
    if(!rebuildOnly){
      const plan=copyPlan(),copy={...s,plan};
      improvePlan(copy,null,true,allowExtra);
      consider(plan);
    }
    for(let variant=0;variant<variants;variant++){
      const plan=copyPlan(),copy={...s,plan};
      for(let d=from;d<plan.length;d++)for(const k of slots(s,d))if(plan[d][k]!==TEMP)plan[d][k]=EMPTY;
      const hours=[],limits=[];
      for(const i of s.staff){hours[i]=totals(copy,i).hours;limits[i]=target(copy,i);}
      let a=view(copy,from);
      for(let d=from;d<plan.length;d++){
        const row=plan[d],tasks=slots(copy,d).filter(k=>row[k]===EMPTY),options=new Map(),owners=new Map();
        for(const k of tasks){
          const duration=shift(copy,d,k).hours;
          const score=i=>{
            const over=Math.max(0,hours[i]+duration-limits[i]);
            const prev=plan[d-1]?.indexOf(i)??-1,rotation=prev<0?0:prev%2===k%2?-0.12:0.18;
            const tie=((i*17+d*13+k*7+variant*11)%23)/1000;
            return over*20+hours[i]/Math.max(1,limits[i])+rotation-a.energy[i]*(variant===1?.004:.0015)+(rankOf(i)===grade(k,copy,d)?0:.025)+tie;
          };
          options.set(k,s.staff.filter(i=>!row.includes(i)&&!status(copy,d,a,i,k)&&(allowExtra||hours[i]+duration<=limits[i])).sort((i,j)=>score(i)-score(j)));
        }
        tasks.sort((k,l)=>options.get(k).length-options.get(l).length||((variant===2?l%2-k%2:k%2-l%2))||k-l);
        // Déplacer un agent déjà pressenti vers un autre poste le même jour
        // uniquement si une chaîne d'échanges permet de remplir les deux.
        function match(k,seen){
          for(const i of options.get(k)){
            if(seen.has(i))continue;seen.add(i);
            if(!owners.has(i)||match(owners.get(i),seen)){owners.set(i,k);return true;}
          }
          return false;
        }
        for(const k of tasks)match(k,new Set());
        for(const [i,k] of owners){row[k]=i;hours[i]+=shift(copy,d,k).hours;}
        a=next(copy,d,a,row);
      }
      improvePlan(copy,null,true,allowExtra);
      consider(plan);
    }
    // Un historique déjà au-dessus de sa cible reste évidemment inchangé.
    if(!best)best=evaluate(copyPlan());
    const changes=best.plan.reduce((n,row,d)=>n+row.filter((i,k)=>i!==s.plan[d][k]).length,0);
    return {...best,changes,from,staffCount:s.staff.length,availableCount:s.staff.filter(i=>!leaving(s,i)).length,allowExtra};
  }
  function personnelCopy(s){
    const copy={...s};
    for(const field of ["staff","energy","worked","joined","quotas"])copy[field]=s[field].slice();
    return copy;
  }
  function enroll(s,i,quota){
    while(s.energy.length<=i){
      s.energy.push(100);s.worked.push(0);s.joined.push(0);s.quotas.push(100);
    }
    s.staff.push(i);s.joined[i]=s.day;s.quotas[i]=quota;
    const cost=hiring[rankOf(i)];
    s.spent+=cost;s.cash-=cost;
  }
  function canHire(s,i,quota){
    return legal(s,s.day)&&Number.isSafeInteger(i)&&i>=0&&!known(s,i)&&!s.excluded?.includes(i)&&
      (i<names.length||candidate(s,rankOf(i))===i)&&[50,75,100].includes(quota);
  }
  function hiringPreview(s,i,quota){
    if(!canHire(s,i,quota))return false;
    const copy=personnelCopy(s);
    enroll(copy,i,quota);
    const wageDay=wage(copy,i);
    const result=balance(copy,true);
    const gained=result.report.people.find(p=>p.i===i);
    return {...result,quota,wageDay,limit:target(copy,i),hours:gained.hours,
      expense:hiring[rankOf(i)]+wageDay*(s.plan.length-s.day)};
  }
  function hire(s,i,quota=100,redistribute=false){
    if(!canHire(s,i,quota)||(!s.freeBudget&&s.cash<hiring[rankOf(i)]))return false;
    enroll(s,i,quota);
    if(redistribute)s.plan=balance(s,true).plan;
    return true;
  }
  function staffingPlan(s,quota=100,allowActive=false){
    if(!(allowActive?canAdd(s):legal(s,s.day))||![50,75,100].includes(quota))return false;
    const game=personnelCopy(s),from=s.day+Number(!!s.desk?.active);
    // Utiliser les heures disponibles dans l’équipe puis remplir un contrat
    // sur l’ensemble du mois avant d’en ouvrir un autre.
    game.plan=s.plan.map(row=>row.slice());
    trimWeeks(game,from);
    const result=balance(game,true);
    game.plan=result.plan;
    const tasks=game.plan.map((row,d)=>d<from?[]:slots(game,d).map(k=>({
      k,g:grade(k,game,d),h:shift(game,d,k).hours
    })));
    // Couvrir d’abord les créneaux imposés. Les dépassements à transférer
    // sont plus souples car il est possible de choisir la date du transfert.
    if(result.report.open){
      const team=[],hours=[];
      let a=view(game,from);
      for(let d=from;d<tasks.length;d++){
        const row=game.plan[d];
        for(const {k,g,h} of tasks[d]){
          if(row[k]!==EMPTY)continue;
          let dest=null;
          for(const i of team){
            if(rankOf(i)!==g||hours[i]+h>target(game,i)||row.includes(i)||status(game,d,a,i,k))continue;
            if(dest===null||hours[i]<hours[dest]||hours[i]===hours[dest]&&a.energy[i]>a.energy[dest])dest=i;
          }
          if(dest===null){
            dest=candidate(game,g);enroll(game,dest,quota);game.joined[dest]=from;team.push(dest);
            hours[dest]=0;a.energy[dest]=100;
          }
          row[k]=dest;hours[dest]+=h;result.added++;
        }
        a=next(game,d,a,row);
      }
      const transfer=balance(game,!!game.desk?.active);
      result.moves+=transfer.moves;
      game.plan=result.plan=transfer.plan;
    }
    const hours=game.energy.map((_,i)=>totals(game,i).hours);
    // Les chefs recrutés peuvent aussi reprendre des vacations SSIAP 1.
    for(const g of [0,1,2]){
      const work=tasks.map(day=>day.filter(t=>t.g===g||g===0&&t.g===1));
      while(true){
        let agent=null,energy=100,night=false;
        for(let d=from;d<work.length;d++){
          const row=game.plan[d];
          let choice=null,best=-1;
          for(const t of work[d]){
            const donor=row[t.k];
            if(donor<0||hours[donor]<=target(game,donor)||agent===null&&t.g!==g)continue;
            if(agent!==null&&(hours[agent]+t.h>target(game,agent)||night&&t.k%2===0||energy<price(game,agent,t.k,d)||standbyHours(game,t.k,agent,d).peak>48))continue;
            const score=(t.g===g?1000:0)+hours[donor]-target(game,donor);
            if(score>best){best=score;choice=t;}
          }
          if(!choice){energy=Math.min(100,energy+50);night=false;continue;}
          if(agent===null){
            agent=candidate(game,g);enroll(game,agent,quota);game.joined[agent]=from;hours[agent]=0;
          }
          const {k,h}=choice,donor=row[k];
          hours[donor]-=h;result.moves++;
          row[k]=agent;hours[agent]+=h;
          energy-=price(game,agent,k,d);night=k%2===1;
        }
        if(agent===null)break;
      }
    }
    const final=balance(game,true);
    result.moves+=final.moves;result.added+=final.added;
    game.plan=result.plan=final.plan;
    result.report=final.report;
    const recruits=game.staff.slice(s.staff.length);
    const counts=roles.map((_,g)=>recruits.filter(i=>rankOf(i)===g).length);
    const cost=s.cash-game.cash;
    const expense=cost+recruits.reduce((n,i)=>n+wage(game,i),0)*(game.plan.length-from);
    return {...result,game,recruits,counts,cost,expense,from};
  }
  // Retour au même matricule : les jours hors effectif restent dans le passé.
  const inactiveAgents=s=>[...new Set([...(s.pendingDepartures||[]),...(s.departures||[]).map(r=>r.i),...(s.excluded||[])])];
  function reactivate(s,i,redistribute=true){
    if(!canAdd(s)||!inactiveAgents(s).includes(i))return false;
    const from=s.day+Number(!!s.desk?.active),out=departed(s,i);
    if(leaving(s,i)){
      s.pendingDepartures=s.pendingDepartures.filter(j=>j!==i);
      if(!s.pendingDepartures.length)delete s.pendingDepartures;
    }else{
      const start=out?.day??0;
      if(start<from)s.employmentGaps=[...(s.employmentGaps||[]),{i,from:start,to:from}];
      s.departures=(s.departures||[]).filter(r=>r.i!==i);
      s.excluded=(s.excluded||[]).filter(j=>j!==i);
      s.staff.push(i);
      if(from===s.day&&s.plan[from-1]?.indexOf(i)>=0&&s.plan[from-1].indexOf(i)%2&&!s.night.includes(i))s.night=[...s.night,i];
      if((s.acquired47?.[i]?.trained||s.history.some((h,d)=>h.course?.includes(i)&&!specialtyCourse(s,i,d)))&&!s.trained.includes(i))s.trained=[...s.trained,i];
    }
    if(redistribute){const p=autoDistribute(s);if(p)s.plan=p.plan;}
    return {i,from};
  }
  // Nouvelle répartition avec embauche : préserve les réservations et le
  // service engagé, réutilise l'équipe existante avant de créer des contrats.
  function completeWithHiring(s,quota=100){
    if(!canAdd(s)||![50,75,100].includes(quota))return false;
    const from=s.day+Number(!!s.desk?.active),game=personnelCopy(s),p=autoDistribute(s);
    if(!p)return false;
    game.plan=p.plan.map(row=>row.slice());
    const hours=game.energy.map((_,i)=>totals(game,i).hours),recruits=[];
    let a=view(game,from),added=0,moves=0;
    for(let d=from;d<game.plan.length;d++){
      const row=game.plan[d];
      const work=slots(game,d).filter(k=>row[k]===EMPTY||row[k]>=0&&hours[row[k]]>target(game,row[k]));
      // Ne remplacer une vacation excédentaire que si elle reste à venir.
      work.sort((k,l)=>Number(row[l]===EMPTY)-Number(row[k]===EMPTY));
      for(const k of work){
        const old=row[k],g=grade(k,game,d),h=shift(game,d,k).hours;
        if(old>=0&&hours[old]<=target(game,old))continue;
        let i=recruits.filter(j=>!row.includes(j)&&hours[j]+h<=target(game,j)&&!status(game,d,a,j,k))
          .sort((j,l)=>Number(rankOf(j)!==g)-Number(rankOf(l)!==g)||hours[l]-hours[j])[0];
        if(i===undefined){
          i=candidate(game,g);enroll(game,i,quota);game.joined[i]=from;
          recruits.push(i);hours[i]=0;a.energy[i]=100;
        }
        if(old>=0){hours[old]-=h;moves++;}else added++;
        row[k]=i;hours[i]+=h;
      }
      a=next(game,d,a,row);
    }
    const counts=roles.map((_,g)=>recruits.filter(i=>rankOf(i)===g).length),cost=s.cash-game.cash;
    const expense=cost+recruits.reduce((n,i)=>n+wage(game,i),0)*(game.plan.length-from);
    let best={game,recruits,counts,cost,expense,from,added:added+p.changes,moves,report:loadReport(game)};
    // Comparer également l'optimisation qui concentre les heures dans des
    // contrats complets, et retenir le plus petit effectif à couverture égale.
    for(const source of [s,{...s,plan:p.plan}]){
      const alternative=staffingPlan(source,quota,true);
      if(!alternative||!valid(alternative.game))continue;
      const a=alternative.report,b=best.report;
      if(a.open<b.open||a.open===b.open&&(a.excess<b.excess||a.excess===b.excess&&(alternative.recruits.length<best.recruits.length||alternative.recruits.length===best.recruits.length&&alternative.expense<best.expense))){
        alternative.added+=source===s?0:p.changes;
        best=alternative;
      }
    }
    return best;
  }
  function recordDepartures(game,ids,day){
    const keep=i=>!ids.includes(i);
    game.departures=[...(game.departures||[]),...ids.map(i=>({i,day,limit:target(game,i)}))];
    if(game.hr47)game.hr47=game.hr47.filter(x=>keep(x.i)||x.kind!=="stage"||x.d<game.history.length);
    for(const key of ["staff","course","night","trained"])game[key]=game[key].filter(keep);
  }
  // Traiter toute la sélection en une fois. Aucun sortant ne peut remplacer un autre.
  function removalPreview(s,selection){
    const ids=Array.isArray(selection)?selection.slice():[selection];
    const from=s.day+Number(!!s.desk?.active);
    if(s.finish||from>lastDay(s)||!ids.length||new Set(ids).size!==ids.length||
      !ids.every(i=>s.staff.includes(i)&&!leaving(s,i)))return false;
    const people=ids.map(i=>({i,...totals(s,i)})),game=personnelCopy(s);
    if(from===s.day)recordDepartures(game,ids,from);
    else game.pendingDepartures=[...(s.pendingDepartures||[]),...ids];
    const available=game.staff.filter(i=>!leaving(game,i));
    const selected=new Set(ids),keep=i=>!selected.has(i);
    game.plan=s.plan.map(row=>row.slice());
    game.calendar=s.calendar.map((c,d)=>d<from?c:{...c,
      absent:c.absent.filter(keep),rest:c.rest.filter(keep),leave:c.leave.filter(keep)});
    const changes=[],hours=[],limits=[];
    for(const j of available){
      const v=totals(game,j);
      hours[j]=v.hours;limits[j]=v.limit;
    }
    let a=view(game,from),vacant=0;
    for(let d=from;d<game.plan.length;d++){
      const row=game.plan[d];
      for(const k of slots(game,d)){
        const i=row[k];
        if(!selected.has(i))continue;
        const {hours:h,role}=shift(game,d,k);
        let dest=EMPTY,best=Infinity;
        for(const j of available){
          if(hours[j]+h>limits[j]||row.includes(j)||status(game,d,a,j,k)||!keepsFuture(game,d,a,j,k))continue;
          const score=(rankOf(j)===role?0:1)+hours[j]/limits[j];
          if(score<best){best=score;dest=j;}
        }
        row[k]=dest;
        if(dest===EMPTY)vacant++;
        else hours[dest]+=h;
        changes.push({i,d,k,dest});
      }
      a=next(game,d,a,row);
    }
    const savings=ids.reduce((sum,i)=>sum+wage(s,i),0)*(game.plan.length-from);
    return {game,t:totals(s,ids[0]),people,from,changes,vacant,savings};
  }
  // V47 · Les compétences internes n'accordent aucune qualification APS ou SSIAP.
  // Les acquis sont calculés sur les vacations clôturées, y compris les anciennes parties.
  const skills47=["Intervention","Surveillance","Coordination"];
  const stageFee47=180,raise47=6;
  const specialty47=m=>video(m)||access(m)?1:isRadio(m)||["dispatch","closeSSI"].includes(m.task)?2:0;
  const specialtyCourse=(s,i,d)=>s.hr47?.some(x=>x.i===i&&x.d===d&&x.kind==="stage");
  function support47(s,i){
    let boost=s.acquired47?.[i]?.lead?5:0;
    for(const x of s.hr47||[])if(x.i===i){
      if(x.kind==="review"&&s.day-x.d<4)boost+=10;
      if(x.kind==="lead")boost+=5;
    }
    return boost;
  }
  function career47(s,i){
    const base=s.acquired47?.[i],log=(s.hr47||[]).filter(x=>x.i===i),skills=base?base.skills.slice():[0,0,0];
    const review=log.findLast(x=>x.kind==="review"),lead=!!base?.lead||log.some(x=>x.kind==="lead");
    const courses=log.filter(x=>x.kind==="stage"),current=courses.find(x=>x.d>=s.history.length);
    let tenure=0,shifts=0,nights=0,missions=0,recent=0,streak=0;
    for(const [d,h] of s.history.entries()){
      if(!employed(s,i,d)){streak=0;continue;}
      tenure++;
      const k=s.plan[d].indexOf(i);
      if(k<0){streak=0;continue;}
      shifts++;streak++;nights+=k%2;
      const goal=log.find(x=>x.kind==="review"&&d>=x.d&&d<x.d+4)?.skill;
      const duty=fixedSlot(s,d,k)?2:k%2?1:0;
      skills[duty]+=5+(goal===duty?3:0);
      for(const r of h.records||[])if(engaged44(r,i)){
        const skill=r.cover===i||r.option===6?2:specialty47(r);
        skills[skill]+=6+(goal===skill?3:0);
        missions++;if(d>=s.history.length-3)recent++;
      }
    }
    for(const x of courses)if(x.d<s.history.length)skills[x.skill]+=30;
    const xp=10*shifts+4*missions+15*(courses.length-Number(!!current));
    const supported=review&&s.day-review.d<4;
    const risk=!supported&&!lead&&(recent>=6||streak>=3&&s.energy[i]<=30);
    tenure+=base?.tenure||0;shifts+=base?.shifts||0;nights+=base?.nights||0;missions+=base?.missions||0;
    const eligible=!lead&&!!review&&shifts>=3&&Math.max(...skills)>=30;
    return {i,tenure,shifts,nights,missions,recent,streak,skills:skills.map(n=>Math.min(n,100)),xp:xp+(base?.xp||0),
      log,lead,review,risk,eligible,current,boost:support47(s,i),courses:[...(base?.courses||[]),...courses.map(x=>x.skill)]};
  }
  function careerBlock47(s,i,kind,skill){
    if(s.finish||s.desk.active||!s.staff.includes(i)||!employed(s,i,s.day))return "À gérer avant la prise de service";
    const p=career47(s,i),why=status(s,s.day,s,i);
    if(why)return why;
    if(kind==="review"){
      if(p.review&&s.day-p.review.d<4)return skills47[p.review.skill]+" · suivi jusqu’à J"+Math.min(s.plan.length,p.review.d+4);
      if((s.hr47||[]).filter(x=>x.d===s.day&&x.kind==="review").length>=2)return "Deux entretiens déjà réalisés aujourd’hui";
    }else if(kind==="lead"){
      if(p.lead)return "Déjà référent";
      if(!p.eligible)return "Il faut un entretien, 3 vacations et une compétence à 30 ou plus";
    }else if(kind==="stage"){
      if(![0,1,2].includes(skill)||p.courses.includes(skill))return "Module déjà suivi ou indisponible";
      if(p.skills[skill]===100)return "Niveau maximal atteint";
      if(s.plan[s.day].includes(i))return "Vacation prévue aujourd’hui";
      if(s.night.includes(i))return "Repos après nuit";
      if(!s.freeBudget&&s.cash<stageFee47)return "Trésorerie insuffisante";
    }else if(kind==="sick"){
      if(!s.plan[s.day].includes(i))return "Aucune vacation prévue";
    }else return "Action indisponible";
    return "";
  }
  function careerAct47(s,i,kind,skill){
    if(careerBlock47(s,i,kind,skill))return false;
    const entry={i,d:s.day,kind};
    if(kind==="review"){
      if(![0,1,2].includes(skill))return false;
      entry.skill=skill;
    }
    if(kind==="stage"){
      s.course.push(i);s.spent+=stageFee47;s.cash-=stageFee47;entry.skill=skill;
    }
    if(kind==="sick"){
      const k=s.plan[s.day].indexOf(i);
      if(skill!==EMPTY&&!standby(s,k).some(a=>a.i===skill))return false;
      s.plan[s.day][k]=skill;s.calendar[s.day].absent.push(i);
    }
    s.hr47=[...(s.hr47||[]),entry];
    return true;
  }
  function carryCareers47(source,target){
    const acquired={};
    for(const i of target.staff){
      if(!source.staff.includes(i))continue;
      const {tenure,shifts,nights,missions,skills,xp,lead,courses,current}=career47(source,i);
      if(tenure||xp||lead||source.trained.includes(i))acquired[i]={trained:source.trained.includes(i),tenure,shifts,nights,missions,skills,xp,lead,courses:courses.filter(c=>c!==current?.skill)};
      if(source.trained.includes(i)&&!target.trained.includes(i))target.trained.push(i);
    }
    if(Object.keys(acquired).length)target.acquired47=acquired;
  }
  function careerOK47(s){
    if(s.acquired47!==undefined&&(!s.acquired47||typeof s.acquired47!=="object"||Array.isArray(s.acquired47)||
      !Object.entries(s.acquired47).every(([id,b])=>String(+id)===id&&known(s,+id)&&b&&typeof b.lead==="boolean"&&(b.trained===undefined||typeof b.trained==="boolean")&&
      [b.tenure,b.shifts,b.nights,b.missions,b.xp].every(n=>Number.isSafeInteger(n)&&n>=0&&n<=100000000)&&
      b.nights<=b.shifts&&b.shifts<=b.tenure&&Array.isArray(b.skills)&&b.skills.length===3&&
      b.skills.every(v=>Number.isInteger(v)&&v>=0&&v<=100)&&Array.isArray(b.courses)&&
      new Set(b.courses).size===b.courses.length&&b.courses.every(c=>[0,1,2].includes(c)))))return false;
    if(s.hr47===undefined)return true;
    if(!Array.isArray(s.hr47)||s.hr47.length>s.energy.length*40)return false;
    const once=new Set(),review=new Map(),count=new Map();
    for(const x of s.hr47){
      if(!x||!Number.isInteger(x.i)||!known(s,x.i)||!Number.isInteger(x.d)||x.d<0||x.d>s.day||
        x.d<s.joined[x.i]||!["review","lead","stage","sick"].includes(x.kind))return false;
      const {d,i,kind,skill}=x;
      if(kind==="stage"){
        if(![0,1,2].includes(skill)||s.acquired47?.[i]?.courses.includes(skill)||!(s.history[d]?.course||s.course).includes(i)||once.has(i+"@"+d))return false;
        once.add(i+"@"+d);
      }else if(kind==="review"?![0,1,2].includes(skill):skill!==undefined)return false;
      if(kind==="review"){
        if(d-(review.get(i)??-4)<4||(count.get(d)||0)>=2)return false;
        review.set(i,d);count.set(d,(count.get(d)||0)+1);
      }
      if(kind==="lead"&&(!review.has(i)||s.acquired47?.[i]?.lead))return false;
      const key=i+":"+kind+":"+(kind==="stage"?skill:kind==="lead"?"":d);
      if(once.has(key))return false;
      once.add(key);
    }
    return true;
  }
  function train(s,i){
    if(s.finish||s.desk?.active||!s.staff.includes(i)||s.trained.includes(i)||s.plan[s.day].includes(i)||status(s,s.day,s,i)||!s.freeBudget&&s.cash<training)return false;
    s.course.push(i);s.spent+=training;s.cash-=training;return true;
  }
  function forecast(s,d){
    const rules=settings(s,d),keys=slots(s,d),row=s.plan[d],missing=[],loss=[0,0];
    const payroll=s.history[d]?.payroll??s.staff.reduce((n,i)=>n+(!employed(s,i,d)?0:wage(s,i)),0);
    let premiums=0,temp=0,overtime=0,extraHours=0;
    for(const k of keys){
      if(row[k]===EMPTY){missing.push(k);loss[grade(k,s,d)===2?1:0]+=idAt(settings(s,d),k)===0?14:8;}
      else if(row[k]===TEMP)temp+=fees[grade(k,s,d)];
      else {
        if(k%2)premiums+=25;
        const i=row[k],h=shift(s,d,k).hours;
        extraHours+=Math.min(h,Math.max(0,hoursBefore(s,i,d)+h-target(s,i,rules)));
      }
    }
    const agreement=sale48(s,d,keys);
    const ordinary=keys.length-Number(agreement?.slot>=0);
    const income=(s.legacy?1630:2290)+(ordinary-8)*135+(agreement?agreement.rate+agreement.bill:0),penalty=missing.length*190;
    overtime=extraHours*rules.rate;
    const net=income-penalty-payroll-premiums-temp-150-overtime;
    return {income,penalty,payroll,premiums,temp,overtime,extraHours,net,missing,loss,count:keys.length,hits:keys.length-missing.length,...(agreement?{sale48:agreement}:{})};
  }
  function advance(s){
    if(s.desk?.commercial48&&!s.desk.deal48)return false;
    if(s.finish||s.desk?.transit!=null||(!s.desk?.active&&(badgeDue(s)||videoDue(s)))||s.desk?.active&&(dossier(s)||nextCheckpoint(s)))return false;
    initDesk(s);
    const d=s.day,row=s.plan[d],f=outcome(s),t=s.desk;
    s.cash+=f.net;s.ratings=f.ratings.slice();t.client=f.client;
    Object.assign(s,next(s,d,s,row));
    const rested=new Set(f.pauses.map(p=>p.i));
    s.energy=s.energy.map((v,i)=>Math.min(100,v-loadOf(s,i)+(rested.has(i)?restGain:0)));
    delete t.reserve44;delete t.pauses;delete t.breakDraft;
    delete t.sheets;delete t.rollDraft;
    delete t.located;delete t.firstCall;delete t.first46;
    t.active=false;t.records=[];t.carry=f.carry;t.pending=f.pending;t.note="";
    row.forEach(i=>{if(i>=0)s.worked[i]++;});
    s.trained.push(...s.course.filter(i=>!specialtyCourse(s,i,d)));
    s.history.push({...f,rules:settings(s,d),course:s.course.slice(),spent:s.spent,cash:s.cash,ratings:s.ratings.slice()});
    delete t.deal48;
    s.course=[];s.spent=0;
    if(!s.freeBudget&&s.cash<0)s.finish="Budget épuisé";
    else if(s.ratings.includes(0)||t.client===0)s.finish="Contrat interrompu";
    else if(d===lastDay(s))s.finish=s.ratings.every(v=>v>=75)&&t.client>=70&&(!f.audit48||f.audit48.score>=3)?"Contrat renouvelé":"Contrat non renouvelé";
    // Les affectations des jours suivants ont déjà été converties à la validation.
    // Ne pas les déplacer une seconde fois lors de la clôture du service.
    const transition=s.pendingRules;
    if(transition)s.rules=transition;
    delete s.pendingRules;
    delete s.pendingFrom;
    if(s.pendingDepartures){
      recordDepartures(s,s.pendingDepartures,d+1);
      delete s.pendingDepartures;
    }
    if(!s.finish){
      s.day++;
      const removed=reconcile(s);
      if(!transition)s.history[d].removed=removed;
    }
    return f;
  }
  function valid(s){
    const ints=(a,max)=>Array.isArray(a)&&a.every(n=>Number.isInteger(n)&&n>=0&&n<=max);
    const ids=a=>ints(a,s.energy.length-1)&&new Set(a).size===a.length;
    if(!s||!Array.isArray(s.calendar)||!Array.isArray(s.energy)||!Array.isArray(s.worked))return false;
    const size=s.month?lengthOf(s.month):days;
    if(!size||s.calendar.length!==size||s.calendar.some(c=>!c||typeof c!=="object"))return false;
    if(!s.month)restoreMonth(s);
    initRules(s);
    if(s.freeBudget!==undefined&&typeof s.freeBudget!=="boolean")return false;
    if(!ids(s.staff))return false;
    if(s.weekStart!==undefined&&(!ints(s.weekStart,168)||s.weekStart.length>s.energy.length))return false;
    const out=s.departures===undefined?[]:s.departures;
    if(!Array.isArray(out)||!out.every(r=>r&&ints([r.day],s.day+Number(!!s.finish&&s.day<size-1))&&ints([r.limit],240)&&r.limit>=24))return false;
    if(s.excluded!==undefined&&!exclusionsOK(s.excluded))return false;
    if(s.pendingDepartures!==undefined&&(!s.desk?.active||s.day>=size-1||!ids(s.pendingDepartures)||
      !s.pendingDepartures.every(i=>s.staff.includes(i))))return false;
    const roster=s.staff.concat(out.map(r=>r.i),s.excluded||[]);
    if(!ids(roster)||roster.length<14||s.energy.length!==roster.reduce((n,i)=>Math.max(n,i+1),names.length))return false;
    if(s.employmentGaps!==undefined&&(!Array.isArray(s.employmentGaps)||!s.employmentGaps.every((r,n,a)=>r&&roster.includes(r.i)&&known(s,r.i)&&Number.isInteger(r.from)&&Number.isInteger(r.to)&&r.from>=s.joined?.[r.i]&&r.from<r.to&&r.to<=Math.min(size-1,s.day+Number(!!s.desk?.active||!!s.finish&&s.day<size-1))&&r.to<=(departed(s,r.i)?.day??Infinity)&&!a.slice(0,n).some(q=>q.i===r.i&&q.from<r.to&&r.from<q.to))))return false;
    if(s.profiles!==undefined&&(!s.profiles||typeof s.profiles!=="object"||Array.isArray(s.profiles)||!Object.entries(s.profiles).every(([key,p])=>{const i=Number(key);return String(i)===key&&roster.includes(i)&&known(s,i)&&profileOK(p)&&rankOf(i)===p.grade&&p.quota===s.quotas?.[i];})))return false;
    if(s.agentPrefs!==undefined&&(!s.agentPrefs||typeof s.agentPrefs!=="object"||Array.isArray(s.agentPrefs)||!Object.entries(s.agentPrefs).every(([key,versions])=>{
      const i=Number(key);return String(i)===key&&(known(s,i)||s.excluded?.includes(i))&&Array.isArray(versions)&&versions.length>0&&versions.every((v,n)=>v&&Number.isInteger(v.from)&&v.from>=s.joined[i]&&v.from<=lastDay(s)&&(!n||v.from>versions[n-1].from)&&prefsOK(v.prefs));
    })))return false;
    if(s.pendingFrom!==undefined&&(!s.pendingRules||s.pendingFrom!==s.day+1))return false;
    if(s.pendingRules!==undefined&&(!s.desk?.active||s.day>=size-1||!rulesOK(s.pendingRules)))return false;
    if(!rulesOK(s.rules)||!Array.isArray(s.quotas)||s.quotas.length!==s.energy.length||!s.quotas.every(v=>[50,75,100].includes(v)))return false;
    if(!ints(s.joined,size-1)||s.joined.length!==s.energy.length||out.some(r=>r.day<s.joined[r.i]))return false;
    if(!ints([s.day],size-1)||typeof s.finish!=="string"||!Number.isSafeInteger(s.cash)||!ints([s.spent],Number.MAX_SAFE_INTEGER)
      ||!ids(s.night)||!ids(s.course)||!ids(s.trained)||s.course.some(i=>!s.staff.includes(i))
      ||!ints(s.ratings,100)||s.ratings.length!==2||!ints(s.energy,100)
      ||!ints(s.worked,size)||s.worked.length!==s.energy.length||!Array.isArray(s.history)||s.history.length!==s.day+Number(!!s.finish)
      ||!s.history.every(f=>f&&(!f.rules||rulesOK(f.rules))&&(f.overtime==null||Number.isInteger(f.overtime))&&(!f.course||ids(f.course))&&ints([f.hits,f.count],width(f.rules||defaults(s)))&&Number.isInteger(f.net)&&Number.isInteger(f.cash)&&ints(f.missing,width(f.rules||defaults(s))-1)&&ints(f.ratings,100))
      ||!Array.isArray(s.calendar)||s.calendar.length!==size||!s.calendar.every(c=>c&&ints([c.event],events.length-1)&&ids(c.absent)&&ids(c.rest)&&ids(c.leave)&&ids([...c.absent,...c.rest,...c.leave]))
      ||!Array.isArray(s.plan)||s.plan.length!==size)return false;
    if(!careerOK47(s)||!commercialOK48(s))return false;
    let a=view(s,s.day);
    const plansOK=s.plan.every((row,d)=>{
      if(!Array.isArray(row)||row.length!==width(settings(s,d))||!ids(row.filter(i=>i>=0))||!row.every((i,k)=>i===EMPTY||
        (need(s,d,k)&&(i===TEMP||employed(s,i,d)&&compatible(i,k,s,d)&&availableShift(i,k,s,d)&&(d<s.day||s.finish||!status(s,d,a,i,k))))))return false;
      if(d>=s.day&&!s.finish)a=next(s,d,a,row);
      return true;
    });
    if(!plansOK||!deskValid(s)||!loansOK(s)||!tasksOK49(s))return false;
    // Les sauvegardes antérieures gardaient les anciennes lignes jusqu'à la
    // relève. Les convertir une seule fois après avoir vérifié leur cohérence.
    if(s.pendingRules&&s.pendingFrom===undefined)scheduleRules(s,s.pendingRules);
    return true;
  }
  return {tasks49,deadline49,addTask49,finishTask49,deferTask49,skip49,nextWeekCarry,commercial48,sign48,period48,offers48,request48,career47,carryCareers47,careerAct47,careerBlock47,skills47,specialty47,stageFee47,raise47,isIncident,incidentPair,prioritizeIncident,incidentDay,internalBreaks,reserveRoster,reserveSuggestion,setReserve,inReserve,condition,internalRelief,delayCrew,order,responses,coverEffort,reserveState,locate,site,sitePath,travel,along,fireAreas,isSSI,timeNow,targetTime,beginTransit,tick,paidLeaveOK,paidLeave,date,holiday,holidays,holidayMode,holidayLabel,cycleOK,cycleDay,serviceOf,serviceMatches,serviceReport,inactiveAgents,reactivate,completeWithHiring,serviceDays,serviceDayLabel,autoDistribute,defaultPrefs,prefsOK,agentPrefs,updateAgentPrefs,postCode,postLegend,addAgent,canAdd,profileOK,availableShift,gapReport,initialStaff,leaving,hasShift,timeProblem,settings,span,jobId,indexOfId,idAt,eventJob,newJob,scheduleRules,renamePosts,nameLimit,cleanName,nameError,jobName,postName,removalPreview,nameOf,rankOf,candidates,staffingPlan,prepare,stride,maxCrew,jobIndex,counts,defaults,rulesOK,configure,loadReport,balance,hiringPreview,target,wage,shift,totals,mark,block,place,buildMonth,lengthOf,weekday,restoreMonth,cases,initDesk,pickCall,dispatchPair,video,videoDue,videoWall,observation,trades,access,visitRegister,badgeNumber,badgeDue,exitTime,faults,technical,maintenanceState,verifyTime,sceneFor,followups,prioritize,equipment,deskTime,borrowers,lend,returnLoan,isRadio,radioState,pauseLength,reliefFee,restGain,fixedSlot,breakWindow,breakCost,reliefOptions,pauseProblem,nextCheckpoint,nextBreak,suggestBreaks,breakPreview,confirmBreaks,moveBreak,nextRoll,rollCall,rollPreview,confirmRoll,standby,rollCosts,dossier,describe,serviceMinute,clockAt,schedule:scheduleWithChoices,fieldCrew,callbackCrew,mobile,proposal,launch,decide,outcome,names,roles,grades,salary,fees,hiring,training,posts,sector,events,EMPTY,TEMP,days,grade,compatible,need,slots,price,lastDay,create,status,view,assign,swap,fill,hire,train,forecast,advance,valid};
})();
if(typeof module!=="undefined")module.exports=Direction;


