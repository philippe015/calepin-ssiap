"use strict";
// Même format pour les emplacements du navigateur et les fichiers transférables.
// La partie automatique reste indépendante de ces instantanés.
const Sauvegarde=(Q=>{
  const format="quart-de-nuit/1",maxBytes=8*1024*1024;
  const tabs=["desk","month","planning","staff","hire","history","config"];
  function capture({setup,month,seed,autoStart,rules,game,tab,day},name=""){
    const meta={format,at:Date.now(),name:name.trim().slice(0,40)};
    return setup?{...meta,kind:"preparation",month,seed,autoStart,rules}:
      {...meta,kind:"campagne",game,tab,day,...(tab==="config"?{rules}:{})};
  }
  function validGame(g){
    if(!g?.desk||!Q.lengthOf(g.month)||!Q.valid(g))return false;
    if(!["","Budget épuisé","Contrat interrompu","Contrat renouvelé","Contrat non renouvelé"].includes(g.finish))return false;
    if(g.departures!==undefined&&!Array.isArray(g.departures))return false;
    if(g.legacy!==undefined&&typeof g.legacy!=="boolean")return false;
    return g.history.every(h=>[h.spent,h.payroll,h.temp].every(x=>x==null||Number.isSafeInteger(x))&&
      (h.records==null||Array.isArray(h.records))&&(h.removed==null||Array.isArray(h.removed)));
  }
  function read(text){
    try{
      if(typeof text!=="string"||text.length>maxBytes)return null;
      const v=JSON.parse(text);
      if(!v||v.format!==format||typeof v.name!=="string"||v.name.length>40||
         !Number.isSafeInteger(v.at)||v.at<=0||v.at>8640000000000000)return null;
      if(v.kind==="preparation"){
        return v.game===undefined&&Q.lengthOf(v.month)&&Number.isSafeInteger(v.seed)&&typeof v.autoStart==="boolean"&&Q.rulesOK(v.rules)?v:null;
      }
      if(v.kind!=="campagne"||!validGame(v.game)||!tabs.includes(v.tab))return null;
      const g=v.game;
      if(!Number.isInteger(v.day)||v.day<g.day||v.day>Q.lastDay(g))return null;
      if(g.finish&&!["history","month"].includes(v.tab))return null;
      if(g.desk.active&&!["desk","month","history","config"].includes(v.tab))return null;
      if(v.tab!=="config"&&v.rules!==undefined)return null;
      if(v.tab==="config"&&(!Q.rulesOK(v.rules)||g.desk.active&&g.day===Q.lastDay(g)))return null;
      return v;
    }catch{return null;}
  }
  return {capture,read,maxBytes};
})(typeof module!=="undefined"?require("./direction.js"):Direction);
if(typeof module!=="undefined")module.exports=Sauvegarde;
