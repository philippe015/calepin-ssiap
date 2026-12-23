"use strict";
// Simulation du jeu : ne commande que les actions courantes gratuites,
// via le moteur existant. Aucune décision réelle ou dépense automatique.
const AutoQuart=(()=>{
  const stop=reason=>({kind:"stop",reason}),ok=(kind,label,at)=>({kind,label,at});
  function choose(Q,s,m){
    const r=Q.responses(s);if(!r)return null;
    const options=[];
    function add(option,agent=null,partner=null,cover=null){
      const c=m.choices[option];
      if(!c||c.fee||c.trust+c.quality<0||c.delay||c.pending||c.handover)return;
      options.push({option,agent,partner,cover,score:c.trust+c.quality});
    }
    for(const j of r.allowed){
      if(j===0&&r.solo.length)add(j,r.solo[0].i);
      else if(j===3&&r.pair.length>=2)add(j,r.pair[0].i,r.pair[1].i);
      else if(j===6&&r.pc.length)add(j,r.pc[0].i);
      // Pas de report, de prestataire ou d'option non interne.
    }
    if(r.swaps.length)add(0,r.swaps[0].lead.i,null,r.swaps[0].cover.i);
    options.sort((a,b)=>b.score-a.score||Number(a.cover!=null)-Number(b.cover!=null)||Number(a.partner!=null)-Number(b.partner!=null)||a.option-b.option);
    return options[0]||null;
  }
  function step(Q,s){
    if(!s||s.finish)return stop("Campagne terminée.");
    if(!s.desk.active){
      if(s.desk.commercial48)return stop("Contrat commercial à confirmer.");
      const p=Q.proposal(s);
      if(p.paid.length||p.removed.length||p.ledger.temp||p.ledger.missing.length||(!s.freeBudget&&s.cash+p.ledger.net<0))
        return stop("Vérifiez l’équipe proposée et le budget avant la prise de service.");
      if(!Q.launch(s,true))return stop("Prise de service à confirmer.");
      for(const key of ["extendedVideo","dual","incidents46","ssi"])s.desk[key]??=true;
      return ok("launch","Prise de service sans renfort payant.",345);
    }
    if(s.desk.paused)return stop("Horloge suspendue ou rappel : reprenez la main.");
    if(s.desk.transit!=null){
      Q.skip49(s);
      return ok("clock",s.desk.paused?"Rappel atteint.":"Horloge avancée.");
    }
    if(Q.tasks49(s).some(r=>!r.done&&r.late))return stop("Consigne ou rappel à traiter.");
    const check=Q.nextCheckpoint(s);
    if(check?.kind==="roll"){
      const h=Q.rollCall(s);if(!h)return stop("Pointage à vérifier.");
      if(h.lines.some(r=>r.delay!==0||r.who!==r.planned||r.who<0))return stop("Retard, absence ou poste vacant : pointage à traiter.");
      const p=Q.rollPreview(s,h.lines);
      if(!p||p.costs.relay||p.costs.uncovered||(!s.freeBudget&&s.cash+p.f.net<0))return stop("Pointage à vérifier.");
      return Q.confirmRoll(s,h.lines)?ok("roll","Pointage confirmé.",h.at):stop("Pointage à confirmer.");
    }
    if(check?.kind==="break"){
      const lines=s.desk.breakDraft?.map(p=>({...p}))||Q.suggestBreaks(s),p=Q.breakPreview(s,lines);
      if(!p||Q.breakCost(lines))return stop("Relèves ou pauses à confirmer.");
      return Q.confirmBreaks(s,lines)?ok("break","Pauses internes validées.",check.at):stop("Pauses à vérifier.");
    }
    const m=Q.dossier(s);
    if(m){
      // Les observations à l'écran et les décisions complexes appartiennent au joueur.
      if(Q.isIncident(m)||Q.isSSI(m)||Q.isRadio(m)||["camera","dispatch","finding","review","fault","verify","badge","inspection","field","support"].includes(m.task)||m.follow||m.urgent||m.missing)
        return stop("Décision manuelle requise : "+m.title);
      const c=choose(Q,s,m);if(!c)return stop("Aucun choix interne gratuit et favorable : "+m.title);
      const old=Q.outcome(s),at=Q.serviceMinute(m.time);
      if(!Q.order(s,{...c,note:"Décision du mode automatique (simulation)."}))return stop("Équipe indisponible : "+m.title);
      const result=Q.outcome(s);
      if(result.fees>old.fees||result.ratings.some((v,i)=>v<75&&v<old.ratings[i])||(result.client<70&&result.client<old.client)||(!s.freeBudget&&s.cash+result.net<0))
        return stop("Décision à vérifier avant validation.");
      return ok("decision","Décision automatique : "+m.title,at);
    }
    const f=Q.outcome(s);
    if((s.loans||[]).some(l=>!l.back)||f.pending?.length||f.carry!==null||Q.tasks49(s).some(r=>!r.done)||(!s.freeBudget&&s.cash+f.net<0)||f.client===0||f.ratings.includes(0))
      return stop("Relève avec réserve : consultez le bilan.");
    return Q.advance(s)?ok("close","Quart clôturé. Consultez le bilan de vacation."):stop("Clôture à confirmer.");
  }
  // Le calcul s'effectue toujours sur une copie, jamais sur l'état actif.
  function preview(Q,game){
    try{
      const copy=JSON.parse(JSON.stringify(game)),result=step(Q,copy);
      if(result.kind==="stop")return result;
      if(!Q.valid(copy))return stop("État à vérifier : aucune modification appliquée.");
      return {...result,game:copy};
    }catch{return stop("Situation à vérifier manuellement.");}
  }
  return {preview};
})();
if(typeof module!=="undefined")module.exports=AutoQuart;
