"use strict";
// Le plan et l'horloge utilisent la même chronologie que le journal du PC.
function supervision39(Q,get,draw,save,wall,agent,icon,thumbnail,picture,escape){
  const $=id=>document.getElementById(id);
  let speed=-1,open=false,selected=9,stamp=0,lastSave=0;
  try{
    const value=localStorage.getItem("quart.vitesse");
    if(value!==null&&[-1,0,1,60,600,3600].includes(+value))speed=+value;
  }catch{}
  const clock=v=>Q.clockAt(Math.floor(v))+":"+String(Math.floor(v*60)%60).padStart(2,"0");
  const status=s=>s.desk.transit!=null?s.desk.paused?"En pause":"En cours":s.desk.active?"Décision attendue":"Préparation";
  const current=s=>s.desk.active&&s.desk.transit==null&&!Q.nextCheckpoint(s)?Q.dossier(s):null;
  const zoneCode=i=>"ZD "+String(i+1).padStart(2,"0");
  const led=(style,label)=>'<b class="lamp39 '+style+'">'+label+'</b>';
  const ssiMode=(on,id="ssiDuty")=>'<label class="doubleDuty"><input type="checkbox" id="'+id+'" '+(on?"checked":"")+'><span><b>Centrale SSI</b><small>Simulation de détection incendie et de dérangement. Un scénario tous les trois services dès J1.</small></span></label>';
  function fireState(s,m,records){
    const events=records.filter(Q.isSSI),last=events.at(-1);
    const item=Q.isSSI(m)?m:last?Q.describe(last):null;
    if(!item)return {text:s.desk.ssi===false?"Désactivé":"Veille",style:""};
    const done=!Q.isSSI(m)&&last?.task==="closeSSI";
    if(done)return {text:"Veille rétablie",style:"",item};
    const text=Q.isSSI(m)?m.task==="ssi"?(m.fault?"Dérangement":"Alarme"):m.task==="closeSSI"?"Fin confirmée":m.title:
      last.task==="ssi"?"Vérification en cours":item.fire?"Secours en cours":"Suivi technique";
    return {item,text,style:item.fault||item.task==="closeSSI"||item.task==="checkSSI"&&!item.fire?"amber39":"alarm39"};
  }
  const C=centre45(Q),{position,destination}=C;
  let follow=null,feed=null,radio=[],lastMessage="",announceNext=false,day=-1;
  function command(s){
    if(!s.desk.active)return "";
    return '<div class="centre45"><div class="mast45"><strong>Centre de commandement</strong><small>J'+(s.day+1)+' · Site industriel</small></div>'+
      '<div class="tiles45"><button id="staff45" aria-expanded="false">'+icon("team")+'<span>Effectif<b id="count45"></b></span></button>'+
      '<button id="log45" aria-expanded="false">'+icon("radio")+'<span>Radio<b id="total45"></b></span></button>'+
      '<button id="wall45">'+icon("monitor")+'<span>Vidéo<b id="video45"></b></span></button></div>'+
      '<div id="crew45" hidden></div><div class="line45"><span id="last45"></span><button id="listen45" aria-label="Écouter le dernier message radio">'+icon("radio")+' Écouter</button></div>'+
      '<div id="radio45" hidden></div><button id="live45" hidden></button></div>';
  }
  function focusUnit(a){
    selected=a.area;
    selectArea(get());
  }
  const time45=at=>Q.clockAt(at)+(at>=1440?" · J+1":"");
  function paintCentre(s,now,announce){
    if(!$("count45"))return;
    const people=C.teams(s,records,now,current(s)),tracked=people.find(a=>a.i===follow);
    if(!tracked)follow=null;
    const free=people.filter(a=>a.kind==="Mobile").length;
    const nextStart=people.length?Infinity:Math.min(...Q.slots(s,s.day).filter(k=>s.plan[s.day][k]>=0).map(k=>{
      const delay=s.desk.sheets?.flatMap(h=>h.lines).find(r=>r.k===k)?.delay||0;
      return Q.shift(s,s.day,k).start*60+Math.max(0,delay);
    }).filter(t=>t>now));
    $("count45").textContent=Number.isFinite(nextStart)?"Dès "+Q.clockAt(nextStart):people.length+" en poste";
    $("staff45").title=free+" mobiles hors mission";
    const team='<div class="people45">'+people.map(a=>'<button data-track45="'+a.i+'" aria-pressed="'+(a.i===follow)+'"><b>'+a.code+' · '+agent(a.i)+'</b><small>'+Q.roles[a.role]+(a.reserve?" · Réserve":"")+' · '+a.kind+' jusqu’à '+time45(a.until)+'</small><span>'+(a.kind==="Contact perdu"?"Dernier point · ":a.point?"Secteur · ":"")+Q.site[a.area][0]+'</span></button>').join("")+'</div>';
    const html=people.length?'<p>'+free+' mobile(s) hors mission · Choisissez un agent pour le suivre sur le plan.</p>'+team:'<p>Aucun agent interne en poste à cette heure.'+(Number.isFinite(nextStart)?' Prochaine prise de poste à '+time45(nextStart)+'.':'')+'</p>';
    if($("crew45").last!==html){
      const active=document.activeElement?.dataset?.track45;
      $("crew45").innerHTML=html;$("crew45").last=html;
      if(active!=null)document.querySelector('[data-track45="'+active+'"]')?.focus({preventScroll:true});
    }
    if($("areaInfo39")){
      if(tracked&&selected!==tracked.area)focusUnit(tracked);
      const stationary=people.filter(a=>!a.point);
      for(const b of document.querySelectorAll("[data-area39]")){
        const n=stationary.filter(a=>a.area===+b.dataset.area39).length;
        b.querySelector(".occupants45").textContent=n||"";
        b.querySelector(".occupants45").hidden=!n;
      }
      const here=people.filter(a=>a.area===selected);
      $("zone45").innerHTML=here.map(a=>'<small>'+a.code+' · '+agent(a.i)+' · '+a.kind+(a.kind==="Contact perdu"?" (dernier point)":a.point?" (trajet simulé)":"")+'</small>').join("");
      if(tracked){
        const [x,y]=tracked.point||Q.sitePath(selected,selected)[0];
        $("track45").innerHTML='<circle cx="'+x+'" cy="'+y+'" r="31" stroke="#70ffce" fill="none" stroke-width="5"/>';
        const tracking='<b>'+tracked.code+' · '+agent(tracked.i)+'</b> · '+tracked.kind+' <button id="stop45">Arrêter le suivi</button>';
        if($("tracked45").innerHTML!==tracking)$("tracked45").innerHTML=tracking;
      }else{$("track45").innerHTML="";$("tracked45").innerHTML="";}
    }
    const lines=C.transmissions(s,records,current(s),now),last=lines.at(-1),key=last?.id||"";
    if(key!==lastMessage||!$("last45").textContent){
      radio=lines;
      $("total45").textContent=lines.length+" msg";
      $("last45").innerHTML=last?'<b>'+time45(last.at)+' · '+last.from+'</b> '+escape(last.text):"Canal en veille";
      $("listen45").hidden=!last;
      $("radio45").innerHTML='<div class="head45"><strong>Transmissions du quart</strong><button id="voice45">Réglages du son</button></div>'+
        (lines.length?lines.map((l,i)=>'<button data-msg45="'+i+'"><b>'+time45(l.at)+' · '+l.from+'</b><span>'+escape(l.text)+'</span>'+icon("radio")+'</button>').reverse().join(""):'<small>Aucune transmission reçue.</small>');
      if(announce&&last&&key!==lastMessage)window.QuartSon?.radio(last);
      lastMessage=key;
    }
    const live=$("live45");
    $("video45").textContent=feed?feed.f.tag:"16 vues";
    live.hidden=!feed;
    if(feed){
      const {x,f}=feed,{state,remaining,duration}=C.videoProgress(x,now);
      const stage=state==="report"?"field":C.frames(x).at(-1).task;
      const label={sent:"En route",alert:"À examiner",report:"Retour terrain",checking:"Contrôle",pending:"Relève à 08:05",closed:"Clôturé",unfinished:"Non clôturé"}[state];
      const left=Math.ceil(remaining),key=state+"-"+left;
      if(live.last!==key){
        const progress=remaining==null?"":'<progress aria-label="Temps restant" value="'+remaining+'" max="'+duration+'"></progress>';
        live.innerHTML=picture(Q.sceneFor({task:stage,sector:f.sector}))+'<span><b>'+f.tag+' · '+f.place+'</b><small>'+label+(remaining==null?"":" · "+left+" min avant retour")+'</small>'+progress+'</span>'+icon("right");
        live.last=key;
      }else if(remaining!=null)live.querySelector("progress").value=remaining;
    }
  }
  function moving(records,now){
    const dots=[],rows=[];
    for(const r of records){
      if(!r.duration||r.option===6||r.option===2||(!r.task&&(r.option===1||r.option===4)))continue;
      const m=Q.describe(r),elapsed=now-Q.serviceMinute(m.time);
      if(elapsed<0||elapsed>=r.duration)continue;
      const lost=C.lostContact(records,m,current(get()),now);
      const [x,y]=position(m,lost?10:elapsed),n=rows.length+1;
      dots.push('<g transform="translate('+x+' '+y+')"><circle r="20" fill="'+(lost?"#ff8b76":m.r?"#8dbdff":"#ffb276")+'" stroke="#06111e" stroke-width="5"/><text stroke="none" fill="#06111e" font-size="24" font-weight="800" text-anchor="middle" y="8">'+n+'</text></g>');
      const who=r.agent==null?(r.option===5?"Renfort de nuit":"Renfort"):agent(r.agent)+(r.cover!=null?" · poste tenu par "+agent(r.cover):r.partner==null?"":" et "+agent(r.partner));
      const points=m.task==="round"?m.points.filter((_,i)=>[10,25,35][i]<=elapsed):[];
      const label=lost?"Contact perdu · Dernier point connu · "+m.points[0]:m.task==="round"?(points.length?"Dernier point · "+points.at(-1):"Départ en ronde"):m.title;
      rows.push('<div><b>' +n+' · '+who+' · '+(m.r?"APS":"SSIAP")+'</b><small>'+label+' · fin à '+Q.clockAt(Q.serviceMinute(m.time)+r.duration)+'</small></div>');
    }
    return {dots:dots.join(""),rows:rows.join("")};
  }
  // Les boutons HTML restent utilisables au clavier et en mode tactile.
  function plan(state,active){
    const area=state.style?state.item.area:active?destination(active):-1;
    const pair=Q.isIncident(active)&&active.step===0?Q.incidentPair(get()):[];
    const blocks=Q.site.map(([name,cams],i)=>{
      const x=i%4,y=Math.floor(i/4),zone=Q.fireAreas.indexOf(i),alert=pair.find(x=>x.area===i);
      return '<button type="button" class="area39 '+(alert?(alert.urgent?"alarm39":"amber39"):i===area?(state.style||"mission39"):"")+'" data-area39="'+i+'" style="left:'+(x*24+4)+'%;top:'+(y*31.25+5)+'%" aria-pressed="'+(selected===i)+'"><small>'+(alert?(alert.urgent?"URGENT":"APPUI"):zone>=0?zoneCode(zone):i===9?"PC":"EXT")+'</small><b>'+name+'</b><span>'+(cams.length?cams.length+" cam.":"Poste")+'</span><i class="occupants45" hidden></i></button>';
    }).join("");
    const m=state.item;
    const evidence=state.style?'<div class="evidence39">'+thumbnail(m,m.title,"photo39")+'<div><small>'+m.time+' · '+m.place+'</small><b>'+m.title+'</b>'+
      (active&&Q.isSSI(active)&&(active.task!=="ssi"||get().desk.located)?'<button id="go39">Traiter au PC '+icon("right")+'</button>':"")+'</div></div>':"";
    return '<div class="board39"><div class="grounds39"><svg class="roads39" viewBox="0 0 800 640" aria-hidden="true">'+
      '<path d="M208 10V630M400 10V630M592 10V630M10 204H790M10 404H790M10 604H790"/><path d="M208 10V630M400 10V630M592 10V630M10 204H790M10 404H790M10 604H790"/>'+
      '</svg>'+blocks+'<svg class="paths39" viewBox="0 0 800 640" aria-hidden="true"><polyline id="line39" fill="none" stroke="#60f2d0" stroke-width="5" stroke-dasharray="9 6"/><g id="dots39"></g><g id="track45"></g></svg></div>'+
      '<div class="side39"><div id="tracked45"></div><div id="areaInfo39"></div>'+evidence+'<div id="patrol39"></div></div></div>';
  }
  function selectArea(s){
    const [name,cams]=Q.site[selected],route=Q.travel(selected),m=current(s);
    $("line39").setAttribute("points",route.path.join(" "));
    document.querySelectorAll("[data-area39]").forEach(b=>b.setAttribute("aria-pressed",+b.dataset.area39===selected));
    const alert=Q.isIncident(m)&&m.step===0?Q.incidentPair(s).find(x=>x.area===selected):null;
    const locate=m?.task==="ssi"&&!s.desk.located;
    $("areaInfo39").innerHTML='<b>'+name+'</b><span>'+(selected===9?"Origine des trajets":route.metres+' m · '+route.minutes+' min depuis le PC')+'</span>'+
      (alert?'<small>'+alert.title+' · '+(alert.r?"APS":"SSIAP")+'</small><button data-priority46="'+alert.slot+'">Traiter en premier</button>':"")+
      (locate?(m.area===selected?'<button class="primary" id="locate39">Confirmer '+zoneCode(m.zone)+'</button>':'<small class="gold">Sélectionnez '+zoneCode(m.zone)+' sur le plan.</small>'):"")+
      cams.map(i=>'<button data-cam39="'+i+'">'+icon("monitor")+' CAM '+String(i+1).padStart(2,"0")+'</button>').join("")+
      '<div id="zone45"></div><small>Positions simulées. Les points mobiles indiquent les trajets. Les pastilles comptent les agents sur place.</small>';
  }
  function render(){
    const s=get(),t=s.desk,now=Q.timeNow(s),m=current(s),run=t.transit!=null;
    if(state!==s||day!==s.day){open=false;follow=null;lastMessage="";day=s.day;selected=9;}
    const records=t.active?Q.outcome(s).records:[];
    const panel=fireState(s,m,records),hot=!!panel.style;
    const mustLocate=m?.task==="ssi"&&!t.located;
    const show=open||run||mustLocate;
    if(m?.task==="ssi"&&!t.located){selected=9;follow=null;}
    else if(hot)selected=panel.item.fire&&panel.item.task==="checkSSI"?10:panel.item.area;
    else if(m&&!open)selected=destination(m);
    const time='<div class="time39"><b id="clock39">'+clock(now)+'</b><small id="timeText39">'+status(s)+'</small></div>';
    const speeds='<select id="speed39" aria-label="Vitesse de simulation">'+[-1,0,1,60,600,3600].map(v=>'<option value="'+v+'" '+(v===speed?"selected":"")+'>'+(v===-1?"Auto":v===0?"Instantané":v===1?"Temps réel":"× "+v)+'</option>').join("")+'</select>';
    const bar='<div class="strip39">'+time+speeds+(run?'<button id="pause39">'+(s.desk.paused?"Reprendre":"Pause")+'</button><button id="skip39">Étape suivante '+icon("right")+'</button>':'<button id="map39" aria-expanded="'+show+'" '+(mustLocate?"disabled":"")+'>'+icon("map")+' Plan du site</button>')+'</div>';
    const msg=panel.item;
    const info=hot?'<div class="info39"><b>'+zoneCode(msg.zone)+' · '+msg.place+'</b> · '+msg.sensor+
      (msg.fire?'<p>Évacuation et alerte des secours simulées · accueil au portail sud.</p>':"")+
      (m?.task==="ssi"&&!t.located?'<p>Repérez la zone sur le plan pour prendre en compte le signal.</p>':"")+'</div>':"";
    return '<section class="panel console39">'+bar+command(s)+'<div class="ssi39"><strong>'+icon("fire")+' SSI · Simulation</strong>'+led(panel.style,panel.text)+'</div>'+info+
      (show?plan(panel,m):"")+'</section>';
  }
  let records=[],state=null;
  function paint(s,announce=false){
    const now=Q.timeNow(s);
    $("clock39").textContent=clock(now);
    $("timeText39").textContent=status(s)+(now>=1440?" · J+1":"");
    paintCentre(s,now,announce);
    if(!$("dots39"))return;
    const data=moving(records,now);
    $("dots39").innerHTML=data.dots;
    $("patrol39").innerHTML=data.rows||'<small>Aucun déplacement en cours.</small>';
  }
  function mount(){
    const s=get();
    state=s;
    if(!$("clock39"))return;
    stamp=performance.now();
    records=s.desk.active?Q.outcome(s).records:[];
    feed=s.desk.active?C.monitor(Q.videoWall(s),s.day):null;
    if($("areaInfo39"))selectArea(s);
    paint(s,announceNext);announceNext=false;
  }
  function showStep(){
    announceNext=true;
    const s=get(),now=Q.timeNow(s);
    const alarm=Q.tasks49(s).some(r=>!r.done&&r.due.day===s.day&&r.due.at===now);
    draw(null,alarm&&s.desk.paused?"review":true);
    if(alarm){
      document.querySelector(".console39").scrollIntoView({block:"start"});return;
    }
    const bar=document.querySelector(".bar461");
    if(bar&&!document.querySelector(".console39 .info39")&&!document.querySelector("dialog[open]")){
      bar.scrollIntoView({block:"start"});
    }else window.scrollTo(0,0);
  }
  function next(at){
    const s=get();delete s.desk.paused;
    if(Q.beginTransit(s,at)&&!speed)Q.skip49(s);
    showStep();
  }
  function finish(){
    Q.skip49(get());showStep();
  }
  document.addEventListener("change",ev=>{
    if(ev.target.id!=="speed39")return;
    speed=+ev.target.value;ev.target.blur();
    try{localStorage.setItem("quart.vitesse",speed)}catch{}
    stamp=performance.now();
    if(!speed&&get().desk.transit!=null)finish();
  });
  document.addEventListener("click",ev=>{
    const b=ev.target.closest(".console39 button");
    if(!b)return;
    const s=get(),data=b.dataset;
    if(data.area39!=null){follow=null;selected=+data.area39;selectArea(s);paint(s);return;}
    if(b.id==="wall45")return wall();
    if(b.id==="live45"&&feed)return wall(feed.f.sector);
    if(b.id==="voice45")return $("audioOpen").click();
    if(b.id==="listen45"||data.msg45!=null)return window.QuartSon?.radio(data.msg45!=null?radio[+data.msg45]:radio.at(-1),true);
    if(b.id==="log45"||b.id==="staff45"){
      const panel=$(b.id==="log45"?"radio45":"crew45");
      panel.hidden=!panel.hidden;b.setAttribute("aria-expanded",String(!panel.hidden));return;
    }
    if(b.id==="stop45"){follow=null;paint(s);return;}
    if(data.track45!=null){
      follow=+data.track45;
      if(!$("areaInfo39")){
        const sight=document.querySelector('input[name="sighting"]:checked')?.value;
        open=true;draw();
        if(sight!=null)document.querySelector('input[name="sighting"][value="'+sight+'"]').checked=true;
      }
      follow=+data.track45;paint(s);document.querySelector(".board39")?.scrollIntoView({block:"nearest"});return;
    }
    if(data.cam39!=null){wall(+data.cam39);return;}
    if(b.id==="map39"){
      const sight=document.querySelector('input[name="sighting"]:checked')?.value;
      open=!open;if(!open)follow=null;draw();
      if(sight!=null)document.querySelector('input[name="sighting"][value="'+sight+'"]').checked=true;
    }
    if(b.id==="locate39"&&Q.locate(s,selected)){
      open=false;draw();$("decision38")?.scrollIntoView({block:"start"});
    }
    if(b.id==="go39")$("decision38")?.scrollIntoView({block:"start"});
    if(b.id==="skip39")finish();
    if(b.id==="pause39"){if(!speed)return finish();s.desk.paused=!s.desk.paused;stamp=performance.now();b.textContent=s.desk.paused?"Reprendre":"Pause";paint(s);save();}
  });
  function automaticRate(s){
    const at=s.desk.transit;
    let rate=3600;
    for(const r of records){
      if(!r.duration||r.option===6||r.option===2)continue;
      const task=Q.describe(r);
      if(at>=Q.serviceMinute(task.time)+r.duration)continue;
      rate=Math.min(rate,task.task==="ssi"?60:600);
    }
    return rate;
  }
  setInterval(()=>{
    const s=get(),now=performance.now(),dt=(now-stamp)/1000;stamp=now;
    if(!s?.desk||s.desk.transit==null||!$("clock39")||s.desk.paused||document.hidden||document.querySelector("dialog[open]"))return;
    const rate=speed===-1?automaticRate(s):speed;
    if(!rate)return finish();
    if(Q.tick(s,Math.min(dt,.5),rate)||s.desk.paused){showStep();return;}
    paint(s,true);
    if(now-lastSave>3000){save();lastSave=now;}
  },200);
  addEventListener("pagehide",()=>{if($("clock39")&&get().desk.transit!=null)save()});
  document.addEventListener("visibilitychange",()=>{stamp=performance.now();});
  return {render,mount,next,ssiMode};
}
