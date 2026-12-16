"use strict";
(() => {
  const scenes=Array.from(document.querySelectorAll("#scenes .scene"));
  const controls=document.querySelector(".preview .arrows");
  if(controls && scenes.length>1){
    let current=0;
    controls.hidden=false;
    for(const button of controls.querySelectorAll("[data-step]")){
      button.addEventListener("click",()=>{
        scenes[current].hidden=true;
        current=(current+Number(button.dataset.step)+scenes.length)%scenes.length;
        scenes[current].hidden=false;
      });
    }
  }
  // Only a public card key is passed to the guide. The query stays in the input.
  const preview=document.getElementById("legal-preview");
  if(!preview || typeof legalSearch!=="function" || typeof legalData==="undefined") return;
  const input=document.getElementById("quick-query");
  const results=document.getElementById("quick-results");
  const status=document.getElementById("quick-status");
  function refreshPreview(){
    const query=input.value.trim();
    results.replaceChildren();
    status.textContent="";
    if(!query)return;
    const matches=legalSearch(legalData.cards,query);
    status.textContent=matches.length===0?"Aucune fiche trouvée. Essayez un mot-clé ou un article.":
      matches.length===1?"1 fiche trouvée":matches.length+" fiches trouvées";
    for(const card of matches){
      const link=document.createElement("a");
      link.href="juridique.html#"+card.key;
      link.textContent=card.title+" →";
      results.append(link);
    }
  }
  input.addEventListener("input",refreshPreview);
  input.addEventListener("keydown",event=>{
    if(event.key==="Enter" && !event.isComposing && results.childElementCount===1){
      event.preventDefault();
      results.firstElementChild.click();
    }
  });
  window.addEventListener("pageshow",refreshPreview);
  preview.hidden=false;
  refreshPreview();
})();
