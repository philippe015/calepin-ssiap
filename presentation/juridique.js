"use strict";
function legalNorm(value) {
  return value.toLowerCase().normalize("NFD").replace(/\p{M}+/gu,"").replace(/[^a-z0-9]+/g," ").trim();
}
function legalSearch(cards,query,theme="",models=false) {
  const q=legalNorm(query).replace(/\b(art|article|du|de|des|le|la|les|d|un|une|mon|ma|mes|je|j|au|aux|a|en|sur|est|ce|que|qu|qui|comment|pour|puis|peut|on|faire|si|n|pas|ne|ai|ete)\b/g," ").replace(/ +/g," ").trim();
  const ref=q.replaceAll(" ","");
  const digits=q.replace(/[^0-9]/g,"");
  const buckets=[[],[],[],[]];
  for(const c of cards) {
    if((theme && theme!==c.topic) || (models && !c.model)) continue;
    const full=legalNorm([c.title,c.words,c.example,...c.sections.flat(),c.model].join(" "));
    if(legalNorm(c.title)===legalNorm(query) || legalNorm(c.title).replaceAll(" ","").includes(ref)) buckets[0].push(c);
    else if(legalNorm(c.words).includes(q)) buckets[1].push(c);
    else if(full.replaceAll(" ","").includes(ref)) buckets[2].push(c);
    else if((!digits || full.replaceAll(" ","").includes(digits)) && q.split(" ").every(word=>full.includes(word))) buckets[3].push(c);
  }
  return buckets.flat();
}
if(typeof module!=="undefined") module.exports={legalSearch};
if(typeof document!=="undefined" && document.getElementById("guide")) {
  const el=id=>document.getElementById(id);
  const {cards,themes,notice}=legalData;
  const query=el("query"),theme=el("theme"),models=el("models"),list=el("results");
  el("notice").textContent=notice;
  themes.forEach((t,i)=>theme.add(new Option(t,i?t:"")));
  const sources={"www.legifrance.gouv.fr":"Légifrance","www.service-public.gouv.fr":"Service Public",
    "www.cnil.fr":"CNIL","cnaps.interieur.gouv.fr":"CNAPS","eur-lex.europa.eu":"EUR-Lex"};
  function add(parent,tag,text="") {
    const node=document.createElement(tag);
    node.textContent=text;
    parent.append(node);
    return node;
  }
  function makeCard(c) {
    const card=add(list,"details");
    card.id="fiche-"+c.key;
    const title=add(card,"summary",c.title);
    add(title,"small",c.topic+(c.model?" · Modèle disponible":""));
    add(card,"p",c.example).className="case";
    for(const [heading,body] of c.sections) {
      add(card,"h3",heading);
      add(card,"p",body);
    }
    if(c.model) {
      add(card,"h3","Modèle à adapter");
      add(card,"p","Après la copie, complétez les passages entre crochets dans votre messagerie. Vérifiez le destinataire et les pièces jointes avant envoi.");
      const letter=add(card,"p",c.model);
      letter.className="letter";
      const copy=add(add(card,"p"),"button","Copier le modèle");
      const status=add(card,"p");
      status.setAttribute("role","status");
      copy.onclick=async()=>{
        try{
          await navigator.clipboard.writeText(c.model);
          status.textContent="Modèle copié.";
        }catch{
          const range=document.createRange(),sel=window.getSelection();
          range.selectNodeContents(letter);
          sel.removeAllRanges();
          sel.addRange(range);
          status.textContent="Texte sélectionné. Utilisez la commande Copier de votre appareil.";
        }
      };
    }
    add(card,"h3","Sources officielles");
    c.urls.forEach((url,i)=>{
      const link=add(card,"a",(i+1)+" · "+sources[new URL(url).hostname]+" ↗");
      link.href=url;
      link.rel="noopener noreferrer";
      link.target="_blank";
    });
    add(card,"p",notice).className="notice";
    return card;
  }
  function render(key) {
    const matches=legalSearch(cards,query.value,theme.value,models.getAttribute("aria-pressed")==="true");
    el("count").textContent=matches.length+(matches.length===1?" fiche sur ":" fiches sur ")+cards.length;
    list.replaceChildren();
    if(!matches.length) add(list,"p","Aucun résultat. Essayez un autre mot-clé ou choisissez « Tout afficher ».");
    for(const c of matches){
      const item=makeCard(c);
      if(key===c.key){
        item.open=true;
        item.querySelector("summary").focus({preventScroll:true});
        item.scrollIntoView();
      }
    }
  }
  function reset(){
    query.value=""; theme.value=""; models.setAttribute("aria-pressed","false");
  }
  query.oninput=theme.onchange=()=>render();
  models.onclick=()=>{
    models.setAttribute("aria-pressed",String(models.getAttribute("aria-pressed")!=="true"));
    render();
  };
  el("reset").onclick=()=>{reset();render();query.focus()};
  function shortcut(key){
    reset();
    if(key==="modeles") models.setAttribute("aria-pressed","true");
    const c=cards.find(c=>c.key===key);
    if(c) query.value=c.title;
    render(key);
  }
  document.querySelectorAll("[data-key]").forEach(b=>b.onclick=()=>shortcut(b.dataset.key));
  window.addEventListener("hashchange",()=>shortcut(location.hash.slice(1)));
  shortcut(location.hash.slice(1));
}
