"use strict";
(() => {
  const Q=Quart, $=id=>document.getElementById(id);
  const icons={
    left:"M19 12H5m7-7-7 7 7 7",right:"M5 12h14m-7-7 7 7-7 7",
    play:"M7 4v16l13-8Z",restart:"M3 4v6h6M3 10a9 9 0 1 1 2 8",
    help:"M22 12a10 10 0 1 1-20 0 10 10 0 1 1 20 0M9 9a3 3 0 1 1 4.5 2.6Q12 12 12 14m0 3h.01",
    mute:"M11 4 5 9H2v6h3l6 5ZM16 10l5 5m0-5-5 5",
    sound:"M11 4 5 9H2v6h3l6 5ZM15 8q4 4 0 8m3-11q7 7 0 14",
    moon:"M21 13A9 9 0 0 1 11 3a9 9 0 1 0 10 10Z",
    wallet:"M20 8V5L5 5Q2 5 2 8v10q0 2 3 2h16V8H4m17 4h-5a2 2 0 1 0 0 4h5",
    flame:"M12 2c1 6-7 8-7 13a7 7 0 1 0 14 0c0-3-1-6-3-8l-1 4q1-5-3-9Zm0 20q-6-2 0-8 6 6 0 8",
    shield:"M12 2 3 6v5q1 8 9 11 8-3 9-11V6Z M8 12l3 3 5-6",
    trophy:"M6 3h12v6a6 6 0 1 1-12 0ZM6 5H2q0 7 5 7m11-7h4q0 7-5 7m-5 3v6m-5 0h10",
    people:"M15 8a4 4 0 1 1-8 0 4 4 0 1 1 8 0ZM3 21v-1a8 6 0 0 1 16 0v1M18 5q6 4 0 7m2 3q3 1 3 6",
    pin:"M20 10q0 5-8 12Q4 15 4 10a8 8 0 1 1 16 0ZM15 10a3 3 0 1 1-6 0 3 3 0 1 1 6 0",
    check:"m4 12 5 5L20 6",bolt:"M14 2 4 14h7l-1 8 10-12h-7Z",
    alert:"M12 3 2 21h20ZM12 10v4m0 3h.01",plus:"M12 5v14M5 12h14",
    save:"M3 3h14l4 4v14H3ZM7 3v6h9V3M7 21v-7h10v7",
    clock:"M22 12a10 10 0 1 1-20 0 10 10 0 1 1 20 0M12 6v6l4 2"
  };
  const icon=n=>'<svg viewBox="0 0 24 24" aria-hidden="true"><path d="'+icons[n]+'"/></svg>';
  document.querySelectorAll("[data-icon]").forEach(el=>el.outerHTML=icon(el.dataset.icon));
  const esc=v=>String(v).replace(/[&<>"']/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
  const money=n=>n.toLocaleString("fr-FR")+" €",delta=n=>(n>0?"+":"")+n;
  const pos=[[20,24],[78,23],[50,47],[20,73],[80,73]];
  const key="calepin.quart.v1";
  let s=Q.create(),record=0,sound=false,audio,resumed=false;
  try{
    const cache=JSON.parse(localStorage.getItem(key));
    if(cache&&Q.valid(cache.game)){s=cache.game;resumed=true;}
    if(Number.isSafeInteger(cache?.record))record=cache.record;
    sound=cache?.sound===true;
  }catch{}
  let focus=s.jobs.find(m=>!Q.covered(s,m.z))?.z??s.jobs[0].z,tab="jobs",timer;
  const roleIcon=r=>icon(r?"shield":"flame"),face=i=>'<span class="face f'+i+'"></span>';
  function persist(){
    try{
      localStorage.setItem(key,JSON.stringify({game:s,record,sound}));
      $("saved").innerHTML=icon("save")+" Partie sauvegardée sur cet appareil";
    }catch{$("saved").textContent="Sauvegarde locale indisponible";}
  }
  function beep(hz){
    if(!sound)return;
    try{
      audio??=new AudioContext();audio.resume();
      const tone=audio.createOscillator(),gain=audio.createGain(),t=audio.currentTime;
      tone.frequency.value=hz;gain.gain.setValueAtTime(.055,t);
      gain.gain.exponentialRampToValueAtTime(.001,t+.18);
      tone.connect(gain);gain.connect(audio.destination);tone.start();tone.stop(t+.2);
    }catch{}
  }
  function toast(msg){
    $("toast").textContent=msg;$("toast").classList.add("on");
    clearTimeout(timer);timer=setTimeout(()=>$("toast").classList.remove("on"),3000);
  }
  function stat(n,title,value,extra=""){
    return '<div class="stat '+n+'"><span>'+icon(n)+'</span><div><small>'+title+'</small><b>'+value+'</b>'+extra+'</div></div>';
  }
  function status(){
    const t=s.turn%6,ended=s.finish||s.break;
    $("stats").innerHTML=stat("moon","Nuit "+Q.night(s)+" / 3",Q.hours[t+Number(!!ended)],
      '<div class="ticks">'+Array.from({length:6},(_,i)=>'<i class="'+(i<=t?'lit':'')+'"></i>').join("")+'</div>')+
      stat("wallet","Budget",money(s.coins))+
      s.health.map((v,r)=>stat(r?"shield":"flame",r?"Sûreté":"Incendie",v+" %",
        '<div class="meter"><i style="width:'+v+'%"></i></div>')).join("")+
      stat("trophy","Score",s.points.toLocaleString("fr-FR"));
    $("sound").innerHTML=icon(sound?"sound":"mute");
    $("sound").title=(sound?"Couper":"Activer")+" le son";
    $("sound").setAttribute("aria-label",$("sound").title);
  }
  function board(){
    $("pins").innerHTML=Q.zones.map((name,z)=>{
      const j=Q.task(s,z),ok=Q.covered(s,z),agent=s.orders.indexOf(z);
      const mark=agent>=0?face(agent):ok?icon("check"):j?roleIcon(j.r):"";
      const desc=agent>=0?Q.team[agent]:ok?"Renfort":j?Q.roles[j.r]+" demandé":"Ronde possible";
      return '<button data-zone="'+z+'" aria-label="'+name+' · '+desc+'" aria-pressed="'+(focus===z)+'" style="left:'+pos[z][0]+'%;top:'+pos[z][1]+'%" class="pin '+(j?'r'+j.r:'')+(ok?' ready':'')+'">'+mark+name+(j&&!ok?'<em>!</em>':'')+'</button>';
    }).join("");
  }
  function crew(){
    const locked=!!s.finish||s.break;
    const m=Q.task(s,focus),ok=Q.covered(s,focus);
    const rest=s.orders.filter(z=>z<0).length;
    $("available").textContent=rest+" au repos";
    const available=s.orders.some((z,i)=>z<0&&!Q.reason(s,i,focus));
    if(locked)$("available").textContent="Fin de service";
    const info=ok?(s.jobs.every(j=>Q.covered(s,j.z))?"Missions couvertes. Ronde ou repos au choix.":"Zone couverte. Sélectionnez une autre mission."):
      !m?"Ronde facultative · +3 dans la spécialité de l’agent.":
      available?"Choisissez un agent "+Q.roles[m.r]+" · "+Q.price(s,m)+" énergie.":
      "Aucun agent libre. Appelez un renfort ou modifiez le planning.";
    $("instruction").innerHTML='<b>'+Q.zones[focus]+'</b> · '+info;
    if(locked)$("instruction").textContent="Consultez le bilan dans le journal de bord.";
    $("agents").innerHTML=Q.team.map((name,i)=>{
      const z=s.orders[i],r=Q.role(i),busy=z!==-1,reason=Q.reason(s,i,focus);
      const target=locked?"Relève":busy?Q.zones[z]:s.energy[i]===0?"Épuisé":!ok&&!reason?"Affecter":"Repos";
      const title=busy?"Retirer "+name+" de la zone "+target:reason||"Affecter "+name+" · "+Q.zones[focus];
      return '<button '+(locked?'disabled ':'')+'class="person r'+r+(busy?' busy':reason?' idle':' can')+'" data-agent="'+i+'" title="'+title+'" aria-label="'+name+', '+Q.roles[r]+', énergie '+s.energy[i]+' sur 3. '+title+'">'+
        face(i)+'<span class="who"><b>'+name+'</b><small>'+Q.roles[r]+'</small></span>'+
        '<span class="energy" aria-hidden="true">'+icon("bolt")+[1,2,3].map(n=>'<i class="'+(s.energy[i]>=n?'lit':'')+'"></i>').join("")+'</span>'+
        '<span class="assign">'+(busy?'× ':reason?'':'+ ')+target+'</span></button>';
    }).join("");
  }
  function jobs(f){
    const j=Q.task(s,focus),ok=Q.covered(s,focus),agent=s.orders.indexOf(focus);
    let list='<div class="line"><h2>À traiter</h2><strong>'+f.hits+' / '+s.jobs.length+' couvertes</strong></div>';
    for(const m of s.jobs){
      const on=focus===m.z,done=Q.covered(s,m.z),who=s.orders.indexOf(m.z);
      const event=Q.events[m.z*2+m.r][m.e];
      list+='<button class="ticket r'+m.r+(done?' done':'')+'" data-zone="'+m.z+'" aria-pressed="'+on+'">'+
        '<span class="badge">'+roleIcon(m.r)+Q.roles[m.r]+'</span><b>'+Q.zones[m.z]+'</b>'+
        '<span class="cost">'+(done?icon("check")+(who<0?"Renfort":Q.team[who]):icon("bolt")+Q.price(s,m))+'</span>'+
        '<span class="subject">'+event[0]+'</span>'+
        (on?'<span class="detail">'+event[1]+' '+(m.hard?"Mission renforcée. ":"")+(done?"":'Risque · −'+(m.hard?18:12)+' pts')+'</span>':"")+'</button>';
    }
    if(!j)list+='<div class="patrol"><b>'+Q.zones[focus]+' · Ronde</b><p>Une ronde rapporte 25 points et améliore la jauge de l’agent de 3. Elle consomme 1 énergie.</p></div>';
    if(agent>=0)list+='<button class="minor" data-remove="'+agent+'">Retirer '+Q.team[agent]+' de cette zone</button>';
    else if(j){
      const funded=s.coins>=(s.temps.length+1)*Q.relief(s);
      list+='<button class="minor" id="reserve" '+(!ok&&!funded?'disabled':'')+'>'+icon("people")+(ok?"Annuler le renfort":"Renfort "+Q.roles[j.r])+" · "+money(Q.relief(s))+'</button>';
    }
    if(s.jobs.length<=2)list+='<p class="tip">'+(f.hits===s.jobs.length?'Toutes les missions sont couvertes. Lancez une ronde ou laissez souffler votre équipe.':'Touchez une mission, puis un agent de la spécialité demandée. Les agents libres récupèrent au repos.')+'</p>';
    const upcoming=Q.incoming(s);
    list+='<div class="next"><b>'+icon("clock")+(upcoming.length?" Prochain tour · "+Q.hours[s.turn%6+1]:" Fin de nuit · 08 h 00")+'</b>'+
      (upcoming.length?'<div>'+Q.roles.map((role,r)=>'<span class="r'+r+'">'+roleIcon(r)+' '+upcoming.filter(j=>j.r===r).length+' '+role+'</span>').join("")+'</div>':
        '<p>'+(s.turn===17?'Dernier tour. Visez au moins 60 % dans chaque jauge.':'Les agents retrouveront toute leur énergie après la relève.')+'</p>')+'</div>';
    return list;
  }
  function shop(){
    return '<h2>Investissements</h2><p class="tip">Effets permanents dès ce tour. Les achats sont déduits immédiatement.</p>'+
      Q.upgrades.map(([name,desc,cost],i)=>'<button data-buy="'+i+'" class="purchase" '+(s.tools[i]||s.coins-s.temps.length*Q.relief(s)<cost?"disabled":"")+'><b>'+name+'</b><strong>'+(s.tools[i]?"Acquis":money(cost))+'</strong><span>'+desc+'</span></button>').join("");
  }
  function journal(){
    return '<h2>Journal de bord</h2><p class="tip">Record de campagne · '+record+' points</p>'+
      (s.log.map(l=>'<article><small>Nuit '+(1+Math.floor(l.turn/6))+' · '+Q.hours[l.turn%6]+'</small>'+
      (l.note?'<b>'+esc(l.note)+'</b>':'<b>'+l.hits+'/'+l.total+' missions · '+esc(delta(l.net))+' €</b>Incendie '+esc(delta(l.delta[0]))+' · Sûreté '+esc(delta(l.delta[1]))+
        (l.misses.length?'<p>Non couvert · '+esc(l.misses.join(", "))+'</p>':'')+
        (l.patrols.length?'<p>Rondes · '+esc(l.patrols.join(", "))+'</p>':''))+'</article>').join("")||
        '<article><b>Prise de service</b>Le Domaine Lumière vous confie trois nuits de surveillance. Terminez avec au moins 60 % dans chaque jauge et un budget positif ou nul.</article>');
  }
  function controls(f){
    if(s.finish||s.break)return '<button id="review" class="primary">Voir le bilan '+icon("right")+'</button>';
    const diff=f.health.map((v,r)=>v-s.health[r]);
    const impact=(v,unit)=>'<b class="'+(v<0?"loss":"gain")+'">'+delta(v)+unit+'</b>';
    return '<button class="preview" title="Détail des prévisions" id="budget"><span>Prévision '+icon("help")+'</span>'+icon("wallet")+impact(f.net," €")+icon("flame")+impact(diff[0],"")+icon("shield")+impact(diff[1],"")+'</button>'+
      '<button class="primary" id="advance">'+icon("play")+'Valider le tour <span>'+Q.hours[s.turn%6+1]+icon("right")+'</span></button>';
  }
  function draw(){
    const f=Q.forecast(s);
    status();board();crew();
    document.querySelectorAll("[data-tab]").forEach(b=>b.setAttribute("aria-pressed",b.dataset.tab===tab));
    $("console").innerHTML=tab==="jobs"?jobs(f):tab==="shop"?shop():journal();
    $("controls").innerHTML=controls(f);
    $("console").scrollTop=0;
    if(tab==="jobs"&&window.innerWidth>820){
      const active=$("console").querySelector('[aria-pressed="true"]');
      if(active&&active.getBoundingClientRect().bottom>$("console").getBoundingClientRect().bottom)
        $("console").scrollTop=active.offsetTop-8;
    }
    persist();
  }
  const modal=$("modal");
  function ask(title,body,ok,action,cancel="Annuler"){
    $("content").innerHTML='<div class="overline">QUART DE NUIT &nbsp; / &nbsp; SSIAP + APS</div><h2 id="dialog-title">'+esc(title)+'</h2>'+body+
      '<div class="buttons">'+(cancel?'<button id="cancel">'+cancel+'</button>':'')+'<button class="primary" id="ok">'+ok+'</button></div>';
    if(cancel)$("cancel").onclick=()=>modal.close();
    $("ok").onclick=()=>{modal.close();action?.();};
    modal.showModal();
    $("content").scrollTop=0;
  }
  function guide(){
    ask("Prise de service",'<p>Vous pilotez quatre agents sur cinq zones. Après <b>3 nuits de 6 tours</b>, gardez les deux jauges à <b>60 % ou plus</b> et un budget au moins nul. À 0 % ou à découvert, la partie s’arrête.</p>'+
      '<h3>01 &nbsp; Répartir les missions</h3><p>Touchez un lieu ou une mission, puis un agent libre. <b class="r0">SSIAP</b> couvre l’incendie, <b class="r1">APS</b> la sûreté. Touchez un agent affecté pour le libérer. Une zone sans alerte peut accueillir une ronde facultative.</p>'+
      '<h3>02 &nbsp; Prévoir les pauses</h3><p>Une mission coûte 1 ou 2 énergies. Au repos, un agent récupère 1 énergie, jusqu’à 3. L’équipe récupère entièrement entre deux nuits. Un renfort couvre une seule mission pour le tour.</p>'+
      '<h3>03 &nbsp; Gérer les comptes</h3><p>Coût fixe de 145 € par tour. Une mission rapporte 65 € et 100 points, une mission renforcée 85 € et 150 points. Chacune apporte +2 à sa jauge, ou −12 / −18 si elle reste sans agent. Une ronde vaut +3 et 25 points. Investissez dans Gestion pour améliorer ces conditions.</p>'+
      '<p>Le temps avance uniquement à la validation. Le journal conserve les résultats. La partie reprend dans ce navigateur si le stockage local est disponible.</p>',"Jouer",null,null);
  }
  function begin(){
    s=Q.create();tab="jobs";focus=s.jobs[0].z;draw();beep(540);
    window.scrollTo(0,0);
  }
  function summary(){
    const rounds=s.log.filter(l=>!l.note&&Math.floor(l.turn/6)===Q.night(s)-1);
    const total=rounds.reduce((n,r)=>n+r.total,0),hits=rounds.reduce((n,r)=>n+r.hits,0);
    const end=!!s.finish;
    const hint=s.coins<0?"Gardez une réserve pour les 145 € de frais fixes par tour.":
      Math.min(...s.health)<60?"Prévoyez des rondes "+(s.health[0]<=s.health[1]?"SSIAP":"APS")+" pour relever votre jauge la plus basse.":
      end?"Rejouez pour battre votre record avec une nouvelle répartition des missions.":"L’équipe récupère toute son énergie. Vos investissements, votre budget et vos jauges sont conservés.";
    ask(s.finish||"Fin de la nuit "+Q.night(s),
      '<p>Cette nuit, vous avez couvert <b>'+hits+' missions sur '+total+'</b>.</p>'+
      '<div class="recap"><b>'+s.points+' points</b><span>'+s.hits+'/'+s.total+' missions depuis le départ</span><span>Incendie '+s.health[0]+' % · Sûreté '+s.health[1]+' %</span><span>Budget restant · '+money(s.coins)+'</span>'+(end?'<span>Record · '+record+' points</span>':'')+'</div><p>'+hint+'</p>',
      end?"Rejouer":"Nuit "+(Q.night(s)+1),()=>{
        if(end)begin();else{Q.nextNight(s);tab="jobs";focus=s.jobs[0].z;draw();window.scrollTo(0,0);}
      },"Journal");
    $("cancel").onclick=()=>{modal.close();tab="log";draw();$("console").scrollIntoView({block:"nearest"});};
  }
  function advance(){
    const f=Q.advance(s);
    if(!f)return;
    beep(f.misses.length?240:760);
    if(s.finish)record=Math.max(record,s.points);
    tab=s.finish||s.break?"log":"jobs";focus=s.jobs[0].z;draw();
    if(s.finish||s.break)summary();
    else{
      toast(f.hits+"/"+(f.hits+f.misses.length)+" missions · "+delta(f.net)+" € · +"+f.points+" pts");
      if(window.innerWidth<=820)window.scrollTo(0,0);
    }
  }
  function validate(){
    const f=Q.forecast(s),loss=s.coins+f.net<0||f.health.includes(0);
    if(loss||f.misses.length){
      ask(loss?"Fin de partie prévue":"Mission"+(f.misses.length>1?"s":"")+" sans agent",
        (f.misses.length?'<p>'+f.misses.join(", ")+' · sans couverture.</p>':'')+
        '<p>Après ce tour, votre budget sera de <b>'+money(s.coins+f.net)+'</b>. Incendie '+f.health[0]+' % · Sûreté '+f.health[1]+' %.</p>'+
        (loss?'<p>Ces décisions mettent fin à la campagne.</p>':""),"Valider quand même",advance,"Revoir");
    }else advance();
  }
  function suggest(){
    focus=s.jobs.find(j=>!Q.covered(s,j.z))?.z??focus;
  }
  document.addEventListener("click",ev=>{
    const b=ev.target.closest("button");
    if(!b||b.disabled||b.closest("dialog"))return;
    if(b.id==="help")return guide();
    if(b.id==="restart")return ask("Nouvelle partie ?","<p>La partie en cours sera remplacée. Votre record sera conservé.</p>","Recommencer",begin);
    if(b.id==="sound"){sound=!sound;beep(600);status();persist();return;}
    if(b.id==="review")return summary();
    const d=b.dataset;
    if(d.tab){
      if((s.break||s.finish)&&d.tab!=="log"){summary();return;}
      tab=d.tab;draw();return;
    }
    if(s.break||s.finish){summary();return;}
    if(b.id==="budget"){
      const f=Q.forecast(s);
      return ask("Prévision du tour",
        '<div class="recap"><span>Budget actuel · '+money(s.coins)+'</span><span>Missions · +'+money(f.income)+'</span><span>Frais fixes · −145 €</span><span>Renforts · −'+money(f.fee-145)+'</span><b>Solde prévu · '+money(s.coins+f.net)+'</b></div>'+
        '<p>Incendie '+f.health[0]+' % · Sûreté '+f.health[1]+' % · +'+f.points+' points</p><p>Pour renouveler le contrat après trois nuits, terminez avec au moins 60 % dans chaque jauge et un budget au moins nul.</p>',"Retour au jeu",null,null);
    }
    if(b.id==="advance")return validate();
    if(d.buy!==undefined){
      const i=+d.buy,[name,desc,cost]=Q.upgrades[i];
      return ask(name,"<p>"+desc+"</p><p>"+money(cost)+" seront débités maintenant. Solde après achat, hors renforts · "+money(s.coins-cost)+".</p>","Acheter",()=>{
        if(Q.buy(s,i)){beep(790);draw();toast(name+" · acquis");}
      });
    }
    if(d.zone!==undefined){
      focus=+d.zone;tab="jobs";
    }else if(d.agent!==undefined||d.remove!==undefined){
      const i=Number(d.agent??d.remove),z=s.orders[i];
      if(z>=0){Q.assign(s,i,z);focus=z;}
      else if(!Q.assign(s,i,focus)){toast(Q.reason(s,i,focus));return;}
      else suggest();
      tab="jobs";
    }else if(b.id==="reserve"){
      if(Q.reserve(s,focus)&&Q.covered(s,focus))suggest();
    }else return;
    beep(500);draw();
    if(d.zone!==undefined&&window.innerWidth<=820&&!b.classList.contains("pin")){
      $("agents").scrollIntoView({block:"nearest"});
    }
    if(ev.detail===0){
      const selector=d.zone!==undefined?(b.classList.contains("pin")?"#pins":"#console")+' [data-zone="'+d.zone+'"]':
        d.agent!==undefined?'[data-agent="'+d.agent+'"]':"#advance";
      document.querySelector(selector)?.focus({preventScroll:true});
    }
  });
  draw();
  if(s.break||s.finish)summary();
  else if(resumed&&s.turn>0)toast("Partie reprise · Nuit "+Q.night(s));
})();