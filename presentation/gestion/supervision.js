"use strict";
// Le plan et l'horloge utilisent la même chronologie que le journal du PC.
function supervision39(Q,get,draw,save,wall,agent,icon,thumbnail){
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
  // Répartition graphique des trois points de chaque circuit.
  const routes=[[5,6,3],[11,2,1],[1,1,3],[5,8,9],[5,5,5],[6,1,0],[0,0,3],[10,9,5]];
  function destination(m){
    if(Q.isSSI(m))return m.fire&&m.task==="checkSSI"?10:m.area;
    if(Q.video(m))return Q.site.findIndex(x=>x[1].includes(m.sector));
    if(Q.access(m))return 10;
    if(m.route!=null)return routes[m.route][1];
    const text=m.place.toLowerCase();
    const area=Q.site.findIndex(([label])=>text.includes(label.toLowerCase()));
    return area>=0?area:
      /quai|logistique/.test(text)?2:/atelier|production|essais/.test(text)?6:/accueil|bureau|administr|réunion/.test(text)?5:
      /portail|entrée|garde/.test(text)?10:/réserve|stock|galerie|magasin/.test(text)?1:/travaux/.test(text)?0:/technique/.test(text)?3:9;
  }
  function position(m,elapsed){
    if(m.task==="round"){
      const stops=[9,...routes[m.route],9],times=[0,10,25,35,45],i=times.findIndex(x=>x>elapsed);
      return Q.along(Q.sitePath(stops[i-1],stops[i]),(elapsed-times[i-1])/(times[i]-times[i-1]));
    }
    const travel=Q.travel(destination(m));
    return Q.along(travel.path,elapsed/Math.min(m.duration||travel.minutes,travel.minutes));
  }
  function moving(records,now){
    const dots=[],rows=[];
    for(const r of records){
      if(!r.duration||r.option===6||r.option===2||(!r.task&&(r.option===1||r.option===4)))continue;
      const m=Q.describe(r),elapsed=now-Q.serviceMinute(m.time);
      if(elapsed<0||elapsed>=r.duration)continue;
      const [x,y]=position(m,elapsed),n=rows.length+1;
      dots.push('<g transform="translate('+x+' '+y+')"><circle r="20" fill="'+(m.r?"#8dbdff":"#ffb276")+'" stroke="#06111e" stroke-width="5"/><text stroke="none" fill="#06111e" font-size="24" font-weight="800" text-anchor="middle" y="8">'+n+'</text></g>');
      const who=r.agent==null?(r.option===5?"Renfort de nuit":"Renfort"):agent(r.agent)+(r.cover!=null?" · poste tenu par "+agent(r.cover):r.partner==null?"":" et "+agent(r.partner));
      const points=m.task==="round"?m.points.filter((_,i)=>[10,25,35][i]<=elapsed):[];
      const label=m.task==="round"?(points.length?"Dernier point · "+points.at(-1):"Départ en ronde"):m.title;
      rows.push('<div><b>' +n+' · '+who+' · '+(m.r?"APS":"SSIAP")+'</b><small>'+label+' · fin à '+Q.clockAt(Q.serviceMinute(m.time)+r.duration)+'</small></div>');
    }
    return {dots:dots.join(""),rows:rows.join("")};
  }
  // Les boutons HTML restent utilisables au clavier et en mode tactile.
  function plan(state,active){
    const area=state.style?state.item.area:active?destination(active):-1;
    const blocks=Q.site.map(([name,cams],i)=>{
      const x=i%4,y=Math.floor(i/4),zone=Q.fireAreas.indexOf(i);
      return '<button type="button" class="area39 '+(i===area?(state.style||"mission39"):"")+'" data-area39="'+i+'" style="left:'+(x*24+4)+'%;top:'+(y*31.25+5)+'%" aria-pressed="'+(selected===i)+'"><small>'+(zone>=0?zoneCode(zone):i===9?"PC":"EXT")+'</small><b>'+name+'</b><span>'+(cams.length?cams.length+" cam.":"Poste")+'</span></button>';
    }).join("");
    const m=state.item;
    const evidence=state.style?'<div class="evidence39">'+thumbnail(m,m.title,"photo39")+'<div><small>'+m.time+' · '+m.place+'</small><b>'+m.title+'</b>'+
      (active&&Q.isSSI(active)&&(active.task!=="ssi"||get().desk.located)?'<button id="go39">Traiter au PC '+icon("right")+'</button>':"")+'</div></div>':"";
    return '<div class="board39"><div class="grounds39"><svg class="roads39" viewBox="0 0 800 640" aria-hidden="true">'+
      '<path d="M208 10V630M400 10V630M592 10V630M10 204H790M10 404H790M10 604H790"/><path d="M208 10V630M400 10V630M592 10V630M10 204H790M10 404H790M10 604H790"/>'+
      '</svg>'+blocks+'<svg class="paths39" viewBox="0 0 800 640" aria-hidden="true"><polyline id="line39" fill="none" stroke="#60f2d0" stroke-width="5" stroke-dasharray="9 6"/><g id="dots39"></g></svg></div>'+
      '<div class="side39"><div id="areaInfo39"></div>'+evidence+'<div id="patrol39"></div></div></div>';
  }
  function selectArea(s){
    const [name,cams]=Q.site[selected],route=Q.travel(selected),m=current(s);
    $("line39").setAttribute("points",route.path.join(" "));
    document.querySelectorAll("[data-area39]").forEach(b=>b.setAttribute("aria-pressed",+b.dataset.area39===selected));
    const locate=m?.task==="ssi"&&!s.desk.located;
    $("areaInfo39").innerHTML='<b>'+name+'</b><span>'+(selected===9?"Origine des trajets":route.metres+' m · '+route.minutes+' min depuis le PC')+'</span>'+
      (locate?(m.area===selected?'<button class="primary" id="locate39">Confirmer '+zoneCode(m.zone)+'</button>':'<small class="gold">Sélectionnez '+zoneCode(m.zone)+' sur le plan.</small>'):"")+
      cams.map(i=>'<button data-cam39="'+i+'">'+icon("monitor")+' CAM '+String(i+1).padStart(2,"0")+'</button>').join("")+
      '<small>Estimation incluant 2 min de préparation. Positions simulées.</small>';
  }
  function render(){
    const s=get(),t=s.desk,now=Q.timeNow(s),m=current(s),run=t.transit!=null;
    const records=t.active?Q.outcome(s).records:[];
    const panel=fireState(s,m,records),hot=!!panel.style;
    const mustLocate=m?.task==="ssi"&&!t.located;
    const show=open||run||mustLocate;
    if(m?.task==="ssi"&&!t.located)selected=9;
    else if(hot)selected=panel.item.fire&&panel.item.task==="checkSSI"?10:panel.item.area;
    else if(m&&!open)selected=destination(m);
    const time='<div class="time39"><b id="clock39">'+clock(now)+'</b><small id="timeText39">'+status(s)+'</small></div>';
    const speeds='<select id="speed39" aria-label="Vitesse de simulation">'+[-1,0,1,60,600,3600].map(v=>'<option value="'+v+'" '+(v===speed?"selected":"")+'>'+(v===-1?"Auto":v===0?"Instantané":v===1?"Temps réel":"× "+v)+'</option>').join("")+'</select>';
    const bar='<div class="strip39">'+time+speeds+(run?'<button id="pause39">'+(s.desk.paused?"Reprendre":"Pause")+'</button><button id="skip39">Étape suivante '+icon("right")+'</button>':'<button id="map39" aria-expanded="'+show+'" '+(mustLocate?"disabled":"")+'>'+icon("map")+' Plan du site</button>')+'</div>';
    const msg=panel.item;
    const info=hot?'<div class="info39"><b>'+zoneCode(msg.zone)+' · '+msg.place+'</b> · '+msg.sensor+
      (msg.fire?'<p>Évacuation et alerte des secours simulées · accueil au portail sud.</p>':"")+
      (m?.task==="ssi"&&!t.located?'<p>Repérez la zone sur le plan pour prendre en compte le signal.</p>':"")+'</div>':"";
    return '<section class="panel console39">'+bar+'<div class="ssi39"><strong>'+icon("fire")+' SSI · Simulation</strong>'+led(panel.style,panel.text)+'</div>'+info+
      (show?plan(panel,m):"")+'</section>';
  }
  let records=[],state=null;
  function paint(s){
    const now=Q.timeNow(s);
    $("clock39").textContent=clock(now);
    $("timeText39").textContent=status(s)+(now>=1440?" · J+1":"");
    if(!$("dots39"))return;
    const data=moving(records,now);
    $("dots39").innerHTML=data.dots;
    $("patrol39").innerHTML=data.rows||'<small>Aucun déplacement en cours.</small>';
  }
  function mount(){
    const s=get();
    if(state!==s){state=s;open=false;}
    if(!$("clock39"))return;
    stamp=performance.now();
    records=s.desk.active?Q.outcome(s).records:[];
    if($("areaInfo39"))selectArea(s);
    paint(s);
  }
  function next(at){
    const s=get();delete s.desk.paused;
    if(speed)Q.beginTransit(s,at);
    draw(null,true);window.scrollTo(0,0);
  }
  function finish(){
    delete get().desk.transit;delete get().desk.paused;draw(null,true);window.scrollTo(0,0);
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
    if(data.area39!=null){selected=+data.area39;selectArea(s);return;}
    if(data.cam39!=null){wall(+data.cam39);return;}
    if(b.id==="map39"){
      const sight=document.querySelector('input[name="sighting"]:checked')?.value;
      open=!open;draw();
      if(sight!=null)document.querySelector('input[name="sighting"][value="'+sight+'"]').checked=true;
    }
    if(b.id==="locate39"&&Q.locate(s,selected)){
      open=false;draw();$("decision38")?.scrollIntoView({block:"start"});
    }
    if(b.id==="go39")$("decision38")?.scrollIntoView({block:"start"});
    if(b.id==="skip39")finish();
    if(b.id==="pause39"){s.desk.paused=!s.desk.paused;stamp=performance.now();b.textContent=s.desk.paused?"Reprendre":"Pause";paint(s);save();}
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
    if(!rate||Q.tick(s,Math.min(dt,.5),rate)){finish();return;}
    paint(s);
    if(now-lastSave>3000){save();lastSave=now;}
  },200);
  addEventListener("pagehide",()=>{if($("clock39")&&get().desk.transit!=null)save()});
  document.addEventListener("visibilitychange",()=>{stamp=performance.now();});
  return {render,mount,next,ssiMode};
}
