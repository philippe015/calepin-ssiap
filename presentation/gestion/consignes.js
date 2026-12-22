"use strict";
// Carnet de consignes du PC. Les heures sont celles de la simulation.
function consignes49(Q,get,show,save,toast,icon,esc,downloadCSV,safeCSV,formatDate,agent,wall){
  const $=id=>document.getElementById(id);
  const end=1785;
  const date=({day,at})=>formatDate(day+Number(at>=1440),{day:"2-digit",month:"2-digit"})+" · "+Q.clockAt(at);
  const now=()=>get().finish?end:Math.floor(Q.timeNow(get()));
  const plural=n=>n>1?"consignes":"consigne";
  const pending=()=>Q.tasks49(get()).filter(r=>!r.done);
  const clockRow=()=>({day:get().day,at:now()});
  const dayLabel=(day)=>"J"+(day+1);
  function bar(){
    const list=pending(),r=list[0],urgent=list.filter(t=>t.late).length;
    const label=urgent?urgent+" à traiter":r?list.length+" à suivre":"";
    const title=urgent&&get().desk.paused?"Rappel du PC":"Consignes du PC";
    const line=r?`<small><b>${date(r.due)} · ${esc(r.place)}</b> · ${esc(r.text)}</small>`:"";
    return `<div id="pcTasks49" aria-live="polite" class="tasks49 ${urgent?"due49":""}">
      <button type="button" class="read49" data-open49 aria-haspopup="dialog">
        ${icon("bell")}<span><strong>${title}</strong> ${label?`<em>${label}</em>`:""}${line}</span>
      </button>
      <button type="button" data-open49="new" aria-haspopup="dialog" aria-label="Ajouter une consigne">${icon("add")} Ajouter</button>
    </div>`;
  }
  function link(){
    const list=pending();
    return `<button class="link49" data-open49 aria-haspopup="dialog">${icon("bell")} Consignes du PC · ${list.length} à suivre ${icon("right")}</button>`;
  }
  function report(day){
    const tasks=Q.tasks49(get(),day);
    if(!tasks.length)return "";
    return '<div class="report49"><h3>Consignes du PC</h3>'+tasks.map(r=>{
      const state=r.done?"Traitée le "+date(r.done):get().finish&&day===get().day?"Ouverte en fin de campagne":"Transmise à la relève";
      return `<p><b>${esc(r.place)} · ${date(r.due)}</b><br>${esc(r.text)}<br>${state}${r.done?.note?" · "+esc(r.done.note):""}</p>`;
    }).join("")+'</div>';
  }
  function recap(){
    const n=pending().length;
    return n?`<button class="link49" data-open49>${icon("bell")} ${n} ${plural(n)} ${n===1?"ouverte":"ouvertes"} · ${get().day===Q.lastDay(get())?"Fin de campagne":"Voir avant la relève"}</button>`:"";
  }
  function refresh(msg){
    const ok=save();
    // Laisser en place les choix, observations vidéo et brouillons du joueur.
    if($("pcTasks49"))$("pcTasks49").outerHTML=bar();
    if($("recap49"))$("recap49").innerHTML=recap();
    if($("history49"))$("history49").innerHTML=link();
    $("modal").close();
    toast(ok?msg+(get().desk.paused?" · Horloge en pause":""):"Sauvegarde locale indisponible");
  }
  function cameras(place,feeds){
    const area=Q.site.find(([name])=>name===place);
    const list=area?area[1].map(i=>feeds[i]):feeds.filter(f=>f.place===place);
    if(!list.length)return "";
    return '<div class="cams49">'+list.map(f=>'<button data-watch49="'+f.sector+'" title="'+esc(f.place)+'">'+icon("monitor")+f.tag+' · '+esc(f.place)+'</button>').join("")+'</div>';
  }
  function card(r,feeds){
    const s=get(),closed=r.done,at=now();
    const status=closed?"Traitée":r.late?"À traiter":"À venir";
    const actions=closed||s.finish?"":`<div class="act49">
        <button data-done49="${r.id}">${icon("check")} Traiter</button>
        ${r.late&&at<end&&s.tasks49[r.id].delays.length<100?`<button data-defer49="${r.id}">Reporter à ${Q.clockAt(Math.min(at+15,end))}</button>`:""}
      </div>`;
    return `<article class="entry49 ${closed?"closed49":r.late?"late49":""}">
      <div><b>${date(r.due)} · ${esc(r.place)}</b><strong>${status}</strong></div>
      <p>${esc(r.text)}</p><small>${s.day>r.day&&!closed?"Reçue de la relève · ":""}Créée le ${date(r)} · ${dayLabel(r.day)}</small>
      ${closed?"":cameras(r.place,feeds)}
      ${closed?`<p>${icon("check")} ${date(closed)} ${esc(closed.note)}</p>`:""}${actions}
    </article>`;
  }
  function exportRows(){
    const s=get(),rows=[["Vacation","Créée le","Secteur","Consigne","Rappel initial","Reports demandés le","Dernière échéance","État","Traitée le","Compte rendu"]];
    for(const r of s.tasks49||[]){
      const initial={day:r.day,at:r.due},due=Q.deadline49(r,s.day);
      rows.push([dayLabel(r.day),date(r),safeCSV(r.place),safeCSV(r.text),date(initial),r.delays.map(date).join(" / "),date(due),
        r.done?"Traitée":"Ouverte",r.done?date(r.done):"",safeCSV(r.done?.note||"")]);
    }
    downloadCSV("Consignes-PC-"+s.month+".csv",rows);
  }
  function book(){
    const s=get(),rows=pending(),feeds=Q.videoWall(s),done=(s.tasks49||[]).map((r,id)=>({...r,id,due:Q.deadline49(r,s.day)})).filter(r=>r.done)
      .sort((a,b)=>b.done.day-a.done.day||b.done.at-a.done.at||b.id-a.id);
    const head=`<div class="head49"><b>${s.finish?"Fin de campagne":dayLabel(s.day)+" · "+date(clockRow())}</b>
      ${s.finish?"":'<button class="primary" id="new49">'+icon("add")+' Ajouter</button>'}</div>`;
    const help=s.finish?"Le registre est conservé avec le bilan du mois.":"Un rappel suspend l’horloge du jeu. Les consignes ouvertes restent visibles à la relève suivante de cette campagne.";
    show("Consignes du PC",`<section class="book49">${head}
      <p>${help}</p>
      ${rows.length?rows.map(r=>card(r,feeds)).join(""):'<div class="empty49">Aucune consigne en attente.</div>'}
      ${done.length?`<details><summary>Consignes traitées · ${done.length}</summary>${done.map(r=>card(r,feeds)).join("")}</details>`:""}
      ${s.tasks49?.length?'<button id="export49">'+icon("download")+' Exporter le registre CSV</button>':""}
      </section>`);
    for(const b of document.querySelectorAll("[data-watch49]"))b.onclick=()=>wall(+b.dataset.watch49,book);
    if($("new49"))$("new49").onclick=()=>editor();
    if($("export49"))$("export49").onclick=exportRows;
    for(const b of document.querySelectorAll("[data-done49]"))b.onclick=()=>resolve(+b.dataset.done49);
    for(const b of document.querySelectorAll("[data-defer49]"))b.onclick=()=>{
      if(Q.deferTask49(s,+b.dataset.defer49))refresh("Rappel reporté à "+Q.clockAt(Math.min(now()+15,end)));
    };
  }
  function resolve(id){
    const r=get().tasks49[id];
    show("Traiter la consigne",`<div class="book49">
      <b class="gold">${esc(r.place)} · ${date(clockRow())}</b><p>${esc(r.text)}</p>
      <label>Compte rendu facultatif<textarea id="result49" rows="3" maxlength="200" placeholder="Résultat du contrôle, retour radio…"></textarea></label>
      <small>Ce compte rendu est ajouté au registre. Les interventions du jeu restent à traiter séparément.</small>
      </div>`,"Marquer comme traitée",()=>{
        if(Q.finishTask49(get(),id,$("result49").value))refresh("Consigne traitée");
      });
  }
  function editor(){
    const s=get(),start=now();
    if(s.tasks49?.length>=500)return show("Registre complet","<p>Les 500 consignes de cette campagne sont conservées dans le registre. Vous pouvez les consulter et les exporter.</p>");
    const m=s.desk.active&&s.desk.transit==null&&!Q.nextCheckpoint(s)?Q.dossier(s):null;
    const places=[...new Set([m?.place||"PC sécurité",...Q.site.map(([name])=>name)])];
    const presets=[[15,"+15 min"],[30,"+30 min"],[60,"+1 h"]].filter(([delay])=>start+delay<end);
    presets.push([end-start,"Relève"]);
    const ideas=["Demander un retour radio","Contrôler la fermeture de l’accès","Revoir les images de la caméra"];
    show("Ajouter une consigne",`<div class="book49">
      <p class="now49">${icon("bell")} ${dayLabel(s.day)} · ${date(clockRow())} · Heure du jeu</p>
      <label>Secteur<select id="place49">${places.map(n=>`<option>${esc(n)}</option>`).join("")}</select></label>
      <label>Consigne<textarea id="text49" rows="3" maxlength="200" placeholder="Ex. Vérifier la fermeture du portail sud"></textarea></label>
      <div class="ideas49">${ideas.map((n,i)=>`<button data-idea49="${i}">${n}</button>`).join("")}</div>
      <label class="at49">Heure du rappel<input type="time" id="at49" required step="60" value="${Q.clockAt(start+presets[0][0])}"></label>
      <div class="preset49">${presets.map(([n,v])=>`<button data-delay49="${n}">${v}</button>`).join("")}</div>
      <p id="when49" role="status"></p><small>Un rappel ne mobilise aucun agent. Les consignes ouvertes passent à la relève dans cette campagne.</small>
      </div>`,"Enregistrer",()=>{
        if(Q.addTask49(s,$("place49").value,$("text49").value,due()))refresh("Consigne enregistrée · "+date({day:s.day,at:due()}));
        else toast("Consigne déjà inscrite ou registre complet.");
      });
    const field=$("at49"),text=$("text49");
    function due(){
      if(!/^\d\d:\d\d$/.test(field.value))return NaN;
      const [h,m]=field.value.split(":").map(Number),t=h*60+m;
      return t<start||t===start&&t+1440<=end?t+1440:t;
    }
    function update(){
      const at=due(),ok=Number.isInteger(at)&&at>=start&&at<=end;
      const exists=s.tasks49?.some(r=>!r.done&&r.place===$("place49").value&&r.text===text.value.trim()&&r.day===s.day&&r.due===at);
      $("ok").disabled=!ok||!text.value.trim()||!!exists;
      $("when49").className=ok&&!exists?"green":"gold";
      if(exists){$("when49").textContent="Cette consigne est déjà inscrite pour cette heure.";return;}
      $("when49").textContent=ok?"Rappel le "+date({day:s.day,at})+(at>=1440?" · lendemain":""):"Choisissez une heure avant la relève de 05 h 45 ou à la relève.";
      for(const b of document.querySelectorAll("[data-delay49]"))b.setAttribute("aria-pressed",at===start+Number(b.dataset.delay49));
    }
    for(const b of document.querySelectorAll("[data-idea49]"))b.onclick=()=>{text.value=ideas[+b.dataset.idea49];text.focus();update();};
    for(const b of document.querySelectorAll("[data-delay49]"))b.onclick=()=>{field.value=Q.clockAt(start+Number(b.dataset.delay49));update();};
    $("place49").onchange=field.oninput=text.oninput=update;update();
  }
  // Le suivi proposé pendant une décision est facultatif et indépendant du coût.
  const dueFor=m=>Math.min(end,Q.serviceMinute(m.time)+15);
  function follow(m){
    if(get().tasks49?.length>=500)return "";
    const at=dueFor(m);
    return `<label class="follow49"><input type="checkbox" id="follow49"><span>${icon("bell")} Me rappeler à ${Q.clockAt(at)}${at>=1440&&Q.serviceMinute(m.time)<1440?" le lendemain":""}<small>Ajouter le suivi de cet événement aux consignes du PC.</small></span></label>`;
  }
  function attach(game,m,selection){
    const team=[selection.agent,selection.partner].filter(i=>i!=null).map(agent);
    const text=(team.length?"Demander un retour à "+team.join(" et "):"Faire le point au PC")+" · "+m.title;
    return Q.addTask49(game,m.place||"PC sécurité",text.slice(0,200),dueFor(m));
  }
  return {bar,link,book,editor,report,recap,follow,attach};
}
