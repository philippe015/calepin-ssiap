"use strict";
(() => {
 const search=document.getElementById("knowledge-search"),theme=document.getElementById("knowledge-theme"),clear=document.getElementById("knowledge-clear"),count=document.getElementById("knowledge-count"),controls=document.getElementById("knowledge-controls");
 if(!search||!theme||!clear||!count||!controls)return;
 const normalize=s=>s.normalize("NFD").replace(/[\u0300-\u036f]/g,"").toLowerCase();
 const sections=[...document.querySelectorAll("section[id^='theme-']")].map(section=>({section,cards:[...section.querySelectorAll(".knowledge-sheet")].map(card=>({card,text:normalize(card.textContent)}))}));
 function filter(){const words=normalize(search.value.trim()).split(/\s+/).filter(Boolean);let n=0;for(const group of sections){let visible=0;for(const item of group.cards){const show=(!theme.value||theme.value===group.section.id)&&words.every(word=>item.text.includes(word));item.card.hidden=!show;if(show)visible++;}group.section.hidden=visible===0;n+=visible;}count.textContent=n+" fiche(s) sur "+sections.reduce((sum,g)=>sum+g.cards.length,0);}
 search.addEventListener("input",filter);theme.addEventListener("change",filter);clear.addEventListener("click",()=>{search.value="";theme.value="";filter();search.focus();});controls.hidden=false;filter();
})();
