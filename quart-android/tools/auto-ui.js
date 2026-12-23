  // Mode automatique du jeu Android. Sans action arrière-plan ni reprise silencieuse.
  let autoRunning=false,autoCount=0,autoText="Prêt · les dépenses et situations délicates restent manuelles.";
  function autoBar(){
    const bar=$("autoQuartBar"),btn=$("autoQuartToggle");
    if(!bar||!btn)return;
    bar.hidden=setup||tab!=="desk"||!!s.finish;
    btn.disabled=bar.hidden;
    btn.setAttribute("aria-pressed",String(autoRunning));
    btn.textContent=autoRunning?"⏸ Reprendre la main":"▶ Mode automatique";
    $("autoQuartStatus").textContent=(autoRunning?"Actif · ":"")+autoText+(autoCount?" · "+autoCount+" étapes":"");
  }
  function autoStop(reason){
    autoRunning=false;autoText=reason;autoBar();
  }
  function autoTick(){
    if(!autoRunning)return;
    if(document.hidden||setup||tab!=="desk"||s.finish||document.querySelector("dialog[open]"))return autoStop("En pause · reprise manuelle.");
    const result=AutoQuart.preview(Q,s);
    if(!result.game)return autoStop(result.reason);
    s=result.game;d=s.day;autoCount++;autoText=result.label;
    if(result.kind==="close"){
      tab="history";undo=null;autoStop(result.label);draw(null,"end");window.scrollTo(0,0);return;
    }
    if(result.kind==="clock"){
      draw(null,true);
      if(s.desk.paused)autoStop("Rappel atteint · reprise manuelle.");
      return;
    }
    supervision.next(result.at);
    autoBar();
  }
  $("autoQuartToggle").addEventListener("click",()=>{
    if(autoRunning)return autoStop("Mode manuel.");
    if(setup||tab!=="desk"||s.finish)return;
    autoRunning=true;autoCount=0;autoText="Simulation en cours.";autoBar();
  });
  document.addEventListener("pointerdown",ev=>{
    if(autoRunning&&!ev.target.closest("#autoQuartToggle"))autoStop("Mode manuel · intervention du joueur.");
  },true);
  document.addEventListener("visibilitychange",()=>{if(document.hidden&&autoRunning)autoStop("En pause · application en arrière-plan.");});
  window.QuartAutoPause=()=>{if(autoRunning)autoStop("En pause · reprise manuelle.");};
  addEventListener("pagehide",()=>{autoRunning=false;});
  setInterval(autoTick,1500);
