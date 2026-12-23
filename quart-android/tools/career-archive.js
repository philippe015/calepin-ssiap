"use strict";
// Sauvegarde de la gestion du site, sans données d'autres modules.
const CareerArchive = ((Q,A)=>{
  const prefix="calepin.direction.v1", active=prefix, format="quart-de-nuit/carriere/1", maxBytes=8*1024*1024;
  const monthKey=m=>prefix+".mois."+m, annual=prefix+".annual", draft=prefix+".noms";
  const monthOf=k=>k.startsWith(prefix+".mois.")?k.slice((prefix+".mois.").length):null;
  const slot=k=>[1,2,3].some(i=>k===prefix+".manuel."+i);
  const known=k=>typeof k==="string"&&(k===active||k===annual||k===draft||slot(k)||!!Q.lengthOf(monthOf(k)||""));
  const bytes=s=>new TextEncoder().encode(s).length;
  function gameOK(g){return !!g&&!!Q.lengthOf(g.month)&&Q.valid(g);}
  function valueOK(k,v){
    if(!known(k)||typeof v!=="string"||bytes(v)>maxBytes)return false;
    const value=JSON.parse(v);
    if(k===active)return gameOK(value);
    if(slot(k))return !!A.read(v);
    if(k===annual)return value===null||!!value&&Array.isArray(value.months)&&value.months.length===12&&value.months.every(gameOK);
    if(k===draft)return Q.rulesOK(value)||Array.isArray(value)&&value.length===Q.posts.length&&value.every(n=>typeof n==="string")&&!Q.nameError({jobs:value.map(name=>({name}))});
    return gameOK(value)&&value.month===monthOf(k);
  }
  function collect(storage){
    const data=[];
    for(let i=0;i<storage.length;i++){
      const k=storage.key(i);if(!known(k))continue;
      data.push([k,storage.getItem(k)]);
    }
    return data.sort((a,b)=>a[0].localeCompare(b[0]));
  }
  function validate(v){
    if(!v||v.format!==format||!Number.isSafeInteger(v.at)||v.at<=0||!Array.isArray(v.entries)||!v.entries.length||v.entries.length>1210)return false;
    const seen=new Set();
    return v.entries.every(e=>{
      if(!Array.isArray(e)||e.length!==2||seen.has(e[0])||!valueOK(e[0],e[1]))return false;
      seen.add(e[0]);return true;
    });
  }
  function read(raw){
    try{
      if(typeof raw!=="string"||raw.length>maxBytes||bytes(raw)>maxBytes)return null;
      const v=JSON.parse(raw);
      return validate(v)?v:null;
    }catch{return null;}
  }
  function capture(storage){
    const raw=JSON.stringify({format,at:Date.now(),entries:collect(storage)});
    if(!read(raw))throw Error("Aucune carrière enregistrée, archive trop volumineuse (8 Mo) ou donnée locale illisible.");
    return raw;
  }
  function summary(v){
    const months=new Map();
    for(const [k,raw] of v.entries){
      if(monthOf(k)){const g=JSON.parse(raw);months.set(g.month,g);}
    }
    const raw=v.entries.find(e=>e[0]===active)?.[1];
    const current=raw?JSON.parse(raw):null;
    if(current)months.set(current.month,current);
    return {months:[...months.values()].sort((a,b)=>b.month.localeCompare(a.month)),current:current?.month||null,slots:v.entries.filter(e=>slot(e[0])).length};
  }
  // Aucun accès hors de la liste des clés carrière. Restaurer les valeurs
  // antérieures en cas d'échec de quota ou d'écriture.
  function restore(storage,raw){
    const v=read(raw);if(!v)throw Error("Archive invalide : aucune donnée modifiée.");
    const before=collect(storage);
    const clear=()=>{for(const [k] of collect(storage))storage.removeItem(k);};
    try{
      clear();
      for(const [k,value] of v.entries)storage.setItem(k,value);
      for(const [k,value] of v.entries)if(storage.getItem(k)!==value)throw Error("écriture incomplète");
    }catch(e){
      try{clear();for(const [k,value] of before)storage.setItem(k,value);}
      catch(rollback){throw Error("Stockage indisponible : vérifiez votre sauvegarde externe avant de continuer.");}
      throw Error("Restauration impossible ; la carrière précédente est conservée.");
    }
    return summary(v);
  }
  function resume(storage,month){
    const raw=storage.getItem(monthKey(month));
    if(!raw||!valueOK(monthKey(month),raw))throw Error("Mois enregistré indisponible.");
    storage.setItem(active,raw);
  }
  return {format,maxBytes,read,capture,summary,restore,resume};
})(typeof module!=="undefined"?require("../../presentation/gestion/direction.js"):Direction,
   typeof module!=="undefined"?require("../../presentation/gestion/sauvegarde.js"):Sauvegarde);
if(typeof module!=="undefined")module.exports=CareerArchive;
