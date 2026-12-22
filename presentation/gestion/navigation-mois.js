"use strict";
// Les plannings mensuels sont indépendants ; la clé historique garde le mois affiché.
const NavigationMois=(()=>{
  const key="calepin.direction.v1";
  const monthKey=m=>key+".mois."+m;
  function shiftMonth(month,offset){
    if(!/^20\d\d-(0[1-9]|1[0-2])$/.test(month)||!Number.isInteger(offset))return null;
    const [year,m]=month.split("-").map(Number),date=new Date(Date.UTC(year,m-1+offset,1)),y=date.getUTCFullYear();
    return y>=2000&&y<=2099?y+"-"+String(date.getUTCMonth()+1).padStart(2,"0"):null;
  }
  function get(storage,Q,month){
    if(!Q.lengthOf(month))throw Error("Mois invalide");
    const raw=storage.getItem(monthKey(month));
    if(raw===null)return null;
    let game;
    try{game=JSON.parse(raw);}catch{throw Error("Le planning enregistré est illisible.");}
    if(!Q.valid(game)||game.month!==month)throw Error("Le planning enregistré est invalide.");
    return game;
  }
  function save(storage,game){
    const raw=JSON.stringify(game);
    // Priorité à la sauvegarde historique utilisée par les anciennes versions.
    storage.setItem(key,raw);
    storage.setItem(monthKey(game.month),raw);
  }
  function switchTo(storage,Q,P,current,month){
    if(!Q.lengthOf(month))throw Error("Choisissez un mois valide entre 2000 et 2099.");
    if(month===current.month)return {game:current,created:false};
    // Ne jamais changer de mois si le planning actuel ne peut pas être conservé.
    storage.setItem(monthKey(current.month),JSON.stringify(current));
    let target=get(storage,Q,month),created=false,source=null;
    if(!target){
      // Reprendre de préférence le mois précédent déjà préparé.
      const previous=shiftMonth(month,-1);
      source=previous===current.month?current:previous?get(storage,Q,previous):null;
      source=source||current;
      const carry=source.month===previous?(source.finish?{energy:source.energy,night:source.night}:Q.view(source,source.plan.length)):null;
      if(carry)carry.weekStart=Q.nextWeekCarry(source);
      target=P.projectMonth(Q,source,month,carry,Number(month.replace("-","")));
      if(source.month<month)Q.carryCareers47(source,target);
      target.freeBudget=!!source.freeBudget;
      // Reprendre les cases cochées ou décochées, jamais le service en cours.
      for(const key of ["commercial48","attendance","pauseMode","incidents46","chief","dual","visits","ssi",
        "video","extendedVideo","radio","maintenance","double"]){
        if(typeof source.desk?.[key]==="boolean")target.desk[key]=source.desk[key];
      }
      if(!Q.valid(target))throw Error("Impossible de construire un planning valide.");
      created=true;
      storage.setItem(monthKey(month),JSON.stringify(target));
    }
    storage.setItem(key,JSON.stringify(target));
    return {game:target,created,source:source?.month};
  }
  // Synchroniser uniquement les CP, sans écraser les autres réglages d'un mois.
  function applyPaidLeave(Q,source,target,i,periods,redistribute){
    if(target.month<=source.month||!Q.canAdd(target)||!target.staff.includes(i)||Q.leaving(target,i)||Q.nameOf(i,target)!==Q.nameOf(i,source))return false;
    const from=Math.max(target.joined[i],target.day+Number(!!target.desk.active));
    const prefs=Q.agentPrefs(target,i,from);
    if(JSON.stringify(prefs.paidLeave||[])===JSON.stringify(periods))return false;
    const result=Q.updateAgentPrefs(target,i,{...prefs,paidLeave:periods},redistribute);
    if(!result||!Q.valid(target))throw Error("Congés non appliqués au mois "+target.month);
    return result;
  }
  function syncPaidLeave(storage,Q,source,i,periods,redistribute){
    let updated=0,failed=0;
    const keys=Array.from({length:storage.length||0},(_,n)=>storage.key(n)).filter(k=>k?.startsWith(key+".mois."));
    for(const k of keys){
      const month=k.slice((key+".mois.").length);
      if(month<=source.month)continue;
      try{
        const g=get(storage,Q,month);
        if(g&&applyPaidLeave(Q,source,g,i,periods,redistribute)){storage.setItem(k,JSON.stringify(g));updated++;}
      }catch{failed++;}
    }
    return {updated,failed};
  }
  return {key,monthKey,shiftMonth,get,save,switchTo,applyPaidLeave,syncPaidLeave};
})();
if(typeof module!=="undefined")module.exports=NavigationMois;
