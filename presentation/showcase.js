"use strict";
(() => {
 const cards=[
  {question:"Que signifie CMSI ?",answer:"Centralisateur de mise en sécurité incendie.",explanation:"Il contribue aux commandes et signalisations de mise en sécurité selon l’architecture du SSI."},
  {question:"Quels sont les deux modes principaux de désenfumage ?",answer:"Naturel et mécanique.",explanation:"Le naturel utilise des ouvrants adaptés ; le mécanique utilise notamment des ventilateurs."},
  {question:"Une commande envoyée suffit-elle à prouver la mise en sécurité ?",answer:"Non.",explanation:"Il faut distinguer la commande des retours de position et des états réellement confirmés."}
 ];
 const get=id=>document.getElementById(id);
 const position=get("demo-position"),score=get("demo-score"),label=get("demo-label"),text=get("demo-text"),explanation=get("demo-explanation"),reveal=get("demo-reveal"),missed=get("demo-missed"),known=get("demo-known"),reset=get("demo-reset");
 if(![position,score,label,text,explanation,reveal,missed,known,reset].every(Boolean))return;
 let index=0,correct=0,shown=false;
 function render(){
  const done=index===cards.length;
  position.textContent=done?"Série terminée":"Carte "+(index+1)+" / "+cards.length;
  score.textContent="Connues : "+correct;
  label.textContent=done?"BILAN":shown?"RÉPONSE":"QUESTION";
  text.textContent=done?correct+" / "+cards.length+" cartes déclarées connues":shown?cards[index].answer:cards[index].question;
  explanation.hidden=!shown||done;
  explanation.textContent=shown&&!done?cards[index].explanation:"";
  reveal.hidden=shown||done;reveal.disabled=false;
  known.hidden=missed.hidden=!shown||done;reset.hidden=!done;
 }
 function rate(ok){if(!shown||index>=cards.length)return;if(ok)correct++;index++;shown=false;render();(index===cards.length?reset:reveal).focus();}
 reveal.addEventListener("click",()=>{if(index>=cards.length)return;shown=true;render();missed.focus();});
 known.addEventListener("click",()=>rate(true));missed.addEventListener("click",()=>rate(false));
 reset.addEventListener("click",()=>{index=correct=0;shown=false;render();reveal.focus();});
 render();
})();
