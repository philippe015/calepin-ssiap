"use strict";
(()=>{
  const $=id=>document.getElementById(id), panel=$("careerPanel"), button=$("careerOpen");
  if(!panel||!button)return;
  const status=$("careerStatus"), list=$("careerMonths"), file=$("careerFile"), confirm=$("careerConfirm");
  const info=$("careerInfo"), save=$("careerSave"), cancel=$("careerCancel");
  let pending=null,token=0;
  function say(s){status.textContent=s;}
  function reset(){
    pending=null;confirm.hidden=true;cancel.hidden=true;info.textContent="";file.value="";
  }
  function refresh(){
    reset();list.replaceChildren();say("");
    try{
      const data=CareerArchive.read(CareerArchive.capture(localStorage)),summary=CareerArchive.summary(data);
      save.disabled=false;
      info.textContent=summary.months.length+" mois enregistrés · "+summary.slots+" copie(s) manuelle(s).";
      for(const g of summary.months){
        const b=document.createElement("button");b.type="button";b.className="archiveCard";
        const name=document.createElement("span"),title=document.createElement("b"),small=document.createElement("small");
        title.textContent=g.month+(g.month===summary.current?" · Actuel":"");
        small.textContent=(g.finish?"Clôturé":"Jour "+(g.day+1))+" · "+g.staff.length+" agents";
        name.append(title,small);b.append(name);list.append(b);
        b.disabled=g.month===summary.current;
        b.onclick=()=>{
          pending={type:"month",month:g.month};
          info.textContent="Reprendre "+g.month+" ? Les autres mois et copies restent enregistrés.";
          confirm.textContent="Reprendre ce mois";confirm.hidden=false;cancel.hidden=false;
        };
      }
    }catch(e){save.disabled=true;say(e.message||"Carrière non disponible.");}
  }
  button.addEventListener("click",()=>{refresh();panel.showModal();});
  $("careerClose").addEventListener("click",()=>panel.close());
  panel.addEventListener("close",()=>{token++;reset();});
  cancel.addEventListener("click",refresh);
  save.addEventListener("click",()=>{
    try{
      const raw=CareerArchive.capture(localStorage),blob=new Blob([raw],{type:"application/json"}),a=document.createElement("a");
      a.href=URL.createObjectURL(blob);a.download="Quart-de-nuit-Carriere-"+new Date().toISOString().slice(0,10)+".json";
      document.body.append(a);a.click();a.remove();setTimeout(()=>URL.revokeObjectURL(a.href),30000);
      say("Choisissez la destination du fichier dans Android.");
    }catch(e){say(e.message);}
  });
  $("careerLoad").addEventListener("click",()=>{reset();file.click();});
  file.addEventListener("change",async()=>{
    const f=file.files[0];file.value="";if(!f)return;
    const sequence=++token;
    try{
      if(f.size>CareerArchive.maxBytes)throw Error("Fichier trop volumineux (8 Mo maximum).");
      const raw=await f.text();if(sequence!==token||!panel.open)return;
      const v=CareerArchive.read(raw);
      if(!v)throw Error("Ce fichier n’est pas une archive de carrière complète. Pour un seul mois, utilisez Charger.");
      const s=CareerArchive.summary(v);pending={type:"archive",raw};
      info.textContent=s.months.length+" mois et "+s.slots+" copies manuelles à restaurer. La carrière locale et ses copies seront remplacées ; les autres modes de jeu restent inchangés. Exportez d’abord votre carrière actuelle.";
      confirm.textContent="Restaurer la carrière";confirm.hidden=false;cancel.hidden=false;say("");
    }catch(e){if(sequence===token&&panel.open){reset();say(e.message||"Fichier illisible.");}}
  });
  confirm.addEventListener("click",()=>{
    if(!pending)return;
    try{
      if(pending.type==="month")CareerArchive.resume(localStorage,pending.month);
      else CareerArchive.restore(localStorage,pending.raw);
      location.replace("index.html");
    }catch(e){say(e.message);pending=null;confirm.hidden=true;cancel.hidden=true;}
  });
})();
