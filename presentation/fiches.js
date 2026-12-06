"use strict";
const sheets=[...document.querySelectorAll(".sheet")],search=document.querySelector("#search"),theme=document.querySelector("#theme"),level=document.querySelector("#level"),fav=document.querySelector("#favorites");
const key="calepin-web-fiches-favorites-v1";let saved=new Set(),persistent=true;
try{const data=JSON.parse(localStorage.getItem(key)||"[]");if(Array.isArray(data))saved=new Set(data.filter(id=>sheets.some(s=>s.id===id)));}catch(e){persistent=false;}
const normal=s=>s.normalize("NFD").replace(/[\u0300-\u036f]/g,"").toLowerCase().replace(/[’']/g," ");
const index=new Map(sheets.map(s=>[s.id,normal([...s.querySelectorAll("h2,p,.sheet-meta")].map(e=>e.textContent).join(" "))]));
function update(){
 const words=normal(search.value.trim()).split(/\s+/).filter(Boolean);let count=0;
 for(const sheet of sheets){
  const show=words.every(word=>index.get(sheet.id).includes(word))&&(!theme.value||theme.value===sheet.dataset.theme)&&(!level.value||sheet.dataset.level==="SSIAP "+level.value||sheet.dataset.level==="SSIAP 1 et 2")&&(!fav.checked||saved.has(sheet.id));
  sheet.hidden=!show;if(show)count++;
  const btn=sheet.querySelector(".favorite");btn.setAttribute("aria-pressed",String(saved.has(sheet.id)));btn.textContent=saved.has(sheet.id)?"Retirer des favoris":"Ajouter aux favoris";
 }
 document.querySelector("#result-count").textContent=count+" fiche(s) sur "+sheets.length;
 document.querySelector("#no-results").hidden=count!==0;
 const note=document.querySelector("#storage-note");note.hidden=false;note.textContent=persistent?"Favoris conservés uniquement dans ce navigateur. Aucun compte requis, pas de synchronisation Android.":"Stockage du navigateur indisponible : favoris valables uniquement pendant cette session.";
}
for(const input of [search,theme,level,fav])input.addEventListener("input",update);
for(const button of document.querySelectorAll("[data-favorite]"))button.addEventListener("click",()=>{const id=button.dataset.favorite;if(saved.has(id))saved.delete(id);else saved.add(id);try{localStorage.setItem(key,JSON.stringify([...saved]));}catch(e){persistent=false;}update();});
document.querySelector("#reset").addEventListener("click",()=>{search.value="";theme.value="";level.value="";fav.checked=false;update();});
document.querySelector("#print-all").addEventListener("click",()=>window.print());
for(const button of document.querySelectorAll("[data-print]"))button.addEventListener("click",()=>{document.body.classList.add("single-print");button.closest(".sheet").classList.add("print-target");try{window.print();}finally{document.body.classList.remove("single-print");button.closest(".sheet").classList.remove("print-target");}});
document.querySelector("#filters").hidden=false;document.body.classList.add("fiches-ready");update();