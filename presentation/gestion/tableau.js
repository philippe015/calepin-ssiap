"use strict";
(()=>{
  const Q=Direction, $=id=>document.getElementById(id);
  const icons={
    bell:"M5 10a7 7 0 0 1 14 0v4l2 3H3l2-3v-4M10 20q2 3 4 0M12 2V1",
    film:"M7 4v16l13-8z",
    monitor:"M3 4h18v13H3zM12 17v4m-5 0h10M3 10h18M12 4v13",
    zoom:"M15 15l6 6M10 3a7 7 0 1 0 0 14a7 7 0 1 0 0-14M7 10h6M10 7v6",
    disk:"M4 3h12l5 5v13H3V3h1 M8 3v6h8V3 M7 21v-8h10v8",
    download:"M12 3v12m-5-5 5 5 5-5M4 15v6h16v-6",
    folder:"M3 19V5h6l2 3h10v3M3 19l3-8h16l-3 8H3",
    pencil:"M4 16 16.5 3.5a2.83 2.83 0 0 1 4 4L8 20l-5 1 1-5Zm10-10 4 4",
    radio:"M10 12a2 2 0 1 1 4 0 2 2 0 1 1-4 0M7 7q-4 5 0 10M17 7q4 5 0 10M4 4q-7 8 0 16M20 4q7 8 0 16",
    client:"M12 2l3 6 7 1-5 5 1 7-6-3-6 3 1-7-5-5 7-1z",
    calendar:"M4 5h16v16H4zM8 3v4m8-4v4M4 10h16M8 14h2m4 0h2m-8 3h2",
    team:"M15 8a4 4 0 1 1-8 0 4 4 0 1 1 8 0ZM3 21v-1a8 6 0 0 1 16 0v1M18 5q6 4 0 8m2 3q3 1 3 6",
    plus:"M4 20v-1a6 5 0 0 1 12 0v1M14 8a4 4 0 1 1-8 0 4 4 0 1 1 8 0Zm5 1v6m-3-3h6",
    chart:"M4 3v17h17M9 16v-5m5 5V5m5 11V8",
    map:"M3 5l6-2 6 2 6-2v16l-6 2-6-2-6 2zM9 3v16m6 2V5",
    help:"M22 12a10 10 0 1 1-20 0 10 10 0 1 1 20 0M9 9a3 3 0 1 1 4.5 2.6Q12 12 12 14m0 3h.01",
    reset:"M3 4v6h6M3 10a9 9 0 1 1 2 8",right:"M4 12h16m-7-7 7 7-7 7",
    sun:"M17 12a5 5 0 1 1-10 0 5 5 0 1 1 10 0M12 2v2m0 16v2M2 12h2m16 0h2M5 5l1 1m12 12 1 1M5 19l1-1M18 6l1-1",
    moon:"M21 13A9 9 0 0 1 11 3a9 9 0 1 0 10 10Z",
    down:"M6 9l6 6 6-6", cross:"M6 6l12 12M6 18 18 6",check:"M4 12l5 5L20 6",
    auto:"M5 21 19 7l-3-3L2 18zM12 8l3 3M5 3v6M2 6h6m11 7v6m-3-3h6",
    fire:"M12 2c1 6-7 8-7 13a7 7 0 1 0 14 0c0-3-1-6-3-8l-1 4q1-5-3-9Z",
    shield:"M12 2 3 6v5q1 8 9 11 8-3 9-11V6Z M8 12l3 3 5-6",add:"M4 12h16M12 4v16",
    wallet:"M20 8V5L5 5Q2 5 2 8v10q0 2 3 2h16V8H4m17 4h-5a2 2 0 1 0 0 4h5"
  };
  const icon=n=>'<svg viewBox="0 0 24 24" aria-hidden="true"><path d="'+icons[n]+'"/></svg>';
  document.querySelectorAll("[data-icon]").forEach(el=>el.outerHTML=icon(el.dataset.icon));
  const key="calepin.direction.v1",money=n=>(n||0).toLocaleString("fr-FR")+" €",signed=n=>(n>0?"+":"")+money(n);
  const colour=n=>n<0?"red":"green";
  const rawName=i=>Q.nameOf(i,setup?null:s);
  const agentName=i=>htmlText(rawName(i));
  const first=i=>htmlText(rawName(i).split(" ")[0]);
  const currentPrefs=i=>setup?(draftAgentPrefs[i]||Q.defaultPrefs(Q.rankOf(i))):Q.agentPrefs(s,i,Math.max(s.joined[i]??0,s.day+Number(!!s.desk.active&&!s.finish)));
  const qualification=i=>currentPrefs(i).qualifications.map(g=>Q.roles[g]).join(" + ");
  const prefsSummary=p=>availability(p)+" · "+({both:"Semaine et week-end",weekday:"Sans week-end",weekend:"Week-end uniquement"}[p.weekend])+(p.hours==="0618"?" · 06 h–18 h":"")+(p.cycle?" · Cycle "+p.cycle.pattern.length+" j":"");
  const availability=p=>({day:"Jour uniquement",night:"Nuit uniquement",both:"Jour et nuit"}[p.availability]);
  const period=k=>k%2?"Nuit":"Jour";
  // Le CSV reçoit le texte original. Les fragments HTML et leurs attributs sont échappés.
  const htmlText=value=>value.replaceAll("&","&amp;").replaceAll("<","&lt;").replaceAll(">","&gt;").replaceAll('"',"&quot;").replaceAll("'","&#39;");
  function postText(k,n=s.day){
    const rules=Q.settings(s,n),rank=Math.floor(k/Q.span(rules));
    return Q.jobName(rules,Q.jobIndex(k,rules))+(rank?" n°"+(rank+1):"");
  }
  const post=(k,n)=>htmlText(postText(k,n));
  function locationName(place,n){
    const j=Q.indexOfId(Q.settings(s,n),Q.posts.indexOf(place));
    return j<0?htmlText(place):post(j*2,n);
  }
  const role=r=>'<span class="role r'+r+'">'+Q.roles[r]+'</span>';
  const badge=i=>'<span class="avatar a'+i%6+'">'+htmlText(rawName(i).split(" ").slice(0,2).map(p=>p[0]).join(""))+'</span>';
  const meter=n=>'<span class="meter"><i style="width:'+n+'%"></i></span>';
  function currentMonth(){
    const t=new Date();
    return t.getFullYear()+"-"+String(t.getMonth()+1).padStart(2,"0");
  }
  const shortDays=["Lu","Ma","Me","Je","Ve","Sa","Di"];
  const labels={"·":"Libre",R:"Repos",C:"Congé",CP:"Congés payés",A:"Absence",F:"Formation","–":"Hors effectif",J:"Jour",N:"Nuit"};
  const monthDate=n=>new Date(s.month+"-01T12:00:00Z").getTime()+n*86400000;
  const formatDate=(n,options)=>new Date(monthDate(n)).toLocaleDateString("fr-FR",{...options,timeZone:"UTC"});
  const dateLabels=new Map();
  function fullDate(n){
    const key=s.month+"-"+n;
    if(!dateLabels.has(key))dateLabels.set(key,formatDate(n,{weekday:"long",day:"numeric",month:"long"}));
    return dateLabels.get(key);
  }
  const monthName=()=>formatDate(0,{month:"long",year:"numeric"});
  const editable=n=>!s.finish&&!s.desk.active&&n>=s.day;
  const staffOrder=()=>s.staff.slice().sort((i,j)=>Q.rankOf(i)-Q.rankOf(j)||i-j);
  let excluded=[],draftRecruits=[],inactiveRecruits=[],draftAgentPrefs={},underTarget=false,group=-1,service="all",scrollX=0,scrollY=0;
  function assignment(n,i,raw=false){
    const k=s.plan[n].indexOf(i);
    return k<0?labels[Q.mark(s,n,i)]:Q.postCode(s,n,k)+" · "+period(k)+" · "+(raw?postText(k,n):post(k,n))+" · "+times(n,k)+" · "+Q.roles[Q.grade(k,s,n)];
  }
  const serviceNames={all:"Tous les services",surete:"Sûreté · APS",ssiap:"Sécurité incendie · SSIAP"};
  const visibleService=(d,k)=>Q.serviceMatches(s,d,k,service);
  const relevantAgent=i=>service==="all"||s.plan.some((row,d)=>{const k=row.indexOf(i);return k>=0&&visibleService(d,k);})||currentPrefs(i).qualifications.some(g=>service==="surete"?g===2:g!==2);
  function monthlyLegend(){
    const active=new Set(s.plan.flatMap((row,d)=>Q.slots(s,d).filter(k=>visibleService(d,k)).map(k=>Q.postCode(s,d,k))));
    const entries=Q.postLegend(s).filter(e=>service==="all"||active.has(e.code));
    const one=({code,period,segments})=>'<li><b class="m'+(period?"N":"J")+'">'+code+'</b><div>'+
      segments.map(({name,start,end,schedule,festive,from,to})=>'<div><strong>'+htmlText(name)+'</strong><small>'+hh(start)+' – '+hh(end)+' · '+Q.serviceDayLabel(schedule)+' · '+Q.holidayLabel(festive)+(from===0&&to===Q.lastDay(s)?"":" · "+(from===to?"le "+(from+1):"du "+(from+1)+" au "+(to+1)))+'</small></div>').join("")+'</div></li>';
    return '<section class="postLegend" aria-label="Légende des postes"><h3>Légende des codes du planning</h3><p>J = jour · N = nuit · le numéro identifie le poste.</p><div class="postLegendGroups">'+
      [0,1].map(period=>{const list=entries.filter(x=>x.period===period);return list.length?'<div><h4>'+icon(period?"moon":"sun")+(period?"Postes de nuit":"Postes de jour")+'</h4><ul>'+list.map(one).join("")+'</ul></div>':"";}).join("")+'</div><div class="monthLegend"><b class="mR">R</b> Repos <b class="mC">C</b> Congé <b class="mCP">CP</b> Congés payés <b class="mA">A</b> Absence <b class="mF">F</b> Formation <b>·</b> Libre <b>–</b> Hors effectif</div></section>';
  }
  function monthNavigation(){
    const prev=NavigationMois.shiftMonth(s.month,-1),next=NavigationMois.shiftMonth(s.month,1);
    return '<div class="monthNavigator" aria-label="Changer le mois du planning"><button data-month-step="-1" '+(prev?"":"disabled")+' aria-label="Mois précédent">‹ <span>Précédent</span></button><label for="planningMonth">Mois du planning<input id="planningMonth" type="month" min="2000-01" max="2099-12" value="'+s.month+'"></label><button id="openPlanningMonth">Ouvrir</button><button data-month-step="1" '+(next?"":"disabled")+' aria-label="Mois suivant"><span>Suivant</span> ›</button><small>Chaque mois est sauvegardé séparément.</small></div>';
  }
  function switchPlanningMonth(month){
    if(setup||!Q.lengthOf(month))return toast("Choisissez un mois valide entre 2000 et 2099.");
    if(month===s.month)return;
    let result;
    try{result=NavigationMois.switchTo(localStorage,Q,Paie,s,month);}
    catch(error){toast("Changement de mois impossible · "+error.message);return;}
    s=result.game;Q.initDesk(s);hasGame=true;tab="month";d=s.day;undo=null;underTarget=false;filter=group=-1;quota=100;returnTab="month";
    const matrix=$("matrix");if(matrix){matrix.scrollLeft=0;matrix.scrollTop=0;}scrollX=scrollY=0;
    window.history.replaceState(null,"",location.pathname+location.search+"#planning");
    draw();window.scrollTo(0,0);
    toast(result.created?"Nouveau planning créé · "+monthName()+" · paramètres repris de "+result.source:"Planning sauvegardé chargé · "+monthName());
  }
  function month(){
    const readonly=!editable(s.day);
    const serviceData=Q.serviceReport(s,service),coverage=serviceData.days;
    const vacancies=coverage.reduce((a,f,n)=>a+(n<s.day||s.finish?0:f.missing.length),0);
    const filled=coverage.reduce((a,f)=>a+f.hits,0),all=coverage.reduce((a,f)=>a+f.count,0);
    const firstGap=coverage.findIndex((f,n)=>n>=s.day&&f.missing.length);
    const cls=n=>Paie.dayClass(s.month,n)+" "+(Q.weekday(s.month,n)>=5?"weekend ":"")+(n===s.day?"today ":"")+(n<s.history.length?"past":"");
    const headers=s.plan.map((row,n)=>'<th scope="col" class="'+cls(n)+'"><button data-date="'+n+'" title="'+htmlText(dateLabel(s,n))+'" aria-label="'+htmlText(dateLabel(s,n))+'"><small>'+shortDays[Q.weekday(s.month,n)]+'</small>'+(n+1)+(Paie.holiday(s.month,n)?' ★':'')+'</button></th>').join("");
    const gaps=coverage.map((f,n)=>'<td class="'+cls(n)+'"><button data-date="'+n+'" class="'+(f.missing.length?"gap":"green")+'" title="'+f.missing.map(k=>Q.postCode(s,n,k)).join(", ")+'" aria-label="'+fullDate(n)+' · '+f.missing.length+' postes vacants">'+(f.missing.length?f.missing.length:icon("check"))+'</button></td>').join("");
    const rows=staffOrder().filter(i=>relevantAgent(i)&&(group<0||currentPrefs(i).qualifications.includes(group))).map(i=>{
      const t=Q.totals(s,i),shown=serviceData.people[i]||0;
      return '<tr><th scope="row"><button data-stats="'+i+'" title="'+agentName(i)+'"><span class="screenName">'+first(i)+'<small>'+qualification(i)+'</small></span><span class="printName">'+agentName(i)+'<small>'+qualification(i)+'</small></span><b class="'+(t.extra?"gold":"")+'">'+(service==='all'?t.hours:shown)+' h<small>'+(service!=='all'?'Total '+t.hours+' h':t.extra?"+"+t.extra+" h":t.night+" N")+'</small></b></button></th>'+
        s.plan.map((row,n)=>{
          const code=Q.mark(s,n,i),k=row.indexOf(i),other=k>=0&&!visibleService(n,k),display=other?"↔":k>=0?Q.postCode(s,n,k):code,title=agentName(i)+" · "+fullDate(n)+" · "+(other?"Autre service · ":"")+assignment(n,i);
          return '<td class="'+cls(n)+'"><button class="mark '+(other?'mOther':'m'+code)+'" data-cell="'+i+'-'+n+'" title="'+title+'" aria-label="'+title+'">'+display+'</button></td>';
        }).join("")+'</tr>';
    }).join("");
    return '<div class="panel monthly">'+monthNavigation()+'<div class="serviceTabs" role="group" aria-label="Planning par service">'+Object.entries(serviceNames).map(([v,label])=>'<button data-service="'+v+'" aria-pressed="'+(service===v)+'">'+label+'</button>').join("")+'</div><div class="monthTop"><h2>'+icon("calendar")+' '+monthName()+' · '+serviceNames[service]+'</h2><div class="mActions">'+
      (readonly?(undo&&!undo.removal?'<button id="undo">Annuler</button>':'<small>Consultation</small>'):(undo&&!undo.removal?'<button id="undo">Annuler</button>':'')+'<button id="complete" '+(vacancies?"":"disabled")+'>'+icon("auto")+'Compléter le mois</button><button id="clearMonth">Vider</button>')+
      (!s.finish&&(!s.desk.active||s.day<Q.lastDay(s))?'<button id="completeHire" class="primary">'+icon("add")+'Compléter avec embauches</button><button class="primary" data-auto-distribute>'+icon("auto")+'Répartition automatique</button>':"")+'<button id="csv">CSV</button><button id="printMonth">Imprimer / PDF</button></div></div>'+
      loadBar()+'<div class="serviceTotals"><b>'+h(serviceData.hours)+' agents</b><span>'+h(serviceData.requiredHours)+' demandées</span><span>'+h(serviceData.reliefHours)+' renforts</span>'+(service!=="all"?'<small>↔ Affectation dans l’autre service. Les outils de répartition s’appliquent à l’équipe commune.</small>':'')+'</div><div class="monthFilters"><div class="filters">'+["Tous",...Q.roles].map((r,i)=>'<button data-group="'+(i-1)+'" aria-pressed="'+(group===i-1)+'">'+r+'</button>').join("")+'</div>'+
      '<div class="coverage"><b>'+filled+' / '+all+' postes</b>'+(vacancies?'<button class="gap" data-date="'+firstGap+'">'+vacancies+' à pourvoir</button>':'<b class="green">'+(s.finish?"Bilan":"Complet")+'</b>')+'</div></div>'+

      '<div class="mTools"><button data-jump="-7" aria-label="Reculer de sept colonnes">‹ 7 j</button><button id="jumpNow">Jour '+(s.day+1)+'</button><button data-jump="7" aria-label="Avancer de sept colonnes">7 j ›</button><span>Dimanche bleu · férié orange ★ · Touchez une date pour les postes.</span></div>'+
      '<div id="matrix" tabindex="0" aria-label="Planning mensuel défilant"><table class="monthGrid"><thead><tr><th scope="col">Agent · Heures</th>'+headers+'</tr><tr><th scope="row">À pourvoir</th>'+gaps+'</tr><tr><th scope="row">Heures agents</th>'+coverage.map((r,n)=>'<td class="'+cls(n)+'">'+r.hours+'</td>').join("")+'</tr></thead><tbody>'+rows+'</tbody></table></div>'+
      monthlyLegend()+'<div class="monthBottom"><span>'+(readonly?"Planning en consultation.":'Touchez une case pour la modifier ou un prénom pour consulter le détail des heures.')+' Les heures en orange dépassent la cible. Chaque nuit est comptée à la date de départ.'+(s.legacy?' Partie historique de 30 jours rattachée à novembre 2026.':'')+'</span>'+
      '<button id="backPC">'+(s.finish?"Bilan":"PC site")+' '+icon("right")+'</button></div></div>';
  }
  const payNote='<p class="payNote">Estimation brute au minimum conventionnel 2026 (IDCC 1351, 151,67 h). Nuit 21 h–6 h : +10 % et repos compensateur 1 % ; dimanche : +10 % ; férié travaillé : indemnité estimée +100 % (hors choix de repos). Les majorations se calculent sur les heures civiles, cumulées sur la même base. France métropolitaine hors particularités locales. Hors heures supplémentaires, primes, cotisations, ajustements au SMIC et règles individuelles. Les vacations sont comptabilisées au mois de départ. Grille 2026 indicative pour les autres années. Simulation distincte du budget fictif du jeu.</p>';
  const dateLabel=(g,n)=>Paie.date(g.month,n).toLocaleDateString("fr-FR",{weekday:"long",day:"numeric",month:"long",timeZone:"UTC"})+(Paie.holiday(g.month,n)?" · "+Paie.holiday(g.month,n):"");
  const monthLabel=g=>Paie.date(g.month,0).toLocaleDateString("fr-FR",{month:"long",year:"numeric",timeZone:"UTC"});
  const h=n=>n.toLocaleString("fr-FR",{maximumFractionDigits:2})+" h";
  const payRows=(g)=>Paie.roster(g).map(i=>({i,name:Q.nameOf(i,g),...Paie.report(Q,g,i)}));
  function payTable(rows){
    const t=Paie.total(rows),e=Paie.euros;
    const row=r=>'<tr><td>'+htmlText(r.name)+'</td><td>'+htmlText(r.coefficient||"—")+'</td><td>'+h(r.hours)+'</td><td>'+e(r.base)+'</td><td>'+h(r.night)+'<br>'+e(r.nightPay)+'</td><td>'+h(r.sunday)+'<br>'+e(r.sundayPay)+'</td><td>'+h(r.festive)+'<br>'+e(r.holidayPay)+'</td><td>'+h(r.nightRest)+'</td><td><b>'+e(r.gross)+'</b></td></tr>';
    return '<div class="payScroll"><table class="payTable"><thead><tr><th>Agent</th><th>Coefficient</th><th>Heures</th><th>Base brute</th><th>Nuit +10 %</th><th>Dim. +10 %</th><th>Férié +100 %</th><th>Repos nuit</th><th>Brut estimé</th></tr></thead><tbody>'+rows.map(row).join("")+row({...t,name:"Total"})+'</tbody></table></div>';
  }
  function planningTemplate(){
    if(!setup)return s;
    const rules=readRules(),month=$("newMonth").value;
    if(!Q.rulesOK(rules)||!Q.lengthOf(month))return null;
    return Q.prepare(seed,month,rules);
  }
  function downloadCSV(filename,rows){
    const quote=v=>'"'+String(v??"").replaceAll('"','""')+'"';
    const txt=rows.map(r=>r.map(quote).join(";")).join("\r\n");
    const a=document.createElement("a");a.href=URL.createObjectURL(new Blob(["\ufeff"+txt],{type:"text/csv;charset=utf-8"}));a.download=filename;a.click();setTimeout(()=>URL.revokeObjectURL(a.href),3000);
  }
  const payrollColumns=["Coefficient","Heures","Base brute EUR","Heures nuit","Prime nuit EUR","Heures dimanche","Prime dimanche EUR","Heures fériées","Prime férié EUR","Repos nuit h","Brut estimé EUR"];
  const payrollValues=r=>[r.coefficient,r.hours,r.base,r.night,r.nightPay,r.sunday,r.sundayPay,r.festive,r.holidayPay,r.nightRest,r.gross];
  const safeCSVName=n=>/^\s*[=+@-]/.test(n)?"'"+n:n;
  function showPayroll(){
    const g=planningTemplate();
    if(!g)return toast("Vérifiez les réglages du planning.");
    const rows=payRows(g);
    show("Salaires et majorations · "+monthLabel(g),payTable(rows)+payNote+'<button id="payDownload">Exporter les salaires CSV</button>');
    $("payDownload").onclick=()=>downloadCSV("Salaires-"+g.month+".csv",[["Agent",...payrollColumns],...rows.map(r=>[safeCSVName(r.name),...payrollValues(r)])]);
  }
  const annualKey=key+".annual";
  let annualMonths=[];
  const annualAgent=(g,i,mode)=>mode==="all"||g.plan.some((row,d)=>{const k=row.indexOf(i);return k>=0&&Q.serviceMatches(g,d,k,mode);})||Q.agentPrefs(g,i,Q.lastDay(g)).qualifications.some(x=>mode==="surete"?x===2:x!==2);
  function annualGrid(g,mode="all"){
    const heads=g.plan.map((_,d)=>'<th class="'+Paie.dayClass(g.month,d)+'" title="'+htmlText(dateLabel(g,d))+'"><small>'+shortDays[Q.weekday(g.month,d)]+'</small><br>'+(d+1)+(Paie.holiday(g.month,d)?' ★':'')+'</th>').join("");
    const body=Paie.roster(g).filter(i=>annualAgent(g,i,mode)).map(i=>'<tr><th>'+htmlText(Q.nameOf(i,g))+'</th>'+g.plan.map((row,d)=>{
      const k=row.indexOf(i),code=Q.mark(g,d,i),other=k>=0&&!Q.serviceMatches(g,d,k,mode);
      return '<td class="'+Paie.dayClass(g.month,d)+'"><span class="'+(other?"mOther":"m"+code)+'">'+(other?"↔":k<0?code:Q.postCode(g,d,k))+'</span></td>';
    }).join("")+'</tr>').join("");
    const gaps=g.plan.map((row,d)=>'<td class="'+Paie.dayClass(g.month,d)+'">'+Q.slots(g,d).filter(k=>row[k]===Q.EMPTY&&Q.serviceMatches(g,d,k,mode)).length+'</td>').join("");
    const codes=new Set(g.plan.flatMap((row,d)=>Q.slots(g,d).filter(k=>Q.serviceMatches(g,d,k,mode)).map(k=>Q.postCode(g,d,k))));
    return '<div class="payScroll"><table class="monthGrid annualGrid"><thead><tr><th>Agent</th>'+heads+'</tr><tr><th>À pourvoir</th>'+gaps+'</tr></thead><tbody>'+body+'</tbody></table></div><p>Dimanche en bleu · jour férié en orange ★ · R repos · A absence · C congé · CP congés payés · F formation · · libre · – hors effectif.</p><details><summary>Légende des postes</summary>'+Q.postLegend(g).filter(x=>mode==="all"||codes.has(x.code)).map(x=>'<p><b>'+x.code+'</b> · '+x.segments.map(t=>htmlText(t.name)+' · '+hh(t.start)+' – '+hh(t.end)+' · '+Q.serviceDayLabel(t.schedule)+' · '+Q.holidayLabel(t.festive)).join(" / ")+'</p>').join("")+'</details>';
  }
  function mergePreparedMonths(months){
    return months.map(g=>{
      if(!setup&&s.month===g.month)return JSON.parse(JSON.stringify(s));
      try{return NavigationMois.get(localStorage,Q,g.month)||g;}catch{return g;}
    });
  }
  function annualDetails(){
    if(!annualMonths.length)return;
    const g=annualMonths[+$("annualMonth").value],mode=$("annualService").value,reports=annualMonths.map(payRows),all=Paie.total(reports.flat()),rows=reports[+$("annualMonth").value],monthTotal=Paie.total(rows),services=annualMonths.map(m=>Q.serviceReport(m,mode));
    $("annualDetails").innerHTML='<div class="annualStats">'+line("Année · heures agents du service",h(services.reduce((n,r)=>n+r.hours,0)))+line("Année · brut tous services",Paie.euros(all.gross))+line("Mois · brut tous services",Paie.euros(monthTotal.gross))+line("Année · vacations non pourvues",services.reduce((n,r)=>n+r.days.reduce((a,d)=>a+d.missing.length,0),0))+'</div>'+annualGrid(g,mode)+'<h3>Majorations et salaires du mois · tous services</h3>'+payTable(rows)+payNote;
  }
  function showAnnual(){
    let saved=null;try{saved=JSON.parse(localStorage.getItem(annualKey));if(saved?.months?.length===12&&saved.months.every(Q.valid))annualMonths=mergePreparedMonths(saved.months);}catch{}
    const selected=annualMonths[0]?.month.slice(0,4)||(setup?$("newMonth").value:s.month).slice(0,4);
    show("Planning annuel",'<p>Générez les 12 mois avec les postes, horaires, coefficients et agents actuels. Les mois préparés et sauvegardés dans le planning mensuel sont repris ; les autres mois sont des projections à effectif constant. Aucune embauche automatique ; les manques restent visibles. L’activité variable des postes est simulée ; la projection ne modifie pas le planning mensuel.</p><div class="annualControls"><label>Année <input id="annualYear" type="number" min="2000" max="2099" value="'+selected+'"></label><button id="annualGenerate" class="primary">Générer et sauvegarder</button><label>Mois <select id="annualMonth">'+Array.from({length:12},(_,i)=>'<option value="'+i+'">'+new Date(2026,i,1).toLocaleDateString("fr-FR",{month:"long"})+'</option>').join("")+'</select></label><label>Service <select id="annualService">'+Object.entries(serviceNames).map(([v,label])=>'<option value="'+v+'" '+(v===service?"selected":"")+'>'+label+'</option>').join("")+'</select></label><button id="annualCSV" '+(annualMonths.length?"":"disabled")+'>CSV annuel</button></div><p id="annualStatus" role="status">'+(annualMonths.length?"Projection enregistrée / chargée.":"Choisissez une année.")+'</p><div id="annualDetails"></div>');
    if(annualMonths.length){$("annualMonth").value=String(Number((setup?$("newMonth").value:s.month).slice(5,7))-1);annualDetails();}
    $("annualMonth").onchange=$("annualService").onchange=annualDetails;
    $("annualGenerate").onclick=async()=>{
      const year=Number($("annualYear").value),g=planningTemplate();
      if(!g||!Number.isInteger(year)||year<2000||year>2099){$("annualStatus").textContent="Vérifiez l’année (2000–2099) et les paramètres.";return;}
      const status=$("annualStatus"),button=$("annualGenerate");button.disabled=true;
      try{
        const result=await Paie.annual(Q,g,year,m=>{status.textContent="Calcul du mois "+m+" / 12…";},!setup);
        annualMonths=mergePreparedMonths(result);
        let savedOK=true;try{localStorage.setItem(annualKey,JSON.stringify(annualMonths.length?{months:annualMonths}:null));}catch{savedOK=false;}
        if(!status.isConnected)return;
        status.textContent=savedOK?"12 mois générés et sauvegardés localement.":"12 mois générés ; sauvegarde indisponible.";
        $("annualCSV").disabled=false;annualDetails();
      }catch(err){status.textContent="Impossible de générer : "+err.message;}
      finally{button.disabled=false;}
    };
    $("annualCSV").onclick=()=>{
      const mode=$("annualService").value;
      if(mode!=="all"){
        const rows=[["Mois","Agent",...Array.from({length:31},(_,d)=>"Jour "+(d+1)),"Heures service","Heures tous services"]];
        for(const g of annualMonths){const r=Q.serviceReport(g,mode);for(const i of Paie.roster(g).filter(i=>annualAgent(g,i,mode)))rows.push([g.month,safeCSVName(Q.nameOf(i,g)),...Array.from({length:31},(_,d)=>{if(d>=g.plan.length)return "";const k=g.plan[d].indexOf(i);return k<0?Q.mark(g,d,i):Q.serviceMatches(g,d,k,mode)?Q.postCode(g,d,k):"Autre service";}),r.people[i]||0,Q.totals(g,i).hours]);}
        downloadCSV("Planning-annuel-"+mode+"-"+annualMonths[0].month.slice(0,4)+".csv",rows);return;
      }
      const rows=[["Mois","Agent",...Array.from({length:31},(_,d)=>"Jour "+(d+1)),...payrollColumns]];
      for(const g of annualMonths)for(const r of payRows(g))rows.push([g.month,safeCSVName(r.name),...Array.from({length:31},(_,d)=>{if(d>=g.plan.length)return "";const k=g.plan[d].indexOf(r.i);return k<0?Q.mark(g,d,r.i):Q.postCode(g,d,k);}),...payrollValues(r)]);
      downloadCSV("Planning-annuel-"+annualMonths[0].month.slice(0,4)+".csv",rows);
    };
  }

  function agentSummary(i){
    const t=Q.totals(s,i);
    show(agentName(i),'<p>'+qualification(i)+' · '+monthName()+'</p>'+
      line("Heures de vacation",t.hours+" h")+line("Dont heures réalisées",t.done+" h")+line("Cible · "+s.quotas[i]+" %",t.limit+" h")+line("Heures supplémentaires",t.extra+" h",t.extra?"gold":"green")+line("Vacations de jour",t.day)+line("Vacations de nuit",t.night)+
      line("Dont samedi et dimanche",t.weekend+" vacations")+payTable([{name:rawName(i),...Paie.report(Q,s,i)}])+payNote+
      line("Congés",s.plan.filter((_,n)=>Q.mark(s,n,i)==="C").length+" j")+line("CP · jours calendaires",s.plan.filter((_,n)=>Q.mark(s,n,i)==="CP").length+" j")+
      '<p>Les vacations de nuit sont rattachées au jour de prise de poste. Les heures de formation ne sont pas incluses.</p>'+
      s.plan.map((row,n)=>row.includes(i)?line(formatDate(n,{day:"2-digit",weekday:"short"}),assignment(n,i)):"").join(""),
      !s.finish&&s.day+Number(s.desk.active)<=Q.lastDay(s)&&s.staff.includes(i)&&!Q.leaving(s,i)?"Retirer cet agent":null,()=>reviewDeparture(i));
  }
  function editCell(i,n){
    const row=s.plan[n],k=row.indexOf(i),code=Q.mark(s,n,i),title=first(i)+" · "+fullDate(n);
    const readOnly=!editable(n)||["–","F","A"].includes(code);
    const base='<p>'+qualification(i)+' · '+assignment(n,i)+'</p>';
    if(code==="CP"){show(title,base+'<p>Congés payés programmés. Modifiez les périodes dans les paramètres de l’agent.</p>'+(!readOnly?'<button id="editCP">Modifier les congés payés</button>':""));if($("editCP"))$("editCP").onclick=()=>{modal.close();editAgentSettings(i);};return;}
    if(readOnly)return show(title,base+'<p>Cette case est en consultation.</p>');
    const a=Q.view(s,n),cycleRest=Q.cycleDay(Q.agentPrefs(s,i,n),s.month,n)==="R",locked=code==="R"||code==="C";
    const choices=locked?"":Q.slots(s,n).filter(j=>Q.compatible(i,j,s,n)&&j!==k&&visibleService(n,j)).map(j=>{
      const who=row[j],reason=Q.status(s,n,a,i,j)||(k>=0&&who>=0?Q.status(s,n,a,who,k):"");
      const desc=reason|| (who===-1?"À pourvoir":who===-2?"Remplacer le renfort":(k<0?"Remplacer ":"Permuter avec ")+first(who));
      return '<button class="pick" data-place="'+j+'" '+(reason?"disabled":"")+'><span class="m'+(j%2?"N":"J")+'">'+(j%2?"N":"J")+'</span><span>'+post(j,n)+'<small>'+period(j)+' · '+times(n,j)+'</small></span><strong>'+desc+'</strong></button>';
    }).join("");
    show(title,base+'<div class="choices">'+(k>=0?'<button id="release">Libérer la vacation</button>':'')+(locked?'<button id="unblock">Rendre disponible</button>':'')+'</div>'+
      '<div class="timeOff"><label>Jusqu’au <select id="through">'+s.plan.map((_,j)=>j<n?"":'<option value="'+j+'">'+fullDate(j)+'</option>').join("")+'</select></label>'+
      '<div class="choices"><button data-off="R">Fixer un repos</button><button data-off="C">Poser un congé</button></div></div>'+
      (cycleRest?'<p>Repos imposé par le cycle. Modifiez le cycle dans Paramètres agents si nécessaire.</p>':locked?'<p>Rendez cet agent disponible pour lui attribuer une vacation.</p>':'<h3>Affecter à un poste</h3>'+choices)+
      '<button class="inspect" id="inspect">Voir les postes de cette journée '+icon("right")+'</button>');
    const apply=fn=>{modal.close();d=n;change(fn);};
    $("inspect").onclick=()=>{modal.close();openDate(n);};
    if($("release"))$("release").onclick=()=>apply(()=>Q.assign(s,n,k,-1));
    if($("unblock"))$("unblock").onclick=()=>apply(()=>Q.block(s,n,+$("through").value,i,""));
    $("content").querySelectorAll("[data-off]").forEach(b=>b.onclick=()=>{
      const end=+$("through").value,mode=b.dataset.off;
      const count=s.plan.slice(n,end+1).filter(row=>row.includes(i)).length;
      const commit=()=>apply(()=>Q.block(s,n,end,i,mode));
      if(count||end>n)show(labels[mode]+" · "+first(i),'<p>Du '+fullDate(n)+' au '+fullDate(end)+' inclus. Vacations à réaffecter · '+count+'. Les absences et formations sont conservées.</p>',"Confirmer",commit);
      else commit();
    });
    $("content").querySelectorAll("[data-place]").forEach(b=>b.onclick=()=>{
      const j=+b.dataset.place;
      const commit=()=>apply(()=>Q.place(s,n,i,j));
      if(row[j]!==-1||k!==-1)show("Changer l’affectation ?",'<p>'+first(i)+' · '+period(j)+' · '+post(j,n)+'</p><p>'+htmlText(b.querySelector("strong").textContent)+'.'+(k>=0&&row[j]<0?" Le poste précédent sera vacant.":"")+'</p>',"Confirmer",commit);
      else commit();
    });
  }
  function openDate(n){
    if(editable(n)){
      d=n;tab="planning";draw();window.scrollTo(0,0);
    }else show(fullDate(n),roster(s.plan[n],false,n));
  }
  function exportMonth(){
    if(service!=="all"){
      const report=Q.serviceReport(s,service),rows=[["Agent","Qualification",...s.plan.map((_,n)=>fullDate(n)+" "+s.month.slice(0,4)),"Heures service","Heures tous services"]];
      Paie.roster(s).filter(relevantAgent).forEach(i=>rows.push([safeCSVName(rawName(i)),qualification(i),...s.plan.map((row,n)=>{const k=row.indexOf(i);return k>=0&&!visibleService(n,k)?"Autre service":assignment(n,i,true);}),report.people[i]||0,Q.totals(s,i).hours]));
      rows.push(["Vacations à pourvoir","",...report.days.map(r=>r.missing.length)],["Heures agents","",...report.days.map(r=>r.hours)]);
      downloadCSV("Planning-"+service+"-"+s.month+".csv",rows);return;
    }
    const totals=["Jour","Nuit","Week-end","Heures de vacation","Heures réalisées","Cible mensuelle","Heures supplémentaires","Contrat (%)"];
    const rows=[["Agent","Qualification",...s.plan.map((_,n)=>fullDate(n)+" "+s.month.slice(0,4)),...totals]];
    const former=(s.departures||[]).filter(r=>r.day>s.joined[r.i]);
    staffOrder().concat(former.map(r=>r.i)).forEach(i=>{
      const t=Q.totals(s,i);
      const out=former.find(r=>r.i===i)||(Q.leaving(s,i)?{day:s.day+1}:null);
      rows.push([(/^[=+@-]/.test(rawName(i))?"'":"")+rawName(i)+(out?" (départ J"+(out.day+1)+")":""),qualification(i),...s.plan.map((_,n)=>assignment(n,i,true)),t.day,t.night,t.weekend,t.hours,t.done,t.limit,t.extra,s.quotas[i]]);
    });
    rows.push(["Postes vacants","",...s.plan.map((_,n)=>Q.forecast(s,n).missing.length)]);
    rows.push(["Renforts","",...s.plan.map((row,n)=>row.map((i,k)=>i===-2?period(k)+" "+postText(k,n)+" "+times(n,k)+" "+Q.roles[Q.grade(k,s,n)]:"").filter(Boolean).join(" / "))]);
    const text=rows.map(r=>r.map(v=>'"'+String(v).replaceAll('"','""')+'"').join(";")).join("\r\n");
    const link=document.createElement("a");
    link.href=URL.createObjectURL(new Blob(["\ufeff"+text],{type:"text/csv;charset=utf-8"}));
    link.download="Planning-SSIAP-APS-"+s.month+".csv";
    link.click();setTimeout(()=>URL.revokeObjectURL(link.href),3000);
  }
  let hasGame=false,setup=true,seed=Date.now();
  let s=Q.create(seed,currentMonth()),tab=location.hash==="#planning"?"month":"desk",d=0,timer,filter=-1,undo=null;
  try{const saved=JSON.parse(localStorage.getItem(key));if(Q.valid(saved)){s=saved;hasGame=true;setup=location.hash==="#effectifs";}}catch{}
  Q.initDesk(s);
  d=s.day;
  if(location.hash==="#recruter"&&hasGame&&editable(s.day))tab="hire";
  if(location.hash==="#personnel"&&hasGame&&editable(s.day))tab="staff";
  if(s.finish&&tab!=="month")tab="history";
  function save(){
    try{NavigationMois.save(localStorage,s);$("save").innerHTML=icon("check")+" Sauvegarde locale";return true;}
    catch{$("save").textContent="Sauvegarde indisponible";return false;}
  }
  function toast(msg){
    $("toast").textContent=msg;$("toast").classList.add("on");
    clearTimeout(timer);timer=setTimeout(()=>$("toast").classList.remove("on"),3800);
  }
  const film=$("filmDialog"),player=$("filmPlayer");
  function watchFilm(){
    window.QuartSon?.sync(Q,null);
    film.showModal();
    player.poster="quart-de-nuit.jpg";
    player.play().catch(()=>{}); // Les commandes natives restent accessibles.
  }
  film.addEventListener("close",()=>{
    player.pause();
    if(player.readyState)player.currentTime=0;
    window.QuartSon?.sync(Q,!setup&&tab==="desk"?s:null);
  });
  const modal=$("modal");
  function show(title,html,ok,action){
    $("content").innerHTML='<div class="row"><h2 id="modal-title">'+title+'</h2><button id="close" aria-label="Fermer">'+icon("cross")+'</button></div>'+html+
      (ok?'<div class="row actions"><button id="cancel">Annuler</button><button class="primary" id="ok">'+ok+'</button></div>':"");
    $("close").onclick=()=>modal.close();
    if(ok){
      $("ok").onclick=()=>{modal.close();action();};
      $("cancel").onclick=()=>modal.close();
    }
    modal.showModal();modal.scrollTop=0;
  }
  // Les trois copies manuelles ne sont jamais modifiées par draw() ni par save().
  const archiveKey=i=>key+".manuel."+i;
  const stamp=at=>new Date(at).toLocaleString("fr-FR",{dateStyle:"short",timeStyle:"short"});
  function archiveLabel(v){
    const g=v.game,month=g?g.month:v.month;
    const date=new Date(month+"-01T12:00:00Z").toLocaleDateString("fr-FR",{month:"long",year:"numeric",timeZone:"UTC"});
    const count=(v.rules||g.rules).jobs.length;
    const state=!g?"Préparation":g.finish?"Bilan":v.tab==="config"?"Réglages en cours":g.desk.active?"En service":"Campagne";
    return state+" · "+date+(g?" · J"+(g.day+1):"")+" · "+count+" poste"+(count>1?"s":"");
  }
  function captureArchive(){
    const rules=setup||tab==="config"?readRules():null;
    if(setup&&!Q.lengthOf($("newMonth").value)){
      $("newMonth").focus();toast("Choisissez le mois à sauvegarder.");return;
    }
    if(rules&&!checkRules(rules))return;
    return Sauvegarde.capture({setup,seed,month:$("newMonth")?.value,autoStart:$("autoStart")?.checked,
      rules,game:s,tab,day:d});
  }
  function restoreArchive(v){
    if(v.kind==="preparation"){
      // Charger une préparation laisse la partie automatique disponible.
      setup=true;seed=v.seed;
      draw(v.rules);
      $("newMonth").value=v.month;
      $("autoStart").checked=v.autoStart;
      toast("Préparation chargée · vérifiez le planning avant de démarrer");
    }else{
      s=v.game;hasGame=true;setup=false;tab=v.tab;d=v.day;
      returnTab=s.desk.active?"desk":"month";
      undo=null;underTarget=false;filter=group=-1;quota=100;scrollX=scrollY=0;
      if(location.hash==="#effectifs")window.history.replaceState(null,"",location.pathname+location.search);
      const stored=draw(tab==="config"?v.rules:undefined);
      if(tab==="config")document.querySelector(".rules").classList.add("structural");
      toast(!stored?"Partie chargée · sauvegarde automatique indisponible":tab==="config"?
        "Réglages chargés · vérifiez et appliquez les modifications":"Partie chargée · J"+(s.day+1));
    }
    window.scrollTo(0,0);
  }
  function confirmLoad(v){
    const message=v.kind==="preparation"?"Les réglages affichés seront remplacés. Votre campagne actuelle restera disponible.":
      "La partie chargée remplacera la sauvegarde automatique. Les trois copies manuelles seront conservées.";
    show("Charger la sauvegarde ?",'<p class="green">'+htmlText(v.name||archiveLabel(v))+'</p>'+
      (v.name?'<p>'+htmlText(archiveLabel(v))+'</p>':"")+'<small>'+stamp(v.at)+'</small><p>'+message+'</p>',"Charger",()=>restoreArchive(v));
  }
  function archives(writing){
    const current=writing?captureArchive():null;
    if(writing&&!current)return;
    const entries=[1,2,3].map(i=>{
      try{
        const raw=localStorage.getItem(archiveKey(i));
        return {i,raw,v:Sauvegarde.read(raw)};
      }catch{return {i,unavailable:true};}
    });
    const cards=entries.map(({i,raw,v,unavailable})=>{
      const detail=unavailable?"Stockage indisponible":v?archiveLabel(v):raw!==null?"Copie illisible":"Emplacement libre";
      const title=v?.name?htmlText(v.name):"Emplacement "+i;
      return '<button class="archiveCard" data-archive="'+i+'" '+(unavailable||!writing&&!v?"disabled":"")+'>'+
        '<span class="archiveNum">'+i+'</span><span><b>'+title+'</b><small>'+detail+'</small>'+
        (v?'<small>'+stamp(v.at)+'</small>':"")+'</span>'+icon("right")+'</button>';
    }).join("");
    const head=writing?'<p class="green">'+archiveLabel(current)+'</p>'+
      '<label for="archiveName">Nom de la sauvegarde <small>(facultatif)</small></label>'+
      '<input id="archiveName" type="text" maxlength="40" autocomplete="off" placeholder="Ex. Avant les embauches">'+
      '<p>Choisissez un emplacement pour enregistrer une copie dans ce navigateur. Utilisez « Charger » pour la retrouver.</p>':
      '<p>Choisissez une copie sur ce navigateur ou ouvrez un fichier de sauvegarde du jeu.</p>';
    const file=writing?'<button id="backupFile">'+icon("download")+'Télécharger la sauvegarde</button>':
      '<input id="archiveFile" type="file" accept=".json,application/json" hidden><button id="openFile">'+icon("folder")+'Charger un fichier</button>';
    show(writing?$("saveLabel").textContent:"Charger une sauvegarde",head+'<div class="archiveList">'+cards+'</div>'+
      '<div class="archiveFile">'+file+'<small>Fichier JSON pour reprendre sur un autre appareil.</small></div>'+
      '<p id="archiveError" role="alert" class="red"></p>');
    const box=$("archiveError"),fail=msg=>{box.textContent=msg;box.scrollIntoView({block:"nearest"});};
    function serialize(){
      current.name=$("archiveName").value.trim();
      const raw=JSON.stringify(current);
      if(new Blob([raw]).size>Sauvegarde.maxBytes){fail("La sauvegarde dépasse 8 Mo.");return;}
      if(!Sauvegarde.read(raw)){fail("La partie ne peut pas être enregistrée dans cet état.");return;}
      return raw;
    }
    for(const entry of entries){
      const {i,raw,v}=entry;
      document.querySelector('[data-archive="'+i+'"]').onclick=()=>{
        if(!writing)return confirmLoad(v);
        const data=serialize();
        if(!data)return;
        const commit=()=>{
          try{
            if(localStorage.getItem(archiveKey(i))!==raw){
              show("Emplacement modifié","<p>Une autre fenêtre a modifié cette copie. Rouvrez les sauvegardes pour vérifier son contenu.</p>");return;
            }
            localStorage.setItem(archiveKey(i),data);
            modal.close();toast("Sauvegarde "+i+" enregistrée · "+stamp(current.at));
          }catch{
            show("Sauvegarde impossible","<p>Le stockage du navigateur est plein ou bloqué. Téléchargez une copie du jeu sur votre appareil.</p>",
              "Télécharger la sauvegarde",()=>download(data));
          }
        };
        if(raw===null)commit();
        else show("Remplacer la copie "+i+" ?",'<p>'+(v?htmlText(v.name||archiveLabel(v))+" · "+stamp(v.at):"Copie illisible")+
          '</p><p>Cette copie sera remplacée par la sauvegarde actuelle.</p>',"Remplacer",commit);
      };
    }
    function download(raw){
      const url=URL.createObjectURL(new Blob([raw],{type:"application/json"})),a=document.createElement("a");
      a.href=url;a.download="Quart-de-nuit-"+(current.game?.month||current.month)+"-"+current.at+".json";
      document.body.append(a);a.click();a.remove();setTimeout(()=>URL.revokeObjectURL(url),30000);
      modal.close();toast("Téléchargement de la sauvegarde demandé");
    }
    if(writing){
      $("backupFile").onclick=()=>{const data=serialize();if(data)download(data);};
    }else{
      const input=$("archiveFile");
      $("openFile").onclick=()=>input.click();
      input.onchange=async()=>{
        const file=input.files[0];if(!file)return;
        input.value="";
        if(file.size>Sauvegarde.maxBytes)return fail("Fichier trop volumineux (8 Mo maximum).");
        try{
          const data=Sauvegarde.read(await file.text());
          if(!modal.open||!box.isConnected)return;
          if(!data)return fail("Sauvegarde incompatible ou incomplète. Choisissez un fichier JSON du jeu Quart de nuit.");
          confirmLoad(data);
        }catch{fail("Impossible de lire ce fichier. Votre partie reste inchangée.");}
      };
    }
  }
  function metrics(){
    const card=(ico,name,value,extra)=>'<div class="stat '+ico+'"><span>'+icon(ico)+'</span><div><small>'+name+'</small><b>'+value+'</b>'+extra+'</div></div>';
    const fire=s.staff.filter(i=>Q.rankOf(i)<2).length;
    $("metrics").innerHTML=card("wallet","Trésorerie",money(s.cash),s.freeBudget?'<small>Budget libre</small>':'<small>Budget disponible</small>')+
      card("team","Effectif",s.staff.length+' agents','<small>'+fire+' SSIAP · '+(s.staff.length-fire)+' APS</small>')+
      card("fire","Incendie",s.ratings[0]+" %",meter(s.ratings[0]))+
      card("shield","Sûreté",s.ratings[1]+" %",meter(s.ratings[1]))+
      card("client","Client",s.desk.client+" %",meter(s.desk.client));
    $("day").innerHTML=icon("calendar")+(s.finish?"Bilan · ":"")+formatDate(s.day,{day:"numeric",month:"short"})+' <span>· J'+(s.day+1)+'/'+s.plan.length+'</span>';
  }
  function inactiveLabel(day,base){
    const job=Q.settings(s,day).jobs[Math.floor(base/2)];
    return Q.hasShift(job,base%2)?"—":'<span class="noShift">Sans prestation</span>';
  }
  function cell(day,base,a,locked){
    const keys=Q.slots(s,day).filter(k=>k%Q.span(Q.settings(s,day))===base);
    return keys.length?'<td>'+keys.map(k=>seat(day,k,a,locked)).join("")+'</td>':'<td class="off">'+inactiveLabel(day,base)+'</td>';
  }
  function seat(day,k,a,locked){
    const i=s.plan[day][k],label=i===-1?"À pourvoir":i===-2?"Renfort":agentName(i);
    const value=i<0?(i===-1?icon("add"):"")+label:badge(i)+'<span><b>'+first(i)+'</b><small>'+qualification(i)+' · '+a.energy[i]+' %</small></span>';
    return '<div class="seat"><button class="slot '+(i===-1?"vacant":i===-2?"temp":"")+'" data-slot="'+k+'" aria-label="'+post(k,day)+' · '+period(k)+' · '+label+'" '+(locked?"disabled":"")+'>'+value+(i>=0?icon("down"):"")+'</button><small class="timing">'+times(day,k)+' · '+Q.roles[Q.grade(k,s,day)]+'</small></div>';
  }
  function planning(){
    const f=Q.forecast(s,d),a=Q.view(s,d),c=s.calendar[d],event=Q.events[c.event],future=d!==s.day;
    const days=[];
    const from=Math.max(s.day,Math.min(d-3,s.plan.length-7));
    for(let n=from;n<Math.min(s.plan.length,from+7);n++){
      const v=Q.forecast(s,n);
      days.push('<button data-day="'+n+'" aria-pressed="'+(d===n)+'"><b>'+shortDays[Q.weekday(s.month,n)]+' '+(n+1)+'</b><small class="'+(v.hits===v.count?"green":"")+'">'+v.hits+'/'+v.count+'</small></button>');
    }
    const rows=Q.settings(s,d).jobs.map((_,j)=>'<tr><th scope="row"><b>'+post(j*2,d)+'</b><button class="renameOne" data-rename="'+j+'" aria-label="Renommer '+post(j*2,d)+'">'+icon("pencil")+'Renommer</button></th>'+cell(d,j*2,a,false)+cell(d,j*2+1,a,false)+'</tr>').join("");
    const side='<aside><div class="panel activity"><div class="photo"><small>Activité · J'+(d+1)+'</small><h2>'+event[0]+'</h2></div><div class="note">'+event[1]+
      (c.absent.length?'<p class="gold">Absence'+(c.absent.length>1?'s':'')+' · '+c.absent.map(first).join(", ")+'</p>':'')+
      (!future&&s.course.length?'<p class="blue">Formation · '+s.course.map(first).join(", ")+'</p>':'')+'</div></div>'+
      '<div class="panel ledger"><h2>Budget du jour</h2>'+line("Prestation",money(f.income))+line("Salaires et primes",money(-f.payroll-f.premiums))+line("Heures sup. · "+f.extraHours+" h",money(-f.overtime))+line("Frais du site",money(-150))+line("Renforts",money(-f.temp))+line("Pénalités",money(-f.penalty),f.penalty?"red":"")+
      line("Solde prévu",signed(f.net),colour(f.net),"sum")+'<small>Hors achats déjà débités</small></div>'+
      '<div class="validate"><button class="primary" id="'+(future?"today":"advance")+'">'+(future?"Revenir au jour "+(s.day+1):"Démarrer avec ce planning")+icon("right")+'</button></div></aside>';
    return '<div class="layout"><div class="panel board"><div class="row heading"><button id="toMonth">‹ Mois</button><h2 class="dayHeading">'+fullDate(d)+'</h2><span class="cover '+(f.missing.length?"gold":"green")+'">'+f.hits+' / '+f.count+' affectations</span></div>'+
      '<div class="days">'+days.join("")+'</div><div class="row tools"><span>'+(future?"Prévision · J"+(d+1):"Aujourd’hui")+'</span><div>'+(undo&&!undo.removal?'<button id="undo">Annuler</button>':'')+
      '<button id="fill" '+(f.missing.length?"":"disabled")+'>'+icon("auto")+'Compléter</button></div></div>'+
      '<table class="grid"><thead><tr><th>Poste</th><th>'+icon("sun")+' Jour</th><th>'+icon("moon")+' Nuit</th></tr></thead><tbody>'+rows+'</tbody></table>'+
      '<div class="hint">Touchez une case pour affecter ou remplacer un agent. Le pourcentage indique son énergie en début de journée.'+(future?' Les prévisions supposent que les agents sans affectation se reposent.':'')+'</div></div>'+side+'</div>';
  }
  function line(label,value,c="",extra=""){
    return '<div class="row '+extra+'"><span>'+label+'</span><b class="'+c+'">'+value+'</b></div>';
  }
  function initialCount(){
    const team=Q.initialStaff().filter(i=>!excluded.includes(i));
    $("initialCount").textContent=(team.length+draftRecruits.length)+" agents disponibles · qualifications : "+[2,1,0].map(g=>(team.filter(i=>currentPrefs(i).qualifications.includes(g)).length+draftRecruits.filter(p=>(p.options||Q.defaultPrefs(p.grade,p.aps,p.availability)).qualifications.includes(g)).length)+" "+Q.roles[g]).join(", ");
    if($("draftRecruits"))$("draftRecruits").innerHTML=draftRecruits.map((p,j)=>'<div class="row"><span>'+htmlText(p.name)+' · '+(p.options||Q.defaultPrefs(p.grade,p.aps,p.availability)).qualifications.map(g=>Q.roles[g]).join(" + ")+' · '+p.quota+' % · '+prefsSummary(p.options||Q.defaultPrefs(p.grade,p.aps,p.availability))+'</span><button data-draft-remove="'+j+'" aria-label="Retirer '+htmlText(p.name)+'">Retirer</button></div>').join("");
  }
  function chooseDepartures(){
    if(!setup&&(s.finish||s.desk.active&&s.day===Q.lastDay(s))){
      return show("Fin de campagne","<p>Il ne reste aucune journée modifiable sur ce mois.</p>");
    }
    const ids=setup?Q.initialStaff():s.staff.filter(i=>!Q.leaving(s,i));
    if(!ids.length)return show("Équipe","<p>Aucun autre agent à retirer.</p>");
    const people=ids.map(i=>({i,t:setup?null:Q.totals(s,i)}));
    if(!setup)people.sort((a,b)=>(b.t.limit-b.t.hours)-(a.t.limit-a.t.hours)||a.i-b.i);
    const hint=setup?"Cochez les agents à retirer de l’équipe de départ. Décochez-les pour les réintégrer.":
      (s.desk.active?"Le service en cours reste inchangé. Départs le "+fullDate(s.day+1)+". ":"")+"Les agents auxquels il manque le plus d’heures apparaissent en premier.";
    const rows=people.map(({i,t})=>'<label class="departureRow"><input type="checkbox" value="'+i+'" '+(setup&&excluded.includes(i)?"checked":"")+'>'+
      '<span><b>'+agentName(i)+'</b><small>'+qualification(i)+(setup?"":" · "+s.quotas[i]+" %")+'</small></span>'+
      (t?'<span>'+t.hours+' / '+t.limit+' h<small class="'+(t.hours<t.limit?"gold":"green")+'">'+(t.hours<t.limit?t.limit-t.hours+" h à prévoir":t.hours>t.limit?"+"+(t.hours-t.limit)+" h":"Cible atteinte")+'</small></span>':"")+'</label>').join("");
    show("Retirer des agents",'<p>'+hint+'</p><div class="departureFilters"><input type="search" id="agentSearch" placeholder="Rechercher un nom" aria-label="Rechercher un nom">'+
      '<select id="agentGrade" aria-label="Qualification"><option value="-1">Tous</option>'+Q.roles.map((r,g)=>'<option value="'+g+'">'+r+'</option>').join("")+'</select></div>'+
      '<div id="departureList">'+rows+'<p id="noAgent" hidden>Aucun résultat</p></div><p id="departureCount" role="status"></p>',
      setup?"Appliquer":"Vérifier",()=>{
        const selection=checked();
        if(!setup)return reviewDeparture(selection);
        excluded=selection;
        initialCount();saveDraft(readRules());
        toast((ids.length-excluded.length)+" agents dans l’équipe de départ");
      });
    const boxes=[...$("departureList").querySelectorAll("input")];
    const checked=()=>boxes.filter(el=>el.checked).map(el=>+el.value);
    const clean=str=>str.normalize("NFD").replace(/[\u0300-\u036f]/g,"").toLowerCase();
    function update(){
      const search=clean($("agentSearch").value.trim()),g=+$("agentGrade").value;
      let shown=0;
      for(const box of boxes){
        const i=+box.value;
        const visible=(g<0||currentPrefs(i).qualifications.includes(g))&&clean(rawName(i)).includes(search);
        box.parentElement.hidden=!visible;
        if(visible)shown++;
      }
      $("noAgent").hidden=shown>0;
      const n=checked().length;
      $("departureCount").textContent=n+" à retirer · "+(ids.length-n)+" dans l’équipe";
      $("ok").disabled=!setup&&!n;
    }
    $("agentSearch").oninput=$("agentGrade").onchange=$("departureList").onchange=update;
    update();
  }
  function reactivateAgents(){
    if(!setup&&!Q.canAdd(s))return show("Réactiver un agent","<p>La campagne est terminée ou le dernier service est engagé.</p>");
    const ids=setup?excluded.concat(inactiveRecruits.map((_,j)=>-1-j)):Q.inactiveAgents(s);
    const name=i=>i<0?inactiveRecruits[-1-i].name:rawName(i);
    const quals=i=>i<0?(inactiveRecruits[-1-i].options||Q.defaultPrefs(inactiveRecruits[-1-i].grade,inactiveRecruits[-1-i].aps)).qualifications.map(g=>Q.roles[g]).join(" + "):qualification(i);
    if(!ids.length)return show("Réactiver un agent","<p>Aucun agent retiré à réactiver.</p>");
    show("Réactiver des agents",'<p>'+(setup?"Réintégrer dans l’équipe de départ.":(s.desk.active?"Retour à la prochaine relève. ":"Retour immédiat. ")+"Les matricules, qualifications et heures déjà réalisées sont conservés. Les anciennes vacations futures retirées ne sont pas restaurées.")+'</p>'+
      '<div class="departureFilters"><input id="reactivateSearch" type="search" placeholder="Rechercher un agent" aria-label="Rechercher un agent"></div><div id="reactivateList">'+ids.map(i=>'<label class="departureRow"><input type="checkbox" value="'+i+'"><span><b>'+htmlText(name(i))+'</b><small>'+quals(i)+(setup?"":Q.leaving(s,i)?" · Départ prévu":s.excluded?.includes(i)?" · Exclu au départ":" · Agent parti")+'</small></span></label>').join("")+'</div>'+
      (setup?"":'<label class="strict"><input id="reactivateBalance" type="checkbox" checked>Répartir automatiquement les vacations disponibles</label>')+'<p id="reactivateCount" role="status"></p>',"Réactiver",()=>{
        const selected=boxes.filter(b=>b.checked).map(b=>+b.value);
        if(setup){excluded=excluded.filter(i=>!selected.includes(i));draftRecruits.push(...inactiveRecruits.filter((_,j)=>selected.includes(-1-j)));inactiveRecruits=inactiveRecruits.filter((_,j)=>!selected.includes(-1-j));initialCount();saveDraft(readRules());}
        else{
          const game=structuredClone(s);
          for(const i of selected)if(!Q.reactivate(game,i,false))return toast("Réactivation impossible.");
          if($("reactivateBalance").checked){const p=Q.autoDistribute(game);if(p)game.plan=p.plan;}
          if(!Q.valid(game))return toast("Planning invalide. Aucun changement effectué.");
          s=game;undo=null;refreshTeam();
        }
        toast(selected.length+" agent(s) réactivé(s) · équipe mise à jour");
      });
    const boxes=[...$("reactivateList").querySelectorAll("input")];
    const update=()=>{const q=$("reactivateSearch").value.toLocaleLowerCase("fr");
      boxes.forEach(b=>b.parentElement.hidden=!name(+b.value).toLocaleLowerCase("fr").includes(q));
      const n=boxes.filter(b=>b.checked).length;$("reactivateCount").textContent=n+" sélectionné(s)";$("ok").disabled=!n;};
    $("reactivateSearch").oninput=$("reactivateList").onchange=update;update();
  }
  function departureNote(){
    let message="";
    if(!setup&&s.pendingDepartures?.length)message="Départ le "+fullDate(s.day+1)+" · "+s.pendingDepartures.map(agentName).join(", ");
    else if(!setup&&undo?.removal)message="Retrait confirmé · "+undo.names;
    if(message&&undo?.vacant)message+=" · "+undo.vacant+" vacation(s) à pourvoir";
    $("departureBanner").innerHTML=message?'<div class="departureNote"><span>'+message+'</span>'+(undo?.removal?'<button id="undo">Annuler le retrait</button>':"")+'</div>':"";
  }
  function refreshTeam(){
    // Préserver aussi les réglages de postes en cours de saisie.
    if(tab==="config"){metrics();departureNote();save();}
    else draw();
    window.scrollTo(0,0);
  }
  function reviewDeparture(selection,resignation=false){
    const p=Q.removalPreview(s,selection);
    if(!p)return toast("Retrait indisponible pour cette sélection.");
    const {people,from,changes,vacant}=p;
    const names=people.map(a=>agentName(a.i)).join(", ");
    const details=changes.map(({i,d,k,dest})=>line("J"+(d+1)+" · "+post(k,d)+" · "+period(k)+" · "+first(i),
      dest===Q.EMPTY?"À pourvoir":agentName(dest),dest===Q.EMPTY?"gold":"green")).join("");
    const multiple=people.length>1;
    const summary=people.map(a=>line(agentName(a.i)+" · "+Q.roles[Q.rankOf(a.i)],a.hours+" / "+a.limit+" h")).join("");
    const number=s.staff.length-(s.pendingDepartures?.length||0);
    show(resignation?"Démission de "+names+" ?":multiple?"Retirer "+people.length+" agents ?":"Retirer "+names+" ?",
      '<p>À compter du '+fullDate(from)+'. '+(s.desk.active?"Le service en cours reste inchangé.":"")+'</p>'+
      line("Effectif",number+" → "+(number-people.length))+
      (multiple?'<details open><summary>Agents sélectionnés · heures prévues</summary>'+summary+'</details>':summary)+
      line("Heures réalisées conservées",people.reduce((n,a)=>n+a.done,0)+" h")+
      line("Vacations réattribuées",changes.length-vacant,"green")+
      line("Nouvelles vacations à pourvoir",vacant,vacant?"gold":"green")+
      line("Salaires économisés ce mois",money(p.savings))+
      (vacant?'<p class="gold">Ces vacations resteront libres. Vous pourrez les compléter dans le planning ou recruter un remplaçant.</p>':"")+
      (details?'<details><summary>Voir les vacations concernées</summary>'+details+'</details>':'<p>Aucune vacation à réattribuer.</p>')+
      '<p>Seuls les agents disponibles et qualifiés qui restent dans leur cible peuvent reprendre ces vacations. Les frais déjà engagés sont conservés.</p>'+
      (!s.desk.active&&people.some(a=>s.course.includes(a.i))?'<p class="gold">Les formations du jour des agents retirés seront annulées sans remboursement.</p>':""),
      resignation?"Accepter le départ":multiple?"Retirer les agents":"Retirer l’agent",()=>{
        undo={removal:s,d,names,vacant};s=p.game;refreshTeam();
      });
  }
  // V47 · Suivi des carrières avant la prise de service.
  let careersOpen47=false,focus47="all";
  const track47=p=>p.lead?"Référent de site":p.risk?"Départ envisagé":p.eligible?"Promotion possible":p.current?"En formation":p.xp>=60?"Confirmé":p.xp?"En progression":"Prise de poste";
  const classes47=p=>p.risk?"red":p.lead||p.eligible?"green":"blue";
  const reason47=p=>p.recent>=6?p.recent+" missions en trois jours":p.streak+" vacations consécutives · énergie "+s.energy[p.i]+" %";
  function skillBars47(p){
    return '<span class="skills47">'+Q.skills47.map((title,j)=>'<span><span>'+title+'</span><progress value="'+p.skills[j]+'" max="100" aria-label="'+title+'"></progress><b>'+p.skills[j]+'</b></span>').join("")+'</span>';
  }
  function brief47(){
    const team=s.staff.map(i=>Q.career47(s,i)),risk=team.filter(p=>p.risk),ready=team.filter(p=>p.eligible);
    const msg=risk.length?risk.length+' risque(s) de départ · '+risk.slice(0,2).map(p=>first(p.i)).join(", "):ready.length?ready.length+' promotion(s) possible(s)':"Entretiens, formations et promotions";
    return '<button class="brief47" data-open47="'+(risk.length?"risk":ready.length?"ready":"all")+'">'+icon("team")+'<span><b>Carrières · '+team.length+' agents</b><small class="'+(risk.length?"gold":"")+'">'+msg+'</small></span>'+icon("right")+'</button>';
  }
  function careerGrid47(list){
    const people=list.map(({i})=>Q.career47(s,i));
    const filters={all:["Équipe",()=>true],risk:["Départs envisagés",p=>p.risk],ready:["Promotions",p=>p.eligible],free:["À former",p=>[0,1,2].some(k=>!Q.careerBlock47(s,p.i,"stage",k))]};
    const nav=Object.entries(filters).map(([id,[label,test]])=>'<button data-focus47="'+id+'" aria-pressed="'+(focus47===id)+'">'+label+' · '+people.filter(test).length+'</button>').join("");
    const cards=people.filter(filters[focus47][1]).sort((a,b)=>Number(b.risk)-Number(a.risk)||Number(b.eligible)-Number(a.eligible)||b.xp-a.xp).map(p=>{
      const i=p.i,k=s.plan[s.day].indexOf(i),duty=k>=0?Q.postCode(s,s.day,k)+" · "+times(s.day,k):Q.status(s,s.day,s,i)||"Libre";
      return '<button class="file47" data-career47="'+i+'"><span class="person47">'+badge(i)+'<span><b>'+agentName(i)+'</b><small>'+qualification(i)+' · '+duty+'</small></span>'+icon("right")+'</span>'+
        '<span class="rank47"><b class="'+classes47(p)+'">'+track47(p)+'</b><strong>'+p.xp+' XP</strong></span>'+skillBars47(p)+
        '<small>'+(p.risk?reason47(p):p.tenure+' j sur site · '+p.shifts+' vacations · '+p.missions+' missions')+'</small></button>';
    }).join("");
    return '<div class="chips47">'+nav+'</div><div class="grid47">'+(cards||'<p>Aucun agent dans cette sélection.</p>')+'</div>';
  }
  function file47(i){
    const p=Q.career47(s,i),k=s.plan[s.day].indexOf(i);
    const action=(kind,title,hint,skill)=>{
      const why=Q.careerBlock47(s,i,kind,skill);
      return '<button data-act47="'+kind+'" '+(skill==null?'':'data-skill="'+skill+'" ')+(why?'disabled':'')+'><span><b>'+title+'</b><small>'+(why||hint)+'</small></span>'+(why?"":icon("right"))+'</button>';
    };
    const stats=[[p.tenure+" j","Sur site"],[p.shifts,"Vacations"],[p.nights,"Nuits"],[p.missions,"Missions"]];
    const modules=Q.skills47.map((name,j)=>p.courses.includes(j)?'<div class="done47">'+icon("check")+name+' · '+(p.current?.skill===j?"En cours":"Acquis")+'</div>':action("stage",name,"+"+Math.min(30,100-p.skills[j])+" points · "+money(Q.stageFee47),j)).join("");
    const fatigue=s.trained.includes(i)?'<div class="done47">'+icon("check")+'Gestion de la fatigue · Acquis</div>':
      k<0&&!Q.status(s,s.day,s,i)&&!s.night.includes(i)&&(s.freeBudget||s.cash>=Q.training)?'<button id="fatigue47"><span><b>Gestion de la fatigue</b><small>−6 d’énergie consommée par vacation de 12 h · '+money(Q.training)+'</small></span>'+icon("right")+'</button>':"";
    const events=p.log.slice().reverse().map(x=>line("J"+(x.d+1),({stage:"Formation · "+Q.skills47[x.skill],review:"Entretien · "+Q.skills47[x.skill],lead:"Promotion · Référent",sick:"Arrêt maladie"})[x.kind])).join("");
    show("Fiche carrière",'<section class="profile47"><div class="person47">'+badge(i)+'<span><b>'+agentName(i)+'</b><small>'+qualification(i)+' · '+(k>=0?Q.postCode(s,s.day,k)+" · "+times(s.day,k):Q.status(s,s.day,s,i)||"Libre")+'</small></span></div>'+
      '<div class="rank47"><b class="'+classes47(p)+'">'+track47(p)+'</b><strong>'+p.xp+' XP</strong></div>'+
      '<div class="metrics47">'+stats.map(([n,t])=>'<span><b>'+n+'</b>'+t+'</span>').join("")+'</div>'+skillBars47(p)+
      '<small>Énergie '+s.energy[i]+' % · Bonus de moral +'+p.boost+' · '+money(Q.wage(s,i))+' / jour</small>'+
      (p.current?'<div class="done47">'+icon("calendar")+Q.skills47[p.current.skill]+' · formation du jour</div>':"")+
      (p.risk?'<div class="risk47"><b>'+agentName(i)+' envisage de démissionner</b><p>'+reason47(p)+'. Un entretien permet de soutenir l’agent. Vérifiez aussi les prochains repos.</p><button id="leave47">Examiner le départ et les remplacements</button></div>':"")+
      '<h3>Accompagnement</h3>'+action("review","Entretien individuel","Moral +10 pendant quatre jours · sans frais")+
      (!p.lead?action("lead","Promouvoir au rôle de référent","Moral +5 · "+money(Q.raise47)+" de plus par jour"):"")+
      (k>=0?action("sick","Signaler un arrêt maladie","Pour la vacation du jour · chercher un remplaçant"):"")+
      '<h3>Formations internes</h3><small>Une journée libre par module. Les points sont acquis à la relève. Les qualifications APS et SSIAP restent inchangées.</small>'+modules+
      fatigue+
      '<details><summary>Progression et historique</summary><p>Chaque vacation clôturée rapporte 10 XP et 5 points en coordination au poste fixe, en surveillance la nuit ou en intervention le jour. Chaque mission ajoute 4 XP et 6 points dans sa spécialité. Un module rapporte 15 XP et jusqu’à 30 points. Les compétences sont plafonnées à 100.</p>'+events+'</details></section>');
    if($("fatigue47"))$("fatigue47").onclick=()=>{modal.close();trainAgent47(i,true);};
    if($("leave47"))$("leave47").onclick=()=>{modal.close();reviewDeparture(i,true);};
    for(const b of modal.querySelectorAll("[data-act47]"))b.onclick=()=>{
      modal.close();review47(i,b.dataset.act47,b.dataset.skill==null?undefined:+b.dataset.skill);
    };
  }
  function review47(i,kind,skill){
    const p=Q.career47(s,i),k=s.plan[s.day].indexOf(i);
    const options=kind==="sick"?Q.standby(s,k):[];
    const choice=options.map(a=>'<option value="'+a.i+'">'+agentName(a.i)+' · '+a.peak+' h max / sem. · '+a.extra+' h sup.</option>').join("");
    const goal=k<0?0:Q.fixedSlot(s,s.day,k)?2:k%2?1:0;
    const objectives=Q.skills47.map((title,j)=>'<option value="'+j+'" '+(j===goal?"selected":"")+'>'+title+' · '+p.skills[j]+'/100</option>').join("");
    const review=p.risk?"La charge inquiète l’agent. Faites le point sur ses missions et prévoyez du repos.":p.shifts?"Faites le point sur les missions et les acquis de l’agent.":"Présentez les consignes et les besoins du site à l’agent.";
    const [title,detail,ok]={
      review:["Entretien individuel",'<p>'+review+'</p><div class="team40"><label>Objectif de progression<select id="goal47">'+objectives+'</select></label></div><p>Chaque vacation ou mission dans ce domaine rapporte 3 points supplémentaires pendant le suivi.</p><p>Moral +10 de J'+(s.day+1)+' à J'+Math.min(s.plan.length,s.day+4)+' inclus. Deux entretiens possibles par jour. Le planning reste inchangé.</p>',"Mener l’entretien"],
      lead:["Nommer un référent",'<p>Ce rôle interne donne 5 points de moral et ne change aucune habilitation.</p>'+line("Coût quotidien",money(Q.wage(s,i))+" → "+money(Q.wage(s,i)+Q.raise47))+line("Surcoût sur le mois restant",money((s.plan.length-s.day)*Q.raise47)),"Promouvoir"],
      stage:["Formation · "+Q.skills47[skill],'<p>Indisponible aujourd’hui. À la clôture du service, l’agent gagne 15 XP.</p>'+line("Compétence",p.skills[skill]+" → "+Math.min(100,p.skills[skill]+30))+line("Trésorerie",money(s.cash)+" → "+money(s.cash-Q.stageFee47)),"Inscrire · "+money(Q.stageFee47)],
      sick:["Arrêt maladie",kind==="sick"?'<p>'+post(k)+' · '+times(s.day,k)+' · '+fullDate(s.day)+'. Seule cette vacation sera libérée.</p><div class="team40"><label>Remplacement interne<select id="replacement47">'+choice+'<option value="'+Q.EMPTY+'">Laisser à pourvoir</option></select></label></div><p>'+(options.length?"Les agents proposés respectent la qualification, le repos et le plafond de 48 h.":"Aucun remplaçant interne disponible. Le poste restera à pourvoir.")+'</p>':"","Enregistrer"]
    }[kind];
    show(title,'<b>'+agentName(i)+'</b>'+detail,ok,()=>{
      const arg=kind==="sick"?+$("replacement47").value:kind==="review"?+$("goal47").value:skill;
      const game=structuredClone(s);
      if(!Q.careerAct47(game,i,kind,arg)||!Q.valid(game))return toast("Action indisponible. Aucun changement enregistré.");
      s=game;undo=null;draw();
      if(kind==="sick")toast(arg===Q.EMPTY?"Absence enregistrée · vacation à pourvoir":"Remplacement par "+rawName(arg));
      else file47(i);
    });
  }
  function trainAgent47(i,profile=false){
    show("Former "+first(i)+" ?",'<p>Gestion de la fatigue · '+money(Q.training)+'. L’agent sera indisponible jusqu’à demain puis dépensera 6 points d’énergie de moins par vacation de 12 h.</p>',"Former",()=>{
      if(Q.train(s,i)){undo=null;draw();if(profile)file47(i);else toast(rawName(i).split(" ")[0]+" est en formation");}
    });
  }
  function gains47(records){
    const people=s.plan[s.day].filter(i=>i>=0).map(i=>{
      const calls=records.filter(r=>[r.agent,r.cover,r.partner].includes(i)).length;
      return {i,xp:10+4*calls};
    });
    for(const i of s.course)if(Q.career47(s,i).current)people.push({i,xp:15});
    if(!people.length)return "";
    return '<details class="report47"><summary>Expérience à la relève · +'+people.reduce((n,a)=>n+a.xp,0)+' XP</summary>'+
      people.sort((a,b)=>b.xp-a.xp).map(({i,xp})=>line(agentName(i),"+"+xp+" XP","green")).join("")+'</details>';
  }
  function careerReport47(){
    const team=s.staff.map(i=>Q.career47(s,i)).sort((a,b)=>b.xp-a.xp);
    const count=kind=>(s.hr47||[]).filter(x=>x.kind===kind).length;
    return '<details class="report47"><summary>Suivi du personnel · '+team.filter(p=>p.lead).length+' référent(s)</summary>'+
      line("Entretiens",count("review"))+line("Modules spécialisés",count("stage"))+line("Promotions",count("lead"))+line("Arrêts signalés",count("sick"))+
      team.map(p=>line(agentName(p.i)+(p.lead?" · Référent":""),p.missions+" missions · "+p.xp+" XP")).join("")+'</details>';
  }
  function personnel(){
    const row=s.plan[s.day];
    const people=s.staff.filter(i=>filter<0||currentPrefs(i).qualifications.includes(filter)).map(i=>{
      const t=Q.totals(s,i);
      return {i,t,gap:t.limit-t.hours};
    });
    const under=people.filter(p=>p.gap>0).sort((a,b)=>b.gap-a.gap||a.i-b.i);
    const list=underTarget?under:people.sort((a,b)=>Q.rankOf(a.i)-Q.rankOf(b.i));
    const cards=careersOpen47?"":list.map(({i,t,gap})=>{
      const k=row.indexOf(i),why=Q.status(s,s.day,s,i),trained=s.trained.includes(i);
      const what=k>=0?post(k)+" · "+times(s.day,k):why||"Repos";
      const train=trained?'<span class="green">Formé</span>':why==="Formation"?"En formation":'<button data-train="'+i+'" '+(why||k>=0||!s.freeBudget&&s.cash<Q.training?"disabled":"")+'>Former</button>';
      return '<tr><th>'+badge(i)+'<div>'+agentName(i)+'<small>'+qualification(i)+' · '+s.quotas[i]+' %'+' · '+prefsSummary(currentPrefs(i))+'</small></div></th><td class="'+(why?"gold":k<0?"green":"")+'">'+what+'</td><td>'+s.energy[i]+' %</td>'+
        '<td><b>'+t.hours+' / '+t.limit+' h</b><small class="'+(gap>0?"gold":gap<0?"red":"green")+'">'+(gap>0?gap+" h à prévoir":gap<0?(-gap)+" h en plus":"Cible atteinte")+'</small></td>'+
        '<td>'+money(Q.wage(s,i))+'</td><td><div class="agentActions"><button data-career47="'+i+'">Carrière</button>'+train+
        '<button data-agent-settings="'+i+'" aria-label="Paramètres de '+agentName(i)+'">Paramètres</button><button data-remove="'+i+'" aria-label="Retirer '+agentName(i)+'">Retirer</button></div></td></tr>';
    }).join("");
    const archive=(s.departures||[]).map(r=>line(agentName(r.i)+" · départ J"+(r.day+1),Q.totals(s,r.i).done+" h réalisées")).join("");
    return '<div class="panel report personnel"><h2>Personnel · Jour '+(s.day+1)+'</h2>'+
      '<div class="tabs47"><button data-view47="list" aria-pressed="'+!careersOpen47+'">Effectif</button><button data-view47="career" aria-pressed="'+careersOpen47+'">'+icon("chart")+' Carrières</button></div>'+
      (careersOpen47?'<p>Ouvrez une fiche pour former un agent, mener un entretien ou gérer une absence. Les compétences influencent les propositions de départ en mission.</p>':'<p>Comparez les heures à la cible du contrat ou ouvrez la fiche carrière d’un agent.</p>')+
      '<div class="filters">'+["Tous",...Q.roles].map((r,i)=>'<button data-filter="'+(i-1)+'" aria-pressed="'+(filter===i-1)+'">'+r+'</button>').join("")+
      '<button id="underTarget" aria-pressed="'+underTarget+'">Sous la cible · '+under.length+'</button></div>'+
      (careersOpen47?careerGrid47(list):cards?'<div class="scroll"><table class="roster"><thead><tr><th>Agent</th><th>Affectation</th><th>Énergie</th><th>Heures du mois</th><th>Salaire / j</th><th>Actions</th></tr></thead><tbody>'+cards+'</tbody></table></div>':
        '<p>'+(underTarget?"Aucun agent sous sa cible dans cette sélection.":"Aucun agent dans cette sélection.")+'</p>')+
      (Q.inactiveAgents(s).length?'<button data-reactivate>Réactiver des agents</button>':"")+(archive?'<details class="departures"><summary>Départs du mois · '+s.departures.length+'</summary>'+archive+'</details>':"")+
      (careersOpen47?'':'<p>Un agent libre peut suivre une formation de gestion de la fatigue pour '+money(Q.training)+'. Dès demain, il dépensera 6 points d’énergie de moins par vacation de 12 h.</p>')+'</div>';
  }
  let quota=100,returnTab="month";
  const hh=h=>String(h%24).padStart(2,"0")+" h";
  function times(n,k){
    const j=Q.shift(s,n,k);
    return hh(j.start)+" – "+hh(j.end);
  }
  function loadBar(){
    const a=Q.loadReport(s);
    const distribute=!s.finish&&(!s.desk.active||s.day<Q.lastDay(s));
    const under=a.people.filter(t=>t.hours<t.limit&&!Q.leaving(s,t.i)).length;
    return '<div class="loadBar"><div><strong class="'+(a.excess?"gold":"green")+'">'+a.excess+' h supplémentaires</strong><small>'+a.count+' agent(s) au-dessus de leur cible · '+money(a.cost)+' à venir</small>'+
      (distribute?'<small>'+under+' sous la cible · '+a.vacantHours+' h à pourvoir</small>':'')+'</div>'+
      (distribute?'<div class="loadActions"><button data-balance>'+icon("auto")+'Répartir le mois</button>'+
        (editable(s.day)?'<button data-config>Effectifs et horaires</button>'+(tab==="hire"?"":'<button data-recruit>Recruter</button>'):'')+'</div>':'')+'</div>';
  }
  const draftKey=key+".noms";
  function startingRules(){
    const rules=Q.defaults({});
    try{
      const names=JSON.parse(localStorage.getItem(draftKey));
      if(names?.jobs&&Q.rulesOK(names))return names;
      if(Array.isArray(names)&&names.length===Q.posts.length&&names.every(name=>typeof name==="string")){
        const jobs=rules.jobs.map((job,j)=>({...job,name:names[j]}));
        if(!Q.nameError({jobs}))rules.jobs=jobs;
      }
    }catch{}
    return rules;
  }
  function editPostNames(which){
    const future=setup||!!s.finish;
    const editing=setup||tab==="config";
    const rules=editing?readRules():s.finish?startingRules():s.rules;
    const draftOnly=editing&&!setup&&(s.desk.active||changesInPosts(s.rules,rules).structure);
    const names=rules.jobs.map((_,j)=>editing?$("postName"+j).value:Q.jobName(rules,j));
    const message=draftOnly?"Validez ensuite les modifications avec « Vérifier et appliquer ».":future?"Ces noms seront utilisés pour la prochaine campagne.":
      "Les noms changent dès aujourd’hui, sans modifier les horaires, les affectations ou les journées clôturées.";
    const form=names.map((name,j)=>'<label><span>Poste '+(j+1)+'</span><input id="rename'+j+'" maxlength="'+Q.nameLimit+'" type="text" autocomplete="off" value="'+htmlText(name)+'" required></label>').join("");
    show("Renommer les postes",'<p>'+message+'</p><div id="renameList">'+form+'</div><div class="red" role="alert" id="renameError"></div>',"Enregistrer",()=>{});
    const inputs=[...$("renameList").querySelectorAll("input")];
    const focus=j=>{
      inputs[j].focus();inputs[j].select();
    };
    $("ok").onclick=()=>{
      const values=inputs.map(field=>Q.cleanName(field.value));
      const error=Q.nameError({jobs:values.map(name=>({name}))});
      if(error){$("renameError").textContent=error.message;focus(error.j);return;}
      if(draftOnly){closeEditor(values,true);return;}
      if(future){
        const next={...rules,jobs:rules.jobs.map((job,j)=>({...job,name:values[j]}))};
        if(!Q.rulesOK(next)){closeEditor(values,false);return;}
        try{localStorage.setItem(draftKey,JSON.stringify(next));}
        catch{
          if(!setup){$("renameError").textContent="Stockage indisponible sur cet appareil.";return;}
          closeEditor(values,false);return;
        }
      }else{
        if(!Q.renamePosts(s,values)){
          $("renameError").textContent="Ce nom est déjà prévu pour la relève. Choisissez un autre nom.";
          return;
        }
        undo=null;
      }
      closeEditor(values,true);
    };
    function closeEditor(values,stored){
      modal.close();
      if(editing){
        values.forEach((v,j)=>{const input=$("postName"+j);input.value=v;syncName(input);});
        updateCrew();
      }
      if(draftOnly){toast("Noms modifiés · vérifiez et appliquez les changements");return;}
      if(!future)stored=editing?save():draw();
      toast(stored?"Noms des postes enregistrés":"Noms modifiés pour cette session · sauvegarde indisponible");
    }
    inputs.forEach((field,j)=>field.onkeydown=e=>{
      if(e.key!=="Enter"||e.isComposing)return;
      e.preventDefault();
      if(j+1<inputs.length)focus(j+1);else $("ok").click();
    });
    if(which!=="all")focus(+which);
  }
  function handleRenameLink(){
    if(["#sauvegardes","#charger"].includes(location.hash)){
      const writing=location.hash==="#sauvegardes";
      window.history.replaceState(null,"",location.pathname+location.search);
      if(!modal.open)archives(writing);
      return;
    }
    if(location.hash==="#repartition"){
      window.history.replaceState(null,"",location.pathname+location.search);
      if(!setup&&!s.finish){
        tab="month";draw();
        if(!modal.open)redistribute();
      }
      return;
    }
    if(location.hash==="#ajouter-agent"){
      window.history.replaceState(null,"",location.pathname+location.search);
      if(!modal.open)addAgentForm();return;
    }
    if(location.hash==="#retraits"){
      window.history.replaceState(null,"",location.pathname+location.search);
      if(!modal.open)chooseDepartures();
      return;
    }
    if(location.hash==="#vacations"){
      window.history.replaceState(null,"",location.pathname+location.search);
      showShifts();return;
    }
    if(location.hash==="#gestion-postes"){
      window.history.replaceState(null,"",location.pathname+location.search);
      openJobs();return;
    }
    if(!["#postes","#renommer"].includes(location.hash))return;
    window.history.replaceState(null,"",location.pathname+location.search);
    if(!modal.open)editPostNames("all");
  }
  function showShifts(){
    if(!openJobs())return;
    const first=document.querySelector(".jobsConfig section");
    first.scrollIntoView({block:"start"});
    first.querySelector("[data-shift]").focus({preventScroll:true});
  }
  function shiftAction(t,on){
    return icon(t?"moon":"sun")+(on?"Retirer ":"Ajouter ")+(t?"la nuit":"le jour");
  }
  function toggleShift(button){
    const section=button.closest("section"),j=+button.dataset.job,t=+button.dataset.shift;
    const row=$("shiftRow"+j+"-"+t),on=row.hidden;
    row.hidden=!on;
    $("serviceDaysRow"+j+"-"+t).hidden=!on;
    $("serviceDays"+j+"-"+t).disabled=!on;
    $("holidayModeRow"+j+"-"+t).hidden=!on;
    $("holidayMode"+j+"-"+t).disabled=!on;
    button.setAttribute("aria-expanded",String(on));
    button.innerHTML=shiftAction(t,on);
    const fields=[...row.querySelectorAll("input")];
    if(!fields.every(f=>f.value!==""&&f.validity.valid)||!fields.some(f=>+f.value>0)){
      // Sans effectif mémorisé, proposer un agent de la vacation opposée.
      const other=[...$("shiftRow"+j+"-"+(1-t)).querySelectorAll("input")];
      const pick=Math.max(0,other.findIndex(f=>+f.value>0));
      fields.forEach((f,i)=>f.value=Number(i===pick));
    }
    for(const field of row.querySelectorAll("input,select"))field.disabled=!on;
    const both=[0,1].every(p=>!$("shiftRow"+j+"-"+p).hidden);
    section.querySelector(".crewHead").hidden=![0,1].some(p=>!$("shiftRow"+j+"-"+p).hidden);
    const linked=$("linked"+j);
    if(linked){
      linked.checked=false;
      linked.closest("label").hidden=!both;
      for(const field of section.querySelectorAll(".crewRow select"))field.disabled=field.closest(".crewRow").hidden;
    }
    section.closest(".rules").classList.add("structural");
    updateCrew();
    if(setup)saveDraft(readRules());
  }
  function jobCards(r){
    const hours=(idx,key,lo,hi,locked)=>'<select '+(locked?"disabled ":"")+'aria-label="'+htmlText(Q.jobName(r,idx))+' · '+({start:"Début de jour",stop:"Fin de jour",from:"Début de nuit",to:"Fin de nuit"})[key]+'" id="'+key+idx+'">'+
      Array.from({length:hi-lo+1},(_,x)=>'<option value="'+(lo+x)+'" '+(r.jobs[idx][key]===lo+x?"selected":"")+'>'+hh(lo+x)+'</option>').join("")+'</select>';
    const card=(job,j)=>{
      const id=Q.jobId(job,j),event=Q.eventJob(id);
      const open=[0,1].map(t=>Q.hasShift(job,t)),both=open.every(Boolean),linked=!event&&both&&!job.flex;
      const switches=open.map((on,t)=>'<button type="button" class="shiftSwitch" data-job="'+j+'" data-shift="'+t+
        '" aria-controls="shiftRow'+j+'-'+t+'" aria-expanded="'+on+'">'+shiftAction(t,on)+'</button>').join("");
      const p=Q.posts[id]||"Poste "+(id+1);
      const calendar=t=>'<label class="serviceDaysRow" id="serviceDaysRow'+j+'-'+t+'" '+(open[t]?"":"hidden")+'><span>Jours · '+period(t)+'</span><select id="serviceDays'+j+'-'+t+'" aria-label="'+htmlText(Q.jobName(r,j))+' · Jours '+period(t)+'" '+(open[t]?"":"disabled")+'>'+
        ["both","weekday","weekend",...(event?["activity"]:[])].map(mode=>'<option value="'+mode+'" '+(Q.serviceDays(job,t,id)===mode?"selected":"")+'>'+Q.serviceDayLabel(mode)+'</option>').join("")+'</select></label>';
      const festive=t=>'<label class="serviceDaysRow" id="holidayModeRow'+j+'-'+t+'" '+(open[t]?"":"hidden")+'><span>Jours fériés · '+period(t)+'</span><select id="holidayMode'+j+'-'+t+'" aria-label="'+htmlText(Q.jobName(r,j))+' · Jours fériés '+period(t)+'" '+(open[t]?"":"disabled")+'>'+
        [["normal","Selon les jours habituels"],["yes","Oui · Toujours planifier"],["no","Non · Ne pas planifier"]].map(([mode,label])=>'<option value="'+mode+'" '+(Q.holidayMode(job,t)===mode?"selected":"")+'>'+label+'</option>').join("")+'</select></label>';
      const row=t=>{
        const values=(!open[t]&&job.savedCrew?.[t])||Q.counts(job,t);
        const clock=t?hours(j,"from",16,23,linked||!open[t])+hours(j,"to",0,10,linked||!open[t]):hours(j,"start",5,10,!open[t])+hours(j,"stop",12,22,linked||!open[t]);
        return '<div id="shiftRow'+j+'-'+t+'" class="crewRow" '+(open[t]?"":"hidden")+'><b class="'+(t?"night":"day")+'">'+icon(t?"moon":"sun")+period(t)+'</b>'+clock+
          [2,1,0].map(g=>'<input type="number" inputmode="numeric" min="0" max="'+Q.maxCrew+'" step="1" '+(open[t]?"":"disabled ")+'id="crew-'+j+'-'+t+'-'+g+'" aria-label="'+htmlText(Q.jobName(r,j))+' · '+period(t)+' · '+Q.roles[g]+'" value="'+values[g]+'">').join("")+'</div>';
      };
      return '<section data-job-id="'+id+'"><div class="row nameHeader"><label id="postName'+j+'-title" for="postName'+j+'">Nom du poste '+(j+1)+'</label><span class="placeTotal" id="total'+j+'"></span></div>'+
        '<div class="nameEdit"><input id="postName'+j+'" type="text" maxlength="'+Q.nameLimit+'" autocomplete="off" required aria-label="Nom du poste '+(j+1)+' · '+p+'" value="'+htmlText(Q.jobName(r,j))+'">'+
        '<button type="button" data-original="'+j+'" aria-label="Rétablir le nom '+p+'" title="Rétablir le nom '+p+'" '+(Q.jobName(r,j)===p?"disabled":"")+'>'+icon("reset")+'Nom initial</button></div>'+
        '<div class="shiftSwitches" role="group" aria-labelledby="postName'+j+'-title">'+switches+'</div>'+
        '<div class="crewRow crewHead" '+(open.some(Boolean)?"":"hidden")+'><span>Service</span><span>Début</span><span>Fin</span><span>APS</span><span>SSIAP 1</span><span>SSIAP 2</span></div>'+
        row(0)+row(1)+'<div class="serviceDaysGrid">'+calendar(0)+calendar(1)+festive(0)+festive(1)+'</div>'+
        (!event?'<label class="strict" '+(!both?"hidden":"")+'><input type="checkbox" id="linked'+j+'" '+(linked?"checked":"")+'>Relève automatique après 12 h</label>':"")+
        '<div class="jobFoot"><small>'+(event?"Activité variable":[0,2].includes(id)?"Poste fixe":"Équipe mobile")+'</small>'+
        '<button type="button" class="removePost" data-drop="'+j+'" '+(r.jobs.length===1?"disabled":"")+'>'+icon("cross")+'Retirer le poste</button></div></section>';
    };
    return r.jobs.map(card).join("");
  }
  function config(before=false,r=before?startingRules():(s.pendingRules||s.rules)){
    const limits='<details class="crewLimits" '+(before?"":"open")+'><summary>Heures supplémentaires et contrats</summary>'+
      '<div class="limits"><label>Cible mensuelle à temps plein (h)<input id="limit" type="number" min="48" max="240" step="1" value="'+r.target+'"></label><label>Coût simulé par heure supplémentaire (€)<input id="rate" type="number" min="0" max="40" step="1" value="'+r.rate+'"></label>'+
      '<label class="strict"><input id="strict" type="checkbox" '+(r.strict?"checked":"")+'>Bloquer les nouveaux dépassements automatiques</label></div>'+
      '<p>La cible tient compte du contrat de chaque agent. Le blocage préserve vos choix manuels. Les places libres peuvent nécessiter un renfort payant.</p></details>';
    const header=before?'<div class="prepHead"><div><strong>USINE · 5 HECTARES</strong><h1>Préparer les effectifs</h1><p><span id="initialCount"></span></p><div id="draftRecruits"></div></div>'+
      '<label>Mois de la campagne<input id="newMonth" type="month" min="2000-01" max="2099-12" value="'+currentMonth()+'"></label></div>':
      '<div class="row"><h2>Effectifs et horaires</h2><button id="leaveRules">Retour</button></div><p>Modifications à compter du '+fullDate(s.day+Number(s.desk.active))+'. '+(s.desk.active?'Le service actuel reste inchangé. Le planning des jours suivants sera mis à jour dès validation.':'Les journées clôturées restent inchangées.')+'</p>';
    return '<div class="panel report rules">'+header+
      (before?'<div class="playNow"><div><b>'+icon("moon")+' Chef de poste</b><small>Gérez les relèves, suivez les rondes et réagissez aux appels radio sans réponse. Vous pourrez choisir vos modes à la confirmation.</small></div><div class="playActions"><button id="quickPrep" class="primary" aria-haspopup="dialog">Nouvelle partie '+icon("right")+'</button>'+
        (hasGame?'<button id="cancelSetup">'+(s.finish?(tab==="month"?"Retour au planning":"Retour au bilan"):"Reprendre ma partie")+'</button>':"")+
        '<button type="button" data-film aria-haspopup="dialog">'+icon("film")+' Voir la vidéo · 44 s</button></div></div>':"")+
      '<p>Pour chaque poste, activez le jour, la nuit ou les deux, puis choisissez les horaires, les qualifications et les jours de prestation et les jours fériés. Le réglage férié peut suivre le calendrier habituel ou le remplacer. Une nuit est rattachée au jour où elle commence, y compris pour ce réglage.</p>'+
      (before?'<div class="modelTools"><button id="mixedModel">Modèle Sûreté + SSIAP · 07 h–19 h</button><small>Exemple générique modifiable, sans données de site réel.</small></div>':'')+'<div class="crewSummary" id="crewSummary" aria-live="polite"></div>'+
      (before?"":limits)+'<div class="jobsConfig">'+jobCards(r)+'</div>'+
      '<p>Pour les postes à activité variable, « Selon activité » suit les besoins de l’usine ; les autres choix définissent une prestation fixe. Dans le jeu, un SSIAP 2 peut remplacer un SSIAP 1.</p>'+
      (before?limits+'<div class="hireBox"><label class="strict"><input id="autoStart" type="checkbox">Recruter avant le démarrage pour éviter les heures supplémentaires</label><small>La simulation complète les postes vacants et propose des contrats à temps plein. Vous vérifierez les effectifs et les coûts avant de confirmer.</small></div>':"")+'<div id="ruleError" role="alert" class="red"></div><div class="prepActions">'+
      (before?'<button id="prepareHire" class="primary">'+icon("add")+'Compléter avec embauches</button><button id="prepareExact" class="primary">'+icon("auto")+'Répartition automatique</button><button id="prepare">Vérifier le planning '+icon("right")+'</button>':
      '<small id="pendingShifts" role="status"></small><button id="restoreRules">Valeurs initiales</button><button id="reviewRules" class="primary">Vérifier et appliquer</button>')+'</div></div>';
  }
  function mixedModel(){
    const r=readRules();
    const make=(id,name,grade,dayOnly=false,start=7,stop=19,mode="both")=>{
      const day=[0,0,0],night=[0,0,0];day[grade]=1;if(!dayOnly)night[grade]=1;
      return {id,name,day:grade,night:grade,crew:[day,night],start,stop,from:19,to:7,flex:dayOnly,serviceDays:[mode,"both"]};
    };
    r.jobs=[make(0,"Chef d’équipe incendie",0),make(1,"Opérateur incendie",1),make(2,"Chef de poste sûreté",2),make(3,"Opérateur sûreté",2),make(6,"Accueil et badges",2,true,9,16,"weekday")];
    show("Appliquer le modèle mixte ?",'<p>Les postes du brouillon seront remplacés par cinq prestations génériques Sûreté et SSIAP. Les agents, leurs paramètres et les plannings sauvegardés ne changent pas.</p>',"Appliquer",()=>{renderPosts(r);toast("Modèle mixte chargé · ajustez vos besoins");});
  }
  function readRules(){
    const n=id=>$(id).value===""?NaN:Number($(id).value);
    return {...(setup&&excluded.length?{excluded:excluded.slice()}:{}),...(setup&&draftRecruits.length?{recruits:draftRecruits.map(p=>({...p}))}:{}),...(setup&&inactiveRecruits.length?{inactiveRecruits:inactiveRecruits.map(p=>({...p}))}:{}),...(setup&&Object.keys(draftAgentPrefs).length?{agentSettings:draftAgentPrefs}:{}),target:n("limit"),rate:n("rate"),strict:$("strict").checked,
      jobs:[...document.querySelectorAll(".jobsConfig [data-job-id]")].map((section,j)=>{
        const id=Number(section.dataset.jobId),event=Q.eventJob(id);
        // Seuls les effectifs actifs alimentent le planning et les embauches.
        const values=[0,1].map(t=>Q.roles.map((_,g)=>n("crew-"+j+"-"+t+"-"+g)));
        const crew=values.map((a,t)=>$("shiftRow"+j+"-"+t).hidden?[0,0,0]:a);
        const savedCrew=values.map((a,t)=>a===crew[t]?[0,0,0]:a);
        const primary=t=>Math.max(0,crew[t].findIndex(x=>x>0));
        return {id,name:Q.cleanName($("postName"+j).value),day:primary(0),night:primary(1),crew,...(savedCrew.flat().some(Boolean)?{savedCrew}:{}),flex:!event&&!$("linked"+j).checked,serviceDays:[0,1].map(t=>$("serviceDays"+j+"-"+t).value),holidayMode:[0,1].map(t=>$("holidayMode"+j+"-"+t).value),
          start:n("start"+j),stop:n("stop"+j),from:n("from"+j),to:n("to"+j)};
      })};
  }
  function updateCrew(){
    const rules=readRules(),base=[[0,0],[0,0]],peak=[[0,0],[0,0]];
    rules.jobs.forEach((job,j)=>{
      const amounts=job.crew.map((a,t)=>{
        const total=a.reduce((n,x)=>n+(Number.isInteger(x)&&x>=0?x:0),0);
        const mode=Q.serviceDays(job,t,job.id);
        for(const we of [0,1]){
          if(mode==="activity"||mode==="both"||mode===(we?"weekend":"weekday"))peak[we][t]+=total;
          if(mode==="both"||mode===(we?"weekend":"weekday"))base[we][t]+=total;
        }
        return total;
      });
      $("total"+j).textContent=amounts[0]&&amounts[1]?amounts.join(" J · ")+" N":
        amounts[0]?"Jour seul · "+amounts[0]:amounts[1]?"Nuit seule · "+amounts[1]:"Sans prestation";
    });
    if(setup)initialCount();
    if($("pendingShifts")){
      const changed=changesInPosts(s.pendingRules||s.rules,rules).shifts;
      $("pendingShifts").textContent=changed?"Prestations ou horaires · changements à confirmer":"";
      if(changed)document.querySelector(".rules").classList.add("structural");
    }
    const sum=(we,t)=>base[we][t]+(peak[we][t]>base[we][t]?" à "+peak[we][t]:"");
    $("crewSummary").innerHTML=[0,1].map(we=>'<b>'+(we?"Week-end":"Semaine")+' · J '+sum(we,0)+' / N '+sum(we,1)+'</b>').join("")+'<small>'+rules.jobs.length+' poste(s) · Agents requis par vacation</small>';
    $("ruleError").textContent="";
  }
  function checkRules(r){
    const fail=(msg,id)=>{
      $("ruleError").textContent=msg;
      $(id).focus();toast(msg);
      return false;
    };
    const problem=Q.nameError(r);
    if(problem)return fail(problem.message,"postName"+problem.j);
    for(const input of document.querySelectorAll(".crewRow input:enabled")){
      if(!input.value||!input.validity.valid)return fail("Saisissez un nombre entier de 0 à "+Q.maxCrew+" pour chaque qualification.",input.id);
    }
    for(const [j,job] of r.jobs.entries()){
      const error=Q.timeProblem(job);
      if(error==="overlap")return fail(job.name+" · Les vacations de jour et de nuit se chevauchent.","from"+j);
      if(error)return fail(job.name+" · Prévoyez 4 à 12 h pour la vacation de "+(error==="day"?"jour.":"nuit."),(error==="day"?"start":"from")+j);
    }
    if(!r.jobs.some(j=>j.crew.flat().some(Boolean)))return fail("Gardez au moins une prestation avec un agent sur le site.","postName0");
    if(!Q.rulesOK(r)){
      document.querySelector(".crewLimits").open=true;
      return fail("Vérifiez la cible (48 à 240 h) et le coût (0 à 40 €).","limit");
    }
    return true;
  }
  function openJobs(){
    if(setup||tab==="config")return true;
    if(s.finish){restart();return true;}
    if(s.desk.active&&s.day===Q.lastDay(s)){
      show("Dernier service","<p>Le dernier service est déjà lancé. Vous pourrez modifier les postes de la prochaine campagne.</p>","Préparer la suite",restart);
      return false;
    }
    returnTab=tab;tab="config";draw();window.scrollTo(0,0);
    return true;
  }
  function changesInPosts(before,after){
    const labels=[],gone=[],added=[],services=[];
    before.jobs.forEach((job,j)=>{
      const i=Q.indexOfId(after,Q.jobId(job,j)),old=Q.jobName(before,j);
      if(i<0)gone.push(old);
      else{
        const name=Q.jobName(after,i);
        if(old!==name)labels.push(line(htmlText(old),"→ "+htmlText(name)));
        for(const t of [0,1]){
          const on=Q.hasShift(after.jobs[i],t);
          if(Q.hasShift(job,t)!==on)services.push(line(htmlText(name),period(t)+(on?" · ajout":" · retrait"),on?"green":"red"));
          else if(on){
            const next=after.jobs[i],oldDays=Q.serviceDays(job,t,Q.jobId(job,j)),newDays=Q.serviceDays(next,t,Q.jobId(next,i));
            const fields=t?["from","to"]:["start","stop"];
            if(Q.holidayMode(job,t)!==Q.holidayMode(next,t)||oldDays!==newDays||fields.some(f=>job[f]!==next[f]))services.push(line(htmlText(name),period(t)+" · "+Q.serviceDayLabel(newDays)+" · "+Q.holidayLabel(Q.holidayMode(next,t))+" · "+hh(next[fields[0]])+"–"+hh(next[fields[1]])));
          }
        }
      }
    });
    after.jobs.forEach((job,j)=>{
      if(Q.indexOfId(before,Q.jobId(job,j))<0)added.push(Q.jobName(after,j));
    });
    return {shifts:services.length,structure:!!(gone.length||added.length),html:
      added.map(name=>line("Ajout",htmlText(name),"green")).join("")+
      gone.map(name=>line("Retrait",htmlText(name),"red")).join("")+
      (services.length?'<h3>Prestations</h3>'+services.join(""):"")+
      (labels.length?'<h3>Postes renommés</h3>'+labels.join(""):"")};
  }
  function renderPosts(r){
    document.querySelector(".jobsConfig").innerHTML=jobCards(r);
    document.querySelector(".rules").classList.add("structural");
    updateCrew();
    if(setup)saveDraft(r);
  }
  function saveDraft(r){
    if(Q.rulesOK(r)){
      try{localStorage.setItem(draftKey,JSON.stringify(r));}
      catch{toast("Sauvegarde locale indisponible");}
    }
  }
  function addPost(){
    if(!openJobs())return;
    const r=readRules();
    // Ne jamais réutiliser l'identifiant d'un poste retiré dans ce brouillon.
    const minimum=setup?Q.posts.length:(s.pendingRules||s.rules).jobs.reduce((n,job,j)=>Math.max(n,Q.jobId(job,j)+1),Q.posts.length);
    r.jobs.push(Q.newJob(r,minimum));
    renderPosts(r);
    const input=$("postName"+(r.jobs.length-1));
    input.closest("section").scrollIntoView({block:"center"});
    input.focus({preventScroll:true});input.select();
  }
  function removePost(which){
    if(!openJobs())return;
    const r=readRules();
    if(r.jobs.length===1){toast("Conservez au moins un poste. Ajoutez son remplaçant avant de le retirer.");return;}
    const name=j=>htmlText(Q.jobName(r,j)||"Poste "+(j+1));
    const choice=which==null?'<label for="dropChoice">Poste à retirer</label><select id="dropChoice">'+
      r.jobs.map((_,j)=>'<option value="'+j+'">'+(j+1)+' · '+name(j)+'</option>').join("")+'</select>':'<p><b>'+name(+which)+'</b></p>';
    const info=setup?"Vous pourrez encore ajuster votre équipe avant le démarrage.":
      "Les agents restent dans l’équipe. Leurs affectations sur ce poste seront libérées "+("à partir du "+fullDate(s.day+Number(s.desk.active)))+". Les journées clôturées restent inchangées.";
    show("Retirer un poste ?",choice+'<p>'+info+'</p>'+(!setup?'<p>Confirmez ensuite avec « Vérifier et appliquer ».</p>':""),"Retirer",()=>{
      const j=which==null?Number($("dropChoice").value):+which;
      r.jobs.splice(j,1);
      renderPosts(r);
      const next=$("postName"+Math.min(j,r.jobs.length-1));
      next.closest("section").scrollIntoView({block:"center"});
      toast(setup?"Poste retiré de la préparation":"Retrait préparé · vérifiez et appliquez les changements");
    });
  }
  function previewConfig(reset,destination){
    const rules=reset?Q.defaults(s):readRules();
    if(!reset&&!checkRules(rules))return;
    const changes=changesInPosts(s.pendingRules||s.rules,rules).html;
    const summary=changes?'<div class="renamed">'+changes+'</div>':"";
    const copy={...s,plan:s.plan.map(row=>row.slice())};
    const apply=s.desk.active?Q.scheduleRules:Q.configure;
    const removed=apply(copy,rules);
    if(!removed)return toast("Impossible d’appliquer ces réglages. Vérifiez les postes.");
    const before=Q.loadReport(s),after=Q.loadReport(copy);
    show("Vérifier les modifications",summary+
      line("Cible à temps plein",rules.target+" h")+line("Coût par heure supplémentaire",money(rules.rate))+
      line("Heures au-dessus des cibles",before.excess+" → "+after.excess+" h")+line("Postes à pourvoir",before.open+" → "+after.open)+
      '<p>'+(removed.length?removed.length+' affectation(s) incompatibles seront libérées. Utilisez ensuite « Répartition automatique » pour proposer des remplacements.':'Les affectations actuelles sont compatibles.')+'</p>'+
      (removed.length?'<details><summary>Voir les postes concernés</summary>'+removed.map(x=>line("J"+(x.d+1)+" · "+post(x.k,x.d)+" · "+period(x.k),x.i===Q.TEMP?"Renfort":first(x.i))).join("")+'</details>':'')+
      '<p>Le planning sera mis à jour dès validation pour les vacations à partir du '+fullDate(s.day+Number(s.desk.active))+'. '+(s.desk.active?'La journée en cours reste inchangée.':'Les heures déjà effectuées sont conservées.')+'</p>',"Appliquer",()=>{
        tab=destination||(s.desk.active?"desk":"month");
        if(tab!=="planning")d=s.day;
        if(s.desk.active){apply(s,rules);undo=null;draw();}
        else change(()=>{apply(s,rules);return [];});
        window.scrollTo(0,0);
        toast("Planning mis à jour"+(removed.length?" · "+removed.length+" affectation(s) libérée(s)":""));
      });
  }
  function gapDetails(game,withoutExtra=true){
    const gaps=Q.gapReport(game,withoutExtra);
    if(!gaps.length)return "";
    return '<details class="gapDetails"><summary>Pourquoi ces vacations restent-elles libres ?</summary><p>Pour chaque vacation, voici ce qui empêche une affectation directe parmi les agents qualifiés.</p>'+
      gaps.map(({d,k,h,g,reasons})=>{
        const labels=Object.entries(reasons).map(([reason,n])=>reason+(n>1?" × "+n:""));
        return '<div><b>J'+(d+1)+' · '+post(k,d)+' · '+period(k)+' · '+Q.roles[g]+' · '+h+' h</b><small>'+(labels.join(" · ")||"Aucun agent de qualification compatible")+'</small></div>';
      }).join("")+'</details>';
  }
  function autoCoverage(game,from){
    const byCode=new Map();
    for(let n=from;n<game.plan.length;n++)for(const k of Q.slots(game,n)){
      const code=Q.postCode(game,n,k),j=Q.jobIndex(k,Q.settings(game,n)),name=Q.postName(game,n,j),key=code+"|"+name;
      if(!byCode.has(key))byCode.set(key,{code,name,covered:0,need:0,temp:0});
      const stat=byCode.get(key);stat.need++;
      if(game.plan[n][k]!==Q.EMPTY)stat.covered++;
      if(game.plan[n][k]===Q.TEMP)stat.temp++;
    }
    return '<table class="previewCrew"><thead><tr><th>Poste</th><th>Couvertes</th><th>Libres</th></tr></thead><tbody>'+[...byCode.values()].sort((a,b)=>a.code.localeCompare(b.code,"fr",{numeric:true})).map(x=>'<tr><th>'+htmlText(x.code+" · "+x.name)+'</th><td>'+x.covered+' / '+x.need+(x.temp?' ('+x.temp+' renforts)':'')+'</td><td class="'+(x.need>x.covered?"gold":"green")+'">'+(x.need-x.covered)+'</td></tr>').join("")+'</tbody></table>';
  }
  function exactDistribution(allowExtra=false){
    const p=Q.autoDistribute(s,allowExtra);
    if(!p)return show("Répartition automatique","<p>Aucune journée modifiable sur ce mois.</p>");
    const game={...s,plan:p.plan},a=Q.loadReport(s);
    const report=line("Effectif total conservé",p.staffCount)+line("Agents disponibles pour les vacations à venir",p.availableCount)+
      line("Agents affectés aux prochaines vacations",p.used+" / "+p.availableCount)+
      line("Vacations à pourvoir",a.open+" → "+p.report.open,p.report.open?"gold":"green")+
      line("Heures à pourvoir",a.vacantHours+" → "+p.report.vacantHours+" h")+
      line("Heures supplémentaires",a.excess+" → "+p.report.excess+" h",p.report.excess?"gold":"green")+line("Cases modifiées",p.changes);
    const extraChoice=!p.allowExtra&&p.report.open&&!s.rules.strict&&!s.pendingRules?.strict?'<button id="tryExtra">Essayer avec les heures supplémentaires si nécessaire</button>':"";
    const unused=p.unused.length?'<details><summary>Agents sans vacation à venir ('+p.unused.length+')</summary><p>'+p.unused.map(agentName).join(", ")+'</p></details>':"";
    show("Répartition automatique · effectif fixe",'<p>Le calcul redistribue les postes sur votre équipe actuelle, sans nouvelle embauche ni nouveau renfort. Les journées clôturées, le service engagé, les congés et les repos fixés restent inchangés.</p>'+report+
      '<h3>Couverture par poste</h3>'+autoCoverage(game,p.from)+unused+
      (p.report.open?'<p class="gold">Certaines vacations restent libres : les contraintes des agents ou les heures contractuelles peuvent empêcher une couverture complète.</p>'+gapDetails(game,!p.allowExtra):'<p class="green">Toutes les vacations restantes sont couvertes.</p>')+extraChoice,
      p.changes?"Appliquer la répartition":null,()=>{
        if(!Q.valid(game))return toast("Répartition invalide. Planning actuel conservé.");
        tab="month";group=-1;change(()=>{s.plan=p.plan;return [];});window.scrollTo(0,0);
        toast("Répartition appliquée · "+p.staffCount+" agents conservés");
      });
    if($("tryExtra"))$("tryExtra").onclick=()=>{modal.close();exactDistribution(true);};
  }
  function redistribute(){
    const p=Q.balance(s,true);
    if(!p)return show("Dernier service","<p>Le service en cours est déjà engagé. Il ne reste plus de journée à répartir.</p>");
    const a=Q.loadReport(s),next={...s,plan:p.plan};
    const totals=line("Vacations à pourvoir",a.open+" → "+p.report.open,p.report.open?"gold":"green")+
      line("Heures à pourvoir",a.vacantHours+" → "+p.report.vacantHours+" h")+
      line("Heures supplémentaires",a.excess+" → "+p.report.excess+" h")+
      line("Vacations attribuées",p.added)+line("Vacations transférées",p.moves);
    const gaps=p.report.open?gapDetails(next):"";
    if(!p.moves&&!p.added)return show("Répartition actuelle",totals+
      '<p>'+(p.report.open?"Le calcul n’a trouvé aucune affectation supplémentaire sans dépasser les cibles. Consultez le détail des vacations libres.":"Toutes les vacations sont couvertes. Aucun échange proposé.")+'</p>'+gaps);
    const changes=p.plan.map((row,n)=>row.map((i,k)=>{
      const old=s.plan[n][k];
      return i===old?"":line("J"+(n+1)+" · "+post(k,n)+" · "+period(k),(old===Q.EMPTY?"Libre":agentName(old))+" → "+agentName(i));
    }).join("")).join("");
    const agents=p.report.people.map((t,j)=>{
      const before=a.people[j].hours;
      return before===t.hours?"":line(agentName(t.i)+" · "+Q.roles[Q.rankOf(t.i)],before+" → "+t.hours+" / "+t.limit+" h");
    }).join("");
    show("Répartir le mois",totals+
      '<p>La répartition utilise votre équipe sans ajouter d’heures supplémentaires. Elle peut déplacer des affectations manuelles. Les jours clôturés, le service engagé, les congés, les repos fixés et les renforts réservés restent inchangés.</p>'+
      (agents?'<details><summary>Heures par agent</summary>'+agents+'</details>':'')+
      '<details><summary>Vacations modifiées</summary>'+changes+'</details>'+gaps,"Appliquer",()=>{
        tab="month";change(()=>{s.plan=p.plan;return [];});window.scrollTo(0,0);
        toast("Planning mis à jour · "+p.report.open+" vacation(s) à pourvoir");
      });
  }
  function budgetOption(game,cost,auto=false){
    const required=cost>game.cash;
    return '<div class="hireBox"><label class="strict"><input type="checkbox" id="budgetChoice" '+(game.freeBudget||required||auto?"checked":"")+'>Budget libre</label>'+
      '<small>Les coûts restent visibles. Un solde négatif ne bloque ni les embauches ni la poursuite du jeu.</small>'+
      (required?'<small class="gold">Trésorerie insuffisante. Le budget libre est nécessaire pour cette embauche.</small>':"")+'</div>';
  }
  function guardBudget(game,cost){
    const box=$("budgetChoice");
    if(!box)return;
    const refresh=()=>{$("ok").disabled=!box.checked&&game.cash<cost;};
    box.onchange=refresh;refresh();
  }
  function contractSummary(p){
    return '<div class="hireNumbers">'+[2,1,0].map(g=>'<div>'+role(g)+'<b>+ '+p.counts[g]+'</b></div>').join("")+'</div>'+
      line("Frais d’embauche",money(p.cost))+line("Contrats jusqu’à la fin du mois",money(p.expense))+
      line("Solde après embauche",money(p.game.cash),colour(p.game.cash))+
      '<small>Le coût des contrats inclut les frais et les salaires, hors primes.</small>';
  }
  function simulateHiring(complete=false){
    const a=Q.loadReport(s),p=complete?Q.completeWithHiring(s,100):Q.staffingPlan(s,quota);
    if(!p)return;
    const n=p.recruits.length;
    const summary=line("Effectif",s.staff.length+" → "+p.game.staff.length)+
      line("Heures supplémentaires",a.excess+" → "+p.report.excess+" h","green")+
      line("Vacations à pourvoir",a.open+" → "+p.report.open)+
      line("Vacations transférées",p.moves)+
      (complete&&p.from>s.day?'<p>Le service en cours reste inchangé. Embauches disponibles à partir de la prochaine relève.</p>':"")+
      (p.report.excess?'<p class="gold">Les heures supplémentaires déjà effectuées restent comptabilisées.</p>':"");
    if(!n&&!p.moves&&!p.added)return show("Bilan du planning",summary+'<p>Aucune embauche nécessaire pour les vacations restantes.</p>');
    show(n?"Recruter "+n+" agent"+(n===1?"":"s")+" à "+(complete?100:quota)+" % ?":"Répartir sans embauche",summary+
      (n?contractSummary(p)+(complete?'<details><summary>Agents proposés</summary>'+p.recruits.map(i=>line(htmlText(Q.nameOf(i,p.game)),Q.roles[Q.rankOf(i)]+" · "+Q.totals(p.game,i).hours+" h")).join("")+'</details>':"")+budgetOption(s,p.cost,!complete):"")+
      '<p>La répartition peut modifier des affectations manuelles. Les jours clôturés, le service engagé, les congés, les repos fixés et les renforts réservés sont conservés.</p>',n?"Recruter et répartir":"Répartir",()=>{
        if(n)p.game.freeBudget=$("budgetChoice").checked;
        if(!Q.valid(p.game))return toast("Planning invalide. Aucun changement effectué.");
        s=p.game;undo=null;tab="month";group=-1;d=s.day;draw();window.scrollTo(0,0);
        toast(n+" embauche(s) · "+p.report.excess+" h supplémentaires restantes");
      });
    if(n)guardBudget(s,p.cost);
  }
  function hiring(){
    const a=Q.loadReport(s),base=Q.balance(s,true);
    const proposals=Q.candidates(s).map(i=>{
      const p=Q.hiringPreview(s,i,quota);
      const benefit=base.report.excess-p.report.excess;
      const filled=base.report.open-p.report.open;
      return {i,p,benefit,filled};
    }).sort((a,b)=>b.filled-a.filled||b.benefit-a.benefit||a.p.expense-b.p.expense);
    return '<div class="panel report hiring"><h2>Recrutement</h2>'+loadBar()+
      '<p>Après redistribution avec votre équipe seule, il resterait <b>'+base.report.excess+' h supplémentaires</b> et '+base.report.open+' poste(s) à pourvoir. Les gains affichés ci-dessous mesurent l’apport de la recrue par rapport à cette répartition.</p>'+
      '<div class="quota"><b>Temps de travail</b>'+[50,75,100].map(q=>'<button data-quota="'+q+'" aria-pressed="'+(q===quota)+'">'+q+' %</button>').join("")+'<span>Cible · '+Math.round(s.rules.target*quota/100)+' h</span></div>'+
      '<div class="hireBox"><div class="autoRow"><div><h3>Éviter les heures supplémentaires</h3><small>Le jeu répartit les vacations à venir et propose autant de recrues que nécessaire, à '+quota+' %.</small></div><button id="autoHire" class="primary">Simuler les embauches</button></div>'+
      '<label class="strict"><input id="freeBudget" type="checkbox" '+(s.freeBudget?"checked":"")+'>Budget libre · recruter même à découvert</label>'+
      '<small>Les dépenses restent comptabilisées. En mode classique, une trésorerie négative à la relève met fin à la campagne.</small></div>'+
      '<div class="row"><h3>Recruter un agent</h3><button class="primary" id="manualRecruit">'+icon("plus")+'Ajouter un agent</button></div><p>Après chaque embauche, un nouveau candidat de même qualification se présente. Le coût inclut les frais et salaires jusqu’à la fin du mois, hors primes.</p>'+
      '<div class="candidates">'+proposals.map(({i,p,benefit,filled},rank)=>'<div>'+badge(i)+'<h3>'+agentName(i)+'</h3>'+role(Q.rankOf(i))+
        (rank===0&&(benefit>0||filled>0)?'<p class="green">Meilleure couverture proposée</p>':'')+
        line("Heures confiées",p.hours+" h")+line("Heures sup. évitées",Math.max(0,benefit)+" h",benefit>0?"green":"")+
        line("Postes pourvus en plus",Math.max(0,filled))+line("Salaire / jour",money(p.wageDay))+line("Coût du contrat",money(p.expense))+
        '<button data-hire="'+i+'">Recruter · '+money(Q.hiring[Q.rankOf(i)])+'</button></div>').join("")+
      '</div></div>';
  }
  function leaveRow(r={start:"",end:""}){
    return '<div class="cpPeriod"><label>Du (inclus)<input type="date" class="cpStart" min="2000-01-01" max="2099-12-31" value="'+htmlText(r.start)+'"></label><label>Au (inclus)<input type="date" class="cpEnd" min="2000-01-01" max="2099-12-31" value="'+htmlText(r.end)+'"></label><button type="button" class="cpRemove" aria-label="Supprimer cette période de congés">Supprimer</button></div>';
  }
  function controlsPrefs(p,prefix="pref",qualifications=true,rank=p.qualifications[0]){
    const select=(name,options,value)=>'<select id="'+prefix+name+'">'+options.map(([k,label])=>'<option value="'+k+'" '+(k===value?"selected":"")+'>'+label+'</option>').join("")+'</select>';
    const anchor=p.cycle?.anchor||(setup?$("newMonth")?.value:s.month)+"-01",pattern=p.cycle?.pattern||"TTRRTTTRRTTRRR";
    return (qualifications?'<fieldset class="agentQualifications"><legend>Qualifications autorisées</legend>'+[2,1,0].map(g=>'<label class="strict"><input type="checkbox" id="'+prefix+'Grade'+g+'" '+(p.qualifications.includes(g)?"checked":"")+'>'+Q.roles[g]+'</label>').join("")+'</fieldset>':"")+
      '<label>Vacation'+select("Availability",[["both","Jour et nuit"],["day","Jour uniquement"],["night","Nuit uniquement"]],p.availability)+'</label>'+
      '<label>Jours de travail'+select("Weekend",[["both","Semaine et week-end"],["weekday","Du lundi au vendredi"],["weekend","Week-end uniquement"]],p.weekend)+'</label>'+
      '<label>Horaires autorisés'+select("Hours",[["any","Tous les horaires du poste"],["0618","Uniquement de 06 h à 18 h"]],p.hours)+'</label>'+ '<label>Coefficient salarial · CCN 1351'+select("Coefficient",Object.entries(Paie.grid).map(([c,v])=>[c+"",c.replace("AM","Maîtrise ").replace(/^E/,"Exploitation ")+" · "+Paie.euros(v)+" / mois"]),Paie.coefficient(p,rank))+'</label><small>Grille 2026 · selon l’emploi réellement exercé, pas le diplôme seul.</small>'+ '<label>Cycle de travail'+select("Cycle",[["free","Sans cycle imposé"],["223","2-2-3 (14 jours)"],["custom","Cycle personnalisé"]],p.cycle?(p.cycle.pattern==="TTRRTTTRRTTRRR"?"223":"custom"):"free")+'</label><div id="'+prefix+'CycleFields" class="cycleFields"><label>Premier jour du cycle<input type="date" id="'+prefix+'Anchor" value="'+htmlText(anchor)+'"></label><label>Motif du cycle<input type="text" id="'+prefix+'Pattern" maxlength="42" value="'+htmlText(pattern)+'"></label><small>T = travail (jour ou nuit), J = jour, N = nuit, R = repos. De 2 à 42 jours. Le motif continue d’un mois à l’autre ; le travail autorisé n’est pas une affectation garantie.</small></div>'+
      '<fieldset class="cpSettings"><legend>Congés payés (CP)</legend><div id="'+prefix+'CPPeriods">'+(p.paidLeave||[]).map(leaveRow).join("")+'</div><button type="button" id="'+prefix+'CPAdd">'+icon("plus")+'Ajouter une période de CP</button><small>Dates incluses, même sur plusieurs mois. Aucune vacation pendant ces dates, y compris une nuit qui se termine pendant les CP. Le nombre de jours calendaires n’est pas un solde légal de congés.</small></fieldset>';
  }
  function readPrefs(prefix,grades){
    return {paidLeave:[...$(prefix+"CPPeriods").querySelectorAll(".cpPeriod")].map(row=>({start:row.querySelector(".cpStart").value,end:row.querySelector(".cpEnd").value})).sort((a,b)=>a.start.localeCompare(b.start)),qualifications:grades||[0,1,2].filter(g=>$(prefix+"Grade"+g).checked),availability:$(prefix+"Availability").value,weekend:$(prefix+"Weekend").value,hours:$(prefix+"Hours").value,coefficient:$(prefix+"Coefficient").value,...($(prefix+"Cycle").value==="free"?{}:{cycle:{anchor:$(prefix+"Anchor").value,pattern:$(prefix+"Cycle").value==="223"?"TTRRTTTRRTTRRR":$(prefix+"Pattern").value.toUpperCase().replace(/\s/g,"")}})};
  }
  function linkPrefs(prefix){
    const availability=$(prefix+"Availability"),hours=$(prefix+"Hours");
    const sync=()=>{if(hours.value==="0618")availability.value="day";availability.disabled=hours.value==="0618";};
    hours.onchange=sync;sync();
    const cycle=$(prefix+"Cycle"),pattern=$(prefix+"Pattern");
    const syncCycle=()=>{$(prefix+"CycleFields").hidden=cycle.value==="free";pattern.disabled=cycle.value!=="custom";if(cycle.value==="223")pattern.value="TTRRTTTRRTTRRR";};
    cycle.onchange=syncCycle;syncCycle();
    const list=$(prefix+"CPPeriods");
    list.onclick=e=>{if(e.target.closest(".cpRemove"))e.target.closest(".cpPeriod").remove();};
    $(prefix+"CPAdd").onclick=()=>{if(list.children.length>=100)return;list.insertAdjacentHTML("beforeend",leaveRow());list.lastElementChild.querySelector(".cpStart").focus();};
  }
  function showAgentSettings(){
    if(!setup&&!Q.canAdd(s))return show("Paramètres agents","<p>La campagne est terminée.</p>");
    const ids=setup?Q.initialStaff().filter(i=>!excluded.includes(i)):s.staff.filter(i=>!Q.leaving(s,i));
    const rows=ids.map(i=>({id:i,name:rawName(i),prefs:currentPrefs(i)}));
    if(setup)draftRecruits.forEach((p,j)=>rows.push({id:"draft-"+j,name:p.name,prefs:p.options||Q.defaultPrefs(p.grade,p.aps,p.availability)}));
    if(!rows.length)return show("Paramètres agents","<p>Aucun agent dans l’équipe.</p>");
    show("Paramètres agents",'<p>Sélectionnez un agent pour régler ses qualifications, jours, horaires, coefficient salarial et congés payés.</p><input id="settingsSearch" type="search" placeholder="Rechercher un agent" aria-label="Rechercher un agent"><div class="agentSettingsList">'+rows.map(({id,name,prefs})=>'<button class="settingsRow" data-settings-choice="'+id+'"><span><b>'+htmlText(name)+'</b><small>'+prefs.qualifications.map(g=>Q.roles[g]).join(" + ")+' · '+prefsSummary(prefs)+' · '+(prefs.paidLeave?.length?prefs.paidLeave.length+" période(s) CP · ":"")+(prefs.coefficient||Paie.defaultCoefficient(prefs.qualifications[0]))+'</small></span>'+icon("pencil")+'</button>').join("")+'</div>');
    const buttons=[...$("content").querySelectorAll("[data-settings-choice]")];
    $("settingsSearch").oninput=()=>{const q=$("settingsSearch").value.toLocaleLowerCase("fr");buttons.forEach((b,j)=>{b.hidden=!rows[j].name.toLocaleLowerCase("fr").includes(q);});};
    buttons.forEach(b=>b.onclick=()=>{modal.close();editAgentSettings(b.dataset.settingsChoice);});
  }
  function editAgentSettings(id){
    const draft=setup&&String(id).startsWith("draft-"),j=draft?Number(String(id).slice(6)):-1,i=Number(id),p=draft?draftRecruits[j]:null;
    if(draft&&!p||!draft&&(setup?!Q.initialStaff().includes(i):!Q.canAdd(s)||!s.staff.includes(i)||Q.leaving(s,i)))return;
    const original=draft?(p.options||Q.defaultPrefs(p.grade,p.aps,p.availability)):currentPrefs(i),name=draft?p.name:rawName(i);
    show("Paramètres · "+htmlText(name),'<p>'+(setup?"Appliqué dès le premier jour de la campagne.":s.desk.active?"La journée en cours est conservée. Les nouveaux paramètres s’appliqueront à la prochaine relève.":"Appliqué aux vacations à venir ; les journées clôturées restent intactes.")+'</p><div class="hireBox">'+controlsPrefs(original,"pref",true,draft?p.grade:Q.rankOf(i))+'</div>'+(setup?"":'<label class="strict"><input id="prefsBalance" type="checkbox" checked>Redistribuer les vacations et rechercher les remplaçants automatiquement</label>')+'<p class="red" id="prefsError" role="alert"></p>',"Enregistrer",()=>{});
    linkPrefs("pref");
    $("ok").onclick=()=>{
      const prefs=readPrefs("pref");
      if(!Q.paidLeaveOK(prefs.paidLeave)){$("prefsError").textContent="Congés payés : dates valides, début avant ou égal à la fin, sans chevauchement.";return;}
      if(!Q.prefsOK(prefs)){$("prefsError").textContent="Vérifiez les qualifications et le motif / la date du cycle.";return;}
      if(setup){
        if(draft)draftRecruits[j]={...p,options:prefs};else draftAgentPrefs={...draftAgentPrefs,[i]:prefs};
        initialCount();saveDraft(readRules());modal.close();toast("Paramètres de "+name+" enregistrés");return;
      }
      const copy=JSON.parse(JSON.stringify(s)),result=Q.updateAgentPrefs(copy,i,prefs,$("prefsBalance").checked);
      if(!result||!Q.valid(copy)){$("prefsError").textContent="Impossible d’appliquer les paramètres. Le planning actuel est conservé.";return;}
      const cpChanged=JSON.stringify(original.paidLeave||[])!==JSON.stringify(prefs.paidLeave);
      const redistribute=$("prefsBalance").checked;
      modal.close();s=copy;undo=null;refreshTeam();
      if(cpChanged){
        let sync={updated:0,failed:0};
        try{
          sync=NavigationMois.syncPaidLeave(localStorage,Q,s,i,prefs.paidLeave,redistribute);
          const cached=JSON.parse(localStorage.getItem(annualKey)||"null");
          if(cached?.months?.length===12&&cached.months.every(Q.valid)){
            cached.months.forEach(g=>NavigationMois.applyPaidLeave(Q,s,g,i,prefs.paidLeave,redistribute));
            annualMonths=mergePreparedMonths(cached.months);localStorage.setItem(annualKey,JSON.stringify({months:annualMonths}));
          }
        }catch{sync.failed++;}
        const vac=result.removed.filter(r=>r.i===i),remaining=vac.filter(r=>s.plan[r.d][r.k]===Q.EMPTY).length;
        show("Congés payés enregistrés",'<p>'+vac.length+' vacation(s) libérée(s) · '+(vac.length-remaining)+' couverte(s) · '+remaining+' à pourvoir.</p>'+
          (vac.length?'<h3>Remplacements du mois</h3>'+vac.map(r=>line(fullDate(r.d)+' · '+post(r.k,r.d)+' · '+period(r.k),s.plan[r.d][r.k]>=0?agentName(s.plan[r.d][r.k]):s.plan[r.d][r.k]===Q.TEMP?"Renfort":"À pourvoir",s.plan[r.d][r.k]===Q.EMPTY?"red":"green")).join(""):"")+
          '<p>'+sync.updated+' autre(s) mois sauvegardé(s) actualisé(s). '+(sync.failed?"Certains mois n’ont pas pu être enregistrés. Vérifiez-les manuellement.":"Les périodes sont reprises dans les futurs mois générés.")+'</p>'+
          (remaining?'<p>Utilisez « Compléter avec embauches » pour les vacations encore vacantes.</p>':""));
      }else toast("Paramètres enregistrés · "+result.removed.length+" vacation(s) réexaminée(s)");
    };
  }
  function addAgentForm(preset=null){
    if(!setup&&!Q.canAdd(s))return show("Ajouter un agent","<p>La campagne est terminée ou il ne reste plus de vacations modifiables.</p>");
    const future=setup?"L’agent intégrera l’équipe de départ.":s.desk.active?"L’agent intégrera l’équipe à la prochaine relève.":"L’agent sera disponible immédiatement.";
    show("Ajouter un agent",'<p>'+future+'</p><div class="hireBox"><label>Nom et prénom<input id="newAgentName" type="text" maxlength="60" autocomplete="off" placeholder="Nom de l’agent" required></label>'+
      '<label>Qualification principale<select id="newAgentGrade"><option value="2">APS</option><option value="1">SSIAP 1</option><option value="0">SSIAP 2</option></select></label>'+
      '<label class="strict" id="multiAgent" hidden><input type="checkbox" id="newAgentAPS">Également qualifié APS</label>'+
      '<label>Contrat<select id="newAgentQuota"><option value="100">Temps plein (100 %)</option><option value="75">Temps partiel (75 %)</option><option value="50">Temps partiel (50 %)</option></select></label>'+
      controlsPrefs(Q.defaultPrefs(2),"newAgent",false)+
      '<p id="newAgentCost"></p></div>'+(setup?"":'<label class="strict"><input id="newAgentBalance" type="checkbox" checked>Rééquilibrer le planning et couvrir les vacations disponibles</label><label class="strict"><input id="newAgentBudget" type="checkbox" '+(s.freeBudget?"checked":"")+'>Budget libre (ajouter même à découvert)</label>')+'<div id="duplicate43"></div><p class="red" id="newAgentError" role="alert"></p>',preset?"Confirmer l’embauche":"Ajouter l’agent",()=>{});
    const getProfile=()=>{
      const grade=+$("newAgentGrade").value,aps=grade!==2&&$("newAgentAPS").checked,options=readPrefs("newAgent",Q.defaultPrefs(grade,aps).qualifications);
      return {name:Q.cleanName($("newAgentName").value),grade,quota:+$("newAgentQuota").value,availability:options.availability,aps,options};
    };
    if(preset){
      $("newAgentGrade").value=String(preset.grade);
      $("newAgentQuota").value=String(preset.quota);
      $("newAgentAPS").checked=preset.aps;
      $("newAgentAvailability").value=preset.availability;
      $("newAgentCoefficient").value=Paie.defaultCoefficient(preset.grade);
    }
    linkPrefs("newAgent");
    const update=()=>{
      const p=getProfile(),target=setup?Number($("limit").value):(s.pendingRules||s.rules).target;
      $("multiAgent").hidden=p.grade===2;
      $("newAgentCost").textContent="Cible : "+Math.round(target*p.quota/100)+" h/mois · Embauche : "+money(Q.hiring[p.grade]);
      if(!setup&&s.cash<Q.hiring[p.grade]&&!preset)$("newAgentBudget").checked=true;
    };
    $("newAgentName").oninput=()=>{
      $("duplicate43").innerHTML="";$("newAgentError").textContent="";
    };
    $("newAgentGrade").onchange=()=>{$("newAgentCoefficient").value=Paie.defaultCoefficient(+$("newAgentGrade").value);update();};$("newAgentQuota").onchange=update;
    update();
    $("ok").onclick=()=>{
      const p=getProfile(),error=$("newAgentError");
      if(!Q.paidLeaveOK(p.options.paidLeave)){error.textContent="Vérifiez les dates des congés payés : périodes valides et sans chevauchement.";return;}
      if(!Q.profileOK(p)){error.textContent="Saisissez un nom valide de 1 à 60 caractères."; $("newAgentName").focus();return;}
      if(setup){
        const r=readRules();
        if(!Q.rulesOK(r)){error.textContent="Vérifiez les paramètres de postes et d’horaires avant d’ajouter l’agent.";return;}
        draftRecruits.push(p);initialCount();saveDraft(readRules());modal.close();toast(p.name+" ajouté à l’équipe de départ");return;
      }
      const homonym=$("homonym43")?.checked===true;
      const existing=Effectifs.sameName(s,p.name);
      if(existing!==undefined&&!homonym){
        $("duplicate43").innerHTML='<p class="gold">'+agentName(existing)+' figure déjà dans l’effectif · '+Q.totals(s,existing).hours+' h planifiées.</p><label class="strict"><input id="homonym43" type="checkbox">Il s’agit d’une autre personne qui porte le même nom.</label>';
        $("homonym43").focus();return;
      }
      const freeBudget=$("newAgentBudget").checked,redistribute=$("newAgentBalance").checked;
      if(!freeBudget&&s.cash<Q.hiring[p.grade]){error.textContent="Trésorerie insuffisante pour cette embauche.";return;}
      const hired=Effectifs.recruitment(s,p,{freeBudget,redistribute,homonym});
      if(!hired){error.textContent="Embauche impossible. Aucun changement effectué.";return;}
      $("ok").disabled=true;
      modal.close();s=hired.game;undo=null;
      if(tab==="config"){refreshTeam();toast(p.name+" ajouté · "+Q.totals(s,hired.i).hours+" h planifiées");return;}
      if(!s.desk.active){tab="month";group=-1;service="all";underTarget=false;d=s.day;}
      const saved=draw();
      if(preset)team43({i:hired.i,redistribute,saved});
      else toast(p.name+" ajouté · "+Q.totals(s,hired.i).hours+" h planifiées");
    };
    $("newAgentName").onkeydown=e=>{if(e.key==="Enter"&&!e.isComposing){e.preventDefault();if(preset)$("ok").focus();else $("ok").click();}};
    $("newAgentName").focus();
  }
  function confirmHire(i){
    const p=Q.hiringPreview(s,i,quota),base=Q.balance(s,true),r=Q.rankOf(i);
    if(!p)return;
    const duties=p.plan.map((row,n)=>{
      const k=row.indexOf(i);return k<0?"":line("J"+(n+1)+" · "+post(k,n),times(n,k));
    }).join("");
    const delta=base.report.cost-p.report.cost;
    show("Recruter "+agentName(i)+" ?",'<p>'+Q.roles[r]+' · '+quota+' % · '+p.limit+' h de cible mensuelle</p>'+
      line("Embauche immédiate",money(Q.hiring[r]))+line("Salaire par jour",money(p.wageDay))+line("Coût total hors primes",money(p.expense))+
      line("Économie sur les heures sup.",money(delta))+line("Heures sup. restantes",p.report.excess+" h")+
      '<details><summary>Vacations proposées · '+p.hours+' h</summary>'+(duties||'<p>Aucune vacation compatible à reprendre.</p>')+'</details>'+
      budgetOption(s,Q.hiring[r])+
      '<label class="strict"><input type="checkbox" id="applyHiring" checked>Rééquilibrer l’équipe et compléter les postes libres dès l’embauche</label>'+
      '<p>Les transferts concernent les jours à venir, y compris les affectations manuelles. Décochez pour conserver le planning actuel.</p>',"Recruter",()=>{
        const copy={...s,freeBudget:$("budgetChoice").checked};
        if(Q.hire(copy,i,quota,$("applyHiring").checked)){
          s=copy;undo=null;draw();toast(rawName(i)+" rejoint votre équipe");
        }else toast("Embauche impossible. Vérifiez le budget et la disponibilité du candidat.");
      });
    guardBudget(s,Q.hiring[r]);
  }
  const delta=n=>(n>0?"+":"")+n;
  const clock=t=>t.replace(":"," h ");
  const timeLabel=m=>clock(m.time)+(+m.time.slice(0,2)<6?" · lendemain":"");
  // Les six planches sont chargées à la demande. Le texte reste lisible hors connexion.
  const stamp32=t=>new Date(monthDate(t.d+Math.floor(t.at/1440))).toISOString().slice(0,10).split("-").reverse().join("/")+" · "+Q.clockAt(t.at);
  function equipmentButton(){
    const out=(s.loans||[]).filter(x=>!x.back);
    return '<button class="gear32" data-gear>'+icon("folder")+' Registre du matériel <b class="'+(out.length?"gold":"green")+'">'+out.length+' en prêt</b></button>';
  }
  function loanReport(n){
    const lines=(s.loans||[]).filter(x=>x.d<=n&&(!x.back||x.back.d>=n));
    return lines.length?'<div class="rollReport"><b>Matériel du PC</b>'+lines.map(x=>'<p>'+Q.equipment[x.asset]+' · '+agentName(x.i)+' · '+stamp32(x)+
      (x.back&&x.back.d<=n?' · Rendu le '+stamp32(x.back):' · <b class="gold">À récupérer</b>')+'</p>').join("")+'</div>':"";
  }
  function equipmentDesk(){
    const loans=s.loans||[],now=Q.deskTime(s),team=Q.borrowers(s);
    const open=loans.filter(x=>!x.back);
    const available=Q.equipment.map((name,i)=>({name,i})).filter(({i})=>!open.some(x=>x.asset===i));
    const eligible=available.filter(x=>!now||!loans.some(l=>l.asset===x.i&&l.d===now.d&&l.at===now.at));
    const form=team.length&&eligible.length?'<div class="issue32"><label>Matériel disponible<select id="asset32">'+
      eligible.map(x=>choice29(x.i,x.name,-1)).join("")+'</select></label><label>Agent présent<select id="holder32">'+
      team.map(x=>choice29(x.i,rawName(x.i)+" · "+Q.postCode(s,s.day,x.k),-1)).join("")+'</select></label><button class="primary" id="lend32">Enregistrer la remise</button></div>':
      '<p>'+(team.length&&available.length?"Les nouvelles remises seront disponibles au prochain événement.":available.length?"Les remises sont possibles pendant un événement, à un agent présent et disponible.":"Tout le matériel est en prêt.")+'</p>';
    show("Registre du matériel",'<div class="caseHead32">'+thumbnail({task:"equipment"},"Clés et badges du PC")+'<div><strong>'+available.length+' / '+Q.equipment.length+' disponibles</strong><small>'+(now?stamp32(now):"Consultation hors intervention")+'</small></div></div>'+
      form+'<h3>Matériel à récupérer</h3>'+(open.map(x=>'<div class="ticket32"><b>'+Q.equipment[x.asset]+'</b><p>'+agentName(x.i)+' · '+stamp32(x)+'</p>'+
        (now?'<button data-return-asset="'+loans.indexOf(x)+'">Confirmer la restitution</button>':"")+'</div>').join("")||'<p>Aucun prêt en cours.</p>')+
      (loans.length?'<div class="row"><strong>Historique</strong><button id="loansCSV">'+icon("download")+' CSV</button></div>'+
        loans.slice().reverse().filter(x=>x.back).map(x=>'<p>'+Q.equipment[x.asset]+' · '+agentName(x.i)+'<br>'+stamp32(x)+' → '+stamp32(x.back)+'</p>').join(""):"")+
      '<p id="loanInfo32" class="gold" role="status"></p>');
    function refresh(ok){
      if(!ok){$("loanInfo32").textContent="Remise déjà enregistrée à cette heure. Choisissez un autre matériel ou attendez le prochain événement.";return;}
      modal.close();draw(null,"keys");equipmentDesk();
    }
    if($("lend32"))$("lend32").onclick=()=>refresh(Q.lend(s,+$("asset32").value,+$("holder32").value));
    $("content").querySelectorAll("[data-return-asset]").forEach(b=>b.onclick=()=>refresh(Q.returnLoan(s,+b.dataset.returnAsset)));
    if($("loansCSV"))$("loansCSV").onclick=()=>downloadCSV("Materiel-"+s.month+".csv",[["Matériel","Agent","Remise","Restitution"],...loans.map(x=>[Q.equipment[x.asset],safeCSVName(rawName(x.i)),stamp32(x),x.back?stamp32(x.back):"À récupérer"])]);
  }
  function picture32(index){
    const sheet=Math.floor(index/16),x=index%4,y=Math.floor(index/4)%4;
    return '<span class="picture32" aria-hidden="true" style="background-image:url(scenes-'+sheet+'.webp?v=37);background-position:'+x*100/3+'% '+y*100/3+'%"></span>';
  }
  function thumbnail(m,title,kind="mini32"){
    const idx=Q.sceneFor(m);
    return '<button type="button" class="thumb32 '+kind+'" data-scene="'+idx+'" aria-label="Agrandir · '+htmlText(title)+'">'+picture32(idx)+
      (kind==="lead32"?'<span class="expand32">'+icon("zoom")+' Agrandir</span>':"")+'</button>';
  }
  function enlarge(button){
    const view=$("sceneView"),idx=+button.dataset.scene;
    view.innerHTML='<div class="row"><h2 id="sceneTitle">'+htmlText(button.getAttribute("aria-label").slice(11))+'</h2><button aria-label="Fermer" id="sceneClose">'+icon("cross")+'</button></div><div class="full32">'+picture32(idx)+'</div>';
    const bank=idx>=208?208:176;
    if(idx>=bank&&idx<bank+16){
      const swap=document.createElement("button"),title=$("sceneTitle").textContent;
      let ref=idx<bank+8;
      swap.id="swap36";swap.textContent=ref?"Voir l’alerte":"Voir la référence";
      swap.onclick=()=>{
        ref=!ref;
        view.querySelector(".full32").innerHTML=picture32(bank+(ref?0:8)+idx%8);
        $("sceneTitle").textContent=title.split(" · ")[0]+(ref?" · Référence":" · Alerte");
        swap.textContent=ref?"Voir l’alerte":"Voir la référence";
      };
      view.append(swap);
    }
    $("sceneClose").onclick=()=>view.close();
    view.showModal();
  }
  const state32={waiting:"À reprendre",assigned:"En cours",closed:"Clôturé",sending:"À transmettre",open:"Non clôturé"};
  const caseTitle=x=>x.m.task==="round"?"Ronde non assurée":x.m.title;
  const assignedTo=x=>!x.response?"":teamName40(x.response,"Responsable de permanence");
  function ticket(x,prioritize=false){
    const {m,d,response,status,id,source}=x;
    const desc=m.task==="round"?"Contrôler les trois points du circuit.":m.call;
    return '<article class="ticket32" data-status="'+status+'"><div class="caseHead32">'+thumbnail(m,caseTitle(x))+'<div><small>'+id+' · '+timeLabel(m)+'</small><strong>'+caseTitle(x)+'</strong><span>'+locationName(m.place,d)+' · '+(m.r?"APS":"SSIAP")+'</span></div></div>'+
      '<p>'+desc+'</p>'+(source.note?'<p class="observation31">Équipe sortante · '+htmlText(source.note)+'</p>':"")+
      '<div class="caseState32"><b class="'+(status==="closed"?"green":"gold")+'">'+state32[status]+'</b> <span>'+(status==="open"?"Fin de campagne":"J"+(d+2)+" · "+x.due+(response?" → "+Q.clockAt(x.end):""))+'</span></div>'+
      (response?'<p>'+htmlText(assignedTo(x))+' · '+htmlText(Q.describe(response).choices[response.option].label)+'</p>'+(response.note?'<p class="observation31">Équipe entrante · '+htmlText(response.note)+'</p>':""):"")+
      (prioritize?'<button data-first-case="'+m.route+'">Reprendre en premier à 06 h 35</button>':"")+'</article>';
  }
  function incoming(m){
    if(!m.follow)return "";
    const x=Q.followups(s).find(t=>t.status==="waiting"&&t.d===s.day-1&&t.due===m.time);
    return x?'<section class="handover32"><h3>Dossier transmis · J'+s.day+'</h3>'+ticket(x)+'</section>':"";
  }
  function briefing32(){
    const items=Q.followups(s).filter(x=>x.status==="waiting").sort((a,b)=>a.due.localeCompare(b.due));
    if(!items.length)return "";
    return '<section class="handover32"><div class="caseHead32">'+thumbnail({task:"briefing"},"Relève du matin")+'<h3>Relève du matin · '+items.length+' dossier'+(items.length>1?"s":"")+'</h3></div>'+
      (s.desk.pending?.length===2?'<p>Choisissez le premier circuit à contrôler. Les horaires des appels restent fixes.</p>':"")+
      items.map(x=>ticket(x,!x.carry&&x.due==="07:05")).join("")+'</section>';
  }
  function casebook(){
    const items=Q.followups(s).reverse(),closed=items.filter(x=>x.status==="closed").length;
    if(!items.length)return "";
    return '<details class="book32"><summary>Cahier de relève · '+(items.length-closed)+' en attente · '+closed+' clôturé'+(closed>1?"s":"")+'</summary>'+
      '<div class="caseHead32 bookHead32">'+thumbnail({task:"book"},"Cahier de relève")+'<label><input type="checkbox" class="onlyOpen32"> Dossiers non clôturés</label><button class="caseCSV32">'+icon("download")+' CSV</button></div>'+
      '<div class="cases32">'+items.sort((a,b)=>Number(a.status==="closed")-Number(b.status==="closed")).map(x=>ticket(x)).join("")+'</div></details>';
  }
  function exportTickets(){
    const date=n=>new Date(monthDate(n)).toISOString().slice(0,10);
    const rows=[["Dossier","Date du constat","Heure","Secteur","Événement","Observation de départ","État","Date de reprise prévue","Heure prévue","Intervenant","Décision","Fin prévue","Clôture","Observation de reprise"]];
    for(const x of Q.followups(s)){
      const j=Q.indexOfId(Q.settings(s,x.d),Q.posts.indexOf(x.m.place));
      rows.push([x.id,date(x.d+Number(Q.serviceMinute(x.m.time)>=1440)),x.m.time,safeCSVName(j<0?x.m.place:postText(j*2,x.d)),caseTitle(x),
        safeCSVName(x.source.note||""),state32[x.status],date(x.d+1),x.due,safeCSVName(assignedTo(x)),
        x.response?Q.describe(x.response).choices[x.response.option].label:"",x.response?Q.clockAt(x.end):"",x.status==="closed"?Q.clockAt(x.end):"",safeCSVName(x.response?.note||"")]);
    }
    downloadCSV("Releves-"+s.month+".csv",rows);
  }
  document.addEventListener("click",ev=>{
    const b=ev.target.closest("button");
    if(!b)return;
    if(b.dataset.scene!=null)return enlarge(b);
    if(b.classList.contains("caseCSV32"))return exportTickets();
    if(b.dataset.firstCase!=null&&Q.prioritize(s,+b.dataset.firstCase)){
      draw();toast("Ordre des contrôles mis à jour.");
    }
  });
  const videoMode=(on,id="videoDuty",extended=true)=>'<label class="doubleDuty"><input id="'+id+'" type="checkbox" '+(on?"checked":"")+'><span><b>Veille vidéo</b><small>Comparez les images et organisez les contrôles avec les équipes APS et SSIAP.</small></span></label>'+
    '<label class="doubleDuty extension37"><input id="'+id+'Plus" type="checkbox" '+(extended?"checked ":"")+(on?"":"disabled")+'><span><b>Caméras 09 à 16</b><small>Une alerte chaque nuit sur 16 secteurs. Décochez pour garder les 8 premiers secteurs et environ une alerte tous les deux jours.</small></span></label>';
  const labels37={alert:"À examiner",sent:"En route",report:"Retour reçu",pending:"Relève à 08:05",checking:"Contrôle en cours",closed:"Clôturé",unfinished:"Non clôturé"};
  const open37=x=>x&&x.state!=="closed";
  const stage37=x=>x?.morning?"inspection":x?.received?"field":x?"camera":"reference";
  const when37=(x,at)=>stamp32({d:x.d,at});
  const owner37=r=>teamName40(r,r.option===2?"PC site":"Permanence");
  const pinKey="quart-de-nuit.cameras.1";
  let pins=new Set();
  try{
    const ids=JSON.parse(localStorage.getItem(pinKey)||"[]");
    if(Array.isArray(ids))pins=new Set(ids.filter(i=>Number.isInteger(i)&&i>=0&&i<16));
  }catch{}
  function wallButton(){
    const feeds=Q.videoWall(s),items=feeds.flatMap(f=>f.cases);
    const ready=items.find(x=>x.ready),open=items.filter(open37);
    const text=ready?feeds[ready.sector].tag+" · "+labels37[ready.state]:open.length?open.length+" à suivre":"16 vues";
    return '<button class="gear32 wallLink37" data-wall>'+icon("monitor")+' Mur de caméras <b class="'+(open.length?"gold":"green")+'">'+text+'</b></button>';
  }
  function exportVideo(feeds){
    const rows=[["Caméra","Secteur","Équipe","Date et heure","État du dossier","Étape","Intervenant","Décision","Frais EUR","Observation","Compte rendu"]];
    for(const f of feeds)for(const x of f.cases){
      const base=[f.tag,f.place,f.r?"APS":"SSIAP"];
      if(!x.alert)rows.push([...base,when37(x,Q.serviceMinute(x.time)),labels37[x.state],"Alerte","","","","",""]);
      for(const r of [x.alert,x.field,x.morning].filter(Boolean)){
        const m=Q.describe(r),c=m.choices[r.option],d=x.d+Number(r.task==="inspection");
        rows.push([...base,stamp32({d,at:Q.serviceMinute(m.time)}),labels37[x.state],m.title,safeCSVName(owner37(r)),c.label,c.fee,safeCSVName(r.note||""),resultText(r,d,m,c,true)]);
      }
    }
    downloadCSV("Videosurveillance-"+s.month+".csv",rows);
  }
  function wallDesk(camera,backToBook){
    const feeds=Q.videoWall(s),items=feeds.flatMap(f=>f.cases);
    let filter="all",visible=feeds,scroll=0,timer=null;
    const stopReplay=()=>{
      clearInterval(timer);timer=null;
      if($("play45"))$("play45").textContent="Revoir la séquence";
    };
    modal.addEventListener("close",stopReplay,{once:true});
    const top=f=>f.cases[0],priority=f=>top(f)?.ready?0:open37(top(f))?1:pins.has(f.sector)?2:3;
    const amount=items.filter(open37).length;
    const tile=f=>{
      const x=top(f),idx=Q.sceneFor({task:stage37(x),sector:f.sector});
      return '<button data-feed="'+f.sector+'" class="feed37 '+(x?.ready?"alert37":open37(x)?"open37":"")+'">'+
        '<span class="frame37">'+picture32(idx)+'<strong>'+f.tag+'</strong>'+(pins.has(f.sector)?'<i aria-label="Favori">★</i>':"")+
        (x?'<small>'+when37(x,Q.serviceMinute(x.time)).slice(0,5)+' · '+x.time+'</small>':"")+'</span>'+
        '<b>'+f.place+'</b><span class="state37">'+(x?labels37[x.state]:"Référence")+'</span></button>';
    };
    function grid(focus){
      $("wallBody").innerHTML='<div class="wallSummary37"><span>16 secteurs · simulation</span><strong>'+items.length+' alerte'+(items.length===1?"":"s")+'</strong></div>'+
        '<div class="wallFilters37" role="group" aria-label="Filtrer les caméras">'+
        [["all","Toutes"],["open","À suivre · "+amount],["pins","Favoris · "+pins.size],["log","Historique"]].map(([key,title])=>'<button data-camfilter="'+key+'" aria-pressed="'+(filter===key)+'">'+title+'</button>').join("")+'</div>'+
        '<div class="screen37" id="wallTiles"></div><div class="wallFoot37"><small>Vues illustrées de référence ou du dernier événement. La consultation ne fait pas avancer le quart.</small><button id="camCSV">'+icon("download")+' CSV</button></div>';
      const refresh=()=>{
        visible=feeds.filter(f=>filter==="all"||(filter==="open"?open37(top(f)):filter==="pins"?pins.has(f.sector):f.cases.length)).sort((a,b)=>priority(a)-priority(b)||a.sector-b.sector);
        document.querySelectorAll("[data-camfilter]").forEach(b=>b.setAttribute("aria-pressed",b.dataset.camfilter===filter));
        $("wallTiles").innerHTML=visible.length?visible.map(tile).join(""):'<p>'+(filter==="pins"?"Ouvrez une caméra et ajoutez-la aux favoris.":filter==="open"?"Aucun contrôle vidéo en attente.":"Aucun événement vidéo ce mois-ci.")+'</p>';
        $("camCSV").disabled=!visible.some(f=>f.cases.length);
      };
      $("camCSV").onclick=()=>exportVideo(visible);
      $("wallBody").querySelectorAll("[data-camfilter]").forEach(b=>b.onclick=()=>{filter=b.dataset.camfilter;refresh();});
      $("wallTiles").onclick=ev=>{
        const b=ev.target.closest("[data-feed]");if(!b)return;
        scroll=modal.scrollTop;detail(feeds[+b.dataset.feed]);
      };
      refresh();
      if(focus!=null){
        const back=$("wallTiles").querySelector('[data-feed="'+focus+'"]')||$("wallBody").querySelector('[aria-pressed="true"]');
        back?.focus({preventScroll:true});modal.scrollTop=scroll;
      }
    }
    function detail(f){
      const x=top(f),sector=f.sector,frames=centre45(Q).frames(x);
      const frame=(task,label)=>'<button data-wallphoto="'+Q.sceneFor({task,sector})+'" aria-pressed="'+(task===stage37(x))+'"><span class="frame37">'+picture32(Q.sceneFor({task,sector}))+'</span>'+label+'</button>';
      const log=item=>{
        const lines=[item.alert,item.field,item.morning].filter(Boolean).map(r=>{
          const m=Q.describe(r),c=m.choices[r.option],d=item.d+Number(r.task==="inspection");
          return '<div class="camLine37">'+thumbnail(m,m.title)+'<div><small>'+stamp32({d,at:Q.serviceMinute(m.time)})+'</small><b>'+htmlText(owner37(r))+' · '+money(c.fee)+'</b>'+
            '<p>'+htmlText(resultText(r,d,m,c,true))+'</p>'+(r.note?'<p class="note37">'+htmlText(r.note)+'</p>':"")+'</div></div>';
        }).join("");
        const status=item.state==="sent"?"Retour prévu à "+Q.clockAt(item.arrival):item.state==="checking"?"Fin prévue à "+Q.clockAt(item.close):labels37[item.state];
        const report=item.received&&!item.field?'<p>'+Q.describe({task:"field",sector,time:Q.clockAt(item.arrival)}).call+'</p>':"";
        return '<article class="camLog37"><div><strong>J'+(item.d+1)+' · '+status+'</strong><b>'+money(item.cost)+'</b></div>'+
          (lines||'<p>'+when37(item,Q.serviceMinute(item.time))+' · Observation à consigner au PC.</p>')+report+'</article>';
      };
      $("wallBody").innerHTML='<div class="menu37"><button id="camBack">‹ Toutes les vues</button><button id="camPin"></button></div>'+
        '<div class="detail37"><section><div class="caption37"><strong>'+f.tag+' · '+f.place+'</strong><b>'+(f.r?"APS":"SSIAP")+'</b></div>'+
        '<div class="full32" id="camView">'+picture32(Q.sceneFor({task:stage37(x),sector}))+'</div>'+
        (frames.length>1?'<div class="play45"><button id="play45">Revoir la séquence</button><b id="frame45">'+frames.at(-1).label+'</b></div>':"")+
        '<div class="strip37">'+frames.map(t=>frame(t.task,t.label)).join("")+'</div>'+
        (x?.ready?'<button id="camAct" class="primary">Traiter au PC '+icon("right")+'</button>':"")+'</section>'+
        '<section>'+(f.cases.map(log).join("")||'<p>Vue de référence · Aucun événement consigné pour cette caméra.</p>')+'</section></div>';
      const pin=$("camPin");
      const refresh=()=>{pin.textContent=pins.has(sector)?"★ Retirer des favoris":"☆ Ajouter aux favoris";pin.setAttribute("aria-pressed",pins.has(sector));};
      pin.onclick=()=>{
        if(pins.has(sector))pins.delete(sector);else pins.add(sector);
        try{localStorage.setItem(pinKey,JSON.stringify([...pins]));}catch{pin.title="Favoris conservés pendant cette session uniquement";}
        refresh();
      };
      refresh();
      $("camBack").onclick=()=>{stopReplay();grid(sector);};
      const photos=[...$("wallBody").querySelectorAll("[data-wallphoto]")];
      function display(i){
        $("camView").innerHTML=picture32(+photos[i].dataset.wallphoto);
        photos.forEach((b,j)=>b.setAttribute("aria-pressed",i===j));
        if($("frame45"))$("frame45").textContent=frames[i].label;
      }
      photos.forEach((b,i)=>b.onclick=()=>{stopReplay();display(i);});
      if($("play45"))$("play45").onclick=()=>{
        if(timer!=null)return stopReplay();
        let i=0;display(i);$("play45").textContent="Arrêter";
        timer=setInterval(()=>{
          if(!modal.open||!$("frame45"))return stopReplay();
          display(++i);
          if(i===frames.length-1)stopReplay();
        },1800);
      };
      if($("camAct"))$("camAct").onclick=()=>{
        modal.close();
        if(tab!=="desk"){tab="desk";draw();}
        const el=document.querySelector(".reading36 input:checked,.optionList button[data-decision]");
        el?.focus({preventScroll:true});el?.scrollIntoView({block:"center"});
      };
      modal.scrollTop=0;$("camBack").focus({preventScroll:true});
    }
    show("Mur de caméras",(backToBook?'<button id="back49">‹ Retour aux consignes</button>':'')+'<div id="wallBody"></div>');
    if(backToBook)$("back49").onclick=()=>{
      stopReplay();
      modal.removeEventListener("close",stopReplay);
      backToBook();
    };
    grid();if(Number.isInteger(camera))detail(feeds[camera]);
  }
  function cameraHero(m,heading){
    const frame=(task,label)=>'<div>'+thumbnail({task,sector:m.sector},m.tag+" · "+label,"view36")+'<span>'+label+'</span></div>';
    return '<section class="video36"><div class="caption36"><div><small>'+heading+'</small><h2>'+m.title+'</h2></div><b>Simulation</b></div>'+
      '<div class="views36">'+frame("reference","Référence")+frame("camera","Alerte · "+m.time)+'</div></section>';
  }
  function videoBrief(m,f){
    if(m.task==="camera")return '<fieldset class="reading36"><legend>Observation du PC</legend>'+
      m.observations.map((text,i)=>'<label><input type="radio" name="sighting" value="'+i+'" '+(i===(s.desk.sightingDraft??0)?"checked":"")+'>'+text+'</label>').join("")+'</fieldset>';
    if(m.task!=="field")return "";
    const source=f.records.find(r=>r.task==="camera"),o=Q.observation(source);
    return '<div class="feedback36"><div class="caseHead32">'+thumbnail(Q.describe(source),m.tag+" · Alerte")+'<div><small>'+source.time+' · '+htmlText(teamName40(source))+'</small><strong>'+o.status+'</strong></div></div>'+
      '<p>Au PC · '+o.text+'<br>Sur place · '+o.answer+'</p>'+(source.note?'<p class="observation31">'+htmlText(source.note)+'</p>':"")+'</div>';
  }
  function videoTotals(){
    const records=s.history.flatMap(f=>f.records||[]).filter(Q.video),alerts=records.filter(r=>r.task==="camera");
    if(!alerts.length)return "";
    const count=status=>alerts.filter(r=>Q.observation(r).status===status).length;
    return '<section class="rollReport"><b>Veille vidéo · '+alerts.length+' alerte'+(alerts.length>1?"s":"")+'</b>'+
      line("Observations confirmées",count("Observation confirmée"))+line("Observations rectifiées",count("Observation rectifiée"))+
      line("Doutes signalés",count("Doute signalé"))+line("Délai moyen de vérification",duration29(Math.round(alerts.reduce((sum,r)=>sum+r.duration,0)/alerts.length)))+
      line("Contrôles transmis à 08:05",records.filter(r=>r.task==="field"&&r.option===2).length)+
      line("Frais inclus dans le bilan",money(records.reduce((sum,r)=>sum+Q.describe(r).choices[r.option].fee,0)))+'</section>';
  }
  const visitMode=(on,id="visitDuty")=>'<label class="doubleDuty"><input id="'+id+'" type="checkbox" '+(on?"checked":"")+'><span><b>Accès prestataires</b><small>Une visite par nuit. Organisez l’accueil, la sortie et le suivi des badges manquants à la relève.</small></span></label>';
  const labels34={entering:"Accueil en cours",inside:"Sur site",checking:"Contrôle en cours",pending:"Badge suspendu · relève à 07:40",refused:"Visite reportée",lost:"Perte traitée",returned:"Badge rendu"};
  const openVisit=v=>["entering","inside","checking","pending"].includes(v.state);
  const badgeLabel=v=>v.badge||"Sans badge";
  const visitWho=r=>teamName40(r,r.option===2?"PC sûreté":"Permanence");
  const visitStamp=(v,r)=>stamp32({d:v.d+Number(r.task==="badge"),at:Q.serviceMinute(r.time)});
  function visitButton(){
    const items=Q.visitRegister(s),open=items.filter(openVisit);
    if(!items.length&&!s.desk.visits)return "";
    const recent=open.at(-1),state=recent?recent.state==="pending"?"À reprendre":labels34[recent.state]:items.length+" visite"+(items.length===1?"":"s");
    return '<button class="gear32" data-visits>'+icon("team")+' Registre des visites <b class="'+(recent?"gold":"green")+'">'+state+'</b></button>';
  }
  function visitMission(m){
    if(!Q.access(m))return "";
    const entry=m.task==="exit"?Q.outcome(s).records.find(r=>r.task==="entry"):null;
    return '<div class="pass34"><span>'+icon("shield")+' '+(m.task==="entry"?"Badge prévu":"Badge")+' '+Q.badgeNumber(m.visit)+'</span><b>'+locationName(m.zone,m.visit)+'</b>'+
      (m.task==="entry"?'<small>Sortie prévue le '+fullDate(m.visit+1)+' à '+Q.clockAt(Q.exitTime(m.visit))+'</small>':"")+
      (entry?'<small>Accueil à '+entry.time+' · '+htmlText(visitWho(entry))+'</small>'+(entry.note?'<p>'+htmlText(entry.note)+'</p>':""):"")+'</div>';
  }
  function visitCard(v){
    const job=Q.describe(v.entry);
    return '<article class="visit34"><header><b>'+Q.trades[job.trade][0]+'</b><strong>'+badgeLabel(v)+'</strong></header>'+
      '<div class="state34"><b class="'+(openVisit(v)?"gold":"green")+'">'+labels34[v.state]+'</b><span>'+money(v.cost)+'</span></div>'+
      '<div class="area34">'+locationName(job.zone,v.d)+(v.badge&&!v.exit?" · Sortie prévue à "+v.due+" le "+fullDate(v.d+1):"")+'</div>'+
      [v.entry,v.exit,v.audit].filter(Boolean).map(r=>{
        const m=Q.describe(r);
        return '<div class="step34">'+thumbnail(m,m.title)+'<div><small>'+visitStamp(v,r)+'</small><b>'+({entry:"Accueil",exit:"Sortie",badge:"Relève"})[r.task]+' · '+htmlText(visitWho(r))+'</b>'+
        '<div>'+m.choices[r.option].label+'</div>'+(r.note?'<p>'+htmlText(r.note)+'</p>':"")+'</div></div>';
      }).join("")+'</article>';
  }
  function visitDesk(){
    const visits=Q.visitRegister(s).reverse(),pending=visits.filter(openVisit);
    const total=visits.reduce((a,v)=>a+v.cost,0);
    show("Registre des visites",'<div class="sum34">'+line("Badges délivrés",visits.filter(v=>v.badge).length)+line("Dossiers en cours",pending.length)+line("Frais inclus dans le bilan",money(total))+'</div>'+
      '<input id="visitSearch" type="search" placeholder="Badge, activité, agent, note…" aria-label="Rechercher une visite"><div class="row options34"><label><input id="openVisits" type="checkbox"> En cours</label><button id="visitsCSV">'+icon("download")+' CSV</button></div><div id="visitsList"></div>');
    const norm=t=>t.toLowerCase().normalize("NFD").replace(/[\u0300-\u036f]/g,"").replace(/[- ]/g,"");
    function refresh(){
      const query=norm($("visitSearch").value);
      const list=($("openVisits").checked?pending:visits).filter(v=>norm([badgeLabel(v),labels34[v.state],Q.describe(v.entry).zone,
        ...[v.entry,v.exit,v.audit].filter(Boolean).flatMap(r=>[visitWho(r),Q.describe(r).title,r.note,visitStamp(v,r)])].join(" ")).includes(query));
      $("visitsList").innerHTML=list.map(visitCard).join("")||'<p>'+(visits.length?"Aucune visite ne correspond à la recherche.":"Les premières décisions d’accueil apparaîtront ici.")+'</p>';
      $("visitsCSV").disabled=!list.length;
      $("visitsCSV").onclick=()=>downloadCSV("Visites-"+s.month+".csv",[["Journée","Badge","Activité","Secteur","État","Date et heure","Étape","Intervenant","Décision","Frais EUR","Observation"],
        ...list.slice().reverse().flatMap(v=>[v.entry,v.exit,v.audit].filter(Boolean).map(r=>{
          const m=Q.describe(r),c=m.choices[r.option];
          return [v.d+1,badgeLabel(v),Q.trades[m.trade][0],m.zone,labels34[v.state],visitStamp(v,r),m.title,safeCSVName(visitWho(r)),c.label,c.fee,safeCSVName(r.note||"")];
        }))]);
    }
    $("openVisits").onchange=refresh;$("visitSearch").oninput=refresh;refresh();
  }
  const technicalMode=(on,id="technicalDuty")=>'<label class="doubleDuty"><input id="'+id+'" type="checkbox" '+(on?"checked":"")+'><span><b>Incidents techniques</b><small>Une nuit sur deux, choisissez l’intervention technique et faites contrôler le résultat. Des frais et une mobilisation de l’équipe sont possibles.</small></span></label>';
  const when33=at=>Q.clockAt(at)+(at>=1440?" · J+1":"");
  const checkAt33=(m,j)=>when33(Q.verifyTime(Q.serviceMinute(m.time),j));
  function status33(f,n,compact=false){
    const t=Q.maintenanceState(f.records||[],reportMinute(n));
    if(!t)return "";
    const {source,check,start,due,end,state,cost}=t,done=state==="closed",m=Q.describe(source);
    const label={closed:"Remise en service confirmée",checking:"Contrôle en cours",due:"Contrôle à organiser",working:"En attente du contrôle"}[state];
    if(done&&compact)return '<details class="work33 done33"><summary>'+label+' · '+when33(end)+'</summary>'+status33(f,n)+'</details>';
    const by=(r,fallback)=>htmlText(teamName40(r,fallback));
    const lead=by(source,source.option===1?"Astreinte":"Équipe technique de nuit");
    const verification=check?by(check,"Permanence du site"):"À affecter";
    return '<section class="work33 '+(done?"done33":"")+'"><header><b>'+label+'</b><span>'+money(cost)+'</span></header>'+
      '<strong>'+m.title+' · '+locationName(m.place,n)+'</strong>'+
      (compact?'<small>'+(check?'Fin prévue à '+when33(end)+' · '+verification:'Contrôle prévu à '+when33(due)+' · '+lead)+'</small>':
      '<div class="steps33"><span>'+when33(start)+'</span><div>Signalement · '+lead+'</div><span>'+when33(due)+'</span><div>Contrôle · '+verification+'</div>'+
      (check?'<span>'+when33(end)+'</span><div>'+(done?"Clôture après vérification":"Fin de contrôle prévue")+'</div>':"")+'</div>'+
      (source.note?'<p class="observation31">Signalement · '+htmlText(source.note)+'</p>':"")+
      (done?'<div class="pair33"><div>'+thumbnail(m,m.title,"pairArt33")+'Signalement</div><div>'+thumbnail(Q.describe(check),"Après contrôle","pairArt33")+'Après contrôle</div>'+
        '<p>'+Q.describe(check).choices[check.option].result+'</p>'+(check.note?'<p class="observation31">Contrôle · '+htmlText(check.note)+'</p>':""):""))+'</section>';
  }
  function maintenanceTotals(){
    const items=s.history.map(f=>Q.maintenanceState(f.records||[])).filter(Boolean);
    if(!items.length)return "";
    const sum=fn=>items.reduce((a,t)=>a+fn(t),0);
    return '<section class="rollReport"><b>Suivi technique</b>'+line("Incidents clôturés",items.length)+line("Contrôles après minuit",sum(t=>Number(t.due>=1440)))+
      line("Délai moyen de clôture",duration29(Math.round(sum(t=>t.end-t.start)/items.length)))+line("Frais techniques inclus dans les interventions",money(sum(t=>t.cost)))+'</section>';
  }
  function journalScene33(m,r,n){
    if(m.task==="attendance")return {...m,delay:r.delay,relief:true};
    if(m.task==="verify"&&reportMinute(n)<Q.serviceMinute(m.time)+m.duration)return {...m,task:"fault"};
    return m;
  }
  function galleryTile33({m,n,r,place,date},index){
    const scene=Q.sceneFor(journalScene33(m,r,n));
    return '<button class="tile33" data-tile="'+index+'"><span class="frame33">'+picture32(scene)+'<small>'+m.time+'</small></span>'+
      '<span class="desc33"><small>'+date.slice(5).split("-").reverse().join("/")+' · '+(m.r?"APS":"SSIAP")+'</small><b>'+m.title+'</b><span>'+htmlText(place)+'</span></span></button>';
  }
  function galleryDetail33(list,index){
    const {m,n,r,place,date,who,c}=list[index],view=$("sceneView"),scene=Q.sceneFor(journalScene33(m,r,n));
    const text=resultText(r,n,m,c,true);
    const compare=m.task==="camera"?'<button id="compare36" aria-pressed="false">Voir la référence</button>':"";
    view.innerHTML='<div class="row"><h2 id="sceneTitle">'+m.title+'</h2><button aria-label="Fermer" id="sceneClose">'+icon("cross")+'</button></div>'+
      '<div class="full32">'+picture32(scene)+'</div>'+compare+'<section class="detail33"><small>'+date.split("-").reverse().join("/")+' · '+m.time+' · '+htmlText(place)+'</small>'+
      '<p>'+htmlText(m.call)+'</p><b>'+htmlText(c.label)+(who?" · "+htmlText(who):"")+'</b><p>'+htmlText(text)+'</p>'+
      (r.note?'<p class="observation31">'+htmlText(r.note)+'</p>':"")+line("Frais",money(c.fee))+'</section>'+
      (window.QuartSon?'<button id="listen35">'+icon("radio")+' Écouter le signal</button>':"")+
      '<div class="row pages33"><button id="prev33" '+(index?"":"disabled")+'>Précédent</button><span>'+(index+1)+' / '+list.length+'</span><button id="next33" '+(index+1<list.length?"":"disabled")+'>Suivant</button></div>';
    $("sceneClose").onclick=()=>view.close();
    if($("compare36"))$("compare36").onclick=()=>{
      const b=$("compare36"),ref=b.getAttribute("aria-pressed")!=="true";
      b.setAttribute("aria-pressed",ref);b.textContent=ref?"Revoir l’alerte":"Voir la référence";
      view.querySelector(".full32").innerHTML=picture32(ref?Q.sceneFor({task:"reference",sector:m.sector}):scene);
    };
    if($("listen35"))$("listen35").onclick=()=>window.QuartSon.replay(m);
    $("prev33").onclick=()=>galleryDetail33(list,index-1);
    $("next33").onclick=()=>galleryDetail33(list,index+1);
    if(!view.open)view.showModal();
    view.scrollTop=0;
  }
  let tiles33=true;
  function incident(r){
    const m=Q.describe(r);
    return {m,c:m.choices[r.option]};
  }
  const radioMode=(on,chief,id="radioDuty")=>'<label class="doubleDuty radio31"><input id="'+id+'" type="checkbox" '+(on?"checked ":"")+(chief?"":"disabled")+'><span><b>Veille radio</b><small>En mode Chef de poste, suivez les pointages et gérez les appels sans réponse pendant les rondes.</small></span></label>';
  const patrolName=i=>i==null?"Rondier extérieur":rawName(i);
  const eventNote=()=>'<label class="note28">Observation pour la main courante <small>Facultatif · 240 caractères · Simulation uniquement</small><textarea id="eventNote" rows="2" maxlength="240" placeholder="Faits constatés, personnes avisées, suites données…"></textarea></label>';
  function reportMinute(n){
    if(n===s.day&&s.desk.active&&s.desk.transit!=null)return s.desk.transit;
    if(n===s.day&&s.desk.active){
      const point=Q.nextCheckpoint(s);
      if(point)return point.at;
    }
    const active=n===s.day&&s.desk.active?Q.dossier(s):null;
    return active?Q.serviceMinute(active.time):Infinity;
  }
  function radioResult(r,n){
    const x=Q.radioState(r,reportMinute(n));
    const when=Q.clockAt(x.at);
    if(x.state==="waiting")return "En attente d’un retour à "+when+".";
    if(x.state==="failed")return when+" · Toujours sans réponse. Appui nécessaire.";
    const detail=r.option===2?"Le rondier confirme sa situation sur le canal de secours.":Q.describe(r).choices[r.option].result;
    return when+" · Contact rétabli. "+detail;
  }
  // Tant que le PC attend un retour, seul le dernier point effectivement reçu apparaît.
  function radioTrace(records,m,now){
    const contact=records.filter(r=>Q.isRadio(r)&&r.route===m.route).at(-1);
    const x=contact&&Q.radioState(contact,now);
    const lost=Q.isRadio(m)||x&&x.state!=="clear";
    return {lost,limit:lost?Q.serviceMinute(records.find(r=>r.task==="round"&&r.route===m.route).time)+10:now,x};
  }
  function livePatrol(m,f){
    if(!s.desk.radio)return "";
    const now=Q.serviceMinute(m.time),r=f.records.find(r=>r.task==="round"&&r.option!==2&&
      Q.serviceMinute(r.time)<=now&&now<Q.serviceMinute(r.time)+r.duration);
    if(!r)return "";
    const round=Q.describe(r),start=Q.serviceMinute(r.time);
    const {lost,limit,x}=radioTrace(f.records,Q.isRadio(m)?m:round,now);
    const status=lost?"En attente de contact":x?"Contact rétabli à "+Q.clockAt(x.at):"Ronde en cours";
    const points=round.points.map((p,j)=>{
      const time=start+[10,25,35][j],ok=time<=limit;
      return '<li class="'+(ok?"received31":"")+'"><span>'+Q.clockAt(time)+'</span><b>'+locationName(p,s.day)+'</b><small>'+(ok?"Reçu":time<=now?"Non confirmé":"Prévu")+'</small></li>';
    }).join("");
    return '<section class="trace31 '+(lost?"lost31":"")+'" aria-label="Suivi de ronde"><header>'+icon("radio")+' '+status+'</header>'+
      '<strong>'+htmlText(teamName40(r,"Rondier extérieur"))+' · '+(round.r?"APS":"SSIAP")+'</strong><ol>'+points+'</ol>'+
      '<footer>Départ '+r.time+' · Retour prévu à '+atEnd(round)+'</footer></section>';
  }
  function radioStats(records){
    const calls=records.filter(r=>r.task==="radio");
    if(!calls.length)return "";
    const responses=records.filter(r=>Q.isRadio(r)&&!r.failed);
    const minutes=responses.reduce((sum,r)=>sum+(r.task==="support"?15:r.option===2?5:10),0);
    return line("Alertes radio",calls.length)+line("Appuis sur place",responses.filter(r=>r.option!==2).length)+
      line("Délai moyen de contact",Math.round(minutes/responses.length)+" min")+
      line("Frais d’appui inclus",money(responses.reduce((sum,r)=>sum+Q.describe(r).choices[r.option].fee,0)));
  }
  const taskName=m=>Q.isSSI(m)?"SSI":({incident:"Incident évolutif",dispatch:"Double appel",camera:"Vidéo",field:"Vidéo",inspection:"Vidéo",entry:"Accès",exit:"Accès",badge:"Accès",fault:"Technique",verify:"Technique",radio:"Radio",support:"Radio",attendance:"Pointage",round:"Ronde",finding:"Écart",review:"Reprise"}[m.task]||(m.follow?"Reprise":"Appel"));
  const atEnd=m=>Q.clockAt(Q.serviceMinute(m.time)+m.duration);
  const chefMode=(on,id="chiefDuty")=>'<label class="doubleDuty chief"><input id="'+id+'" type="checkbox" '+(on?"checked":"")+'><span><b>Chef de poste</b><small>Deux rondes de nuit, suivi des agents et consignes de relève. Le temps avance à chaque décision.</small></span></label>';
  function circuit(m){
    if(!m.points||Q.isRadio(m))return "";
    return '<div class="route28"><b>'+icon("map")+' '+(m.task==="round"?"Circuit prévu":"Secteur concerné")+'</b><ol>'+m.points.map((p,i)=>'<li><span>0'+(i+1)+'</span>'+locationName(p,s.day)+'</li>').join("")+'</ol></div>';
  }
  const dualMode=(on,id="dualDuty")=>'<label class="doubleDuty"><input id="'+id+'" type="checkbox" '+(on?"checked":"")+'><span><b>Appels simultanés</b><small>Une nuit sur deux dès J1, triez deux demandes du même service. Gérez les délais, les renforts et les rappels du PC.</small></span></label>';
  const incidentMode46=(on,id="incidents46")=>'<label class="doubleDuty"><input id="'+id+'" type="checkbox" '+(on?"checked":"")+'><span><b>Incidents évolutifs</b><small>Deux alertes à départager à 18 h 10, puis un bilan à 18 h 35. Dès J1, puis les jours pairs à partir de J4.</small></span></label>';
  function incidentHero46(m){
    const cards=Q.incidentPair(s).map(x=>{
      const chosen=s.desk.first46===x.slot;
      return '<article class="call38 '+(chosen?"picked38":"")+'">'+thumbnail(x,x.title,"photo38")+
        '<div><small class="'+(x.urgent?"gold":"blue")+'">'+(x.urgent?"Priorité haute":"Appui demandé")+' · '+(x.r?"APS":"SSIAP")+'</small>'+
        '<h3>'+x.title+'</h3><small>'+x.place+'</small></div><p>'+x.call+'</p>'+
        '<button aria-pressed="'+chosen+'" data-priority46="'+x.slot+'">'+(chosen?icon("check")+" Premier départ":"Traiter en premier")+'</button></article>';
    });
    return '<section class="pair38 case46"><small>'+icon("radio")+' J'+(s.day+1)+' · 18 h 10 · Simulation</small><h2>Deux alertes simultanées</h2>'+
      '<p>'+m.protection+'</p><div class="calls38">'+cards.join("")+'</div><small>Second appel à 18 h 15 · Bilan à 18 h 35</small></section>';
  }
  function context46(m,f){
    if(!Q.isIncident(m))return "";
    const records=f.records.filter(Q.isIncident);
    const heading=["Premier départ","Second appel","Point de situation"][m.step];
    const recap=records.map(r=>'<div><b>'+r.time+'</b> '+Q.describe(r).title+' · '+htmlText(teamName40(r,r.option===2?"Coordination du PC":"Permanence"))+'</div>').join("");
    const advice=m.step===2?(m.first?"Départ prioritaire décalé de 5 min. ":"Priorité respectée. ")+
      (records.some(r=>r.option===2)?"Le PC a assuré une partie du suivi à distance. ":"Les deux secteurs ont reçu un appui sur place. ")+
      "Durée du contrôle sur place · "+m.duration+" min.":m.step===0?(m.urgent?"Une équipe engagée restera indisponible pour le second appel.":"Le départ prioritaire sera retardé de 5 min."):
      (m.late?"Le départ prioritaire a été décalé de 5 min. ":"")+"Le PC attend les deux retours à 18 h 35.";
    return '<section class="steps46 level46-'+(m.step===2?m.level:m.late||m.first?1:0)+'"><strong>'+heading+' · '+m.title+'</strong>'+recap+'<p>'+advice+'</p></section>';
  }
  function stats46(records){
    const all=records.filter(Q.isIncident),reviews=all.filter(r=>r.step===2);
    if(!reviews.length)return "";
    return '<section class="rollReport"><b>Incidents évolutifs · Bilan de 18 h 35</b>'+
      line("Situations stabilisées",reviews.filter(r=>r.level===0).length)+line("Contrôles complémentaires",reviews.filter(r=>r.level===1).length)+
      line("Situations aggravées",reviews.filter(r=>r.level===2).length)+line("Priorités retardées",reviews.filter(r=>r.first===1).length)+
      line("Frais déjà comptabilisés",money(all.reduce((sum,r)=>sum+Q.describe(r).choices[r.option].fee,0)))+'</section>';
  }
  function dualHero(m){
    const cards=Q.dispatchPair(s).map(x=>{
      const chosen=s.desk.firstCall===x.code;
      return '<article class="call38 '+(chosen?"picked38":"")+'">'+thumbnail(x,x.title,"photo38")+
        '<div><small class="'+(x.urgent?"gold":"blue")+'">'+(x.urgent?"Prioritaire":"Délai possible")+' · '+x.duration+' min</small>'+
        '<h3>'+x.title+'</h3><small>'+locationName(x.place,s.day)+'</small></div><p>'+x.call+'</p>'+
        '<button aria-pressed="'+chosen+'" data-choose-call="'+x.code+'">'+(chosen?icon("check")+" Sélectionné":"Traiter en premier")+'</button></article>';
    });
    return '<section class="pair38"><small>'+icon("radio")+' J'+(s.day+1)+' · 00:40 · lendemain · '+(m.r?"APS":"SSIAP")+'</small>'+
      '<h2>Deux appels simultanés</h2><p>Choisissez le premier départ. Le PC traitera l’autre appel à 00 h 45.</p>'+
      '<div class="calls38">'+cards.join("")+'</div></section>';
  }
  function dispatchContext(m){
    if(m.task!=="dispatch")return "";
    const hint=m.step===2?"Rappel convenu à 01 h 10. Vérifiez qui est disponible pour terminer la demande.":
      m.late?"Le départ prioritaire a pris 5 min de retard. Le bilan en tient compte.":
      m.step===1?"L’appel peut attendre jusqu’à 01 h 10. Vous pouvez convenir d’un rappel sans frais.":
      m.urgent?"Le premier départ couvre la priorité. La seconde demande peut être différée.":
      "Ce choix retarde le départ prioritaire de 5 min et réduit la confiance du client.";
    return '<div class="context38 '+(m.late||!m.urgent&&!m.step?"warn38":"")+'"><b>'+(m.step===2?"Rappel du PC":m.step===1?"Second appel":"Premier départ")+' · '+m.title+'</b>'+hint+'</div>';
  }
  function activeMissions(m,f){
    const now=Q.serviceMinute(m.time),rows=[];
    for(const r of f.records){
      if(r.option===2||!r.duration||!r.task&&(r.option===1||r.option===4))continue;
      const task=Q.describe(r),end=Q.serviceMinute(task.time)+r.duration;
      if(end<=now)continue;
      const who=htmlText(teamName40(r,task.task==="dispatch"?"Renfort du site":task.choices[r.option].label));
      rows.push('<div class="running38"><div><b>'+who+'</b><small>'+task.title+' · '+locationName(task.place,s.day)+'</small></div>'+
        '<span>'+Q.clockAt(end)+'<small>dans '+(end-now)+' min</small></span></div>');
    }
    const waiting=f.records.find(r=>r.task==="dispatch"&&r.option===2);
    if(waiting&&now<1510)rows.push('<div class="running38"><div><b>Rappel du PC</b><small>'+Q.describe(waiting).title+'</small></div><span>01:10<small>dans '+(1510-now)+' min</small></span></div>');
    return rows.length?'<section class="runningBox38"><b>'+icon("radio")+' Suivi en cours · '+m.time+'</b>'+rows.join("")+'</section>':"";
  }
  function dispatchStats(records){
    const items=records.filter(r=>r.task==="dispatch"),pairs=items.filter(r=>r.step===0).length;
    if(!pairs)return "";
    const late=items.filter(r=>Q.describe(r).late).length;
    return '<section class="rollReport stats38"><b>Appels simultanés</b>'+
      line("Priorités traitées en premier",(pairs-late)+" / "+pairs,late?"gold":"green")+
      line("Rappels honorés à 01 h 10",items.filter(r=>r.step===2).length)+
      line("Renforts mobilisés",items.filter(r=>r.option===1||r.option===5).length)+
      line("Frais inclus dans le bilan",money(items.reduce((sum,r)=>sum+Q.describe(r).choices[r.option].fee,0)))+
      (late?'<p>Chaque départ prioritaire retardé de 5 min coûte 3 points de confiance et 2 points au service concerné.</p>':"")+'</section>';
  }
  const groups44=["Jour · SSIAP","Jour · APS","Nuit · SSIAP","Nuit · APS"];
  function reserveBar44(){
    const rows=Q.reserveRoster(s),selected=rows.filter(a=>a.selected);
    const info=selected.map(a=>'<span><b>'+Q.postCode(s,s.day,a.k)+'</b> '+agentName(a.i)+' · '+a.status+'</span>').join("");
    return '<div class="reserve44"><div><strong>'+icon("team")+' Réserve mobile</strong><div class="names44">'+(info||(rows.length?"Aucun mobile désigné":"Aucun mobile interne en poste"))+'</div></div>'+
      (rows.length?'<button id="manage44">Gérer</button>':'')+'</div>';
  }
  function reserveDesk44(){
    const rows=Q.reserveRoster(s),recommended=Q.reserveSuggestion(s);
    const blocks=groups44.map((title,g)=>{
      const people=rows.filter(a=>a.group===g);
      if(!people.length)return "";
      const active=people.find(a=>a.selected);
      return '<fieldset class="pool44"><legend>'+icon(g<2?"sun":"moon")+title+'</legend>'+
        people.map(a=>'<label><input type="radio" name="unit44-'+g+'" value="'+a.i+'" '+(a.selected?"checked":"")+'><span><b>'+agentName(a.i)+'</b> · '+Q.postCode(s,s.day,a.k)+'<small>'+times(s.day,a.k)+' · '+a.status+'</small>'+
          '<small class="'+(a.energy<30||a.morale<55?"gold":"")+'">Énergie '+a.energy+' % · Moral '+a.morale+' % · Missions '+a.calls+'</small></span></label>').join("")+
        '<label><input type="radio" name="unit44-'+g+'" value="" '+(active?"":"checked")+'><span>Sans réserve</span></label></fieldset>';
    }).join("");
    show("Réserve mobile",'<p>Gardez un mobile en second choix pour chaque équipe. Vous pourrez le mobiliser sans frais de prestataire. Ses pauses et ses missions restent en vigueur.</p>'+
      '<button id="suggest44">'+icon("auto")+' Rotation conseillée</button><div class="groups44">'+blocks+'</div>'+
      '<small>La rotation laisse au moins un mobile hors réserve par équipe et ménage les plus sollicités. Le moral simulé tient compte des missions du jour, des trois jours précédents, de la fatigue et des pauses terminées.</small>',"Enregistrer",()=>{
        const ids=[...modal.querySelectorAll(".pool44 input:checked")].filter(el=>el.value!=="").map(el=>+el.value);
        if(!Q.setReserve(s,ids))return toast("Réserve indisponible.");
        const sight=document.querySelector('input[name="sighting"]:checked')?.value;
        draw();
        if(sight!=null)document.querySelector('input[name="sighting"][value="'+sight+'"]').checked=true;
        toast("Réserve enregistrée pour cette journée.");
      });
    $("suggest44").onclick=()=>{
      for(const field of modal.querySelectorAll(".pool44")){
        const choices=[...field.querySelectorAll("input")];
        (choices.find(el=>el.value!==""&&recommended.includes(+el.value))||choices.at(-1)).checked=true;
      }
    };
  }
  function status44(chosen,copy,m){
    const at=Q.serviceMinute(m.time);
    return [chosen.agent,chosen.partner,chosen.cover].filter(i=>i!=null).map(i=>{
      const before=Q.condition(s,i,at),after=Q.condition(copy,i,at),profile=Q.career47(s,i);
      const skill=chosen.cover===i||chosen.option===6?2:Q.specialty47(m);
      return '<div class="health44"><b>'+agentName(i)+(Q.inReserve(s,i)?" · Réserve mobilisée":"")+'</b><small class="green">'+Q.skills47[skill]+' · '+profile.skills[skill]+'/100'+(profile.lead?' · Référent':'')+' · '+profile.missions+' missions</small><small>Énergie '+before.energy+' → '+after.energy+' % · Moral '+before.morale+' → '+after.morale+' %</small>'+
        (after.energy<30||after.morale<55?'<small class="gold">Charge élevée. Privilégiez une rotation au prochain départ.</small>':'')+'</div>';
    }).join("");
  }
  function solution44(){
    const plan=Q.internalRelief(s);
    if(!plan?.changes.length)return toast("Aucune couverture interne supplémentaire possible.");
    const details=plan.changes.map(({k,i,previous,delay})=>{
      const old=Number.isInteger(previous)&&previous>=0?agentName(previous)+" → ":"";
      const job=Q.shift(s,s.day,k),a=delay>0?null:Q.standby(s,k).find(x=>x.i===i);
      const info=i==null?"Choix à revoir":delay>0?"Relais jusqu’à "+Q.clockAt(job.start*60+delay)+" · 0 €":
        times(s.day,k)+" · "+a.peak+" h/sem."+(a.extra?" · +"+a.extra+" h sup.":"");
      return '<div class="health44"><b>'+Q.postCode(s,s.day,k)+' · '+Q.roles[job.role]+' · '+old+(i==null?"À pourvoir":agentName(i))+'</b><small>'+info+'</small></div>';
    }).join("");
    show("Remplacements internes",'<p>Proposition sans nouveau prestataire. Les rappels pour une vacation entière peuvent générer des heures supplémentaires.</p>'+details+
      (plan.unresolved?'<p class="gold">Postes sans solution interne · '+plan.unresolved+'</p>':'')+
      '<p>Vous pourrez encore modifier la feuille avant de valider le pointage.</p>',"Préremplir",()=>{
        s.desk.rollDraft=preferSite(plan.lines).map(({k,delay,who,relay})=>({k,delay,who,relay}));
        draw();toast("Proposition appliquée. Vérifiez le pointage.");
      });
  }
  function reliefButton44(lines){
    if(!lines.some(r=>r.delay>0?!Number.isInteger(r.relay):r.who==null||r.who<0))return "";
    return Q.internalRelief(s).changes.length?'<button id="relief44">'+icon("team")+' Proposer des remplacements internes</button>':
      '<p class="gold">Aucun autre relais ou remplacement interne compatible.</p>';
  }
  function commandBoard(m){
    const team=Q.fieldCrew(s),available=team.filter(x=>x.ready),busy=team.filter(x=>x.reason.startsWith("En mission"));
    return '<div class="duty28"><div class="dutyClock">'+icon("radio")+'<b>'+m.time+' → '+atEnd(m)+'</b><span>'+m.duration+' min'+(m.task==="fault"||m.task==="camera"||Q.access(m)?" en interne":"")+'</span><strong>'+(m.r?"APS":"SSIAP")+'</strong></div>'+
      busy.map(x=>'<div class="busy28">'+agentName(x.i)+' · '+x.reason+'</div>').join("")+
      '<details><summary>'+available.length+' agent'+(available.length===1?" disponible":"s disponibles")+' · Voir les postes</summary>'+
      (team.map(x=>'<div class="unit28"><span>'+Q.postCode(s,s.day,x.k)+'</span><div><b>'+agentName(x.i)+(x.reserved?" · Réserve":"")+'</b><small>'+post(x.k)+' · '+times(s.day,x.k)+'</small><small>Énergie '+x.left+' % · Moral '+x.morale+' %</small></div><em class="'+(x.ready?"green":"")+'">'+(x.reason||"Disponible")+'</em></div>').join("")||'<p>Aucun agent interne en poste à cette heure.</p>')+
      '<small>Les renforts affectés à un poste ne peuvent pas partir en mission.</small></details></div>';
  }
  function commandSteps(){
    const t=s.desk,steps=Q.schedule(s),current=t.records.length;
    return '<details class="timeline28"><summary>'+icon("calendar")+' Déroulé du service <b>'+current+' décision'+(current===1?"":"s")+'</b></summary>'+
      steps.map((m,i)=>i>current&&(Q.isIncident(m)||Q.isSSI(m)||m.task==="dispatch"||Q.isRadio(m)||m.task==="fault"||m.task==="camera")?"":'<div class="'+(i===current?"blue":i<current?"green":"")+'"><span>'+m.time+'</span><b>'+(i>current&&m.task==="exit"?"Sortie prévue":i>current&&!m.task?"Appel prévu":m.title)+'</b>'+(i<current?icon("check"):i===current?"En cours":"")+'</div>').join("")+
      '<div><span>05:45</span><b>Relève du lendemain</b></div></details>';
  }
  function transmission(f,n=s.day,withTasks=true){
    if(!f)return "";
    const videoTask=withTasks&&f.records?.find(r=>r.task==="field"&&r.option===2);
    const hold=f.records?.find(r=>Q.isIncident(r)&&r.step===2&&r.option===2);
    const todo=(hold?'<div class="gold">Restriction maintenue · '+Q.describe(hold).place+' · Consulter la direction avant toute reprise.</div>':"")+(videoTask?'<div>08:05 · '+locationName(Q.describe(videoTask).place,n)+' · Contrôle vidéo à reprendre</div>':"")+(withTasks?f.pending||[]:[]).map((p,i)=>{
      const m=Q.describe({task:"review",route:p.route,time:i?"07:05":"06:35",alert:p.alert});
      return '<div>'+m.time+' · '+locationName(m.place,n)+' · '+(p.alert?m.call:"Ronde à rattraper")+'</div>';
    }).join("");
    return todo||f.note?'<div class="transfer28"><b>'+icon("radio")+' Consignes de relève</b>'+todo+(f.note?'<p>'+htmlText(f.note)+'</p>':"")+'</div>':"";
  }
  const noteField=()=>'<label class="note28">Consigne pour la relève <small>Facultatif · 400 caractères</small><textarea id="handover28" maxlength="400" rows="3" placeholder="Secteur, fait constaté, vérification à prévoir…">'+htmlText(s.desk.note||"")+'</textarea></label>';
  function patrolStats(records){
    const rounds=records.filter(r=>r.task==="round");
    if(!rounds.length)return "";
    const done=rounds.filter(r=>r.option!==2).length;
    return '<div class="patrol28">'+line("Rondes assurées",done+" / "+rounds.length,done===rounds.length?"green":"gold")+line("Points contrôlés",done*3+" / "+rounds.length*3)+line("Écarts constatés",records.filter(r=>r.task==="finding").length)+line("Reprises traitées",records.filter(r=>r.task==="review").length)+radioStats(records)+'</div>';
  }
  function printDuty(n){
    const f=s.history[n];
    if(!f)return;
    const sheet=document.createElement("section");
    sheet.id="vacation28";
    sheet.innerHTML='<header><b>QUART DE NUIT · SIMULATION</b><h1>Rapport de vacation · J'+(n+1)+'</h1><p>'+fullDate(n)+' '+s.month.slice(0,4)+' à 05 h 45 → '+fullDate(n+1)+' '+new Date(monthDate(n+1)).getUTCFullYear()+' à 05 h 45</p></header>'+
      '<h2>Couverture et interventions</h2>'+line("Postes couverts",f.hits+" / "+f.count)+line("Frais d’intervention",money(f.fees))+patrolStats(f.records||[])+attendanceReport(f,n)+pauseReport(f,n)+loanReport(n)+status33(f,n)+stats46(f.records||[])+resourceStats40(f.records||[])+ssiStats(f.records||[])+dispatchStats(f.records||[])+logRecords(f,n)+transmission(f,n)+tasks49.report(n)+
      (f.carry!=null?'<p>06 h 20 · Reprise du dossier « '+Q.cases[f.carry][3]+' »</p>':"")+
      '<h2>Affectations</h2>'+Q.slots(s,n).map(k=>{
        const i=s.plan[n][k];
        return line(Q.postCode(s,n,k)+" · "+post(k,n)+" · "+times(n,k),i===Q.TEMP?"Renfort":i===Q.EMPTY?"Vacant":agentName(i));
      }).join("");
    $("vacation28")?.remove();
    document.body.append(sheet);
    window.addEventListener("afterprint",()=>sheet.remove(),{once:true});
    window.print();
  }
  function pointages(m,n,plain,minutes=Infinity){
    return m.points.map((p,i)=>{
      const time=Q.serviceMinute(m.time)+[10,25,35][i];
      const j=Q.indexOfId(Q.settings(s,n),Q.posts.indexOf(p));
      const place=plain?(j<0?p:postText(j*2,n)):locationName(p,n);
      return time>minutes?"":Q.clockAt(time)+" "+place;
    }).filter(Boolean).join(" · ");
  }
  function resultText(r,n,m,c,plain=false){
    if(Q.isIncident(m)){
      const until=Q.serviceMinute(m.time)+m.duration;
      const details=m.step===2?m.call+" ":m.late?"Priorité décalée de 5 min. ":"";
      if(r.option!==2&&reportMinute(n)<until)return details+"Mission en cours jusqu’à "+atEnd(m)+".";
      return details+(m.step<2&&reportMinute(n)>=1115?"Retour intégré au bilan de 18 h 35.":c.result);
    }
    if(Q.isSSI(m)){
      const info="ZD "+String(m.zone+1).padStart(2,"0")+" · "+m.sensor+". ";
      if(m.task==="ssi")return info+"Zone repérée. "+c.result+" Retour prévu à "+atEnd(m)+".";
      if(m.task==="closeSSI")return info+c.result;
      return info+m.call+" "+(reportMinute(n)<Q.serviceMinute(m.time)+m.duration?"Mission en cours jusqu’à "+atEnd(m)+".":c.result);
    }
    if(m.task==="dispatch"){
      if(r.option===2)return c.result;
      const status=reportMinute(n)<Q.serviceMinute(m.time)+m.duration?"En cours jusqu’à "+atEnd(m)+".":c.result;
      return (m.late?"Départ prioritaire retardé de 5 min. ":m.step===2?"Rappel de 01 h 10 honoré. ":m.urgent?"Départ prioritaire à 00 h 40. ":"")+status;
    }
    if(!r.task&&r.duration&&[0,3,5,6].includes(r.option)&&reportMinute(n)<Q.serviceMinute(m.time)+r.duration)
      return "Intervention en cours jusqu’à "+atEnd({...m,duration:r.duration})+".";
    if(Q.isRadio(r))return radioResult(r,n);
    if(Q.video(m)){
      const busy=reportMinute(n)<Q.serviceMinute(m.time)+m.duration;
      if(m.task==="camera"){
        const o=Q.observation(r);
        return "Au PC · "+o.text+". "+c.result+" "+(busy?"Retour attendu à "+atEnd(m)+".":o.status+" à "+atEnd(m)+" · "+o.answer+".");
      }
      return (m.task==="field"?m.call+" ":"")+(busy&&r.option!==2?"Contrôle en cours jusqu’à "+atEnd(m)+".":c.result);
    }
    if(Q.access(m)&&r.option!==2&&reportMinute(n)<Q.serviceMinute(m.time)+m.duration)return "Opération en cours jusqu’à "+atEnd(m)+".";

    if(m.task==="fault")return c.result+" Contrôle prévu à "+checkAt33(m,r.option)+".";
    if(m.task==="verify"&&reportMinute(n)<Q.serviceMinute(m.time)+m.duration)return "Contrôle en cours jusqu’à "+atEnd(m)+".";
    if(r.follow&&r.duration&&reportMinute(n)<Q.serviceMinute(m.time)+r.duration)return "Reprise en cours. Fin prévue à "+atEnd({...m,duration:r.duration})+".";
    if(r.task==="round"&&r.option!==2){
      const active=n===s.day&&s.desk.active?Q.dossier(s):null;
      if(reportMinute(n)<Q.serviceMinute(m.time)+m.duration){
        const now=reportMinute(n),trace=radioTrace(Q.outcome(s).records,active&&Q.isRadio(active)&&active.route===m.route?active:m,now);
        const points=pointages(m,n,plain,trace.limit);
        return (trace.lost?"Contact en attente. ":"Ronde en cours. ")+"Retour prévu à "+atEnd(m)+". "+(points||"En attente du premier pointage.");
      }
      return c.result+" "+pointages(m,n,plain)+" · Retour à "+atEnd(m)+".";
    }
    if(m.task==="finding"||m.task==="review")return m.call+" "+c.result;
    return c.result;
  }
  function journal(){
    const items=[];
    function append(f,n){
      for(const r of f.records||[]){
        const {m,c}=incident(r),j=Q.indexOfId(Q.settings(s,n),Q.posts.indexOf(m.place));
        const place=j<0?m.place:postText(j*2,n),who=Q.isIncident(r)&&r.option===2?"PC site":r.option>=3||r.cover!=null||r.reservists?.length?teamName40(r):Q.isSSI(r)&&r.agent==null?(r.task==="closeSSI"?"PC site":"Réserve"):r.task==="dispatch"&&r.agent==null?(r.option===2?"PC site":"Renfort du site"):Q.isRadio(r)?patrolName(r.patrol)+(r.agent==null?"":" · Appui de "+rawName(r.agent)):r.agent==null?"":rawName(r.agent);
        const date=new Date(monthDate(n+Number(+m.time.slice(0,2)<6))).toISOString().slice(0,10);
        items.push({m,c,n,r,place,who,date});
      }
    }
    s.history.forEach(append);
    if(s.desk.active)append(Q.outcome(s),s.day);
    for(const {n,sheets} of allSheets())for(const sheet of sheets)for(const r of sheet.lines){
      if(!r.delay&&r.who===r.planned&&r.who!==Q.EMPTY)continue;
      const x=Q.rollCosts([r],s,n),team=Number(Q.grade(r.k,s,n)===2),who=rollName(r.planned);
      const m={r:team,task:"attendance",night:!!sheet.period,time:Q.clockAt(sheet.at),title:statusText(r),key:team?"Sûreté":"Incendie",call:who};
      const c={label:coverageText(n,r),result:duration29(x.uncovered)+" sans couverture",fee:x.relay+x.penalty+x.temp+x.vacancy,quality:-x.loss[team]-(x.vacancy?(Q.idAt(Q.settings(s,n),r.k)===0?14:8):0),trust:-x.trust-(x.vacancy?3:0)};
      items.push({m,c,n,r,place:postText(r.k,n),who,date:new Date(monthDate(n)).toISOString().slice(0,10)});
    }
    const minute=m=>m.task==="attendance"?m.time.split(":").reduce((v,x)=>v*60+Number(x),0):Q.serviceMinute(m.time);
    items.reverse().sort((a,b)=>b.n-a.n||minute(b.m)-minute(a.m));
    show("Main courante",'<p>Décisions confirmées du mois de '+monthName()+', y compris le service en cours. Les appels après minuit portent la date du lendemain.</p>'+
      tasks49.link()+casebook()+'<div class="journalFilters"><input id="findCall" type="search" placeholder="Lieu, agent, incident…" aria-label="Rechercher dans les interventions">'+
      '<select id="callTeam" aria-label="Service"><option value="">Tous les services</option><option value="0">SSIAP</option><option value="1">APS</option></select>'+
      '<select id="callPeriod" aria-label="Période"><option value="">Jour et nuit</option><option value="0">Jour</option><option value="1">Nuit</option></select><select id="callType" aria-label="Type de mission"><option value="">Tous les événements</option><option>Ronde</option><option>Écart</option><option>Reprise</option><option>Appel</option><option>Double appel</option><option>SSI</option><option>Radio</option><option>Technique</option><option>Vidéo</option><option>Accès</option><option>Pointage</option></select></div>'+
      '<div class="switch33" role="group" aria-label="Affichage des événements"><button id="tiles33">Vignettes</button><button id="list33">Liste détaillée</button></div>'+
      '<div class="row journalActions"><strong id="journalTotal" role="status"></strong><button id="journalCSV">'+icon("download")+'Exporter CSV</button></div><div id="callEntries"></div>');
    $("content").querySelector("[data-open49]").onclick=ev=>{ev.stopPropagation();tasks49.book();};
    const norm=v=>v.normalize("NFD").replace(/[\u0300-\u036f]/g,"").toLowerCase().trim();
    function refresh(){
      const query=norm($("findCall").value),team=$("callTeam").value,period=$("callPeriod").value;
      const list=items.filter(({m,c,place,who,date,r})=>(!$("callType").value||$("callType").value===taskName(m))&&(!team||m.r===+team)&&(!period||+m.night===+period)&&
        norm([date,m.title,m.call,m.key,c.label,place,who,Q.access(m)&&!(m.task==="entry"&&r.option===2)?Q.badgeNumber(m.visit):"",r.note||""].join(" ")).includes(query));
      $("journalTotal").textContent=list.length+" / "+items.length+" · "+money(list.reduce((t,v)=>t+v.c.fee,0))+" de frais";
      $("tiles33").setAttribute("aria-pressed",tiles33);
      $("list33").setAttribute("aria-pressed",!tiles33);
      $("callEntries").classList.toggle("gallery33",tiles33&&!!list.length);
      $("callEntries").onclick=ev=>{
        const tile=ev.target.closest("[data-tile]");
        if(tile)galleryDetail33(list,+tile.dataset.tile);
      };
      $("callEntries").innerHTML=tiles33&&list.length?list.map(galleryTile33).join(""):list.map(({m,c,place,who,r,n,date})=>'<section class="logItem"><small>'+icon(m.night?"moon":"sun")+' '+date.split("-").reverse().join("/")+' · J'+(n+1)+' · '+(m.r?"APS":"SSIAP")+'</small>'+(m.task==="attendance"?'<div class="entry illustrated32">'+thumbnail({...m,delay:r.delay,relief:true},m.title)+'<small>'+m.time+' · Pointage · '+htmlText(place)+'</small><b>'+htmlText(who)+' · '+m.title+'</b>'+htmlText(c.label)+'<p>'+c.result+' · '+money(c.fee)+' de frais</p></div>':logRecords({records:[r]},n))+'</section>').join("")||
        '<p>'+(items.length?"Aucune intervention ne correspond aux filtres.":"Votre première décision apparaîtra ici dès sa confirmation.")+'</p>';
      $("journalCSV").disabled=!list.length;
      $("journalCSV").onclick=()=>downloadCSV("Main-courante-"+s.month+".csv",[
        ["Date civile","Heure","Journée de jeu","Vacation","Service","Lieu","Incident","Type","Décision","Agent","Résultat","Frais EUR","Confiance","Qualité","Durée prévue (min)","Retour prévu","Observation"],
        ...list.slice().reverse().map(({m,c,n,r,place,who,date})=>[date,m.time,n+1,m.night?"Nuit":"Jour",m.r?"APS":"SSIAP",safeCSVName(place),m.title,taskName(m),safeCSVName(c.label),safeCSVName(who),resultText(r,n,m,c,true),c.fee,c.trust,c.quality,Q.isRadio(r)&&r.option===2?5:r.duration&&r.option!==2?r.duration:"",r.duration&&r.option!==2?atEnd({...m,duration:r.duration}):"",safeCSVName(r.note||"")])
      ]);
    }
    $("tiles33").onclick=()=>{tiles33=true;refresh();};
    $("list33").onclick=()=>{tiles33=false;refresh();};
    $("findCall").oninput=$("callTeam").onchange=$("callPeriod").onchange=$("callType").onchange=refresh;
    refresh();
  }
  function serviceProgress(){
    if(s.desk.incidents46||s.desk.ssi||s.desk.dual||s.desk.chief||s.desk.maintenance||s.desk.visits||Q.badgeDue(s)||s.desk.video||Q.videoDue(s)||s.desk.pending?.length)return commandSteps();
    const steps=[],t=s.desk;
    for(let i=0,m;(m=Q.dossier(s,i));i++)steps.push([m.follow?"Reprise":m.night?"Nuit":"Jour",m.follow?"reset":m.night?"moon":"sun",m.time]);
    steps.push(["Relève","disk","05:45"]);
    return '<ol class="serviceSteps" aria-label="Étapes du service">'+steps.map(([name,pic,time],i)=>{
      const done=i<t.records.length,current=i===t.records.length;
      return '<li '+(current?'aria-current="step"':done?'class="done"':'')+'>'+icon(done?"check":pic)+'<span>'+name+'<small>'+(done?"Traité":time)+'</small></span></li>';
    }).join("")+'</ol>';
  }
  const pace=(on,id="doubleDuty")=>'<label class="doubleDuty"><input id="'+id+'" type="checkbox" '+(on?"checked":"")+'><span><b>Quart renforcé</b><small>Un appel de jour et un de nuit par journée, en plus des reprises. Les deux décisions comptent dans le bilan.</small></span></label>';
  function logRecords(f,n=s.day){
    return (f.records||[]).map((r,index)=>{
      const {m,c}=incident(r);
      return '<div class="entry illustrated32">'+thumbnail(journalScene33(m,r,n),m.title)+'<small>'+timeLabel(m)+' · '+locationName(m.place,n)+' · '+taskName(m)+'</small><b>'+m.title+(Q.isRadio(r)?" · "+htmlText(patrolName(r.patrol)):"")+'</b>'+
        '<div>'+c.label+(r.agent==null?"":" · "+htmlText(teamName40(r)))+'</div><p>'+resultText(r,n,m,c)+'</p>'+
        (r.note?'<p class="observation31">Observation · '+htmlText(r.note)+'</p>':"")+
        '<small>'+money(-c.fee)+' · Client '+delta(c.trust)+' · '+m.key+' '+delta(c.quality)+'</small></div>';
    }).join("");
  }
  function roster(row,proposed,n=s.day){
    const slots=Q.slots(s,n);
    const who=base=>{
      const list=slots.filter(k=>k%Q.span(Q.settings(s,n))===base).map(k=>{
        const i=row[k],extra=proposed&&s.plan[n][k]===Q.EMPTY&&i!==Q.EMPTY;
        const name=i===Q.TEMP?"Renfort":i===Q.EMPTY?"Vacant":first(i);
        return '<div class="rosterName '+(i===Q.TEMP?"gold":extra?"green":"")+'">'+name+'<small>'+Q.roles[Q.grade(k,s,n)]+' · '+times(n,k)+'</small></div>';
      });
      return '<td>'+(list.join("")||inactiveLabel(n,base))+'</td>';
    };
    return '<table class="mini"><thead><tr><th>Poste</th><th>'+icon("sun")+' Jour</th><th>'+icon("moon")+' Nuit</th></tr></thead><tbody>'+
      Q.settings(s,n).jobs.map((_,j)=>'<tr><th>'+post(j*2,n)+'</th>'+who(2*j)+who(2*j+1)+'</tr>').join("")+'</tbody></table>';
  }
  function scores(f){
    return '<div class="estimate">'+(f.sale48?line("Contrat · "+Q.offers48[f.sale48.level].name,signed(f.sale48.rate+f.sale48.bill),colour(f.sale48.rate+f.sale48.bill))+(f.audit48?line("Audit projeté · "+f.audit48.score+"/4",signed(f.audit48.amount),colour(f.audit48.amount)):""):"")+line("Résultat du jour",signed(f.net),colour(f.net))+line("Trésorerie prévue",money(s.cash+f.net),colour(s.cash+f.net))+
      line("Incendie · Sûreté",f.ratings.join(" % · ")+" %")+line("Confiance du client",f.client+" %",f.client<70?"gold":"green")+'</div>';
  }
  function callbackPreview(){
    const team=Q.callbackCrew(s),available=team.filter(x=>x.ready);
    return '<div class="forecast38"><b>Disponibilité prévue à 01 h 10</b>'+
      (available.length?'<p>'+available.map(x=>agentName(x.i)).join(" · ")+'</p>':'<p class="gold">Aucun agent interne disponible en l’état. Prévoyez une autre solution.</p>')+
      team.filter(x=>!x.ready).map(x=>'<small>'+agentName(x.i)+' · '+x.reason+'</small>').join("")+
      '<small>Estimation selon les missions et les pauses déjà confirmées. Aucun agent réservé.</small></div>';
  }
  const teamName40=(r,fallback="Permanence")=>r.agent!=null?rawName(r.agent)+(r.cover!=null?" · poste tenu par "+rawName(r.cover):r.option===6?" · au PC":r.partner!=null?" et "+rawName(r.partner):"")+(r.reservists?.length?" · Réserve mobilisée":""):
    r.option===5?"Renfort de nuit "+(r.pool?"APS":"SSIAP"):r.option===4?"Coordination du site":fallback;
  function timing40(m,j){
    if(Q.isIncident(m)&&j===2)return m.step===2?"Transmission au PC":"Bilan à 18:35";
    if(m.task==="camera")return "Retour "+Q.clockAt(Q.serviceMinute(m.time)+(j===4?10:j===1?25:15));
    if(m.task==="fault")return "Contrôle "+checkAt33(m,j);
    if(Q.isRadio(m))return "Contact "+Q.clockAt(Q.serviceMinute(m.time)+(j===2?5:10));
    if(j===2){
      if(m.task==="dispatch")return "Rappel 01:10";
      if(m.task==="field")return "Relève 08:05";
      if(m.task==="exit")return "Relève 07:40";
      if(m.choices[j].delay)return "Relève 06:20";
      if(m.choices[j].pending)return "Relève du matin";
      return "Décision du PC";
    }
    return m.duration?"Fin "+atEnd(m):"Décision du PC";
  }
  function options(m){
    if(m.task==="ssi"&&!s.desk.located)return '<p class="gold">Confirmez la zone sur le plan avant de choisir une équipe.</p>';
    const list=Q.responses(s);
    if(!list)return "";
    const {solo:ready,pair,swaps,pc,allowed,shifts,local,crew}=list,at=Q.serviceMinute(m.time);
    const reserve=Q.reserveState(s,m.r),role=m.r?"APS":"SSIAP";
    const alt={camera:"Patrouille rapide",fault:"Prioritaire",round:"Contre-visite",ssi:"Astreinte",checkSSI:"Appui renforcé",closeSSI:"Rapport client",entry:"Référent",exit:"Supervision",dispatch:m.urgent?"Chef de secteur":"Référent",field:"Référent",verify:"Essai documenté"};
    const third=m.choices[2];
    const titles=[ready[0]?.reserved?"Réserve mobile":"Interne",m.task==="closeSSI"?"PC site":"Prestation",
      third?.pending||third?.delay||third?.handover?"Relève":m.task==="dispatch"||Q.isRadio(m)?"Rappel":m.task==="entry"?"Report":"Décision du PC",
      "Binôme",alt[m.task]||(Q.isRadio(m)?"Appui renforcé":"Coordination"),reserve?"Renfort actif":"Renfort de nuit","Depuis le PC"];
    const blocks=[],paid=[];
    const value=n=>'<b class="'+(n>0?"green":n<0?"gold":"")+'">'+delta(n)+'</b>';
    const card=({j,swap,mobile},index)=>{
      const c=m.choices[j],charge=c.fee>0,penalty=charge&&j===2&&!m.task&&Q.cases[m.id][8]===1;
      const title=mobile?"Réserve mobile":swap?"Relève interne":penalty?"Retenue client":titles[j];
      const detail=mobile?Q.postCode(s,s.day,mobile.k):swap?"Poste couvert":j===0?ready.length+" disponible"+(ready.length>1?"s":""):j===3?"2 agents":j===5?(reserve?"Jusqu’à 05:45":"Puis 20 € / sortie"):"";
      const label=mobile?(mobile.home?"Mobiliser ":"Redéployer ")+agentName(mobile.i):swap?"Envoyer un agent fixe avec une relève":c.label;
      const action=mobile?'data-reserve-agent="'+mobile.i+'"':swap?'data-rotation="1"':'data-decision="'+j+'"';
      return '<button class="choice40 type40-'+j+(mobile?' call44':'')+(charge?' cost461':'')+'" '+action+'>'+
        '<span class="head40"><span class="kind40"><span class="num461">'+(index+1)+'</span>'+title+'</span><strong>'+money(c.fee)+'</strong></span>'+
        '<span class="text40">'+label+'</span><small>'+timing40(m,j)+(detail?" · "+detail:"")+'</small>'+
        (mobile?'<small>Énergie '+mobile.left+' % · Moral '+mobile.morale+' %</small>':'')+
        '<span class="values40"><span>Client '+value(c.trust)+'</span><span>'+m.key+' '+value(c.quality)+'</span>'+icon("right")+'</span></button>';
    };
    for(const j of allowed){
      if(m.choices[j].fee&&j!==2)paid.push({j});
      else blocks.push({j});
    }
    if(swaps.length)blocks.splice(Number(ready.length>0)+Number(pair.length>=2),0,{j:0,swap:true});
    if(ready.length&&!ready[0].reserved&&allowed.includes(0)){
      const mobile=ready.find(a=>a.reserved);
      if(mobile)blocks.splice(1,0,{j:0,mobile});
    }
    const moves=shifts.map(x=>'<button class="shift41" data-move-pause="'+x.i+'">Décaler la pause pour libérer '+agentName(x.i)+'</button>').join("");
    const names=rows=>rows.slice(0,3).map(a=>agentName(a.i)+(a.reserved?" (réserve)":"")+(a.home?"":" (redéploiement)")).join(" · ")+(rows.length>3?" + "+(rows.length-3):"");
    const info=m.task==="closeSSI"?"Clôture au PC du site":ready.length?names(ready):pair.length>=2?"Départ possible à deux":pc.length?"Coordination à distance · "+names(pc):swaps.length?"Départ possible avec une relève qualifiée":shifts.length?"Une pause à venir peut être décalée.":"Aucun départ "+role+" possible en interne";
    const why=crew.filter(a=>!a.ready&&a.match).map(x=>'<p>'+agentName(x.i)+' · '+(x.reason==="Poste fixe"&&!swaps.some(y=>y.lead.i===x.i)?"Poste fixe à maintenir":x.reason)+'</p>').join("");
    const locked=m.choices[3]&&pair.length<2?'<p>Binôme · Il faut deux agents '+role+' disponibles.</p>':"";
    const waiting=reserve?.until>at?'<p>Renfort déjà mobilisé jusqu’à '+Q.clockAt(reserve.until)+'.</p>':"";
    const backup=paid.length?'<section class="backup41"><h4>Renfort payant · Dernier recours</h4><p>Aucune équipe du site ne peut partir maintenant. Chaque dépense nécessite votre accord.</p><div class="grid40">'+paid.map((item,i)=>card(item,blocks.length+i)).join("")+'</div></section>':"";
    return '<section class="optionList choiceList40" id="actions40" aria-labelledby="decisionTitle461"><div class="intro40"><h3 id="decisionTitle461" tabindex="-1">Votre décision</h3><b>'+(blocks.length+paid.length)+' choix</b></div>'+
      '<div class="people41 '+(local?"":"warn41")+'">'+info+'</div>'+moves+
      '<span class="guide461">Sélectionnez une action pour voir le détail avant de confirmer.</span>'+
      (blocks.length?'<div class="grid40">'+blocks.map(card).join("")+'</div>':"")+backup+
      (why||locked||waiting?'<details class="locks40"><summary>Disponibilité des agents</summary>'+why+locked+waiting+'</details>':"")+
      (m.task==="dispatch"&&m.choices[2]?callbackPreview():"")+'</section>';
  }
  function resourceStats40(records){
    const pairs=records.filter(r=>r.option===3),pool=records.filter(r=>r.option===5);
    const swaps=records.filter(r=>r.cover!=null),site=records.filter(r=>r.agent!=null);
    if(!pool.length&&!site.length)return "";
    return '<section class="rollReport"><b>Équipes engagées</b>'+line("Interventions internes sans supplément",site.length)+line("Missions avec la réserve mobile",site.filter(r=>r.reservists?.length).length)+line("Missions en binôme",pairs.length)+line("Postes relevés pendant une mission",swaps.length)+
      line("Renforts de nuit réservés",pool.filter(r=>!r.reuse).length)+line("Sorties supplémentaires",pool.filter(r=>r.reuse).length)+
      line("Frais de renfort déjà inclus",money(pool.reduce((sum,r)=>sum+Q.describe(r).choices[5].fee,0)))+'</section>';
  }
  const checkMode=(on,id="checkDuty")=>'<label class="doubleDuty checkDuty"><input id="'+id+'" type="checkbox" '+(on?"checked":"")+'><span><b>Pointage des équipes</b><small>Vérifiez les présences de jour et de nuit. Décidez du remplacement en cas de retard ou d’absence.</small></span></label>';
  const duration29=m=>Math.floor(m/60)?Math.floor(m/60)+" h"+(m%60?" "+m%60+" min":""):m+" min";
  const rollName=i=>i===Q.TEMP?"Renfort extérieur":i===Q.EMPTY?"Poste vacant":rawName(i);
  const arrival=(n,r)=>Q.clockAt(Q.shift(s,n,r.k).start*60+Math.max(0,r.delay));
  const statusText=r=>r.delay<0?"Absent":r.delay?"Retard de "+r.delay+" min":r.planned===Q.EMPTY?"Vacant":r.planned===Q.TEMP?"Renfort":"Présent";
  const coverageText=(n,r)=>r.delay>0?(Number.isInteger(r.relay)?"Relais par "+rawName(r.relay):r.relay?"Relais extérieur":"Poste découvert")+" jusqu’à "+arrival(n,r):r.planned===r.who?(r.who===Q.EMPTY?"Poste découvert":"Affectation confirmée"):r.who>=0?"Remplacement par "+rollName(r.who):rollName(r.who);
  function attendanceReport(f,n){
    if(!f.sheets?.length)return "";
    return '<div class="rollReport">'+f.sheets.map(sheet=>{
      const c=Q.rollCosts(sheet.lines,s,n);
      return '<b>'+Q.clockAt(sheet.at)+' · Pointage '+(sheet.period?"de nuit":"de jour")+'</b>'+
        line("Postes vérifiés",sheet.lines.length)+line("Temps sans couverture",duration29(c.uncovered),c.uncovered?"gold":"green")+
        sheet.lines.filter(r=>r.delay||r.who!==r.planned||r.who===Q.EMPTY).map(r=>'<p><b>'+Q.postCode(s,n,r.k)+' · '+htmlText(rollName(r.planned))+'</b> · '+statusText(r)+'<br>'+htmlText(coverageText(n,r))+'</p>').join("")+
        (c.penalty+c.relay?line("Relais et pénalités de retard",money(c.penalty+c.relay)):"");
    }).join("")+'</div>';
  }
  function allSheets(){
    const out=s.history.map((f,n)=>({n,sheets:f.sheets||[]}));
    if(s.desk.active)out.push({n:s.day,sheets:s.desk.sheets||[]});
    return out.filter(x=>x.sheets.length);
  }
  function exportAttendance(){
    const rows=[["Date de vacation","Appel","Équipe","Code","Poste","Qualification","Début prévu","Fin prévue","Agent prévu","Pointage","Retard min","Couverture","Agent affecté","Minutes sans couverture","Renfort EUR","Poste vacant EUR","Relais EUR","Pénalité de retard EUR"]];
    for(const {n,sheets} of allSheets())for(const h of sheets)for(const r of h.lines){
      const job=Q.shift(s,n,r.k),c=Q.rollCosts([r],s,n);
      rows.push([new Date(monthDate(n)).toISOString().slice(0,10),Q.clockAt(h.at),h.period?"Nuit":"Jour",Q.postCode(s,n,r.k),safeCSVName(postText(r.k,n)),Q.roles[job.role],Q.clockAt(job.start*60),Q.clockAt(job.end*60),safeCSVName(rollName(r.planned)),statusText(r),Math.max(0,r.delay),safeCSVName(coverageText(n,r)),safeCSVName(rollName(r.who)),c.uncovered,c.temp,c.vacancy,c.relay,c.penalty]);
    }
    downloadCSV("Pointage-"+s.month+".csv",rows);
  }
  function rollTotals(){
    const days=allSheets();
    if(!days.length)return "";
    const totals={late:0,absent:0,uncovered:0,replaced:0,relay:0,penalty:0};
    for(const {n,sheets} of days){
      const c=Q.rollCosts(sheets.flatMap(h=>h.lines),s,n);
      for(const key of Object.keys(totals))totals[key]+=c[key];
    }
    return '<section class="rollReport"><div class="row"><h3>Pointages validés</h3><button id="exportRoll">'+icon("download")+' CSV</button></div>'+
      line("Retards · Absences",totals.late+" · "+totals.absent)+line("Remplacements",totals.replaced)+
      line("Temps sans couverture",duration29(totals.uncovered))+line("Relais de courte durée",money(totals.relay))+line("Pénalités de retard",money(totals.penalty))+'</section>';
  }
  function choice29(i,label,selected){
    return '<option value="'+i+'"'+(String(i)===String(selected)?" selected":"")+'>'+htmlText(label)+'</option>';
  }
  function rollLine(r,lines){
    const n=s.day,k=r.k,name=htmlText(rollName(r.planned)),job=Q.shift(s,n,k);
    let response="";
    if(r.delay>0){
      const available=Q.delayCrew(s,n,r,lines);
      response='<label>Jusqu’à '+arrival(n,r)+'<select data-relay="'+k+'">'+choice29("","Choisir une couverture",r.relay??"")+
        available.map(i=>choice29(i,rawName(i)+(Q.inReserve(s,i)?" · réserve":" · interne")+" · 0 €",r.relay)).join("")+
        (available.length?"":choice29(true,"Relais extérieur · "+money(45+r.delay),r.relay))+choice29(false,"Attendre · "+money(2*r.delay)+" de pénalité",r.relay)+'</select></label>';
    }else if(r.delay<0||r.planned<0){
      const active=Q.standby(s,k).filter(a=>!lines.some(x=>x.k!==k&&x.who===a.i));
      response='<label>Remplacement<select data-cover="'+k+'">'+choice29("","Choisir une solution",r.who??"")+
        active.map(a=>choice29(a.i,rawName(a.i)+" · "+a.peak+" h/sem."+ (a.extra?" · +"+a.extra+" h sup.":""),r.who)).join("")+
        (active.length?"":choice29(Q.TEMP,"Renfort extérieur · "+money(Q.fees[job.role]),r.who))+choice29(Q.EMPTY,"Laisser vacant · 190 € de pénalité",r.who)+'</select></label>'+
        '<small>'+(active.length?active.length+(active.length>1?" agents disponibles":" agent disponible")+" · Heures sup. estimées sur le mois.":"Aucun remplaçant interne compatible.")+'</small>';
    }
    const select=r.signal||r.planned<0?'<b class="flag29">'+statusText(r)+'</b>':
      '<select aria-label="Pointage de '+name+'" data-delay="'+k+'">'+[0,15,30,60,-1].map(delay=>choice29(delay,statusText({...r,delay}),r.delay)).join("")+'</select>';
    return '<div class="person29 '+(r.delay||r.who===Q.EMPTY?"alert29":"")+'"><div class="member29"><strong>'+Q.postCode(s,n,k)+'</strong><div><b>'+name+'</b><small>'+post(k)+' · '+Q.roles[job.role]+' · '+times(n,k)+'</small></div>'+select+'</div>'+
      (response?'<div class="cover29">'+response+'</div>':"")+'</div>';
  }
  function preferSite(lines){
    for(const r of lines){
      if(r.delay>0){
        const ids=Q.delayCrew(s,s.day,r,lines);
        if((r.relay===true&&ids.length)||(Number.isInteger(r.relay)&&!ids.includes(r.relay)))r.relay=null;
      }else if(r.who===Q.TEMP&&Q.standby(s,r.k).some(a=>!lines.some(x=>x.k!==r.k&&x.who===a.i)))r.who=null;
    }
    return lines;
  }
  function rollScreen(){
    const h=Q.rollCall(s),alert=preferSite(h.lines).find(r=>r.signal),p=h.period,n=s.day;
    const preview=Q.rollPreview(s,h.lines),f=preview?.f,unresolved=h.lines.filter(r=>r.delay>0?r.relay==null:r.who==null).length;
    const title=p?"Relève de nuit":"Prise de service de jour";
    const message=alert?'<div class="message29"><b>'+icon("radio")+' Appel de '+agentName(alert.planned)+'</b><p>'+(alert.signal<0?"Je ne pourrai pas assurer ma vacation. Il faut me remplacer.":"Je vais avoir du retard à cause des transports. J’arrive à "+arrival(n,alert)+".")+'</p></div>':"";
    const warning=preview&&(preview.costs.uncovered||s.cash+f.net<0&&!s.freeBudget);
    const review=preview?
      line("Sans couverture",duration29(preview.costs.uncovered),preview.costs.uncovered?"gold":"green")+
      line("Relais de courte durée",money(preview.costs.relay))+line("Renforts de la vacation",money(preview.costs.temp))+line("Pénalités de la vacation",money(preview.costs.penalty+preview.costs.vacancy))+
      line("Variation du jour",signed(preview.delta),colour(preview.delta))+scores(f)+
      (s.cash+f.net<0&&!s.freeBudget?'<p class="red">Risque de découvert à la relève.</p>':""):
      '<p class="gold" role="status">'+(unresolved?unresolved+" décision(s) à prendre avant validation.":"Sélectionnez des remplaçants distincts et disponibles.")+'</p>';
    const lines=h.lines.slice().sort((a,b)=>Number(!!b.signal)-Number(!!a.signal));
    return '<section class="panel roll29"><div class="rollHead">'+thumbnail({task:"attendance",period:p},title,"head32")+'<div><small>'+icon(p?"moon":"sun")+' J'+(n+1)+' · '+Q.clockAt(h.at)+'</small><h2>'+title+'</h2></div><b>'+h.lines.length+(h.lines.length>1?' postes':' poste')+'</b></div>'+
      '<div class="rollBody"><div class="sheet29">'+message+'<p>Vérifiez les présences. Signalez les écarts avant de valider la feuille d’appel.</p>'+
      reliefButton44(lines)+lines.map(r=>rollLine(r,h.lines)).join("")+'</div><aside class="review29"><h3>Projection à la relève</h3>'+review+
      '<button class="primary" id="commitRoll" '+(preview?"":"disabled")+'>'+(warning?"Vérifier et valider":"Valider le pointage")+' '+icon("right")+'</button>'+
      '<details><summary>Règles de remplacement</summary><p>Le jeu vérifie la qualification, les disponibilités, les congés, l’énergie et les vacations suivantes. Le planning limite les affectations à 48 h par semaine, du lundi au dimanche. Les nuits sont réparties à minuit le lundi. Un rappel exige aussi 11 h de repos. La limite mensuelle s’applique si le blocage est activé.</p><p>Un agent mobile qualifié qui commence à la même heure peut assurer le relais jusqu’à l’arrivée du collègue. Un poste découvert réduit la qualité et la confiance du client. Les horaires contractuels du planning ne changent pas en cas de retard.</p></details></aside></div></section>';
  }
  function changeRoll(el){
    const h=Q.rollCall(s);
    if(!h)return;
    const key=["delay","cover","relay"].find(x=>el.dataset[x]!=null);
    const r=h.lines.find(x=>x.k===+el.dataset[key]);
    if(!r)return;
    if(key==="delay"){
      r.delay=Number(el.value);r.relay=null;r.who=r.delay<0?null:r.planned;
    }else if(key==="cover")r.who=el.value===""?null:Number(el.value);
    else r.relay=el.value===""?null:el.value==="true"?true:el.value==="false"?false:+el.value;
    preferSite(h.lines);
    s.desk.rollDraft=h.lines.map(({k,delay,who,relay})=>({k,delay,who,relay}));
    draw();
    document.querySelector('[data-'+key+'="'+r.k+'"]')?.focus({preventScroll:true});
  }
  function commitRoll(){
    const h=Q.rollCall(s);
    if(!h)return;
    const preview=Q.rollPreview(s,preferSite(h.lines));
    if(!preview)return;
    const apply=()=>{
      if(!Q.confirmRoll(s,h.lines))return toast("Pointage non enregistré. Vérifiez les disponibilités.");
      supervision.next(h.at);
    };
    const extra=preview.costs.relay+h.lines.reduce((sum,r)=>sum+(r.who===Q.TEMP&&r.planned!==Q.TEMP?Q.fees[Q.grade(r.k,s,s.day)]:0),0);
    if(extra&&Q.internalRelief(s).changes.some(x=>x.previous===true||x.previous===Q.TEMP))return solution44();
    if(extra)return show("Autoriser le renfort ?",'<p>Aucun remplacement interne compatible pour les postes concernés.</p>'+line("Dépense supplémentaire",money(extra))+line("Sans couverture",duration29(preview.costs.uncovered))+scores(preview.f),"Autoriser · "+money(extra),apply);
    if(preview.costs.uncovered||!s.freeBudget&&s.cash+preview.f.net<0)
      return show("Confirmer cette relève ?",'<p>Temps sans couverture · '+duration29(preview.costs.uncovered)+'</p>'+scores(preview.f)+'<p>Une fois validée, la feuille d’appel est conservée dans le rapport de vacation.</p>',"Confirmer",apply);
    apply();
  }
  const pauseMode=(on,id="pauseDuty")=>'<label class="doubleDuty"><input id="'+id+'" type="checkbox" '+(on?"checked":"")+'><span><b>Pauses et relèves</b><small>Organisez les pauses de 30 min et maintenez les postes fixes couverts pendant le service.</small></span></label>';
  const pauseSpan=at=>Q.clockAt(at)+" – "+Q.clockAt(at+Q.pauseLength)+(at>=1440?" · J+1":"");
  const reliefName=p=>p.by===Q.EMPTY?"Mission mobile suspendue":p.by===Q.TEMP?"Renfort extérieur":"Relève par "+rawName(p.by);
  function localBreaks(lines){
    for(const p of lines)if(p.by===Q.TEMP){
      const options=Q.reliefOptions(s,s.day,p.k,p.at,lines.filter(x=>x!==p),s.desk.sheets);
      if(options[0]>=0)p.by=options[0];
    }
    return lines;
  }
  const pauseRows=()=>localBreaks(s.desk.breakDraft?.map(p=>({...p}))||Q.suggestBreaks(s));
  function pauseLine(p,lines){
    const n=s.day,k=p.k,job=Q.shift(s,n,k),others=lines.filter(x=>x!==p),win=Q.breakWindow(s,n,k);
    const issue=Q.pauseProblem(s,n,p,others,s.desk.sheets);
    let timesList="",cover='<small>Indisponible pour les départs en mission</small>';
    for(let at=win.from;at<=win.last;at+=15)timesList+=choice29(at,pauseSpan(at),p.at);
    if(Q.fixedSlot(s,n,k)){
      const choices=Q.reliefOptions(s,n,k,p.at,others,s.desk.sheets);
      cover='<label>Relève obligatoire<select data-break-by="'+k+'">'+
        (!choices.includes(p.by)?choice29(Q.EMPTY,"Choisir une relève",Q.EMPTY):"")+
        choices.filter(i=>i!==Q.TEMP||choices.length===1).map(i=>choice29(i,i===Q.TEMP?"Renfort · "+money(Q.reliefFee):rawName(i)+" · interne",p.by)).join("")+'</select></label>';
    }
    const bar=(at,kind)=>'<i class="'+kind+'" style="left:'+((at/60-job.start)/job.hours*100)+'%;width:'+(Q.pauseLength/60/job.hours*100)+'%"></i>';
    return '<div class="person29 '+(issue?"alert29":"")+'"><div class="member29"><strong>'+Q.postCode(s,n,k)+'</strong><div><b>'+agentName(p.i)+'</b><small>'+post(k)+' · '+Q.roles[job.role]+' · '+times(n,k)+'</small></div></div>'+
      '<div class="controls30"><label>Pause<select data-break-at="'+k+'">'+timesList+'</select></label>'+cover+'</div>'+
      '<div class="track30" style="--step:'+(100/job.hours)+'%" aria-hidden="true">'+bar(p.at,"off30")+others.filter(x=>x.by===p.i).map(x=>bar(x.at,"cover30")).join("")+'</div>'+
      others.filter(x=>x.by===p.i).map(x=>'<small class="gold">Relève du poste '+Q.postCode(s,n,x.k)+' · '+pauseSpan(x.at)+'</small>').join("")+
      (issue?'<p role="alert" class="gold">'+issue+'</p>':"")+'</div>';
  }
  function patrolWarnings(lines){
    const warnings=[];
    for(const m of Q.schedule(s).filter(m=>m.task==="round")){
      const start=Q.serviceMinute(m.time),end=start+m.duration;
      const impacted=new Set();
      for(const p of lines){
        if(p.at>=end||p.at+Q.pauseLength<=start)continue;
        for(const i of [p.i,p.by]){
          if(i<0)continue;
          const k=s.plan[s.day].indexOf(i),job=Q.shift(s,s.day,k);
          if(!Q.fixedSlot(s,s.day,k)&&Number(job.role===2)===m.r&&job.start*60<=start&&job.end*60>=end)impacted.add(i);
        }
      }
      if(impacted.size)warnings.push('<p><b>Ronde '+(m.r?"APS":"SSIAP")+' · '+m.time+' – '+atEnd(m)+'</b><br>Indisponibilité pendant la ronde · '+[...impacted].map(i=>agentName(i)).join(", ")+'</p>');
    }
    return warnings.length?'<div role="status" class="message29"><b>'+icon("radio")+' Conflit avec une ronde</b>'+warnings.join("")+'<small>Décalez la pause ou prévoyez un autre agent pour la ronde.</small></div>':"";
  }
  function pauseScreen(){
    const h=Q.nextBreak(s),lines=pauseRows(),preview=Q.breakPreview(s,lines),internal=lines.filter(p=>p.by>=0).length;
    return '<section class="panel roll29"><div class="rollHead">'+thumbnail({task:"break"},"Pauses et relèves","head32")+'<div><small>'+icon(h.period?"moon":"sun")+' J'+(s.day+1)+' · '+Q.clockAt(h.at)+' · '+(h.period?"Nuit":"Jour")+'</small><h2>Pauses et relèves</h2></div><b>'+lines.length+' pause'+(lines.length>1?"s":"")+'</b></div>'+
      '<div class="rollBody"><div class="sheet29"><p>Les pauses proposées sont modifiables. Chaque barre représente une vacation.</p><div class="key30"><span>Pause · 30 min</span><span>Relève d’un collègue</span></div>'+
      lines.map(p=>pauseLine(p,lines)).join("")+'</div><aside class="review29"><h3>Continuité des postes</h3>'+
      patrolWarnings(lines)+line("Relèves internes",internal)+line("Renforts extérieurs",lines.filter(p=>p.by===Q.TEMP).length)+line("Coût des relèves",money(Q.breakCost(lines)))+
      (preview?scores(preview.f)+(!s.freeBudget&&s.cash+preview.f.net<0?'<p class="red">Risque de découvert à la relève.</p>':""):'<p class="gold" role="status">Corrigez les conflits signalés avant validation.</p>')+
      '<button class="primary" id="commitBreaks" '+(preview?"":"disabled")+'>Valider les pauses '+icon("right")+'</button><button id="resetBreaks">Rétablir la proposition</button>'+
      '<p>Seul un agent mobile qualifié et disponible peut tenir un poste fixe. Un renfort extérieur coûte '+money(Q.reliefFee)+' par pause.</p><p>Chaque agent récupère '+Q.restGain+' points d’énergie à son retour. En cas d’appel, vous pourrez décaler une pause qui n’a pas commencé si un créneau reste libre.</p></aside></div></section>';
  }
  function changeBreak(el){
    if(!Q.nextBreak(s))return;
    const attr=el.hasAttribute("data-break-at")?"at":"by",key="data-break-"+attr,k=+el.getAttribute(key);
    const lines=pauseRows().map(p=>p.k===k?{...p,[attr]:+el.value}:p);
    for(const p of lines)if(p.by>=0&&!Q.reliefOptions(s,s.day,p.k,p.at,lines.filter(x=>x!==p),s.desk.sheets).includes(p.by))p.by=Q.EMPTY;
    s.desk.breakDraft=lines;draw();
    document.querySelector("["+key+'="'+k+'"]')?.focus({preventScroll:true});
  }
  function movePause(i){
    const proposal=Q.moveBreak(s,i);
    if(!proposal)return;
    show("Décaler la pause ?",proposal.moves.map(({old,updated})=>'<p><b>'+agentName(old.i)+' · '+Q.postCode(s,s.day,old.k)+'</b><br>'+pauseSpan(old.at)+' → '+pauseSpan(updated.at)+'<br>'+htmlText(reliefName(old))+'</p>').join("")+
      '<p>Coût inchangé. Vous pourrez ensuite envoyer '+agentName(i)+' en intervention.</p>',"Décaler",()=>{
        s=proposal.game;draw();toast("Pause décalée. Choisissez maintenant votre intervention.");
      });
  }
  function pauseReport(f,n,now=null){
    if(!f.pauses?.length)return "";
    const rows=f.pauses.slice().sort((a,b)=>a.at-b.at).map(p=>{
      const state=now===null?"":now<p.at?"À venir":now<p.at+Q.pauseLength?"En cours":"Terminée";
      return '<p><b>'+pauseSpan(p.at)+' · '+Q.postCode(s,n,p.k)+' · '+agentName(p.i)+'</b> '+state+'<br>'+htmlText(reliefName(p))+'</p>';
    }).join("");
    const title="Pauses et relèves · "+money(Q.breakCost(f.pauses));
    return now===null?'<div class="rollReport"><b>'+title+'</b>'+rows+'</div>':'<details class="rollReport"><summary>'+title+'</summary>'+rows+'</details>';
  }
  function allPauses(){
    return [...s.history,...(s.desk.active?[s.desk]:[])].flatMap((f,n)=>(f.pauses||[]).map(p=>({...p,n})));
  }
  function pauseTotals(){
    const lines=allPauses();
    return lines.length?'<section class="rollReport"><div class="row"><h3>Pauses validées</h3><button id="exportPauses">'+icon("download")+' CSV</button></div>'+
      line("Pauses",lines.length)+line("Relèves internes",lines.filter(p=>p.by>=0).length)+line("Renforts de pause",money(Q.breakCost(lines)))+'</section>':"";
  }
  function exportPauses(){
    const date=n=>new Date(monthDate(n)).toISOString().slice(0,10);
    const rows=[["Vacation","Code","Poste","Agent","Date début","Début","Date fin","Fin","Relève","Coût EUR"]];
    for(const p of allPauses().sort((a,b)=>a.n-b.n||a.at-b.at)){
      const end=p.at+Q.pauseLength;
      rows.push([date(p.n),Q.postCode(s,p.n,p.k),safeCSVName(postText(p.k,p.n)),safeCSVName(rawName(p.i)),date(p.n+Math.floor(p.at/1440)),Q.clockAt(p.at),date(p.n+Math.floor(end/1440)),Q.clockAt(end),safeCSVName(reliefName(p)),Q.breakCost([p])]);
    }
    downloadCSV("Pauses-"+s.month+".csv",rows);
  }
  function ssiStats(records){
    const events=records.filter(Q.isSSI);
    if(!events.length)return "";
    return '<section class="rollReport"><b>Centrale SSI · Simulation</b>'+
      line("Signaux reçus",events.filter(r=>r.task==="ssi").length)+
      line("Feux confirmés",events.filter(r=>r.task==="checkSSI"&&Q.describe(r).fire).length)+
      line("Retours à la veille",events.filter(r=>r.task==="closeSSI").length)+
      line("Frais inclus",money(events.reduce((n,r)=>n+Q.describe(r).choices[r.option].fee,0)))+'</section>';
  }
  // V48 · Les montants affichés sont ceux du moteur de simulation.
  const mode48='<label class="doubleDuty"><input id="start48" type="checkbox" checked><span><b>Gestion commerciale · V48</b><small>Négociez les effectifs et les prestations du site. Le dernier audit compte pour le renouvellement.</small></span></label>';
  function brief48(){
    const a=Q.period48(s),request=Q.request48(s);
    const title=a.meeting?"Réunion client":a.final?"Renouvellement du contrat":a.audit?"Audit client":request?"Demande de renfort":"Contrat du site";
    const text=!s.desk.commercial48?"Activer la gestion commerciale":a.meeting?"Négocier les effectifs jusqu’à J"+(a.to+1):Q.offers48[a.level].name+" · "+(a.audit?"Contrôle à la relève":"Audit J"+(a.to+1));
    return '<button class="brief48" id="client48"><span class="visual48">'+picture32(a.audit?79:95)+'</span><span><small>RELATION CLIENT · J'+(s.day+1)+'</small><b>'+title+'</b><span>'+text+'</span></span>'+icon("right")+'</button>';
  }
  function auditSheet48(a,final=false){
    const checks=[["Couverture des postes",a.coverage,98],["Engagements tenus",a.compliance,90],["Incendie et sûreté",a.quality,75],["Confiance avant audit",a.client,70]];
    return '<div class="audit48"><div class="rank47"><b>'+(final?"Audit final":"Audit du client")+'</b><strong>'+a.score+' / 4</strong></div>'+
      checks.map(([label,score,min])=>line(label,score+' % / '+min+' %',score>=min?'green':'gold')).join("")+
      line("Ajustement",signed(a.amount)+" · Client "+delta(a.trust),colour(a.amount))+
      (final?'<small>Renouvellement sous réserve de 3 critères sur 4, des objectifs du site et du budget.</small>':"")+'</div>';
  }
  function saleSheet48(f,d){
    const a=f.sale48;if(!a)return "";
    const extra=a.slot>=0?line("Prestation · "+Q.postCode(s,d,a.slot),a.bill?money(a.bill):"Non facturée",a.bill?"green":"gold"):"";
    return '<section class="close48"><h3>'+icon("client")+' '+Q.offers48[a.level].name+'</h3>'+
      line("Équipe interne",a.internal+" / "+f.count+" postes")+
      line(a.met?"Engagement tenu":"Objectif manqué",signed(a.rate),a.met?"green":"gold")+extra+line("Confiance hors audit",delta(a.trust),colour(a.trust))+
      (f.audit48?auditSheet48(f.audit48,d===Q.lastDay(s)):"")+'</section>';
  }
  function report48(){
    const rows=s.history.flatMap((f,d)=>f.sale48?[{f,d}]:[]);
    if(!rows.length&&!s.desk.commercial48)return "";
    const sum=fn=>rows.reduce((a,{f})=>a+fn(f),0);
    const audit=rows.at(-1)?.f.audit48;
    const reasons=s.finish==="Contrat non renouvelé"?[s.ratings[0]<75?"incendie sous 75 %":"",s.ratings[1]<75?"sûreté sous 75 %":"",s.desk.client<70?"confiance sous 70 %":"",audit?.score<3?"audit final inférieur à 3/4":""].filter(Boolean):[];
    return '<section class="close48"><h3>'+icon("client")+' Relation client</h3>'+
      '<p>Pour renouveler le contrat, validez au moins 3 critères sur 4 au dernier audit et atteignez les objectifs du site.</p>'+
      (reasons.length?'<p class="gold">Renouvellement refusé · '+reasons.join(", ")+'.</p>':"")+
      line("Engagements tenus",sum(f=>Number(f.sale48.met&&(!(f.sale48.slot>=0)||f.sale48.bill>0)))+" / "+rows.length+" jours")+
      line("Primes et retenues",signed(sum(f=>f.sale48.rate)))+
      line("Prestations facturées · "+sum(f=>Number(f.sale48.bill>0)),money(sum(f=>f.sale48.bill)))+
      line("Ajustements des audits",signed(sum(f=>f.audit48?.amount||0)))+
      '<small>Montants déjà comptabilisés dans les résultats journaliers. Les charges figurent dans le budget du site.</small>'+
      rows.reverse().map(({f,d})=>'<details><summary>J'+(d+1)+' · '+Q.offers48[f.sale48.level].name+(f.audit48?' · Audit '+f.audit48.score+'/4':'')+'</summary>'+saleSheet48(f,d)+'</details>').join("")+'</section>';
  }
  function negotiate48(delegate,begin,manualOpen){
    const p=Q.commercial48(s,delegate);if(!p)return;
    const r=p.request,d=s.day;
    const make=()=>Q.sign48(s,delegate,p.meeting?+modal.querySelector('[name="offer48"]:checked').value:p.level,
      $("extra48")&&$("extra48").value!==""&&$("extra48").value!=="pending"?+$("extra48").value:null);
    if(!manualOpen&&!p.meeting&&!r&&!p.audit&&!p.removed.length&&!p.ledger.temp&&!p.ledger.missing.length){
      return begin(Q.sign48(s,delegate,p.level));
    }
    const term='J'+(d+1)+' – J'+(p.to+1);
    const title=p.meeting?"Réunion client":p.final?"Dernier jour du contrat":p.audit?"Audit du site":r?"Prestation supplémentaire":"Engagement du site";
    const head='<div class="account48"><span class="visual48">'+picture32(p.audit?79:95)+'</span><span><b>'+term+' · '+(delegate?"Affectation déléguée":"Planning manuel")+'</b><small>'+p.internal+' agents internes sur '+p.ledger.count+' postes · Confiance '+s.desk.client+' %</small></span></div>';
    const terms=Q.offers48.map((a,j)=>{
      const required=Math.ceil(p.ledger.count*a.share/100);
      return '<label class="bid48"><input type="radio" name="offer48" value="'+j+'" '+(j===p.level?"checked":"")+'><span><b>'+a.name+'</b><small>'+(j?a.share+' % en interne · '+required+' agents minimum aujourd’hui':'Tarif habituel · aucun minimum interne')+'</small></span><strong>'+(j?'+'+money(a.gain)+'<small>−'+money(a.loss)+'</small>':'0 €')+'</strong></label>';
    }).join("");
    const current=Q.offers48[p.level];
    const bids=p.meeting?'<fieldset><legend>Négocier les effectifs</legend><p>Le client veut une équipe stable. Votre engagement reste fixe jusqu’à J'+(p.to+1)+'. Les primes et retenues sont calculées chaque jour.</p>'+terms+
      '<small>Pour la prime, couvrez tous les postes et respectez le minimum interne. Sinon la retenue s’applique.</small></fieldset>':
      '<div class="held48"><b>'+current.name+'</b> · '+(current.share?current.share+' % en interne · '+signed(current.gain)+' ou −'+money(current.loss)+' par jour':'Tarif habituel')+'</div>';
    const service=r?'<section class="extra48"><div class="rank47"><b>Demande du client</b><strong>+'+money(r.price)+'</strong></div>'+
      '<p>Un agent '+Q.roles[r.role]+' de plus pour '+post(r.k)+' · '+Q.postCode(s,d,r.k)+' · '+times(d,r.k)+'.</p>'+
      (p.options.length?'<label>Réponse au client<select id="extra48"><option value="pending" disabled selected>Choisir une réponse</option><option value="">Décliner sans frais</option>'+p.options.map(x=>'<option value="'+x.i+'">'+agentName(x.i)+' · '+x.peak+' h max / sem. · +'+x.extra+' h sup.</option>').join("")+'</select></label>'+
        '<small id="cost48"></small>':'<small class="gold">'+(p.ledger.missing.length?'Complétez d’abord le planning du site.':'Aucun agent interne disponible dans les limites du planning.')+' Demande déclinée sans frais.</small>')+
      '<small>La prestation est facturée si un agent du site assure la vacation. Une prestation acceptée et non assurée en interne coûte 3 points de confiance.</small></section>':"";
    const warning=(p.ledger.temp?'<p class="gold">Renforts payants du planning · '+money(p.ledger.temp)+'. Ce montant est inclus dans la prévision.</p>':"")+
      (p.ledger.missing.length?'<p class="gold">Postes à pourvoir · '+p.ledger.missing.map(k=>post(k)+' ('+period(k)+')').join(", ")+'</p>':"")+
      (p.removed.length?'<p class="gold">'+p.removed.length+' vacation(s) à réattribuer pour repos.</p>':"");
    const audit='<details '+(p.audit?'open':'')+'><summary>Audit '+(p.to===Q.lastDay(s)?"final ":"")+'à la relève de J'+(p.to+1)+'</summary><p>Le client contrôle la couverture des postes (98 %), les journées conformes (90 %), les deux indicateurs du site (75 %) et sa confiance (70 %). Un renfort promis doit être assuré en interne.</p><p>4/4 rapporte 180 € et 2 points de confiance. Sous 3/4, le site perd 120 € et 3 points. Le renouvellement exige au moins 3/4 au dernier audit, en plus des objectifs habituels.</p></details>';
    const notice=s.desk.commercial48?"":'<p class="gold">La signature active la gestion commerciale pour le reste du mois. Annulez pour conserver le mode habituel.</p>';
    show(title,'<div class="deal48">'+head+notice+bids+'<div id="outlook48"></div>'+service+warning+audit+'</div>',p.meeting?"Signer et démarrer":"Démarrer le service",()=>{
      const game=make();
      if(!game||!Q.valid(game))return toast("Accord non enregistré. Vérifiez le planning.");
      begin(game);
    });
    const actions=modal.querySelector(".actions");
    actions.insertAdjacentHTML("beforebegin",'<div class="footer48"><div id="result48" role="status"></div></div>');
    modal.querySelector(".footer48").append(actions);
    const sign=$("ok").onclick,confirmText=$("ok").textContent;
    const respond=()=>{
      $("extra48").focus({preventScroll:true});
      modal.querySelector(".extra48").scrollIntoView({block:"start"});
    };
    function update(){
      const g=make();
      $("ok").disabled=!g;
      if(!g){$("result48").textContent="Affectation indisponible.";return;}
      const f=Q.forecast(g,d),a=f.sale48;
      if($("cost48")){
        const x=p.options.find(o=>o.i===+$("extra48").value);
        $("cost48").textContent=a.slot<0?"Agents qualifiés, repos et plafond de 48 h contrôlés.":rawName(x.i)+" · "+x.peak+" h maximum par semaine · "+x.hours+" h prévues sur le mois, dont "+x.extra+" h supplémentaires liées à la demande. Surcoût mensuel estimé "+money(x.extra*s.rules.rate+(r.k%2?25:0))+".";
      }
      $("result48").innerHTML='<span class="'+(a.met?'green':'gold')+'">'+a.internal+' internes sur '+f.count+(a.required?' · minimum '+a.required:'')+' · '+signed(a.rate)+'<br>Client '+delta(a.trust)+(a.bill?' · Prestation +'+money(a.bill):'')+'</span>'+
        '<span>Avant incidents et audit<b class="'+colour(f.net)+'">'+signed(f.net)+'</b></span>';
      const risks=p.outlook[a.level];
      $("outlook48").innerHTML=risks.length?'<span class="gold">Planning à revoir · '+risks.map(n=>"J"+(n+1)).join(", ")+'</span>':"Planning compatible jusqu’à J"+(p.to+1)+" avant les imprévus.";
      const pending=$("extra48")?.value==="pending";
      $("ok").onclick=pending?respond:sign;
      $("ok").textContent=pending?"Répondre au client ↓":f.temp?"Accepter "+money(f.temp)+" et démarrer":confirmText;
    }
    modal.querySelector(".deal48").onchange=update;update();
  }
  function desk(){
    if(s.desk.transit!=null)return '<p class="hint">L’horloge s’arrête à chaque décision. Ouvrir une caméra ou quitter le PC suspend le temps.</p>';
    if(Q.nextRoll(s))return rollScreen();
    if(Q.nextBreak(s))return pauseScreen();
    const t=s.desk,n=s.day,c=s.calendar[n],activity=Q.events[c.event],a=t.active;
    const plan=a?null:Q.proposal(s),f=a?Q.outcome(s):plan.ledger,m=a?Q.dossier(s):null;
    const fixed=[0,2].map(id=>Q.indexOfId(s.rules,id)).filter(j=>j>=0).map(j=>"« "+post(2*j,n)+" »");
    const last=s.history[n-1],missing=last?.removed?.filter(r=>Q.span(last.rules||s.rules)===Q.span(s.rules)&&Q.idAt(last.rules||s.rules,r.k)===Q.idAt(s.rules,r.k)&&s.plan[r.d]?.[r.k]===Q.EMPTY)||[];
    const heading=m?timeLabel(m)+" · "+locationName(m.place,n):a?"05 h 45 · Relève du lendemain":"05 h 45 · Prise de service";
    const title=m?m.title:a?"Rapport de vacation":activity[0];
    const pair=m?.task==="dispatch"&&m.step===0,priority=Q.isIncident(m)&&m.step===0;
    const hero=priority?incidentHero46(m):pair?dualHero(m):m?.task==="camera"?cameraHero(m,"J"+(n+1)+" · "+heading):'<div class="hero sceneHero32">'+thumbnail(m||(a?{task:"report"}:{task:"activity",event:c.event}),title,"lead32")+
      '<div><small>'+icon("radio")+' J'+(n+1)+' · '+heading+'</small><h2>'+title+'</h2></div></div>';
    const carry=t.carry===null?"":'<div class="carry">À reprendre ce matin · '+Q.cases[t.carry][3]+'</div>';
    const staff=roster(a?s.plan[n]:plan.plan[n],!a);
    const count=f.hits+" / "+f.count;
    const summary='<section class="panel resources"><div class="row"><h2>'+(a?"En service":"Équipe proposée")+'</h2><b class="green">'+count+'</b></div>'+staff+
      (a?"":'<div class="hint">Les agents ajoutés par le jeu figurent en vert. Les renforts payants apparaissent en jaune.</div><button id="manage">Planning du mois '+icon("right")+'</button>')+'</section>';
    let body;
    if(!a){
      const team=c.absent.length?'<p class="gold">Absence · '+c.absent.map(i=>agentName(i)).join(", ")+'</p>':"";
      const paid=plan.paid.length?'<p class="gold">Renforts proposés · '+plan.paid.map(k=>post(k)+" ("+period(k)+")").join(", ")+'</p>':"";
      const changes=missing.length?'<p class="gold">Relèves à revoir après intervention · '+missing.map(r=>"J"+(r.d+1)+" "+post(r.k,r.d)+" "+period(r.k)).join(", ")+'</p>':"";
      body='<div class="brief">'+((s.loans||[]).some(x=>!x.back)?'<div class="message29">Matériel de la veille à récupérer. Consultez le registre du PC.</div>':"")+(Q.followups(s).some(x=>x.status==="waiting")?briefing32():carry)+transmission(last,n-1,false)+'<p>'+activity[1]+'</p>'+team+changes+checkMode(t.attendance)+pauseMode(t.pauseMode)+chefMode(t.chief)+radioMode(t.radio,t.chief)+technicalMode(t.maintenance)+visitMode(t.visits)+videoMode(t.video,"videoDuty",t.extendedVideo!==false)+dualMode(t.dual!==false)+incidentMode46(t.incidents46!==false)+supervision.ssiMode(t.ssi!==false)+pace(t.double)+
        paid+
        line("Coût des renforts",money(f.temp))+line("Résultat avant incidents",signed(f.net),colour(f.net))+
        '<button class="primary" id="delegate">Prendre le service '+icon("right")+'</button><button id="manual">Gérer les affectations moi-même</button><button data-config>Effectifs et horaires</button></div>';
    }else if(m){
      body=(pair&&t.firstCall===undefined||priority&&t.first46===undefined)?'<div class="brief hint">Sélectionnez un appel pour consulter les agents disponibles.</div>':
        '<div class="brief" id="decision38">'+context46(m,f)+dispatchContext(m)+'<span class="role r'+(m.r?2:1)+'">'+(m.r?"APS":"SSIAP")+'</span> <b>'+(m.task?taskName(m):m.follow?"Dossier transmis":"Appel du terrain")+' · '+(m.night?"Nuit":"Jour")+'</b>'+(pair||priority?'':'<p>'+m.call+'</p>')+videoBrief(m,f)+visitMission(m)+incoming(m)+options(m)+watch42(f.records,m)+status33(f,n,m.task!=="verify")+
        (m.task==='closeSSI'?'':m.duration?livePatrol(m,f)+commandBoard(m)+pauseReport(t,n,Q.serviceMinute(m.time))+circuit(m):'<div class="hint">'+(fixed.length?"Les agents affectés à "+fixed.join(" et ")+" restent sur place. ":"")+'L’énergie affichée tient compte de la vacation. Les points indiqués s’ajoutent au bilan des postes.</div>')+
        '</div>';
    }else{
      body='<div class="brief">'+saleSheet48(f,n)+gains47(f.records)+status33(f,n)+stats46(f.records)+resourceStats40(f.records)+ssiStats(f.records)+dispatchStats(f.records)+patrolStats(f.records)+attendanceReport(f,n)+pauseReport(f,n)+loanReport(n)+logRecords(f)+scores(f)+transmission({pending:f.pending,records:f.records})+'<div id="recap49">'+tasks49.recap()+'</div>'+(t.chief||t.video||t.pending?.length?noteField():"")+(f.carry!==null?'<p class="gold">Un dossier sera transmis à l’équipe de demain.</p>':'')+
        (!s.freeBudget&&s.cash+f.net<0||!f.client||f.ratings.includes(0)?'<p class="red">Le contrat prend fin à cette relève.</p>':'')+
        '<button class="primary" id="closeDay">'+(n===Q.lastDay(s)?"Voir le bilan final":"Transmettre et clôturer J"+(n+1))+icon("right")+'</button></div>';
    }
    const info=a&&m?'<section class="panel info"><h3>Projection à la relève</h3>'+scores(f)+'</section>':"";
    const previous=a&&m&&t.records.length?logRecords(f):!a&&last?logRecords(last,n-1):"";
    return '<div class="station"><div><section class="panel mainPC">'+(!a?brief48()+brief47():"")+hero+(m?activeMissions(m,f):'')+(m?body:'')+(a?serviceProgress():'')+wallButton()+equipmentButton()+visitButton()+(m?'':body)+'</section>'+
      (previous?'<section class="panel info"><h3>'+(a?"Suivi des missions":"Dernière transmission")+'</h3>'+previous+(!a&&last?'<button data-print-duty="'+(n-1)+'">'+icon("download")+' Rapport de vacation</button>':"")+'</section>':"")+
      '</div><div>'+summary+info+'<section class="panel info"><h3>Contrat · '+monthName()+'</h3><p>Viser 75 % en incendie et en sûreté et 70 % de confiance client. '+(s.freeBudget?"Budget libre · les dépenses sont suivies sans risque de faillite.":"Éviter le découvert.")+'</p>'+(a&&n<Q.lastDay(s)?'<p>Vous pouvez déjà préparer les départs avec « Retirer des agents ». Toute nouvelle recrue démarrera à la relève.</p>':"")+'</section></div></div>';
  }
  function startDuty(delegate,manualOpen=false){
    const begin=game=>{
      if(!game)return;
      s=game;
      s.desk.extendedVideo??=true;
      s.desk.dual??=true;
      s.desk.incidents46??=true;
      s.desk.ssi??=true;
      d=s.day;tab="desk";undo=null;supervision.next(345);
    };
    if(manualOpen||s.desk.commercial48)return negotiate48(delegate,begin,manualOpen);
    const plan=delegate?Q.proposal(s):null;
    const f=delegate?plan.ledger:Q.forecast(s,s.day);
    const removed=plan?.removed||[];
    const start=()=>{
      if(Q.launch(s,delegate))begin(s);
    };
    if(delegate&&!f.temp&&!removed.length)return start();
    show("Prendre le service · J"+(s.day+1),
      '<p>Les affectations prévues seront conservées hors ajustements de pointage. Vous pourrez alors traiter les appels du terrain.</p>'+
      line("Postes couverts",f.hits+" / "+f.count)+line("Renforts",money(f.temp))+line("Pénalités",money(f.penalty))+
      line("Résultat avant incidents",signed(f.net),colour(f.net))+
      (f.missing.length?'<p class="gold">Sans agent · '+f.missing.map(k=>post(k)+" ("+period(k)+")").join(", ")+'</p>':"")+
      (removed.length?'<p class="gold">Cases à libérer pour repos · '+removed.map(r=>"J"+(r.d+1)+" "+post(r.k,r.d)+" "+period(r.k)).join(", ")+'</p>':""),
      f.temp?"Accepter · "+money(f.temp):"Commencer",start);
  }
  // Le PC compte les mobiles une seule fois, selon leur poste de vacation.
  function watch42(records,m,preview=false){
    if(!m.duration)return "";
    const at=Q.serviceMinute(m.time),end=Math.min(1785,at+60);
    const rows=Effectifs.watch(s,at,end,records);
    if(!rows.length)return "";
    const now=rows[0].counts;
    const label=(r,n)=>'<span class="unit42 '+(n===0?"zero42":"")+'">'+(r?"APS":"SSIAP")+' <b>'+n+'</b></span>';
    const track=r=>'<div class="track42"><b>'+(r?"APS":"SSIAP")+'</b><div>'+rows.map(x=>
      '<span class="level42 v'+Math.min(2,x.counts[r])+'" style="flex:'+ (x.until-x.at)+'" title="'+Q.clockAt(x.at)+' – '+Q.clockAt(x.until)+' · '+x.counts[r]+'">'+(x.until-x.at>=7?x.counts[r]:"")+'</span>').join("")+'</div></div>';
    const previous=preview?Effectifs.watch(s,at,end,records.slice(0,-1)):rows;
    const warn=[m.r,1-m.r].map(r=>{
      const gaps=[];
      for(const x of rows){
        if(x.counts[r])continue;
        if(gaps.at(-1)?.until===x.at)gaps.at(-1).until=x.until;
        else gaps.push({...x});
      }
      return gaps.filter(g=>r===m.r||previous.some(t=>t.counts[r]&&t.at<g.until&&g.at<t.until))
        .map(g=>'<div class="gap42">Aucun mobile '+(r?"APS":"SSIAP")+' libre de '+Q.clockAt(g.at)+' à '+Q.clockAt(g.until)+'.</div>').join("");
    }).join("");
    return '<section class="watch42"><div class="top42"><strong>'+(preview?"Après cet ordre":"Mobiles libres")+'</strong>'+label(1,now[1])+label(0,now[0])+'</div>'+
      (preview?warn:"")+'<details><summary>Prévision de '+Q.clockAt(at)+' à '+Q.clockAt(end)+'</summary>'+
      track(1)+track(0)+rows.map(x=>'<div class="slot42"><span>'+Q.clockAt(x.at)+' – '+Q.clockAt(x.until)+'</span><b>'+x.counts[1]+' APS · '+x.counts[0]+' SSIAP</b></div>').join("")+
      '<small>Agents mobiles du site par service d’affectation, hors pauses, relèves et missions connues. Une double qualification ne compte qu’une fois. L’énergie et la durée requises sont vérifiées pour chaque départ.</small></details></section>';
  }
  function duties43(member){
    if(!member.duties.length)return '<p class="gold">Aucune vacation attribuée ce mois-ci. Vérifiez les postes ouverts, la qualification et les horaires.</p>';
    return '<details class="duties43"><summary>Vacations du mois · '+member.duties.length+'</summary>'+
      member.duties.map(({d,k})=>'<div class="duty42"><b>'+formatDate(d,{weekday:"short",day:"numeric"})+'</b><span>'+Q.postCode(s,d,k)+' · '+post(k,d)+' · '+times(d,k)+'</span></div>').join("")+'</details>';
  }
  function member43(member){
    const {i,totals:t,next,from}=member;
    const arrival=from>s.day?'<p class="gold">Intégration le '+fullDate(from)+'. La vacation en cours reste inchangée.</p>':"";
    const scheduled=next?'<p><b>'+(next.d===s.day&&s.desk.active?"Vacation du jour":"Première vacation restante")+'</b><br>'+fullDate(next.d)+' · '+Q.postCode(s,next.d,next.k)+' · '+post(next.k,next.d)+' · '+times(next.d,next.k)+'</p>':"";
    return '<section class="member43"><div class="name43"><strong>'+agentName(i)+'</strong><b>'+t.hours+' h</b></div>'+
      '<small>'+qualification(i)+' · '+s.quotas[i]+' % · '+availability(currentPrefs(i))+'</small>'+arrival+scheduled+duties43(member)+'</section>';
  }
  function team43(confirmed=null){
    if(setup)return;
    const members=Effectifs.roster(s),a=Effectifs.assessment(s),n=a.vacancies.length;
    const summary='<div class="stats43"><div>Effectif inscrit<strong>'+members.length+' agents</strong></div><div>À pourvoir<strong>'+n+' vacation'+(n>1?"s":"")+'</strong></div><div>Heures sup.<strong>'+a.extra+' h</strong></div></div>'+
      '<p class="scope43">'+(a.from>=s.plan.length?"Aucune autre journée à planifier.":"Besoins du "+fullDate(a.from)+" à la fin du mois"+(s.desk.active?", hors service en cours.":"."))+'</p>'+
      (a.external?'<p class="gold">'+a.external+' vacation(s) avec renfort déjà réservé.</p>':"");
    if(confirmed){
      const member=members.find(x=>x.i===confirmed.i);
      show("Embauche confirmée",'<div id="team43"><p class="receipt43">'+icon("check")+' Effectif mis à jour · '+(members.length-1)+' → '+members.length+' agents</p>'+
        member43(member)+(!confirmed.redistribute?'<p>Vous avez conservé les affectations existantes. Les vacations de cet agent sont à planifier.</p>':"")+
        '<h3>Besoins après embauche</h3>'+summary+
        (confirmed.saved?'<small>Partie enregistrée dans ce navigateur.</small>':'<p class="gold">Sauvegarde locale incomplète. Exportez la partie avant de fermer le jeu.</p>')+
        '<button id="done43" class="primary">Continuer</button></div>');
      $("done43").onclick=()=>modal.close();
      return;
    }
    const gaps=n?'<details><summary>Vacations restantes · '+n+'</summary>'+a.vacancies.map(({d,k,grade})=>line(fullDate(d)+' · '+Q.postCode(s,d,k)+' · '+post(k,d),Q.roles[grade]+' · '+times(d,k))).join("")+'</details>':"";
    show("Besoins du site",'<div id="team43">'+summary+gaps+
      '<h3>Agents pris en compte</h3><div id="members43">'+members.map(m=>'<details><summary><span>'+agentName(m.i)+'</span><b>'+m.totals.hours+' h</b></summary>'+member43(m)+'</details>').join("")+'</div>'+
      (Q.canAdd(s)?'<button id="simulate43">'+icon("chart")+'Simuler une embauche</button>':"")+'</div>');
    if($("simulate43"))$("simulate43").onclick=()=>{modal.close();lab42();};
  }
  function lab42(){
    const base=Effectifs.baseline(s);
    if(!base)return;
    const current=Effectifs.assessment(s);
    const fields='<div class="fields42"><label>Qualification<select id="skill42"><option value="2">APS</option><option value="1">SSIAP 1</option><option value="0">SSIAP 2</option><option value="1a">SSIAP 1 + APS</option><option value="0a">SSIAP 2 + APS</option></select></label>'+
      '<label>Vacation<select id="period42"><option value="both">Jour et nuit</option><option value="night">Nuit</option><option value="day">Jour</option></select></label>'+
      '<label>Contrat<select id="quota42">'+[100,75,50].map(q=>choice29(q,q+" %",quota)).join("")+'</select></label></div>';
    show("Simuler une embauche",'<div id="lab42"><p><b>'+s.staff.length+' agents déjà inscrits.</b> Du '+fullDate(base.from)+' à la fin du mois. '+(s.desk.active?"La vacation en cours est conservée. ":"")+'Essai sans modification du planning ni du budget.</p>'+
      '<h3>Profil à tester</h3>'+fields+'<div id="result42" aria-live="polite"></div>'+
      '<button class="primary" id="prepare42">'+icon("plus")+'Renseigner la fiche d’embauche</button><small>Seul le bouton « Confirmer l’embauche » ajoute cet agent.</small></div>');
    const profile=()=>({name:"Simulation",grade:Number($("skill42").value[0]),aps:$("skill42").value.endsWith("a"),quota:+$("quota42").value,availability:$("period42").value});
    const list=(title,rows,render)=>rows.length?'<details><summary>'+title+' · '+rows.length+'</summary>'+rows.map(render).join("")+'</details>':"";
    const duty=({d,k})=>'<div class="duty42"><b>'+formatDate(d,{weekday:"short",day:"numeric"})+' · '+Q.postCode(s,d,k)+'</b><span>'+post(k,d)+' · '+Q.roles[Q.grade(k,s,d)]+' · '+times(d,k)+'</span></div>';
    const duration=(a,r,n)=>a.thin[r].reduce((v,x)=>v+(x.count===n?x.end-x.start:0),0);
    const compare=(title,value)=>'<div class="compare42"><span>'+title+'</span><b>'+value(current)+'</b><b>'+value(base)+'</b><b>'+value(trial)+'</b></div>';
    let trial;
    function refresh(){
      trial=Effectifs.trial(s,profile());
      $("prepare42").disabled=!trial;
      if(!trial){$("result42").innerHTML='<p class="gold">Simulation indisponible pour cette configuration.</p>';return;}
      const net=trial.net-base.net,filled=base.vacancies.length-trial.vacancies.length,saved=base.extra-trial.extra;
      const t=trial.totals;
      const hint=!t.hours?"Aucune vacation attribuée à ce profil. Essayez une autre qualification ou une autre plage horaire.":
        filled<=0&&saved<=0?"Cette recrue reprend des vacations existantes sans réduire les besoins. Pour disposer d’un mobile de plus en même temps, augmentez aussi le nombre d’agents prévu sur un poste mobile.":
        [filled>0?filled+" vacation"+(filled>1?"s couvertes":" couverte")+" en plus":"",saved>0?saved+" h supplémentaires évitées":""].filter(Boolean).join(" · ")+".";
      const fragility=[1,0].map(r=>list((r?"APS":"SSIAP")+" · créneaux avec 0 ou 1 mobile après essai",trial.thin[r],
        x=>'<div class="duty42"><b>'+formatDate(x.d,{weekday:"short",day:"numeric"})+'</b><span>'+hh(x.start)+' – '+hh(x.end)+(x.end>=24?" (J+1)":"")+' · '+(x.count?"1 mobile":"Aucun mobile")+'</span></div>')).join("");
      $("result42").innerHTML='<div class="impact42"><div><small>Recrue</small><strong>'+t.hours+' h</strong><small>'+t.day+' jour'+(t.day>1?'s':'')+' · '+t.night+' nuit'+(t.night>1?'s':'')+'</small></div><div><small>Effet sur le résultat</small><strong class="'+colour(net)+'">'+signed(net)+'</strong><small>face à l’équipe seule</small></div></div>'+
        '<p class="advice42">'+hint+'</p><div class="compare42 head42"><span>Fin de mois</span><b>Actuel</b><b>Équipe<br>seule</b><b>Avec<br>recrue</b></div>'+
        compare("À pourvoir",x=>x.vacancies.length)+compare("Heures sup.",x=>x.extra+" h")+
        compare("Sans mobile APS",x=>duration(x,1,0)+" h")+compare("Sans mobile SSIAP",x=>duration(x,0,0)+" h")+
        '<small>Les deux simulations rééquilibrent les affectations à venir. Les renforts réservés restent en place. Les heures sans mobile concernent les services ouverts, hors pauses et incidents.</small>'+
        '<details><summary>Budget prévisionnel</summary>'+line("Embauche",money(trial.fee))+line("Salaires de la recrue",money(trial.salary))+
        line("Résultat avec l’équipe seule",signed(base.net))+line("Résultat avec la recrue",signed(trial.net))+
        '<small>Projection des vacations restantes avec salaires, primes de nuit, heures supplémentaires, renforts planifiés et pénalités des postes vacants. Frais d’embauche déduits une fois. Les incidents futurs restent inconnus.</small></details>'+
        (trial.fee>s.cash&&!s.freeBudget?'<p class="gold">Trésorerie insuffisante pour cette embauche en mode classique.</p>':"")+
        list("Vacations de la recrue",trial.duties,duty)+list("Encore à pourvoir",trial.vacancies,duty)+fragility;
    }
    $("skill42").onchange=$("period42").onchange=$("quota42").onchange=refresh;
    $("prepare42").onclick=()=>{const p=profile();modal.close();addAgentForm(p);};
    refresh();
  }
  function takeDecision(option,swap=false,preferred=null){
    const list=Q.responses(s);
    if(!list||!(swap?list.swaps.length:list.allowed.includes(option)))return toast("Décision indisponible.");
    const m=Q.dossier(s),c=m.choices[option],internal=[0,3,6].includes(option);
    const team=option===3?list.pair:option===6?list.pc:list.solo;
    const sighting=m.task==="camera"?Number(document.querySelector('input[name="sighting"]:checked')?.value||0):0;
    const select=(key,name)=>'<label>'+name+'<select id="'+key+'">'+team.map(a=>'<option value="'+a.i+'">'+agentName(a.i)+(a.reserved?" · réserve":"")+(a.home?"":" · redéploiement")+' · '+Q.career47(s,a.i).skills[option===6?2:Q.specialty47(m)]+'/100 · '+a.left+' → '+(a.left-c.effort)+' %</option>').join("")+'</select></label>';
    const form=swap?'<div class="team40"><label>Agent en mission et remplaçant<select id="rotate41">'+list.swaps.map(({lead,cover},i)=>'<option value="'+i+'">'+agentName(lead.i)+' / '+agentName(cover.i)+(cover.reserved?" · réserve":"")+'</option>').join("")+'</select></label><div class="people41" id="cover41"></div></div>':
      internal?'<div class="team40">'+select("lead40",option===3?"Premier agent":option===6?"Agent au poste fixe":"Agent affecté")+
      (option===3?select("second40","Second agent"):"")+'<small>'+Q.skills47[option===6?2:Q.specialty47(m)]+' sur 100, puis énergie avant et après la mission. '+(option===6?"L’agent reste à son poste.":"La réserve passe en dernier. Le service, l’énergie, le moral et la compétence de mission déterminent l’ordre proposé.")+'</small></div>':"";
    function selection(){
      const pair=swap?list.swaps[+$("rotate41").value]:null;
      return {option,agent:swap?pair.lead.i:internal?+$("lead40").value:null,partner:option===3?+$("second40").value:null,cover:pair?.cover.i??null,sighting,approved:true};
    }
    const reserve=option===5?'<p class="pool40">'+(Q.reserveState(s,m.r)?"Renfort réservé. Cette sortie coûte 20 €.":"Les 180 € couvrent la première sortie. Ce renfort "+(m.r?"APS":"SSIAP")+" reste réservé jusqu’à 05 h 45. Chaque nouvelle sortie coûte 20 €.")+' Une seule mission à la fois.</p>':"";
    const text=Q.isIncident(m)?(option===2?c.result:m.step===2?"L’équipe restera engagée jusqu’à "+atEnd(m)+".":m.step===0?"L’équipe restera engagée pendant le second appel. Retour à 18 h 35.":"Les deux secteurs feront le point à 18 h 35."):
      m.task==="camera"?"Observation · "+m.observations[sighting]+". Vérification sur place maintenue.":
      m.task==="dispatch"&&m.step===0?(m.urgent?"Le PC reprendra la seconde demande à 00 h 45.":"Le départ prioritaire sera retardé de 5 min."):
      option===2||!m.duration?c.result:
      m.task==="round"?"Le compte rendu sera disponible au retour de la ronde.":
      Q.isRadio(m)?"Appui mobilisé jusqu’au retour de ronde.":"Le résultat sera consigné à la fin de l’intervention.";
    const toggle=option===3&&list.solo.length?0:option===0&&!swap&&list.pair.length>=2?3:null;
    const switchTeam=toggle===null?"":'<button type="button" class="switch42" id="switch42">'+(toggle===0?"Comparer avec un agent seul":"Comparer avec un binôme")+'</button>';
    const preview=()=>{
      const chosen=selection(),{agent:a,partner:b,cover}=chosen;
      if(swap){
        const pair=list.swaps[+$("rotate41").value];
        $("cover41").innerHTML='<b>'+agentName(a)+'</b> part en mission · '+pair.lead.left+' → '+(pair.lead.left-c.effort)+' %<br><b>'+agentName(cover)+'</b> tient le poste « '+post(pair.lead.k)+' » jusqu’à '+atEnd(m)+' · '+pair.cover.left+' → '+(pair.cover.left-Q.coverEffort)+' %';
      }
      const copy={...s,desk:{...s.desk,records:s.desk.records.slice()}};
      const ok=Q.order(copy,chosen);
      $("ok").disabled=!ok;
      if(!ok){$("preview40").innerHTML='<p class="gold">Choisissez deux agents disponibles et différents.</p>';return;}
      const f=Q.outcome(copy),next=Q.dossier(copy),roll=Q.nextCheckpoint(copy);
      let impact="";
      if(internal&&!next&&s.day<Q.lastDay(s)){
        const after=structuredClone(copy);
        if(Q.advance(after)&&!after.finish)for(const i of [a,b,cover].filter(i=>i!=null)){
          const lost=after.plan.flatMap((row,n)=>n>s.day&&s.plan[n].includes(i)&&!row.includes(i)?[fullDate(n)]:[]);
          if(lost.length)impact+='<p class="gold">Fatigue de '+agentName(i)+' · vacation à réattribuer le '+lost.join(", ")+'.</p>';
        }
      }
      $("preview40").innerHTML=status44(chosen,copy,m)+watch42(f.records,m,true)+scores(f)+impact+(roll?'<p>Étape suivante · '+Q.clockAt(roll.at)+' · '+(roll.kind==="break"?"Pauses":"Pointage")+'</p>':"")+
        (!s.freeBudget&&s.cash+f.net<0?'<p class="red">Découvert prévu à la relève. Le contrat serait interrompu.</p>':"");
    };
    show(c.fee?"Autoriser la dépense":"Confirmer la décision",'<div class="caseHead32">'+thumbnail(m,m.title)+'<div><small>'+timeLabel(m)+'</small><strong>'+m.title+'</strong></div></div>'+
      '<h3>'+(swap?"Envoyer un agent fixe avec une relève":c.label)+'</h3><div class="recap40"><b>'+money(c.fee)+'</b><span>'+timing40(m,option)+'</span><span>Client '+delta(c.trust)+' · '+m.key+' '+delta(c.quality)+'</span></div>'+
      form+reserve+'<p>'+text+'</p>'+switchTeam+'<div id="preview40" aria-live="polite"></div>'+eventNote()+tasks49.follow(m),c.fee?"Autoriser · "+money(c.fee):"Confirmer",()=>{
        const order={...selection(),note:$("eventNote").value};
        const copy={...s,tasks49:s.tasks49?.slice()||[]};
        const follow=$("follow49")?.checked&&tasks49.attach(copy,m,order);
        if(!Q.order(s,order))return toast("Équipe indisponible. Votre décision reste à prendre.");
        if(follow)s.tasks49=copy.tasks49;
        supervision.next(Q.serviceMinute(m.time));
      });
    if(toggle!==null)$("switch42").onclick=()=>{
      const note=$("eventNote").value,lead=$("lead40").value,follow=$("follow49")?.checked;
      modal.close();takeDecision(toggle);
      $("eventNote").value=note;
      if($("follow49"))$("follow49").checked=follow;
      const field=$("lead40");
      if([...field.options].some(o=>o.value===lead))field.value=lead;
      if(toggle===3)$("second40").selectedIndex=field.selectedIndex===0?1:0;
      field.onchange();
      $("switch42").focus({preventScroll:true});
    };
    if(preferred!=null&&team.some(a=>a.i===preferred))$("lead40").value=String(preferred);
    if(option===3)$("second40").selectedIndex=1;
    if(swap)$("rotate41").onchange=preview;
    else if(internal)$("lead40").onchange=preview;
    if(option===3)$("second40").onchange=preview;
    preview();
  }
  function history(){
    const total=key=>s.history.reduce((sum,h)=>sum+h[key],0);
    return '<div class="panel report"><div class="row"><h2>'+(s.finish?["Contrat renouvelé","Contrat non renouvelé","Contrat interrompu","Budget épuisé"].find(x=>x===s.finish)||"Fin de campagne":"Bilan de campagne")+'</h2>'+(s.finish?'<button class="primary" id="again">Rejouer</button>':'')+'</div>'+
      '<p>Objectif de fin de mois · 75 % minimum en incendie et en sûreté, 70 % de confiance client. '+(s.freeBudget?"Budget libre · le solde ne conditionne pas le renouvellement.":"La trésorerie doit rester positive ou nulle.")+'</p>'+
      '<div class="totals">'+line("Postes couverts",total("hits")+" / "+total("count"))+line("Renforts",money(total("temp")))+line("Recrutement et formation",money(total("spent")+s.spent))+line("Frais et retenues sur interventions",money(s.history.reduce((a,h)=>a+(h.fees||0),0)))+line("Heures sup. facturées",money(s.history.reduce((a,h)=>a+(h.overtime||0),0)))+line("Résultat cumulé",signed(s.cash-4500),colour(s.cash-4500))+'</div>'+
      '<div id="history49">'+tasks49.link()+'</div>'+report48()+careerReport47()+wallButton()+equipmentButton()+visitButton()+casebook()+stats46(s.history.flatMap(h=>h.records||[]))+resourceStats40(s.history.flatMap(h=>h.records||[]))+ssiStats(s.history.flatMap(f=>f.records||[]))+dispatchStats(s.history.flatMap(f=>f.records||[]))+videoTotals()+maintenanceTotals()+rollTotals()+pauseTotals()+patrolStats(s.history.flatMap(f=>f.records||[]))+
      (s.history.length?'<h3>Historique des vacations</h3>'+s.history.map((f,n)=>'<details><summary>J'+(n+1)+' · '+f.hits+'/'+f.count+' affectations <b class="'+colour(f.net-f.spent)+'">'+signed(f.net-f.spent)+'</b></summary><p>Incendie '+f.ratings[0]+' % · Sûreté '+f.ratings[1]+' % · Trésorerie '+money(f.cash)+'</p>'+
      '<button data-print-duty="'+n+'">'+icon("download")+' Imprimer le rapport / PDF</button>'+transmission(f,n)+tasks49.report(n)+attendanceReport(f,n)+pauseReport(f,n)+loanReport(n)+status33(f,n)+stats46(f.records||[])+resourceStats40(f.records||[])+ssiStats(f.records||[])+dispatchStats(f.records||[])+logRecords(f,n)+(f.client!=null?'<p>Confiance client · '+f.client+' %</p>':'')+roster(s.plan[n],false,n)+'</details>').reverse().join(""):'<p>Validez votre première journée pour consulter le détail des affectations et des résultats.</p>')+'</div>';
  }
  function draw(draft,announce=false){
    window.QuartSon?.sync(Q,!setup&&tab==="desk"?s:null,announce);
    const scroller=$("matrix");
    if(scroller){scrollX=scroller.scrollLeft;scrollY=scroller.scrollTop;}
    $("toast").classList.remove("on");
    document.body.classList.toggle("setup",setup);
    const compact=setup||["desk","history"].includes(tab);
    document.body.classList.toggle("pcFocus",compact);
    $("toolsToggle").setAttribute("aria-expanded","false");
    $("saveLabel").textContent=setup?"Sauvegarder la préparation":"Sauvegarder ma partie";
    $("needs43").hidden=setup||tab==="config";
    departureNote();
    if(setup){
      $("save").textContent=hasGame?"Partie actuelle conservée jusqu’à confirmation":"Nouvelle campagne";
      const initial=draft||startingRules();
      excluded=(initial.excluded||[]).slice();
      draftRecruits=(initial.recruits||[]).map(p=>({...p}));
      inactiveRecruits=(initial.inactiveRecruits||[]).map(p=>({...p}));
      draftAgentPrefs={...initial.agentSettings};
      $("screen").innerHTML=config(true,initial);
      if(changesInPosts(Q.defaults({}),readRules()).structure)document.querySelector(".rules").classList.add("structural");
      updateCrew();
      return;
    }
    metrics();
    document.querySelectorAll("nav button").forEach(b=>{b.disabled=!!s.finish&&!["history","month"].includes(b.dataset.tab)||s.desk.active&&!["desk","month","history"].includes(b.dataset.tab);b.setAttribute("aria-pressed",b.dataset.tab===(["planning","config"].includes(tab)?"month":tab));});
    $("screen").innerHTML=tab==="config"?config(false,draft):({desk,month,planning,staff:personnel,hire:hiring,history})[tab]();
    if(tab==="desk"){
      $("screen").insertAdjacentHTML("afterbegin",supervision.render());
      document.querySelector(".strip39").insertAdjacentHTML("afterend",tasks49.bar());
      supervision.mount();
      if(s.desk.active&&s.desk.transit==null&&(Q.nextCheckpoint(s)||Q.dossier(s)))
        document.querySelector(".console39").insertAdjacentHTML("beforeend",reserveBar44());
      const count=document.querySelectorAll("#actions40 .choice40").length;
      const priority=document.querySelector(".pair38");
      if(count||priority){
        const label=count?"Voir "+(count===1?"le choix":"les "+count+" choix"):"Choisir la priorité";
        document.querySelector(".strip39").insertAdjacentHTML("beforeend",'<button id="jump40">'+label+' '+icon("down")+'</button>');
        const shortcut=count?'<button id="see461">'+label+' '+icon("down")+'</button>':'<b>Priorité à choisir</b>';
        document.querySelector(".mainPC").insertAdjacentHTML("afterbegin",'<div class="bar461"><button id="pc461">'+icon("down")+' Retour au PC</button>'+shortcut+'</div>');
      }
    }
    if($("matrix")){
      $("matrix").scrollLeft=scrollX;$("matrix").scrollTop=scrollY;
    }
    if(tab==="config")updateCrew();
    if(s.pendingRules&&tab!=="config")$("screen").insertAdjacentHTML("afterbegin",'<div class="pendingJobs">Planning mis à jour à partir du '+fullDate(s.pendingFrom)+' · Journée en cours inchangée <button data-config>Revoir les postes</button></div>');
    return save();
  }
  function change(action){
    const rules=s.rules,previous=s.plan.map(row=>row.slice()),calendar=s.calendar.map(c=>({...c,rest:c.rest.slice(),leave:c.leave.slice()}));
    const removed=action();
    if(!removed)return;
    undo={previous,calendar,d,rules};draw();
    if(removed.length)show("Planning à ajuster",'<p>Vérifiez les disponibilités, les repos, la fatigue et la limite de 48 h par semaine. Les cases ont été libérées. Vous pouvez annuler la modification.</p>'+removed.map(r=>line("J"+(r.d+1)+" · "+post(r.k,r.d)+" · "+period(r.k),first(r.i))).join(""));
    else if(tab==="planning"&&!Q.forecast(s,d).missing.length)toast("Jour "+(d+1)+" · Tous les postes sont couverts");
  }
  function choose(k){
    const row=s.plan[d],a=Q.view(s,d),current=row[k];
    const candidates=s.staff.filter(i=>Q.compatible(i,k,s,d)).map(i=>{
      const assigned=row.indexOf(i),reason=Q.status(s,d,a,i,k);
      const swap=assigned>=0&&assigned!==k&&current>=0&&!reason&&!Q.status(s,d,a,current,assigned);
      return {i,swap,assigned,why:swap?"":reason||(assigned>=0&&assigned!==k?post(assigned,d)+" · "+period(assigned):"")};
    }).sort((a,b)=>Number(!!a.why)-Number(!!b.why));
    const list=candidates.map(({i,why,swap,assigned})=>'<button class="pick" data-person="'+i+'" '+(why||current===i?"disabled":"")+'>'+badge(i)+'<span>'+agentName(i)+'<small>'+qualification(i)+'</small></span><strong class="'+(why?"":"green")+'">'+(swap?"Permuter · "+post(assigned,d)+" · "+period(assigned):why|| (current===i?"En poste":a.energy[i]+" → "+(a.energy[i]-Q.price(s,i,k,d))+" %"))+'</strong></button>').join("");
    show(post(k,d)+" · "+period(k),'<p>J'+(d+1)+' · '+(Q.sector[Q.idAt(Q.settings(s,d),k)]||'Poste personnalisé')+' · '+Q.roles[Q.grade(k,s,d)]+' · '+times(d,k)+'<br>Énergie avant et après la vacation</p>'+
      '<div class="choices">'+(current!==-1?'<button data-person="-1">Libérer le poste</button>':'')+(current!==-2?'<button class="gold" data-person="-2">Renfort · '+money(Q.fees[Q.grade(k,s,d)])+'</button>':'')+'</div>'+list+
      '<p>La permutation échange deux agents si chacun peut tenir le poste de l’autre. Pour déplacer un agent vers une case vide, libérez d’abord son poste.</p>');
    $("content").querySelectorAll("[data-person]").forEach(b=>b.onclick=()=>{
      const i=Number(b.dataset.person),other=row.indexOf(i);
      modal.close();change(()=>i>=0&&other>=0?Q.swap(s,d,k,other):Q.assign(s,d,k,i));
      document.querySelector('[data-slot="'+k+'"]')?.focus({preventScroll:true});
    });
  }
  function guide(){
    show("Direction de site",'<p>Vous pilotez une équipe pendant un mois. Gardez les jauges incendie et sûreté à 75 % ou plus et la confiance du client à 70 % minimum au terme du contrat. Si une jauge tombe à zéro ou si le budget devient négatif à la clôture en mode classique, la partie s’arrête.</p>'+
      '<h3>Consignes du PC · V49</h3><p>Utilisez « Ajouter » sous l’horloge pour programmer un rappel ou cochez « Me rappeler » en confirmant une décision. L’heure est celle de la simulation. À l’échéance, le jeu s’arrête même en mode instantané. Si un appel survient au même moment, il reste prioritaire. Ouvrez « Consignes du PC » pour consulter les caméras du secteur, noter le résultat ou reporter le rappel de 15 minutes, puis reprenez le service. Un rappel seul ne déclenche aucune intervention. Les consignes ouvertes suivent les relèves de la même campagne. Retrouvez le registre CSV dans la main courante et le détail de chaque relève dans son rapport.</p>'+
      '<h3>Sauvegarder et reprendre</h3><p>Le jeu conserve automatiquement chaque mois sur ce navigateur. Depuis le planning, utilisez Précédent, Suivant ou le sélecteur de mois pour préparer ou reprendre un autre planning. Les nouveaux mois reprennent les postes et les agents du mois précédent s’il existe. Les affectations et congés des autres mois restent inchangés. En haut de l’écran, touchez « Sauvegarder ma partie », puis choisissez l’un des trois emplacements ou téléchargez un fichier JSON. En préparation, la copie contient le mois, les postes et les options de départ. En cours de campagne, elle conserve aussi le planning, les agents, les comptes et les interventions. « Charger » permet de revenir à une copie ou de reprendre un fichier sur un autre appareil. Téléchargez une copie avant d’effacer les données du navigateur.</p>'+
      '<h3>Préparer les effectifs</h3><p>Choisissez le mois et donnez à chaque poste un nom distinct. « Ajouter un poste » crée un poste mobile avec un APS de jour. Adaptez ses horaires et ses qualifications. « Retirer un poste » libère ses affectations à venir et conserve les agents. Gardez au moins un poste avec une vacation. En service, les changements s’appliquent immédiatement au planning des jours suivants. La journée en cours est conservée. Utilisez « Renommer les postes » en haut de l’écran, même pendant le service, puis « Enregistrer ». Depuis le planning d’une journée, « Renommer » sélectionne le poste choisi. Les journées clôturées gardent leur ancien nom. « Nom initial » restaure uniquement le nom du poste concerné. Par exemple, saisissez 2 dans APS et 1 dans SSIAP 1 pour demander trois agents ensemble. « Jour / Nuit » donne accès aux prestations de chaque poste. En cours de campagne, sélectionnez « Vérifier et appliquer » puis « Appliquer » pour libérer les affectations de la vacation retirée. Les agents restent dans l’équipe. « Ajouter le jour » et « Ajouter la nuit » rétablissent les besoins et les horaires. Vérifiez ensuite les affectations. Trois effectifs à zéro ferment aussi une vacation. Décochez « Relève automatique après 12 h » pour régler les horaires séparément, de 4 à 12 h par vacation. « Vérifier le planning » présente les places libres et les heures supplémentaires avant de remplacer la partie précédente.</p><h3>Piloter le PC du site</h3><p>Le chef de poste propose une répartition complète, avec votre accord pour les renforts payants. Pour partir avec vos propres affectations, démarrez depuis le planning. La prise de service passe le planning en consultation jusqu’à la relève. Vous pouvez préparer les départs pour le lendemain.</p>'+
      '<h3>Son du PC</h3><p>Ouvrez le haut-parleur en haut du jeu pour activer le son. Réglez le volume des événements. Le fond sonore continu est désactivé. La main courante permet de réécouter le signal d’une vignette.</p>'+
      '<h3>Incidents évolutifs</h3><p>À 18 h 10, choisissez la première alerte puis répartissez les agents. Le second appel arrive cinq minutes plus tard. Une priorité retardée ou une coordination à distance peuvent prolonger le contrôle de 18 h 35. Un binôme sur le secteur prioritaire peut compenser le suivi à distance du second. Les secours et les mesures de protection sont simulés. Ces scénarios sont fictifs.</p><h3>Centre de commandement</h3><p>En service, ouvrez Effectif et choisissez un agent pour le suivre sur le plan. Les positions sont simulées à partir des postes et des missions. Radio regroupe les messages du quart. Dans Son, activez les messages automatiques si votre appareil dispose d’une voix française locale. Vidéo ouvre les 16 caméras. Touchez la vignette du dossier pour revoir les images reçues dans l’ordre.</p><h3>Réserve mobile</h3><p>À la prise de service, le PC désigne un mobile de réserve si au moins deux mobiles de la même équipe sont affectés. Utilisez Gérer pour changer cette rotation. Au pointage, préremplissez les remplacements puis vérifiez les heures supplémentaires. Les missions et les relèves bloquent les agents jusqu’à leur retour.</p><h3>Suivre les effectifs</h3><p>Au PC, dépliez la prévision des mobiles libres pour voir les départs et retours sur une heure. Avant de confirmer un ordre, vérifiez les périodes où votre service risque de rester sans mobile. Dans « Gestion du site », ouvrez « Besoins du site » pour vérifier les agents inscrits et leurs vacations. Choisissez « Simuler une embauche » pour comparer un renfort à votre équipe seule. Remplissez la fiche et confirmez l’embauche pour l’enregistrer. Un recrutement ne crée aucun poste supplémentaire.</p><h3>Comparer les décisions</h3><p>Les cartes indiquent les dépenses, les horaires et les points gagnés ou perdus. Touchez une carte pour voir la projection avant de confirmer. En binôme, deux agents qualifiés se partagent l’effort et sont occupés ensemble. Un renfort de nuit APS ou SSIAP coûte 180 € pour le premier départ puis 20 € par sortie du même renfort jusqu’à 05 h 45. Les deux réservations sont indépendantes.</p>'+
      '<h3>Plan et horloge</h3><p>Sélectionnez un secteur pour consulter ses caméras. Les repères numérotés suivent les missions du PC. Le temps avance entre les décisions. Le mode Auto ralentit pendant les missions. En vitesse × 60, une seconde représente une minute. Utilisez Étape suivante pour passer l’attente.</p><h3>Centrale SSI simulée</h3><p>Repérez la zone du signal sur le plan, confirmez-la, puis mobilisez une équipe SSIAP. Le retour du terrain détermine la suite. En cas de feu, le jeu simule automatiquement l’alerte et l’évacuation. Affectez un APS au portail et attendez la confirmation de fin d’intervention pour clôturer. La simulation ne constitue pas une consigne opérationnelle.</p>'+
      '<h3>Appels simultanés</h3><p>Une nuit sur deux, deux demandes arrivent à 00 h 40. Comparez les situations et choisissez le premier départ. À 00 h 45, un autre agent ou un renfort peut traiter la seconde demande. Si elle peut attendre, convenez d’un rappel à 01 h 10. Le premier agent peut alors revenir si sa vacation et sa pause le permettent. Les délais et les pénalités sont propres au jeu.</p>'+
      '<h3>Veille vidéo</h3><p>Le mur de caméras réunit 16 secteurs. Ouvrez une vignette pour retrouver les étapes de la dernière intervention, les notes et les frais. Ajoutez vos secteurs aux favoris ou utilisez le filtre À suivre. Les images sont des illustrations fictives. Agrandissez les vignettes et comparez la vue de référence avec l’alerte. Indiquez votre observation ou un doute. Un agent disponible ou la permanence vérifie sur place. Seul le contrôle final peut passer à la relève de 08:05. Cette consigne reste active si vous désactivez la veille. Retrouvez vos observations dans le filtre Vidéo et le bilan.</p><h3>Accès prestataires</h3><p>Le registre des visites réunit les entrées, sorties et observations par badge. Chaque accompagnement mobilise un APS ou la permanence. Un badge manquant est suspendu dès le signalement. Vous pouvez transmettre la déclaration à 07:40, sauf le dernier jour. La relève reste due si vous désactivez les visites. Les frais, scénarios et délais sont fictifs.</p><h3>Incidents techniques</h3><p>Activez ce mode avant la prise de service. Une nuit sur deux, un incident mobilise le PC. Comparez les délais et les frais, puis organisez le contrôle de remise en service. Les agents accompagnent les techniciens et vérifient le résultat. Les interventions techniques restent confiées à la maintenance. Les choix, coûts et durées sont fictifs.</p><p>Dans la main courante, choisissez Vignettes ou Liste détaillée. Le filtre Technique regroupe les signalements et les contrôles.</p>'+
      '<h3>Registre du matériel</h3><p>Depuis le PC, confiez un trousseau, un badge ou une radio de réserve à un agent disponible. Enregistrez son retour dans le registre. Tout prêt non restitué reste ouvert à la relève dans la même campagne. Les mouvements suivent l’heure des événements du jeu.</p>'+
      '<h3>Illustrations et cahier de relève</h3><p>Touchez une vignette pour agrandir la scène. Les illustrations présentent le contexte de la simulation. Les noms et les affectations figurent dans le rapport. Retrouvez les dossiers transmis depuis la main courante et le bilan. Si deux circuits sont à reprendre, vous pouvez changer leur ordre avant le service du matin. Les observations des deux équipes sont conservées dans la fiche de suivi.</p>'+
      '<h3>Veille radio</h3><p>Activez Chef de poste et Veille radio avant la prise de service. Si le rondier ne répond pas, vérifiez le dernier pointage reçu. Vous pouvez charger un agent mobile du même service de le rejoindre, mobiliser la permanence ou tenter un rappel. Si le rappel échoue, un appui devient obligatoire. La main courante conserve les heures, vos observations et les réponses reçues. Les délais et les choix proposés sont propres à cette simulation.</p>'+
      '<h3>Pauses et relèves</h3><p>Dans cette simulation, chaque agent interne prévu au moins 6 h bénéficie de 30 min de pause. Le PC incendie et le poste de garde nécessitent une relève qualifiée. Les agents mobiles en pause ou en relève sont indisponibles pour les missions. Un départ en mission peut justifier le décalage d’une pause future. Les horaires du planning restent inchangés. Retrouvez les coûts et les horaires dans le bilan.</p>'+
      '<h3>Pointage des équipes</h3><p>Au PC, activez cette option avant le début du service. Le jeu vous demande de confirmer les présences avant chaque équipe prévue. Traitez les signalements simulés et les écarts que vous constatez. Les modifications restent provisoires jusqu’à la validation. Le bilan permet d’exporter les pointages.</p>'+
      '<h3>Chef de poste</h3><p>Choisissez le mode au PC avant le départ. Une ronde incendie et une ronde de sûreté sont prévues chaque nuit. Pendant une mission, un agent est indisponible jusqu’à son retour. Il doit pouvoir finir avant la fin de sa vacation. Une ronde non assurée ou un écart reporté crée un contrôle le lendemain matin, même si vous désactivez ce mode. Avant de clôturer, écrivez vos consignes pour la relève. Retrouvez chaque rapport dans Bilan.</p>'+
      '<h3>Quart renforcé</h3><p>Activez cette option au démarrage ou au PC avant de prendre le service. Après une éventuelle reprise à 06 h 20, vous traitez un appel de jour et un de nuit, un par service. Le réglage reste actif pour les journées suivantes du mois. Décochez-le avant la prochaine prise de service pour revenir à un seul appel. La main courante regroupe les décisions confirmées. Vous pouvez la filtrer et exporter les résultats.</p>'+
      '<h3>Traiter les appels</h3><p>Les agents de votre site interviennent sans supplément. Choisissez une patrouille, un binôme ou une relève interne. Un agent mobile peut être redéployé si ses qualifications le permettent. Pour certains appels, un agent fixe peut coordonner la réponse depuis son poste. Une pause à venir peut être décalée. Si aucun départ interne n’est possible, ouvrez « Dernier recours » et vérifiez le montant avant d’autoriser la dépense. Les points indiqués pour chaque choix se combinent avec le bilan des postes. Un dossier transmis doit être repris le lendemain. Chaque poste vacant coûte aussi 3 points de confiance client.</p>'+
      '<h3>Planifier le mois</h3><p>Touchez une case pour choisir un agent ou un renfort. « Compléter » répartit les agents disponibles sans toucher à vos choix ni engager de renfort. Les cases barrées d’un tiret sont inactives. Le planning mensuel affiche les heures et les nuits par agent. « Répartition automatique » reconstruit les vacations à venir à effectif fixe, sans recruter ni engager de renfort, et affiche la couverture par poste. Les cases J1, J2, N1, N2, etc. identifient le poste et la vacation. La légende sous la grille indique les intitulés et les horaires. Touchez une date pour gérer les postes, une case pour affecter un agent ou poser un congé. « Compléter le mois » préserve vos choix, les repos fixés et les congés, sans embaucher de renfort. La flèche de redémarrage permet de préparer une nouvelle campagne. Seule la journée en cours peut être validée.</p>'+
      '<h3>Organiser les repos</h3><p>Une seule vacation par agent et par jour. Un SSIAP 2 peut remplacer un SSIAP 1. Une vacation de 12 h coûte 30 points le jour et 35 la nuit. Le coût diminue pour les vacations courtes. Après une nuit, la vacation de jour suivante est indisponible. Repos, formation et absence rendent 50 points. La formation réduit la dépense de 6 points dès le lendemain.</p>'+
      '<h3>Réduire les effectifs</h3><p>Dans « Gestion du site », utilisez « Retirer des agents » pour cocher un ou plusieurs noms. Avant le démarrage, décochez un nom pour réintégrer cet agent. En service, les départs prennent effet le lendemain. Dans Personnel, choisissez « Sous la cible » pour afficher en premier les agents auxquels il manque le plus d’heures. « Retirer » ouvre une simulation. Contrôlez les vacations libres avant de confirmer. Vous pouvez annuler le dernier retrait avant toute autre modification ou actualisation de la page. Les heures réalisées restent dans le bilan des départs et le CSV.</p>'+
      '<h3>Ajouter un agent</h3><p>Dans « Gestion du site », le bouton « Ajouter un agent » permet de saisir son nom, sa qualification, son contrat et ses disponibilités. « Paramètres agents » permet de modifier les qualifications autorisées, le travail de jour/nuit, le week-end ou la plage 06 h–18 h de chaque agent. Vous pouvez l’utiliser avant de démarrer ou en cours de campagne. En service, la recrue commence à la prochaine relève.</p><h3>Recruter sans plafond</h3><p>Une nouvelle candidature de même qualification apparaît après chaque embauche. Dans Recruter, « Simuler les embauches » répartit les vacations restantes entre les agents disponibles et ajoute des contrats si nécessaire. Vous pouvez aussi cocher cette option avant de démarrer. Les heures déjà travaillées sont conservées. En budget libre, les coûts restent comptabilisés et un découvert ne met plus fin à la campagne. Les objectifs de qualité sont maintenus.</p><h3>Limiter les heures supplémentaires</h3><p>Dans Planning, ouvrez « Effectifs et horaires ». Les heures de vacation dépassant la cible mensuelle génèrent un coût de jeu. « Répartir le mois » cherche des échanges entre agents pour couvrir les places libres et répartir les heures selon les contrats, sans créer de dépassement. Vérifiez le détail avant d’appliquer, puis comparez les contrats dans Recruter si nécessaire. Les jours clôturés ne sont jamais recalculés.</p>'+
      '<h3>Équilibrer les comptes</h3><p>Chaque jour, le site rapporte '+money(s.legacy?1630:2290)+' pour huit vacations. Chaque vacation en plus ou en moins fait varier la recette de 135 €. Vous payez les salaires, 25 € par nuit travaillée en interne et 150 € de frais fixes. Les renforts sont facturés à la vacation.</p>'+
      '<p>Tout poste vacant coûte 190 € et 8 points sur sa jauge, ou 14 au PC incendie d’origine, même renommé. Une spécialité entièrement couverte gagne 2 points. Les règles et montants sont fictifs.</p>');
  }
  let previousConfig=null;
  function restart(){
    if(setup)return;
    previousConfig=tab==="config"?{rules:readRules(),structural:document.querySelector(".rules").classList.contains("structural")}:null;
    setup=true;seed=Date.now();draw();window.scrollTo(0,0);
    $("quickPrep").focus({preventScroll:true});
  }
  function exitSetup(){
    setup=false;
    if(location.hash==="#effectifs")window.history.replaceState(null,"",location.pathname+location.search);
    draw(tab==="config"?previousConfig?.rules:undefined);
    if(tab==="config"&&previousConfig?.structural)document.querySelector(".rules").classList.add("structural");
    previousConfig=null;window.scrollTo(0,0);
  }
  function prepare(exact=false,withHiring=false,quick=false){
    const month=$("newMonth").value,rules=readRules();
    if(!Q.lengthOf(month)){
      $("ruleError").textContent="Choisissez un mois valide entre 2000 et 2099.";
      $("newMonth").focus();toast($("ruleError").textContent);return;
    }
    if(!checkRules(rules))return;
    const initial=Q.prepare(seed,month,rules);
    let distribution=null;
    if(exact){
      const blank={...initial,plan:initial.plan.map(row=>row.map(()=>Q.EMPTY))};
      distribution=Q.autoDistribute(blank,false,true);
      if(!distribution||!Q.valid({...initial,plan:distribution.plan})){toast("Répartition invalide. Vérifiez les paramètres.");return;}
      initial.plan=distribution.plan;
    }
    const proposal=withHiring?Q.completeWithHiring(initial):!exact&&$("autoStart").checked?Q.staffingPlan(initial):null;
    const game=proposal?proposal.game:initial;
    if(!Q.valid(game))return toast("Planning invalide. Vérifiez les paramètres.");
    const report=Q.loadReport(game),needs=[0,0,0],gaps=[0,0,0];
    game.plan.forEach((row,n)=>Q.slots(game,n).forEach(k=>{
      const g=Q.grade(k,game,n);
      needs[g]++;
      if(row[k]===Q.EMPTY)gaps[g]++;
    }));
    const total=needs.reduce((a,b)=>a+b,0);
    const date=new Date(month+"-01T12:00:00Z").toLocaleDateString("fr-FR",{month:"long",year:"numeric"});
    let replacing=hasGame&&s.month===month;
    try{replacing||=localStorage.getItem(NavigationMois.monthKey(month))!==null;}catch{replacing=hasGame;}
    const warning=replacing?'<p class="gold">La partie de '+date+' sera remplacée. Les autres mois et vos sauvegardes manuelles seront conservés.</p>':"";
    show("Nouvelle partie · "+date,'<p>'+game.staff.length+' agents · '+game.plan.length+' jours · '+total+' vacations demandées</p>'+(exact?'<p><b>Répartition à effectif fixe</b> · aucun agent supplémentaire ni renfort ajouté automatiquement.</p>'+line("Agents affectés",distribution.used+" / "+distribution.staffCount)+line("Agents sans vacation",distribution.unused.length)+autoCoverage(game,0):"")+
      '<table class="previewCrew"><thead><tr><th>Profil</th><th>Couvertes</th><th>Libres</th></tr></thead><tbody>'+
      [2,1,0].map(g=>'<tr><th>'+role(g)+'</th><td>'+(needs[g]-gaps[g])+' / '+needs[g]+'</td><td class="'+(gaps[g]?"gold":"green")+'">'+gaps[g]+'</td></tr>').join("")+'</tbody></table>'+
      line("Heures supplémentaires",report.excess+" h",report.excess?"gold":"green")+
      line("Vacations à pourvoir",report.open,report.open?"gold":"green")+
      (report.open?'<p>Vous pouvez ajuster les besoins maintenant ou recruter après le démarrage. La prise de service déléguée peut engager des renforts payants.</p>':'<p>Le planning initial couvre toutes les vacations demandées.</p>')+
      (rules.recruits?.length?'<h3>Agents ajoutés manuellement</h3>'+line("Frais d’embauche",money(rules.recruits.reduce((n,p)=>n+Q.hiring[p.grade],0)))+(initial.freeBudget?'<p class="gold">Budget libre activé pour couvrir les frais d’embauche.</p>':""):"")+
      (proposal?.recruits.length?'<h3>Embauches à temps plein</h3>'+contractSummary(proposal)+(withHiring?'<details><summary>Agents proposés</summary>'+proposal.recruits.map(i=>line(htmlText(Q.nameOf(i,game)),Q.roles[Q.rankOf(i)]+" · "+Q.totals(game,i).hours+" h")).join("")+'</details>':"")+budgetOption(initial,proposal.cost,!withHiring):"")+
      mode48+checkMode(true,"startCheck")+pauseMode(true,"startPause")+chefMode(true,"startChief")+radioMode(true,true,"startRadio")+technicalMode(true,"startTechnical")+visitMode(true,"startVisits")+videoMode(true,"startVideo")+dualMode(true,"startDual")+incidentMode46(true,"startIncidents46")+supervision.ssiMode(true,"startSSI")+pace(true,"startDouble")+warning,replacing?"Remplacer et démarrer":"Démarrer la partie",()=>{
        game.desk.commercial48=$("start48").checked;
        game.desk.incidents46=$("startIncidents46").checked;
        game.desk.ssi=$("startSSI").checked;
        game.desk.dual=$("startDual").checked;
        game.desk.double=$("startDouble").checked;
        game.desk.chief=$("startChief").checked;
        game.desk.radio=$("startRadio").checked;
        game.desk.video=$("startVideo").checked;
        game.desk.extendedVideo=$("startVideoPlus").checked;
        game.desk.visits=$("startVisits").checked;
        game.desk.maintenance=$("startTechnical").checked;
        game.desk.attendance=$("startCheck").checked;
        game.desk.pauseMode=$("startPause").checked;
        if($("budgetChoice"))game.freeBudget=$("budgetChoice").checked;
        tab=quick?"desk":location.hash==="#personnel"?"staff":location.hash==="#recruter"?"hire":hasGame||location.hash==="#planning"?"month":"desk";
        if(quick&&location.hash)window.history.replaceState(null,"",location.pathname+location.search);
        service="all";returnTab="month";
        s=game;hasGame=true;underTarget=false;focus47="all";careersOpen47=false;group=-1;quota=100;scrollX=0;scrollY=0;undo=null;filter=-1;d=0;
        exitSetup();
      });
    if(proposal?.recruits.length)guardBudget(initial,proposal.cost);
  }
  function syncName(input){
    const section=input.closest("section"),button=section.querySelector("[data-original]");
    const id=Number(section.dataset.jobId),original=Q.posts[id]||"Poste "+(id+1),name=Q.cleanName(input.value);
    button.disabled=input.value===original;
    for(const field of section.querySelectorAll(".crewRow [aria-label], .serviceDaysRow select[aria-label]")){
      const parts=field.getAttribute("aria-label").split(" · ");
      const suffix=parts.slice(field.tagName==="SELECT"?-1:-2).join(" · ");
      field.setAttribute("aria-label",(name||original)+" · "+suffix);
    }
  }
  document.addEventListener("input",ev=>{
    if(ev.target.id==="handover28"&&s.desk.active){
      s.desk.note=ev.target.value.slice(0,400);save();return;
    }
    if(ev.target.matches(".nameEdit input"))syncName(ev.target);
    if(ev.target.closest(".rules")){
      updateCrew();
      if(setup&&ev.target.closest(".rules"))saveDraft(readRules());
    }
  });
  document.addEventListener("change",ev=>{
    if(ev.target.matches('input[name="sighting"]')&&ev.target.checked&&s.desk.active&&Q.dossier(s)?.task==="camera"){
      s.desk.sightingDraft=Number(ev.target.value);save();return;
    }
    if(ev.target.matches("[data-delay],[data-relay],[data-cover]"))return changeRoll(ev.target);
    if(ev.target.matches("[data-break-at],[data-break-by]"))return changeBreak(ev.target);
    if(ev.target.id==="incidents46"&&!s.desk.active&&!s.finish){
      s.desk.incidents46=ev.target.checked;draw();return;
    }
    if(ev.target.id==="ssiDuty"&&!s.desk.active&&!s.finish){
      s.desk.ssi=ev.target.checked;draw();return;
    }
    if(ev.target.id==="dualDuty"&&!s.desk.active&&!s.finish){
      s.desk.dual=ev.target.checked;save();return;
    }
    if(ev.target.id==="pauseDuty"&&!s.desk.active&&!s.finish){
      s.desk.pauseMode=ev.target.checked;save();return;
    }
    if(ev.target.id==="checkDuty"&&!s.desk.active&&!s.finish){
      s.desk.attendance=ev.target.checked;save();return;
    }
    if(ev.target.id==="startChief"){$("startRadio").disabled=!ev.target.checked;return;}
    if(ev.target.id==="startVideo"){$("startVideoPlus").disabled=!ev.target.checked;return;}
    if(ev.target.id==="videoDutyPlus"&&!s.desk.active&&!s.finish){
      s.desk.extendedVideo=ev.target.checked;save();return;
    }
    if(ev.target.id==="videoDuty"&&!s.desk.active&&!s.finish){
      $("videoDutyPlus").disabled=!ev.target.checked;
      s.desk.video=ev.target.checked;save();return;
    }
    if(ev.target.id==="visitDuty"&&!s.desk.active&&!s.finish){
      s.desk.visits=ev.target.checked;draw();return;
    }
    if(ev.target.id==="technicalDuty"&&!s.desk.active&&!s.finish){
      s.desk.maintenance=ev.target.checked;save();return;
    }
    if(ev.target.id==="radioDuty"&&!s.desk.active&&!s.finish){
      s.desk.radio=ev.target.checked;save();return;
    }
    if(ev.target.id==="chiefDuty"&&!s.desk.active&&!s.finish){
      s.desk.chief=ev.target.checked;$("radioDuty").disabled=!ev.target.checked;save();return;
    }
    if(ev.target.id==="doubleDuty"&&!ev.target.closest("dialog")&&!s.desk.active&&!s.finish){
      s.desk.double=ev.target.checked;
      save();
      return;
    }
    if(ev.target.id==="freeBudget"){
      s.freeBudget=ev.target.checked;metrics();save();
      toast(s.freeBudget?"Budget libre activé":"Budget classique activé");
      return;
    }
    const pair=/^(?:start|linked)([0-9]+)$/.exec(ev.target.id);
    if(pair&&$("linked"+pair[1])){
      const j=pair[1],start=+$("start"+j).value,linked=$("linked"+j).checked;
      for(const field of ["stop","from","to"]){
        $(field+j).disabled=linked;
        if(linked)$(field+j).value=field==="to"?start:start+12;
      }
    }
    if(ev.target.closest(".rules")){
      updateCrew();
      if(setup)saveDraft(readRules());
    }
  });
  document.addEventListener("click",ev=>{
    const b=ev.target.closest("button");if(!b||b.disabled||b.closest("dialog")||b.matches("[data-scene],[data-first-case],.caseCSV32"))return;
    const x=b.dataset;
    if(x.open49!==undefined)return x.open49==="new"?tasks49.editor():tasks49.book();
    if(x.film!==undefined)return watchFilm();
    if(b.id==="client48")return startDuty(true,true);
    if(x.open47!=null){tab="staff";filter=-1;underTarget=false;focus47=x.open47;careersOpen47=true;draw();window.scrollTo(0,0);return;}
    if(x.view47!=null){careersOpen47=x.view47==="career";focus47="all";draw();return;}
    if(x.focus47!=null){focus47=x.focus47;draw();return;}
    if(x.career47!=null)return file47(+x.career47);
    if(b.id==="manage44")return reserveDesk44();
    if(b.id==="relief44")return solution44();
    if(x.reserveAgent!=null)return takeDecision(0,false,+x.reserveAgent);
    if(x.lab42!=null)return team43();
    if(b.id==="pc461"){
      $("jump40").focus({preventScroll:true});window.scrollTo(0,0);return;
    }
    if(b.id==="jump40"||b.id==="see461"){
      const reading=document.querySelector(".reading36");
      const target=reading||$("actions40")||document.querySelector(".pair38");
      const focus=reading?.querySelector("input:checked")||$("decisionTitle461")||target.querySelector("[data-choose-call],[data-priority46]");
      focus?.focus({preventScroll:true});target.scrollIntoView({block:"start"});return;
    }
    if(x.wall!==undefined)return wallDesk();
    if(x.visits!==undefined)return visitDesk();
    if(x.gear!==undefined)return equipmentDesk();
    if(!setup&&tab==="config"&&(x.tab||b.id==="leaveRules")&&$("pendingShifts").textContent){
      const destination=x.tab||returnTab;
      show("Changements à confirmer",'<p>Les prestations, jours ou horaires des postes ont changé. Le planning conserve les anciennes affectations tant que vous n’avez pas validé.</p><button id="discardShifts">Quitter sans appliquer</button>',
        "Vérifier et appliquer",()=>previewConfig(false,destination));
      $("discardShifts").onclick=()=>{modal.close();tab=destination;draw();window.scrollTo(0,0);};
      return;
    }
    if(x.monthStep!==undefined)return switchPlanningMonth(NavigationMois.shiftMonth(s.month,+x.monthStep));
    if(b.id==="openPlanningMonth")return switchPlanningMonth($("planningMonth").value);
    if(b.id==="annualPlan")return showAnnual();
    if(b.id==="payroll")return showPayroll();
    if(b.id==="agentSettings")return showAgentSettings();
    if(x.agentSettings!=null)return editAgentSettings(x.agentSettings);
    if(b.id==="addAgent"||b.id==="manualRecruit")return addAgentForm();
    if(x.draftRemove!=null&&setup){inactiveRecruits.push(...draftRecruits.splice(+x.draftRemove,1));initialCount();saveDraft(readRules());return;}
    if(b.id==="removeAgents")return chooseDepartures();
    if(b.id==="reactivateAgents"||x.reactivate!==undefined)return reactivateAgents();
    if(b.id==="undo"&&undo?.removal){
      s={...undo.removal,freeBudget:s.freeBudget};d=undo.d;undo=null;
      refreshTeam();toast("Équipe et planning rétablis");return;
    }
    if(b.id==="shiftTools")return showShifts();
    if(x.shift!=null)return toggleShift(b);
    if(b.id==="manualSave")return archives(true);
    if(b.id==="manualLoad")return archives(false);
    if(b.id==="addPost")return addPost();
    if(b.id==="removePost"||x.drop!=null)return removePost(x.drop);
    if(x.rename!=null)return editPostNames(x.rename);
    if(x.original!=null){
      const input=$("postName"+x.original);
      const id=Number(b.closest("section").dataset.jobId);
      input.value=Q.posts[id]||"Poste "+(id+1);syncName(input);updateCrew();input.focus();return;
    }
    if(b.id==="mixedModel")return mixedModel();
    if(b.id==="prepareExact")return prepare(true);
    if(b.id==="prepareHire")return prepare(false,true);
    if(b.id==="quickPrep"){
      prepare(false,false,true);
      if(!modal.open&&$("ruleError").textContent)$("ruleError").scrollIntoView({block:"center"});
      return;
    }
    if(b.id==="prepare")return prepare();
    if(b.id==="cancelSetup")return exitSetup();
    if(b.id==="reset"||b.id==="again")return restart();
    if(b.id==="modes")return show("Jeux sur carte",'<p>Ces deux modes conservent leurs propres sauvegardes. Votre campagne de gestion reste ici.</p><a class="mode" href="carte.html">Usine · 3 nuits '+icon("right")+'</a><a class="mode" href="domaine.html">Domaine Lumière '+icon("right")+'</a>');
    if(b.id==="help")return guide();
    if(x.tab==="month"||b.id==="toMonth"){tab="month";draw();return;}
    if(x.tab==="history"||b.id==="backPC"){tab=x.tab|| (s.finish?"history":"desk");draw();window.scrollTo(0,0);return;}
    if(b.id==="csv")return exportMonth();
    if(b.id==="printMonth"){window.print();return;}
    if(x.service!==undefined&&Object.hasOwn(serviceNames,x.service)){service=x.service;group=-1;draw();return;}
    if(x.group!=null){group=+x.group;draw();$("matrix").scrollTop=0;return;}
    if(x.stats!=null)return agentSummary(+x.stats);
    if(x.cell){const [i,n]=x.cell.split("-").map(Number);return editCell(i,n);}
    if(x.date!=null)return openDate(+x.date);
    if(x.jump!=null||b.id==="jumpNow"){
      const matrix=$("matrix"),width=matrix.querySelector("[data-date]").parentElement.offsetWidth;
      matrix.scrollLeft=x.jump?matrix.scrollLeft+width*Number(x.jump):Math.max(0,(s.day-1)*width);return;
    }
    if(x.printDuty!==undefined)return printDuty(+x.printDuty);
    if(b.id==="journal")return journal();
    if(s.finish)return;
    if(x.config!==undefined)return openJobs();
    if(b.id==="leaveRules"){tab=returnTab;draw();return;}
    if(b.id==="reviewRules"||b.id==="restoreRules")return previewConfig(b.id==="restoreRules");
    if(b.id==="autoHire")return simulateHiring();
    if(b.id==="completeHire")return simulateHiring(true);
    if(x.autoDistribute!==undefined)return exactDistribution();
    if(x.balance!==undefined)return redistribute();
    if(x.recruit!==undefined){tab="hire";draw();window.scrollTo(0,0);return;}
    if(x.quota!=null){quota=+x.quota;draw();return;}
    if(b.id==="complete"){
      const generated=Q.buildMonth(s);
      const next={...s,plan:generated.plan};
      show("Compléter le mois ?",line("Vacations proposées",generated.added)+line("Vacations encore à pourvoir",generated.missing)+
        line("Heures supplémentaires",Q.loadReport(s).excess+" → "+Q.loadReport(next).excess+" h")+
        '<p>Vos affectations actuelles sont conservées. Aucun renfort payant ne sera ajouté.</p>'+
        (generated.missing?'<p>Pour autoriser aussi les échanges entre agents, essayez « Répartir le mois ».</p><button id="withMoves">Répartir le mois</button>'+gapDetails(next,s.rules.strict):""),
        generated.added?"Appliquer":null,()=>change(()=>{s.plan=generated.plan;return [];}));
      if($("withMoves"))$("withMoves").onclick=()=>{modal.close();redistribute();};
      return;
    }
    if(b.id==="clearMonth")return show("Vider le planning ?",'<p>Les affectations et les renforts de « '+serviceNames[service]+' » seront retirés du '+fullDate(s.day)+' à la fin du mois. Les repos fixés, congés et absences resteront en place.</p>',"Vider",()=>change(()=>{s.plan.forEach((row,n)=>{if(n>=s.day)row.forEach((_,k)=>{if(Q.need(s,n,k)&&visibleService(n,k))row[k]=Q.EMPTY;});});return [];}));
    if(b.id==="toolsToggle"){
      const expanded=b.getAttribute("aria-expanded")!=="true";
      b.setAttribute("aria-expanded",expanded);
      return;
    }
    if(b.id==="commitBreaks"){
      const at=Q.timeNow(s),lines=pauseRows(),cost=Q.breakCost(lines);
      const apply=()=>{
        if(!Q.confirmBreaks(s,lines))return toast("Vérifiez les créneaux et les relèves.");
        supervision.next(at);
      };
      const alternative=cost&&Q.internalBreaks(s,lines);
      if(alternative){
        const details=alternative.moves.map(x=>'<div class="health44"><b>'+Q.postCode(s,s.day,x.k)+' · Relève par '+agentName(x.by)+'</b><small>'+pauseSpan(x.from)+' → '+pauseSpan(x.at)+'</small></div>').join("");
        show("Éviter une dépense",'<p>En décalant ces pauses, un mobile du site peut prendre la relève. Vérifiez les nouveaux créneaux avant validation.</p>'+details+
          line("Économie proposée",money(alternative.saving),"green")+'<button id="keep44">Conserver les horaires et payer '+money(cost)+'</button>',"Décaler les pauses",()=>{
            s.desk.breakDraft=alternative.lines;draw();toast("Horaires modifiés. Vérifiez les pauses.");
          });
        $("keep44").onclick=()=>{modal.close();apply();};
        return;
      }
      if(cost)return show("Autoriser les relèves payantes ?",'<p>Aucun agent mobile qualifié n’est disponible sur ces créneaux. Vous pouvez annuler pour modifier les pauses.</p>'+
        lines.filter(p=>p.by===Q.TEMP).map(p=>line(Q.postCode(s,s.day,p.k)+" · "+pauseSpan(p.at),money(Q.reliefFee))).join(""),"Autoriser · "+money(cost),apply);
      return apply();
    }
    if(b.id==="resetBreaks"){delete s.desk.breakDraft;draw();return;}
    if(x.movePause!=null)return movePause(+x.movePause);
    if(b.id==="exportPauses")return exportPauses();
    if(b.id==="commitRoll")return commitRoll();
    if(b.id==="exportRoll")return exportAttendance();
    if(b.id==="delegate")return startDuty(true);
    if(b.id==="manual"||b.id==="manage"){d=s.day;tab=b.id==="manual"?"planning":"month";draw();window.scrollTo(0,0);return;}
    if(x.priority46!=null||x.chooseCall!=null){
      const chosen=x.priority46!=null?Q.prioritizeIncident(s,+x.priority46):Q.pickCall(s,+x.chooseCall);
      if(chosen){
        draw();$("decision38")?.scrollIntoView({block:"start"});
        $("actions40")?.querySelector("button")?.focus({preventScroll:true});
      }
      return;
    }
    if(x.rotation!=null)return takeDecision(0,true);
    if(x.decision!=null)return takeDecision(+x.decision);
    if(b.id==="closeDay"){
      const closeShift=()=>{
      const f=Q.advance(s);
      if(!f)return;
      d=s.day;tab=s.finish?"history":"desk";undo=null;draw(null,"end");window.scrollTo(0,0);
      toast(f.hits+"/"+f.count+" postes couverts · "+signed(f.net)+" hors achats");
      };
      const open=(s.loans||[]).filter(l=>!l.back);
      if(open.length)return show("Matériel non restitué",open.map(l=>'<p>'+Q.equipment[l.asset]+' · '+agentName(l.i)+'</p>').join("")+'<p>Les prêts resteront ouverts dans le registre. Annulez pour enregistrer une restitution avant de clôturer.</p>',"Clôturer avec réserve",closeShift);
      return closeShift();
    }
    if(x.tab){tab=x.tab;if(tab==="staff")focus47="all";}
    else if(x.day!=null)d=Number(x.day);
    else if(b.id==="today")d=s.day;
    else if(x.slot!=null)return choose(+x.slot);
    else if(x.filter!=null)filter=+x.filter;
    else if(b.id==="underTarget")underTarget=!underTarget;
    else if(x.remove!=null)return reviewDeparture(+x.remove);
    else if(b.id==="fill"){
      change(()=>Q.fill(s,d));
      const n=Q.forecast(s,d).missing.length;
      if(n)toast(n+" poste(s) à pourvoir · Renfort ou recrutement possible");
      return;
    }else if(b.id==="undo"&&undo){s.plan=undo.previous;s.calendar=undo.calendar;s.rules=undo.rules;d=undo.d;undo=null;}
    else if(b.id==="advance")return startDuty(false);
    else if(x.hire!=null)return confirmHire(+x.hire);
    else if(x.train!=null)return trainAgent47(+x.train);
    else return;
    draw();
  });
  const tasks49=consignes49(Q,()=>s,show,save,toast,icon,htmlText,downloadCSV,safeCSVName,formatDate,rawName,wallDesk);
  const supervision=supervision39(Q,()=>s,draw,save,wallDesk,agentName,icon,thumbnail,picture32,htmlText);
  draw();
  window.addEventListener("hashchange",handleRenameLink);
  handleRenameLink();
})();


