"use strict";
(() => {
  const $=id=>document.getElementById(id);
  const el=(tag,text)=>{const node=document.createElement(tag);node.textContent=text;return node};
  let panel=new SSI.Panel(), paused=false, speed=1, sound=false, audio, previousFocus;
  let last=performance.now(), remainder=0, nextBeep=0, balanceUntil=0, testUntil=0, toast;
  const lamp=(id,on,flash=false)=>{
    const node=$(id);
    node.classList.toggle("on",!!on);
    node.classList.toggle("flash",flash);
    const state=flash?"clignotant":on?"allumé":"éteint";
    node.setAttribute("role","img");
    node.setAttribute("aria-label",node.title+" · "+state);
  };
  document.querySelectorAll(".bank i").forEach(i=>i.title=i.parentNode.textContent);
  SSI.functions.forEach(([code,floor,device,label],i)=>{
    const row=el("div","");
    row.className="matrix";
    const cell=el("div","");cell.className="zone";
    cell.append(el("b",code+" · "+floor),el("span",label));row.append(cell);
    ["Sécurité","Défaut","Attente"].forEach((name,j)=>{
      const light=el("i","");
      light.className="led "+["red","","green"][j];
      light.id="led"+i+j;
      light.title=code+" · "+name;
      row.append(light);
    });
    const key=el("button","Cde "+String(i+1).padStart(2,"0"));
    key.id="cmd"+i;
    key.setAttribute("aria-label","Commander "+code+" · "+device+" au "+floor);
    key.onclick=()=>action(()=>panel.command(i));
    row.append(key);$("rows").append(row);
  });
  const put=(id,text)=>{if($(id).textContent!==text) $(id).textContent=text};
  function renderRadio(){
    const p=panel;
    $("radio").hidden=p.reportState==="none"||p.ended;
    $("radio").classList.toggle("received",p.reportState==="received");
    $("ack").classList.toggle("ready",p.cleared && p.uga==="restricted");
    if($("radio").hidden)return;
    put("radioState",p.waiting?(paused?"En pause":"Radio dans "+p.radioIn+" s"):
      p.reportState==="received"?"Retour reçu · Lire":p.ack?"Processus acquitté":
      p.cleared && p.uga==="restricted"?"Enregistrée · Voir UGA":"Retour enregistré");
    if(!$("radioLive").hidden)put("radioLive",paused?"Horloge en pause · Fermez puis touchez Reprise.":
      "Vérification · Retour radio dans "+p.radioIn+" s");
  }
  function render(){
    const p=panel, e=p.events[p.page], now=performance.now();
    const status=p.ended?"FIN D’INCIDENT":p.fire?"ALARME FEU":p.fault?"DÉRANGEMENT":
      p.uga==="general"?"ÉVACUATION":p.maintenance?"MAINTENANCE":p.active?"COMMANDES":"VEILLE";
    const title="SSI · "+status;
    if(document.title!==title) document.title=title;
    put("exercise",SSI.exercises[p.id][0]);
    put("clock",SSI.time(p.t));
    renderRadio();
    $("trainer").classList.toggle("ready",p.reviewDue);
    put("trainer",p.reviewDue?"Formateur · Fin":"Formateur");
    $("reset").classList.toggle("ready",p.ended);
    put("pause",paused?"Reprise":"Pause");
    put("speed","×"+speed);
    put("audio",sound?"Son actif":"Son coupé");
    $("audio").setAttribute("aria-pressed",String(sound));
    $("audio").classList.toggle("active",sound);
    $("pause").classList.toggle("active",paused);
    $("speed").classList.toggle("active",speed>1);
    $("silence").classList.toggle("active",p.buzzer);
    $("console").classList.toggle("testing",now<testUntil);
    lamp("power",true);lamp("fire",p.fire);lamp("fault",p.fault);
    lamp("test",p.maintenance);lamp("off",p.maintenance);
    lamp("alarm",p.fire);lamp("evac",p.uga==="general");lamp("limited",false);
    lamp("ac",!p.mains);lamp("powerFault",p.mains);lamp("backup",p.mains);
    put("headline",e?e.kind+" · "+e.at:"ECS 01 / "+status);
    put("source",e?e.zone:p.active?"VOIR CMSI / UGA":"SYSTÈME EN VEILLE");
    put("place",e?e.place:"SITE ÉCOLE · A");
    put("counter",p.ended?"TOUCHEZ RÉARMER":p.reviewDue?"FIN · VOIR FORMATEUR":p.reportState==="received"?"RADIO · RETOUR REÇU":
      (e?(p.page+1)+"/"+p.events.length:"0 FEU · 0 DÉF.")+(p.buzzer?" · BIP":""));
    const phase={restricted:"T ",general:"AG ",idle:"VEILLE",acknowledged:"ACQUITTÉ",finished:"FIN AG"};
    put("timer",phase[p.uga]+(p.remaining?SSI.time(p.remaining):""));
    const bilan=now<balanceUntil;
    p.das.forEach(({state},i)=>{
      lamp("led"+i+"0",state==="safe",state==="moving"||state==="missing");
      lamp("led"+i+"1",state==="fault");
      lamp("led"+i+"2",bilan&&state==="idle");
      $("cmd"+i).classList.toggle("sent",["safe","moving","missing"].includes(state));
    });
    const zones=state=>p.das.map((d,i)=>d.state===state?SSI.functions[i][0]:"").filter(Boolean).join(" / ");
    put("feedback",bilan?"Bilan · "+p.das.filter(d=>d.state==="idle").length+" sur 4 en attente":
      zones("missing")?"Retour absent · "+zones("missing"):zones("fault")?"Liaison en défaut · "+zones("fault"):
      zones("moving")?"En mouvement · "+zones("moving"):zones("safe")?"Sécurité confirmée · "+zones("safe"):
      "Séc. sécurité · Déf. défaut · Att. attente");
    fitPanel();
  }
  function fitPanel(){
    const board=document.querySelector(".chassis");
    if(!document.body.classList.contains("fit")){
      board.style.transform="";board.style.marginBottom="";return;
    }
    const available=window.innerHeight-board.offsetTop-$("history").offsetHeight-24;
    const k=Math.max(.35,Math.min(1,available/board.offsetHeight));
    board.style.transform="scale("+k+")";
    board.style.marginBottom=(board.offsetHeight*(k-1))+"px";
  }
  function notify(message){
    clearTimeout(toast);
    put("notice",message);$("notice").hidden=false;
    toast=setTimeout(()=>$("notice").hidden=true,3200);
  }
  function action(fn){
    if(paused){notify("Exercice en pause. Touchez Reprise.");return}
    const readyBefore=panel.reviewDue;
    const result=fn();
    if(!readyBefore && panel.reviewDue){promptTrainer();return}
    render();
    if(result) notify(result);
  }
  function openSheet(title,live=true){
    $("radioLive").hidden=!(live&&panel.waiting);
    renderRadio();
    if($("cover").hidden) previousFocus=document.activeElement;
    $("notice").hidden=true;
    put("heading",title);
    $("details").textContent="";
    $("console").setAttribute("inert","");
    $("cover").hidden=false;
    $("close").focus();
    $("details").scrollTop=0;
  }
  function closeSheet(){
    $("cover").hidden=true;
    $("radioLive").hidden=true;
    $("console").removeAttribute("inert");
    if(previousFocus) previousFocus.focus({preventScroll:true});
    last=performance.now();
  }
  function item(label,detail,run){
    const button=el("button",label);
    if(detail)button.append(el("small",detail));
    button.onclick=run;
    $("details").append(button);
    return button;
  }
  function info(label,detail){
    const line=el("p","");
    line.append(el("b",label+"  "),document.createTextNode(detail));
    $("details").append(line);
  }
  function begin(id){
    panel=new SSI.Panel(id);
    paused=false;speed=1;remainder=testUntil=balanceUntil=nextBeep=0;
    closeSheet();render();
    window.scrollTo(0,0);
  }
  function scenarios(){
    openSheet("Scénarios",false);
    info("Nouvel exercice","Choisir un scénario redémarre la séance. La sélection suspend le chrono.");
    Object.entries(SSI.exercises).forEach(([id,[label,detail]])=>{
      const button=item(label,detail,()=>begin(id));
      button.id="ex-"+id;
      if(SSI.reports[id]) button.append(el("span","Radio à 00:15"));
    });
  }
  function radio(){
    if(panel.reportState==="none" || panel.ended)return;
    openSheet(panel.waiting?"Levée de doute":"Retour radio · 00:15",true);
    if(panel.waiting){
      info(SSI.exercises[panel.id][0],"L’agent vérifie la situation. Le compte rendu s’ouvrira à 00:15.");
      return;
    }
    info("Agent au PC",panel.report.place+". "+panel.report.message);
    const canAck=panel.uga==="restricted" && panel.report.negative===true;
    info("Exercice en pause",panel.uga==="restricted" && !canAck?
      "L’absence d’incendie n’est pas confirmée. L’acquittement du processus reste bloqué dans cet exercice.":canAck?
      "Après enregistrement, touchez Acquittement processus dans l’UGA pendant la temporisation.":
      panel.ack?"Processus déjà acquitté. Ouvrez Formateur pour terminer l’exercice.":
      "La diffusion générale a déjà été lancée. L’enregistrement ne l’interrompt pas.");
    if(panel.reportState==="received"){
      const save=item("Enregistrer la levée de doute",panel.report.outcome,()=>{
        if(!panel.recordReport()) return;
        closeSheet();render();
        if(canAck){
          $("ack").scrollIntoView({block:"center"});
          $("ack").focus({preventScroll:true});
        }
        notify(canAck?"Retour enregistré · "+(paused?"Touchez Reprise.":"Acquittement disponible dans l’UGA."):"Retour radio enregistré dans le journal.");
      });
      save.id="recordReport";
      save.focus({preventScroll:true});
    }else info("PC","Levée de doute enregistrée dans le journal.");
  }
  function promptTrainer(){
    speed=1;
    remainder=0;
    panel.note("Formateur · validation de fin d’incident disponible.");
    render();
    trainer();
  }
  function journal(){
    openSheet(panel.waiting?"Journal":"Journal · "+SSI.time(panel.t));
    if(panel.reviewDue) item("Ouvrir le formateur","La fin d’incident peut être validée.",trainer);
    else if(panel.ended) info("Fin validée","Fermez le journal puis touchez Réarmer.");
    else if(panel.completed && !panel.active) info("Séance terminée","Retour en veille générale.");
    else info("Séance en cours",panel.waiting?"Le retour radio s’affichera ici à 00:15.":"Les événements les plus récents apparaissent en premier. Horloge suspendue.");
    panel.log.slice().reverse().forEach(e=>info(e.at,e.text));
  }
  function trainer(){
    openSheet(panel.reviewDue?"Formateur · "+SSI.time(panel.t):"Formateur");
    if(panel.reviewDue){
      info(panel.uga==="finished"?"Diffusion terminée.":"Processus acquitté.",
        "Chrono suspendu. Validez la fin de l’incident simulé, puis touchez Réarmer sur le tableau.");
      if(panel.reportState==="received") info("Radio","Retour non enregistré. Vous pouvez encore le lire ci-dessous.");
      if(panel.das.some(d=>d.state==="missing")) info("Attention","Retour de position absent. Consultez le journal avant de valider.");
    }else{
      info(SSI.exercises[panel.id][0],SSI.exercises[panel.id][1]);
      info("Compte rendu",panel.ended?"Fin validée. Le réarmement simulé est autorisé.":
        panel.waiting?"Levée de doute en cours. Le retour radio s’ouvrira ici.":
        panel.reportState==="received"?"Retour radio reçu. Touchez Levée de doute pour l’enregistrer.":
        panel.das.some(d=>d.state==="moving")?"Commande en cours. Fermez cette fenêtre pour laisser avancer le chrono.":
        panel.cleared && panel.uga==="restricted"?"Levée de doute enregistrée. Acquittement disponible sur l’UGA.":
        panel.uga==="restricted"?"Aucune levée de doute négative. L’acquittement est verrouillé.":
        panel.uga==="general"?"Diffusion en cours. Il reste "+SSI.time(panel.remaining)+". Fermez cette fenêtre pour reprendre. Le formateur s’ouvrira automatiquement.":
        "Vérifiez le journal et les retours des dispositifs actionnés de sécurité (DAS).");
    }
    if(panel.reportState==="received" && !panel.ended)item("Lire le retour radio",null,radio);
    if(panel.canFinish)
      item("Valider la fin d’incident","Le formateur simule la levée des causes et la remise en état.",()=>{
        closeSheet();action(()=>panel.finish());
        if(panel.ended) $("reset").scrollIntoView({block:"center"});
      }).id="finish";
    item("Rejouer cet exercice","Repartir à 00:00 avec un nouveau journal.",()=>begin(panel.id));
    item("Nouvelle séance en veille","Abandonner l’exercice et son journal.",()=>begin("free"));
  }
  function details(){
    openSheet("Lecture du tableau");
    if(!panel.events.length) info("ECS","Aucun événement de détection.");
    panel.events.forEach((e,i)=>item(e.at+" · "+e.kind,e.zone+" · "+e.place,()=>{
      panel.page=i;closeSheet();render();
    }));
    info("UGA · ZA 01",({idle:"Veille générale",restricted:"Alarme restreinte",general:"Évacuation générale",finished:"Diffusion terminée",acknowledged:"Processus acquitté"})[panel.uga]);
    panel.das.forEach(({state},i)=>{
      const [code,floor,device]=SSI.functions[i];
      info(code+" · "+floor,device+" — "+({idle:"en attente",moving:"commande en cours",missing:"retour de sécurité absent",safe:"position de sécurité confirmée",fault:"liaison en défaut"})[state]);
    });
    info("Alimentation",panel.mains?"Défaut secteur, alimentation sur batterie.":"Secteur présent.");
  }
  function guide(){
    openSheet("Guide du SSI de catégorie A");
    info("Pour commencer","Choisissez Scénarios, puis Détection en réserve. Touchez l’écran vert pour lire les événements et les positions. Utilisez Vue pour afficher tout le tableau ou pincez pour agrandir.");
    info("Cadre","Site école fictif avec personnel qualifié. Les corrélations, durées et voyants sont propres à cette maquette. En situation réelle, appliquez les consignes du site et la notice du matériel. Aucune liaison réelle ni appel.");
    info("SDI · détection","L’équipement de contrôle et de signalisation (ECS) affiche les points et les zones. DAI désigne un détecteur automatique, DM un déclencheur manuel. ZDA et ZDM distinguent leurs zones. Arrêt signal sonore coupe seulement le bip du tableau.");
    info("UGA · gestion de l’alarme","Une alarme feu lance ici une alarme restreinte (T, 60 s). Le bouton rouge lance immédiatement la diffusion générale simulée (AG, 5 min) dans la zone ZA 01, les deux niveaux. La veille restreinte reste éteinte. Son actif ne reproduit que le bip local.");
    info("Levée de doute","Choisissez un scénario marqué Radio à 00:15. À la réception du message, enregistrez le retour. Le bandeau Levée de doute permet de le relire. Seul Vapeur en cuisine confirme l’absence de feu et autorise ensuite Acquittement processus dans l’UGA pendant T. Une diffusion en cours ne peut pas être interrompue.");
    info("CMSI · mise en sécurité","L’unité de commande manuelle centralisée (UCMC) pilote le compartimentage (ZC) et le désenfumage (ZF). Sur cette maquette, un DAI commande les deux fonctions de son niveau. Un DM sollicite seulement l’UGA.");
    info("US · unité de signalisation","Rouge clignotant, position de sécurité non confirmée. Rouge fixe, retour de sécurité reçu. Jaune fixe, défaut de liaison. Bilan affiche en vert les fonctions en attente sans défaut. Les essais de lampes durent 3 s.");
    info("Énergie","EAE et AES représentent les alimentations de la détection et de la mise en sécurité. La maquette regroupe leur signalisation. Essayez Coupure du secteur.");
    info("Fin d’exercice","Le bouton ×1 accélère le temps. Après la diffusion ou l’acquittement, Formateur s’ouvre dès que les commandes sont terminées. Validez la fin d’incident puis touchez Réarmer. Si vous avez fermé la fenêtre, touchez Formateur. Le journal reste disponible jusqu’à la prochaine séance. Le décompte radio continue dans les menus de lecture. Pause, la sélection d’un scénario et le passage en arrière-plan le suspendent.");
  }
  function beep(){
    if(!audio||audio.state!=="running")return;
    const tone=audio.createOscillator(),gain=audio.createGain();
    tone.frequency.value=panel.fire?870:490;
    gain.gain.value=.045;
    tone.connect(gain);gain.connect(audio.destination);
    gain.gain.exponentialRampToValueAtTime(.0001,audio.currentTime+.17);
    tone.start();tone.stop(audio.currentTime+.18);
  }
  $("audio").onclick=()=>{
    if(sound){sound=false;render();return}
    try{
      if(!audio)audio=new (window.AudioContext||window.webkitAudioContext)();
      audio.resume().then(()=>{sound=true;beep();render()}).catch(()=>notify("Son indisponible sur cet appareil."));
    }catch(_){notify("Son indisponible sur cet appareil.")}
  };
  $("speed").onclick=()=>{speed=speed===1?5:speed===5?10:1;render()};
  $("pause").onclick=()=>{paused=!paused;last=performance.now();render()};
  $("fit").onclick=()=>{
    const enabled=document.body.classList.toggle("fit");
    $("fit").classList.toggle("active",enabled);$("fit").setAttribute("aria-pressed",String(enabled));
    fitPanel();window.scrollTo(0,0);
  };
  $("radio").onclick=radio;
  $("scenarios").onclick=scenarios;$("guide").onclick=guide;
  $("display").onclick=details;$("history").onclick=journal;$("trainer").onclick=trainer;
  $("next").onclick=()=>{panel.next();render();if(panel.events.length<2)notify("Aucun autre événement.")};
  $("silence").onclick=()=>action(()=>panel.silence());
  $("general").onclick=()=>action(()=>panel.evacuate());
  $("ack").onclick=()=>{
    if(panel.reportState==="received"&&panel.uga==="restricted"){radio();return}
    action(()=>panel.acknowledge());
  };
  $("reset").onclick=()=>action(()=>panel.reset());
  $("lampTest").onclick=()=>{testUntil=performance.now()+3000;render();notify("Essai des voyants · 3 s")};
  $("balance").onclick=()=>{balanceUntil=performance.now()+5000;render()};
  $("close").onclick=closeSheet;
  $("cover").onclick=e=>{
    // A tap meant for the panel just as the report arrives must not dismiss it.
    if(e.target===$("cover") && !$("recordReport") && !$("finish"))closeSheet();
  };
  document.addEventListener("keydown",e=>{if(e.key==="Escape"&&!$("cover").hidden)closeSheet()});
  window.addEventListener("resize",fitPanel);
  let background=false;
  window.suspendPanel=hidden=>{background=hidden;last=performance.now()};
  document.addEventListener("visibilitychange",()=>{last=performance.now()});
  window.panelBack=()=>{if($("cover").hidden)return false;closeSheet();return true};
  function incomingRadio(){
    // Keep an on-page copy even if the native confirmation cannot be displayed.
    radio();
    if(navigator.userAgent.includes("CalepinSSI/17")){
      const message=panel.report.place+"\n\n"+panel.report.message+
        "\n\nExercice en pause. Enregistrer la levée de doute dans le journal ?";
      if(window.confirm(message)) $("recordReport").click();
      last=performance.now();
    }
  }
  function tick(){
    const now=performance.now(), elapsed=now-last;
    last=now;
    let changed=false;
    if(testUntil && now>=testUntil){testUntil=0;changed=true}
    if(balanceUntil && now>=balanceUntil){balanceUntil=0;changed=true}
    if(!background&&!document.hidden&&!paused&&($("cover").hidden||!$("radioLive").hidden)){
      remainder+=Math.min(elapsed,panel.waiting?15000:3000)*speed;
      const seconds=Math.floor(remainder/1000);
      if(seconds){
        // Stop exactly at the incoming call even if a fast tick spans 00:15.
        if(panel.waiting && seconds>=panel.radioIn){
          panel.advance(panel.radioIn);
          remainder=0;
          speed=1;
          render();incomingRadio();
          return;
        }
        // An accelerated tick can span the last second of diffusion or a moving DAS.
        const readyBefore=panel.reviewDue;
        for(let i=0;i<seconds;i++){
          panel.advance(1);
          if(!readyBefore && panel.reviewDue){promptTrainer();return}
        }
        remainder-=seconds*1000;changed=true;
      }
      if(panel.buzzer && sound && now>=nextBeep){beep();nextBeep=now+(panel.fire?1250:2600)}
    }
    if(changed) render();
  }
  render();
  if(innerHeight>=575 && $("history").getBoundingClientRect().bottom>innerHeight) $("fit").click();
  setInterval(tick,120);
})();
