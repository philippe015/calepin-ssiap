"use strict";
(()=>{
  const Q=Direction, $=id=>document.getElementById(id);
  const icons={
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
  const first=i=>Q.names[i].split(" ")[0];
  const period=k=>k%2?"Nuit":"Jour";
  const post=k=>Q.posts[Math.floor(k/2)];
  const role=r=>'<span class="role r'+r+'">'+Q.roles[r]+'</span>';
  const badge=i=>'<span class="avatar a'+i%6+'">'+Q.names[i].split(" ").slice(0,2).map(p=>p[0]).join("")+'</span>';
  const meter=n=>'<span class="meter"><i style="width:'+n+'%"></i></span>';
  let s=Q.create(),tab="desk",d=0,timer,filter=-1,undo=null;
  try{const saved=JSON.parse(localStorage.getItem(key));if(Q.valid(saved))s=saved;}catch{}
  Q.initDesk(s);
  d=s.day;
  if(s.finish)tab="history";
  function save(){
    try{localStorage.setItem(key,JSON.stringify(s));$("save").innerHTML=icon("check")+" Sauvegarde locale";}
    catch{$("save").textContent="Sauvegarde indisponible";}
  }
  function toast(msg){
    $("toast").textContent=msg;$("toast").classList.add("on");
    clearTimeout(timer);timer=setTimeout(()=>$("toast").classList.remove("on"),3800);
  }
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
  function metrics(){
    const card=(ico,name,value,extra)=>'<div class="stat '+ico+'"><span>'+icon(ico)+'</span><div><small>'+name+'</small><b>'+value+'</b>'+extra+'</div></div>';
    const fire=s.staff.filter(i=>Q.grades[i]<2).length;
    $("metrics").innerHTML=card("wallet","Trésorerie",money(s.cash),'<small>Budget disponible</small>')+
      card("team","Effectif",s.staff.length+' agents','<small>'+fire+' SSIAP · '+(s.staff.length-fire)+' APS</small>')+
      card("fire","Incendie",s.ratings[0]+" %",meter(s.ratings[0]))+
      card("shield","Sûreté",s.ratings[1]+" %",meter(s.ratings[1]))+
      card("client","Client",s.desk.client+" %",meter(s.desk.client));
    $("day").innerHTML=icon("calendar")+(s.finish?"Bilan · ":"")+'Jour '+(s.day+1)+' <span>/ 30</span>';
  }
  function cell(day,k,a,locked){
    if(!Q.need(s,day,k))return '<td class="off">—</td>';
    const i=s.plan[day][k],label=i===-1?"À pourvoir":i===-2?"Renfort":Q.names[i];
    const value=i<0?(i===-1?icon("add"):"")+label:badge(i)+'<span><b>'+first(i)+'</b><small>'+Q.roles[Q.grades[i]]+' · '+a.energy[i]+' %</small></span>';
    return '<td><button class="slot '+(i===-1?"vacant":i===-2?"temp":"")+'" data-slot="'+k+'" aria-label="'+post(k)+' · '+period(k)+' · '+label+'" '+(locked?"disabled":"")+'>'+value+(i>=0?icon("down"):"")+'</button></td>';
  }
  function planning(){
    const f=Q.forecast(s,d),a=Q.view(s,d),c=s.calendar[d],event=Q.events[c.event],future=d!==s.day;
    const days=[];
    for(let n=s.day;n<=Q.lastDay(s);n++){
      const v=Q.forecast(s,n);
      days.push('<button data-day="'+n+'" aria-pressed="'+(d===n)+'"><b>J'+(n+1)+'</b><small class="'+(v.hits===v.count?"green":"")+'">'+v.hits+'/'+v.count+'</small></button>');
    }
    const rows=Q.posts.map((p,j)=>'<tr><th scope="row"><b>'+p+'</b>'+role(Q.grade(j*2))+'</th>'+cell(d,j*2,a,false)+cell(d,j*2+1,a,false)+'</tr>').join("");
    const side='<aside><div class="panel activity"><div class="photo"><small>Activité · J'+(d+1)+'</small><h2>'+event[0]+'</h2></div><div class="note">'+event[1]+
      (c.absent.length?'<p class="gold">Absence'+(c.absent.length>1?'s':'')+' · '+c.absent.map(first).join(", ")+'</p>':'')+
      (!future&&s.course.length?'<p class="blue">Formation · '+s.course.map(first).join(", ")+'</p>':'')+'</div></div>'+
      '<div class="panel ledger"><h2>Budget du jour</h2>'+line("Prestation",money(f.income))+line("Salaires et primes",money(-f.payroll-f.premiums))+line("Frais du site",money(-150))+line("Renforts",money(-f.temp))+line("Pénalités",money(-f.penalty),f.penalty?"red":"")+
      line("Solde prévu",signed(f.net),colour(f.net),"sum")+'<small>Hors achats déjà débités</small></div>'+
      '<div class="validate"><button class="primary" id="'+(future?"today":"advance")+'">'+(future?"Revenir au jour "+(s.day+1):"Démarrer avec ce planning")+icon("right")+'</button></div></aside>';
    return '<div class="layout"><div class="panel board"><div class="row heading"><h2>Planning des postes</h2><span class="cover '+(f.missing.length?"gold":"green")+'">'+f.hits+' / '+f.count+' affectations</span></div>'+
      '<div class="days">'+days.join("")+'</div><div class="row tools"><span>'+(future?"Prévision · J"+(d+1):"Aujourd’hui")+'</span><div>'+(undo?'<button id="undo">Annuler</button>':'')+
      '<button id="fill" '+(f.missing.length?"":"disabled")+'>'+icon("auto")+'Compléter</button></div></div>'+
      '<table class="grid"><thead><tr><th>Poste</th><th>'+icon("sun")+' Jour <small>06 h – 18 h</small></th><th>'+icon("moon")+' Nuit <small>18 h – 06 h</small></th></tr></thead><tbody>'+rows+'</tbody></table>'+
      '<div class="hint">Touchez une case pour affecter ou remplacer un agent. Le pourcentage indique son énergie en début de journée.'+(future?' Les prévisions supposent que les agents sans affectation se reposent.':'')+'</div></div>'+side+'</div>';
  }
  function line(label,value,c="",extra=""){
    return '<div class="row '+extra+'"><span>'+label+'</span><b class="'+c+'">'+value+'</b></div>';
  }
  function personnel(){
    const row=s.plan[s.day];
    const cards=s.staff.filter(i=>filter<0||Q.grades[i]===filter).sort((a,b)=>Q.grades[a]-Q.grades[b]).map(i=>{
      const k=row.indexOf(i),why=Q.status(s,s.day,s,i),trained=s.trained.includes(i);
      const what=k>=0?post(k)+" · "+period(k):why||"Repos";
      return '<tr><th>'+badge(i)+'<div>'+Q.names[i]+'<small>'+Q.roles[Q.grades[i]]+'</small></div></th><td class="'+(why?"gold":k<0?"green":"")+'">'+what+'</td><td>'+s.energy[i]+' %</td><td>'+s.worked[i]+'</td><td>'+money(Q.salary[Q.grades[i]])+'</td><td>'+
      (trained?'<span class="green">Formé</span>':why==="Formation"?"En formation":'<button data-train="'+i+'" '+(why||k>=0||s.cash<Q.training?"disabled":"")+'>Former</button>')+'</td></tr>';
    }).join("");
    return '<div class="panel report"><h2>Personnel · Jour '+(s.day+1)+'</h2><p>Un agent libre peut suivre une formation de gestion de la fatigue pour '+money(Q.training)+'. Dès demain, il dépensera 6 points d’énergie de moins par vacation.</p><div class="filters">'+["Tous",...Q.roles].map((r,i)=>'<button data-filter="'+(i-1)+'" aria-pressed="'+(filter===i-1)+'">'+r+'</button>').join("")+'</div><div class="scroll"><table class="roster"><thead><tr><th>Agent</th><th>Affectation</th><th>Énergie</th><th>Vacations</th><th>Salaire / j</th><th>Formation</th></tr></thead><tbody>'+cards+'</tbody></table></div></div>';
  }
  function hiring(){
    return '<div class="panel report"><h2>Recrutement</h2><p>Chaque recrue rejoint l’équipe dès aujourd’hui et perçoit son salaire chaque jour jusqu’à la fin du contrat, y compris au repos.</p><div class="candidates">'+
      Q.names.map((name,i)=>i<14?'':'<div>'+badge(i)+'<h3>'+name+'</h3>'+role(Q.grades[i])+line("Salaire / jour",money(Q.salary[Q.grades[i]]))+
        '<button data-hire="'+i+'" '+(s.staff.includes(i)||s.cash<Q.hiring[Q.grades[i]]?'disabled':'')+'>'+(s.staff.includes(i)?"Recruté":"Recruter · "+money(Q.hiring[Q.grades[i]]))+'</button></div>').join("")+'</div></div>';
  }
  const delta=n=>(n>0?"+":"")+n;
  const clock=t=>t.replace(":"," h ");
  const timeLabel=m=>clock(m.time)+(+m.time.slice(0,2)<6?" · lendemain":"");
  function logRecords(f){
    return (f.records||[]).map((r,index)=>{
      const m=Q.dossier({day:0,desk:{deck:[r.id],carry:r.follow?r.id:null}},0),c=m.choices[r.option];
      return '<div class="entry"><small>'+timeLabel(m)+' · '+m.place+(r.follow?" · Reprise":"")+'</small><b>'+m.title+'</b>'+
        '<div>'+c.label+(r.agent==null?"":" · "+Q.names[r.agent])+'</div><p>'+c.result+'</p>'+
        '<small>'+money(-c.fee)+' · Client '+delta(c.trust)+' · '+m.key+' '+delta(c.quality)+'</small></div>';
    }).join("");
  }
  function roster(row,proposed){
    const who=k=>{
      const i=row[k],extra=proposed&&s.plan[s.day][k]===Q.EMPTY&&i!==Q.EMPTY;
      return '<td class="'+(i===Q.TEMP?"gold":extra?"green":"")+'">'+(!Q.need(s,s.day,k)?"—":i===Q.TEMP?"Renfort":i===Q.EMPTY?"Vacant":first(i))+'</td>';
    };
    return '<table class="mini"><thead><tr><th>Poste</th><th>'+icon("sun")+' Jour</th><th>'+icon("moon")+' Nuit</th></tr></thead><tbody>'+
      Q.posts.map((p,j)=>'<tr><th>'+p+'</th>'+who(2*j)+who(2*j+1)+'</tr>').join("")+'</tbody></table>';
  }
  function scores(f){
    return '<div class="estimate">'+line("Résultat du jour",signed(f.net),colour(f.net))+line("Trésorerie prévue",money(s.cash+f.net),colour(s.cash+f.net))+
      line("Incendie · Sûreté",f.ratings.join(" % · ")+" %")+line("Confiance du client",f.client+" %",f.client<70?"gold":"green")+'</div>';
  }
  function options(m){
    const agents=Q.mobile(s);
    const card=(choice,j)=>{
      const cost=[choice.fee?money(-choice.fee):"0 €","Client "+delta(choice.trust),m.key+" "+delta(choice.quality)];
      const btn=(i,subtitle)=>'<button data-decision="'+j+'" data-agent="'+i+'">'+subtitle+icon("right")+'</button>';
      return '<div class="option"><h3>'+choice.label+'</h3><small>'+cost.join(" · ")+'</small>'+
      (j===0?(agents.length?agents.map(x=>x.ready?btn(x.i,first(x.i)+" · énergie "+x.left+" → "+(x.left-choice.effort)+" %"):'<p>'+first(x.i)+' · énergie insuffisante</p>').join(""):'<p>Aucun agent mobile interne disponible sur cette vacation.</p>'):btn(-1,choice.delay?"Transmettre à la relève":j===1?"Commander la prestation":"Retenir cette solution"))+'</div>';
    };
    return '<div class="optionList">'+m.choices.map(card).join("")+'</div>';
  }
  function desk(){
    const t=s.desk,n=s.day,c=s.calendar[n],activity=Q.events[c.event],a=t.active;
    const plan=a?null:Q.proposal(s),f=a?Q.outcome(s):plan.ledger,m=a?Q.dossier(s):null;
    const last=s.history[n-1],missing=last?.removed?.filter(r=>s.plan[r.d]?.[r.k]===Q.EMPTY)||[];
    const heading=m?timeLabel(m)+" · "+m.place:a?"05 h 45 · Relève du lendemain":"05 h 45 · Prise de service";
    const hero='<div class="hero"><small>'+icon("radio")+' J'+(n+1)+' · '+heading+'</small><h2>'+(m?m.title:a?"Rapport de vacation":activity[0])+'</h2></div>';
    const carry=t.carry===null?"":'<div class="carry">À reprendre ce matin · '+Q.cases[t.carry][3]+'</div>';
    const staff=roster(a?s.plan[n]:plan.plan[n],!a);
    const count=f.hits+" / "+f.count;
    const summary='<section class="panel resources"><div class="row"><h2>'+(a?"En service":"Équipe proposée")+'</h2><b class="green">'+count+'</b></div>'+staff+
      (a?"":'<div class="hint">Les agents ajoutés par le jeu figurent en vert. Les renforts payants apparaissent en jaune.</div><button id="manage">Modifier le planning '+icon("right")+'</button>')+'</section>';
    let body;
    if(!a){
      const team=c.absent.length?'<p class="gold">Absence · '+c.absent.map(i=>Q.names[i]).join(", ")+'</p>':"";
      const paid=plan.paid.length?'<p class="gold">Renforts proposés · '+plan.paid.map(k=>post(k)+" ("+period(k)+")").join(", ")+'</p>':"";
      const changes=missing.length?'<p class="gold">Relèves à revoir après intervention · '+missing.map(r=>"J"+(r.d+1)+" "+post(r.k)+" "+period(r.k)).join(", ")+'</p>':"";
      body='<div class="brief">'+carry+'<p>'+activity[1]+'</p>'+team+changes+
        '<h3>Organisation de la journée</h3><p>Le chef de poste complète les cases libres. Vous gardez la main sur les effectifs et les décisions de terrain.</p>'+paid+
        line("Coût des renforts",money(f.temp))+line("Résultat avant incidents",signed(f.net),colour(f.net))+
        '<button class="primary" id="delegate">Prendre le service '+icon("right")+'</button><button id="manual">Gérer les affectations moi-même</button></div>';
    }else if(m){
      body='<div class="brief"><span class="role r'+(m.r?2:1)+'">'+(m.r?"APS":"SSIAP")+'</span> <b>'+(m.follow?"Dossier transmis":"Appel du terrain")+' · '+(m.night?"Nuit":"Jour")+'</b><p>'+m.call+'</p>'+
        '<div class="hint">Le PC et la garde restent en poste. L’énergie affichée tient compte de la vacation. Les points indiqués s’ajoutent au bilan des postes.</div>'+
        options(m)+'</div>';
    }else{
      body='<div class="brief">'+logRecords(f)+scores(f)+(f.carry!==null?'<p class="gold">Un dossier sera transmis à l’équipe de demain.</p>':'')+
        (s.cash+f.net<0||!f.client||f.ratings.includes(0)?'<p class="red">Le contrat prend fin à cette relève.</p>':'')+
        '<button class="primary" id="closeDay">'+(n===29?"Voir le bilan final":"Transmettre et clôturer J"+(n+1))+icon("right")+'</button></div>';
    }
    const info=a&&m?'<section class="panel info"><h3>Projection à la relève</h3>'+scores(f)+'</section>':"";
    const previous=a&&m&&t.records.length?logRecords(f):!a&&last?logRecords(last):"";
    return '<div class="station"><div><section class="panel mainPC">'+hero+body+'</section>'+
      (previous?'<section class="panel info"><h3>'+(a?"Déjà traité":"Dernière transmission")+'</h3>'+previous+'</section>':"")+
      '</div><div>'+summary+info+'<section class="panel info"><h3>Contrat · 30 jours</h3><p>Viser 75 % en incendie et en sûreté et 70 % de confiance client. Éviter le découvert.</p></section></div></div>';
  }
  function startDuty(delegate){
    const plan=delegate?Q.proposal(s):null;
    const f=delegate?plan.ledger:Q.forecast(s,s.day);
    const removed=plan?.removed||[];
    const start=()=>{
      if(!Q.launch(s,delegate))return;
      d=s.day;tab="desk";undo=null;draw();window.scrollTo(0,0);
    };
    if(delegate&&!f.temp&&!removed.length)return start();
    show("Prendre le service · J"+(s.day+1),
      '<p>Les affectations seront figées jusqu’à la relève. Vous pourrez alors traiter les appels du terrain.</p>'+
      line("Postes couverts",f.hits+" / "+f.count)+line("Renforts",money(f.temp))+line("Pénalités",money(f.penalty))+
      line("Résultat avant incidents",signed(f.net),colour(f.net))+
      (f.missing.length?'<p class="gold">Sans agent · '+f.missing.map(k=>post(k)+" ("+period(k)+")").join(", ")+'</p>':"")+
      (removed.length?'<p class="gold">Cases à libérer pour repos · '+removed.map(r=>"J"+(r.d+1)+" "+post(r.k)+" "+period(r.k)).join(", ")+'</p>':""),
      f.temp?"Accepter · "+money(f.temp):"Commencer",start);
  }
  function takeDecision(option,i){
    const m=Q.dossier(s),c=m.choices[option],agent=i>=0?i:null;
    const copy={...s,desk:{...s.desk,records:s.desk.records.slice()}};
    if(!Q.decide(copy,option,agent))return;
    const f=Q.outcome(copy);
    show("Confirmer votre décision",'<p>'+c.label+(agent===null?"":" · "+Q.names[agent])+'</p><p>'+c.result+'</p>'+scores(f)+
      (s.cash+f.net<0?'<p class="red">Risque de découvert à la relève.</p>':""),"Confirmer",()=>{
      Q.decide(s,option,agent);draw();window.scrollTo(0,0);
    });
  }
  function history(){
    const total=key=>s.history.reduce((sum,h)=>sum+h[key],0);
    return '<div class="panel report"><div class="row"><h2>'+(s.finish?["Contrat renouvelé","Contrat non renouvelé","Contrat interrompu","Budget épuisé"].find(x=>x===s.finish)||"Fin de campagne":"Bilan de campagne")+'</h2>'+(s.finish?'<button class="primary" id="again">Rejouer</button>':'')+'</div>'+
      '<p>Objectif au jour 30 · 75 % minimum en incendie et en sûreté, 70 % de confiance client et une trésorerie positive ou nulle.</p>'+
      '<div class="totals">'+line("Postes couverts",total("hits")+" / "+total("count"))+line("Renforts",money(total("temp")))+line("Recrutement et formation",money(total("spent")+s.spent))+line("Prestataires en intervention",money(s.history.reduce((a,h)=>a+(h.fees||0),0)))+line("Résultat cumulé",signed(s.cash-4500),colour(s.cash-4500))+'</div>'+
      (s.history.length?'<h3>Historique des vacations</h3>'+s.history.map((f,n)=>'<details><summary>J'+(n+1)+' · '+f.hits+'/'+f.count+' affectations <b class="'+colour(f.net-f.spent)+'">'+signed(f.net-f.spent)+'</b></summary><p>Incendie '+f.ratings[0]+' % · Sûreté '+f.ratings[1]+' % · Trésorerie '+money(f.cash)+'</p>'+
      logRecords(f)+(f.client!=null?'<p>Confiance client · '+f.client+' %</p>':'')+'<table><thead><tr><th>Poste</th><th>Jour</th><th>Nuit</th></tr></thead><tbody>'+Q.posts.map((p,j)=>'<tr><th>'+p+'</th>'+[2*j,2*j+1].map(k=>'<td>'+(!Q.need(s,n,k)?"—":s.plan[n][k]===-1?"Vacant":s.plan[n][k]===-2?"Renfort":first(s.plan[n][k]))+'</td>').join("")+'</tr>').join("")+'</tbody></table></details>').reverse().join(""):'<p>Validez votre première journée pour consulter le détail des affectations et des résultats.</p>')+'</div>';
  }
  function draw(){
    $("toast").classList.remove("on");
    metrics();
    document.querySelectorAll("nav button").forEach(b=>{b.disabled=!!s.finish&&b.dataset.tab!=="history"||s.desk.active&&!["desk","history"].includes(b.dataset.tab);b.setAttribute("aria-pressed",b.dataset.tab===tab);});
    $("screen").innerHTML=({desk,planning,staff:personnel,hire:hiring,history})[tab]();
    save();
  }
  function change(action){
    const previous=s.plan.map(row=>row.slice());
    const removed=action();
    if(!removed)return;
    undo={previous,d};draw();
    if(removed.length)show("Planning à ajuster",'<p>La fatigue ou le repos après une nuit empêche ces affectations. Les cases ont été libérées. Vous pouvez annuler la modification.</p>'+removed.map(r=>line("J"+(r.d+1)+" · "+post(r.k)+" · "+period(r.k),first(r.i))).join(""));
    else if(!Q.forecast(s,d).missing.length)toast("Jour "+(d+1)+" · Tous les postes sont couverts");
  }
  function choose(k){
    const row=s.plan[d],a=Q.view(s,d),current=row[k];
    const candidates=s.staff.filter(i=>Q.compatible(i,k)).map(i=>{
      const assigned=row.indexOf(i),reason=Q.status(s,d,a,i,k);
      const swap=assigned>=0&&assigned!==k&&current>=0&&!reason&&!Q.status(s,d,a,current,assigned);
      return {i,swap,assigned,why:swap?"":reason||(assigned>=0&&assigned!==k?post(assigned)+" · "+period(assigned):"")};
    }).sort((a,b)=>Number(!!a.why)-Number(!!b.why));
    const list=candidates.map(({i,why,swap,assigned})=>'<button class="pick" data-person="'+i+'" '+(why||current===i?"disabled":"")+'>'+badge(i)+'<span>'+Q.names[i]+'<small>'+Q.roles[Q.grades[i]]+'</small></span><strong class="'+(why?"":"green")+'">'+(swap?"Permuter · "+post(assigned)+" · "+period(assigned):why|| (current===i?"En poste":a.energy[i]+" → "+(a.energy[i]-Q.price(s,i,k,d))+" %"))+'</strong></button>').join("");
    show(post(k)+" · "+period(k),'<p>J'+(d+1)+' · '+Q.sector[Math.floor(k/2)]+' · '+Q.roles[Q.grade(k)]+'<br>Énergie avant et après la vacation</p>'+
      '<div class="choices">'+(current!==-1?'<button data-person="-1">Libérer le poste</button>':'')+(current!==-2?'<button class="gold" data-person="-2">Renfort · '+money(Q.fees[Q.grade(k)])+'</button>':'')+'</div>'+list+
      '<p>La permutation échange deux agents si chacun peut tenir le poste de l’autre. Pour déplacer un agent vers une case vide, libérez d’abord son poste.</p>');
    $("content").querySelectorAll("[data-person]").forEach(b=>b.onclick=()=>{
      const i=Number(b.dataset.person),other=row.indexOf(i);
      modal.close();change(()=>i>=0&&other>=0?Q.swap(s,d,k,other):Q.assign(s,d,k,i));
      document.querySelector('[data-slot="'+k+'"]')?.focus({preventScroll:true});
    });
  }
  function guide(){
    show("Direction de site",'<p>Vous pilotez 14 agents pendant 30 jours. Gardez les jauges incendie et sûreté à 75 % ou plus et la confiance du client à 70 % minimum au terme du contrat. Si une jauge tombe à zéro ou si le budget devient négatif à la clôture, la partie s’arrête.</p>'+
      '<h3>Piloter le PC du site</h3><p>Le chef de poste propose une répartition complète, avec votre accord pour les renforts payants. Pour partir avec vos propres affectations, démarrez depuis le planning. La prise de service fige la journée. Les changements de personnel reprennent à la relève.</p>'+
      '<h3>Traiter les appels</h3><p>Choisissez un agent mobile en poste, un prestataire ou une autre solution. Une mission interne réduit le temps de ronde et consomme de l’énergie supplémentaire. Les points indiqués pour chaque choix se combinent avec le bilan des postes. Un dossier transmis doit être repris le lendemain. Chaque poste vacant coûte aussi 3 points de confiance client.</p>'+
      '<h3>Planifier la semaine</h3><p>Touchez une case pour choisir un agent ou un renfort. « Compléter » répartit les agents disponibles sans toucher à vos choix ni engager de renfort. Les cases barrées d’un tiret sont inactives. Sélectionnez J2 à J7 pour préparer la suite. Seule la journée en cours peut être validée.</p>'+
      '<h3>Organiser les repos</h3><p>Une seule vacation par agent et par jour. Un SSIAP 2 peut remplacer un SSIAP 1. Une vacation coûte 30 points le jour et 35 la nuit. Après une nuit, la vacation de jour suivante est indisponible. Repos, formation et absence rendent 50 points. La formation réduit la dépense de 6 points dès le lendemain.</p>'+
      '<h3>Équilibrer les comptes</h3><p>Chaque jour, le site rapporte 1 630 € plus 135 € par poste supplémentaire demandé. Vous payez les salaires, 25 € par nuit travaillée en interne et 150 € de frais fixes. Les renforts sont facturés à la vacation.</p>'+
      '<p>Tout poste vacant coûte 190 € et 8 points sur sa jauge, ou 14 au PC. Une spécialité entièrement couverte gagne 2 points. Les règles et montants sont fictifs.</p>');
  }
  function restart(){
    show("Nouvelle campagne ?",'<p>Cette partie de 30 jours sera remplacée. Les sauvegardes des deux jeux sur carte sont conservées.</p>',"Recommencer",()=>{
      s=Q.create();tab="desk";undo=null;filter=-1;d=0;draw();window.scrollTo(0,0);
    });
  }
  document.addEventListener("click",ev=>{
    const b=ev.target.closest("button");if(!b||b.disabled||b.closest("dialog"))return;
    const x=b.dataset;
    if(b.id==="reset"||b.id==="again")return restart();
    if(b.id==="modes")return show("Jeux sur carte",'<p>Ces deux modes conservent leurs propres sauvegardes. Votre campagne de gestion reste ici.</p><a class="mode" href="carte.html">Usine · 3 nuits '+icon("right")+'</a><a class="mode" href="domaine.html">Domaine Lumière '+icon("right")+'</a>');
    if(b.id==="help")return guide();
    if(s.finish)return;
    if(b.id==="delegate")return startDuty(true);
    if(b.id==="manual"||b.id==="manage"){d=s.day;tab="planning";draw();window.scrollTo(0,0);return;}
    if(x.decision!=null)return takeDecision(+x.decision,+x.agent);
    if(b.id==="closeDay"){
      const f=Q.advance(s);
      if(!f)return;
      d=s.day;tab=s.finish?"history":"desk";undo=null;draw();window.scrollTo(0,0);
      toast(f.hits+"/"+f.count+" postes couverts · "+signed(f.net)+" hors achats");return;
    }
    if(x.tab)tab=x.tab;
    else if(x.day!=null)d=Number(x.day);
    else if(b.id==="today")d=s.day;
    else if(x.slot!=null)return choose(+x.slot);
    else if(x.filter!=null)filter=+x.filter;
    else if(b.id==="fill"){
      change(()=>Q.fill(s,d));
      const n=Q.forecast(s,d).missing.length;
      if(n)toast(n+" poste(s) à pourvoir · Renfort ou recrutement possible");
      return;
    }else if(b.id==="undo"&&undo){s.plan=undo.previous;d=undo.d;undo=null;}
    else if(b.id==="advance")return startDuty(false);
    else if(x.hire!=null){
      const i=+x.hire,r=Q.grades[i];
      return show("Recruter "+Q.names[i]+" ?",'<p>'+Q.roles[r]+' · Disponible aujourd’hui</p>'+line("Embauche immédiate",money(Q.hiring[r]))+line("Salaire par jour",money(Q.salary[r]))+line("Coût total hors primes",money(Q.hiring[r]+Q.salary[r]*(30-s.day))),"Recruter",()=>{
        if(Q.hire(s,i)){draw();toast(Q.names[i]+" rejoint votre équipe");}
      });
    }else if(x.train!=null){
      const i=+x.train;
      return show("Former "+first(i)+" ?",'<p>Formation aujourd’hui · '+money(Q.training)+'. L’agent sera indisponible jusqu’à demain puis dépensera 6 points d’énergie de moins par vacation.</p>',"Former",()=>{
        if(Q.train(s,i)){undo=null;draw();toast(first(i)+" est en formation");}
      });
    }else return;
    draw();
  });
  draw();
})();
