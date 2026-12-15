"use strict";
function normalizeCCN(s){
  return s.normalize("NFD").replace(/[\u0300-\u036f]/g,"").toLowerCase()
    .replace(/[^a-z0-9]+/g," ").trim()
    .replace(/\bl (\d{4}) /g,"l$1 ")
    .replace(/\bcp\b/g,"conges payes").replace(/\bn1\b/g,"n 1")
    .replace(/\b(\d{1,2})h(00)?\b/g,"$1 h")
    .replace(/\b(art|article)\b/g,"art")
    .replace(/\bssiap([123])\b/g,"ssiap $1")
    .replace(/\b(coef|coeff)(\d{3})?\b/g,"coefficient $2")
    .replace(/\bplaning\b/g,"planning")
    .replace(/\b(am|exploitation)(\d{3})\b/g,"$1 $2").replace(/ +/g," ").trim();
}
function searchCCN(items,raw,theme){
  const q=normalizeCCN(raw);
  const words=q.split(" ").filter(w=>!["de","le","les","un","une","des","mon","mes","la","du","suis","est","je","pour","en","que","quel","quelle","combien","ai","droit","a","et","au","d","ma","h"].includes(w));
  const has=t=>(" "+q+" ").includes(" "+t+" ");
  const matches=[];
  for(const item of items){
    if(theme && item.theme!==theme)continue;
    if(!q){matches.push({item,score:0});continue;}
    const title=normalizeCCN(item.title),ref=normalizeCCN(item.ref);
    const body=" "+title+" "+ref+" "+normalizeCCN(item.body+" "+item.theme)+" ";
    let score=0;
    if(title===q||ref===q)score=1000;
    if(ref.includes(q)||title.includes(q))score=Math.max(score,600);
    if(has(ref) && /^(ccn )?art /.test(ref) && !/^art [0-9]{1,2}$/.test(ref))score=Math.max(score,950);
    const article=q.match(/(?:^| )art ([679] [0-9]{2})(?: |$)/);
    if(article && (" "+ref+" ").includes(" "+article[1]+" "))score=990;
    if(body.includes(" "+q+" "))score=Math.max(score,100);
    if(words.length && words.every(w=>body.includes(" "+w+" ")))score=Math.max(score,200+words.filter(w=>title.includes(w)).length*20);
    for(const term of item.terms||[]){
      if(has(term))score=Math.max(score,300+term.length);
    }
    if(has("vacation")&&has("12 h")&&title==="vacation de douze heures")score=650;
    if(has("maladie")&&has("essai")&&title.includes("pendant l essai"))score=980;
    if(has("conges")&&has("maladie")&&title.startsWith("conges acquis"))score=975;
    if(has("report")&&has("maladie")&&title.startsWith("report des conges"))score=980;
    if((has("dimanche")||has("dimanches")) && has("nuit") && title.startsWith("cumul nuit"))score=980;
    if(has("repos") && (has("dimanche")||has("dimanches")) && title.startsWith("dimanches de repos"))score=980;
    if((has("panier")||has("paniers")) && has("12 h") && title.startsWith("panier et vacation"))score=980;
    if(has("n 1") && title.startsWith("solde n 1"))score=980;
    if(has("1er mai") && title.includes("1er mai"))score=980;
    if(has("prime") && has("anciennete") && title==="prime d anciennete")score=980;
    if(has("conges") && has("anciennete") && title==="conges supplementaires")score=980;
    if(has("maladie") && !has("essai") && title.includes("pendant l essai"))score=0;
    if(score>0)matches.push({item,score});
  }
  return matches.sort((a,b)=>b.score-a.score).map(m=>m.item);
}
function shiftCCN(day,begin,end,minimum){
  function minute(value){
    if(!/^([01]\d|2[0-3]):[0-5]\d$/.test(value))return NaN;
    return 60*Number(value.slice(0,2))+Number(value.slice(3));
  }
  const start=minute(begin),duration=(minute(end)-start+1440)%1440;
  if(!duration||!Number.isInteger(day)||day<0||day>6||!Number.isInteger(minimum)||minimum<=0)return null;
  let night=0,sunday=0,common=0;
  for(let m=start;m<start+duration;m++){
    const n=m%1440>=1260||m%1440<360;
    const d=(day+Math.floor(m/1440))%7===6;
    if(n)night++;
    if(d)sunday++;
    if(d&&n)common++;
  }
  // Minimum mensuel en centimes / 151,67 / 60 minutes, majoration de 10 %.
  const premium=minutes=>Math.round(minimum*minutes*10/(15167*60));
  return {duration,night,sunday,common,nightCents:premium(night),sundayCents:premium(sunday)};
}
function leaveCCN(balance,planned){
  const toHundredths=s=>/^\d{1,3}([,.]\d{1,2})?$/.test(s.trim())?Math.round(Number(s.replace(",","."))*100):NaN;
  const a=toHundredths(balance),b=toHundredths(planned);
  return Number.isFinite(a+b)&&a<=36500&&b<=36500?(a-b)/100:null;
}
if(typeof module!=="undefined")module.exports={searchCCN,shiftCCN,leaveCCN};
if(typeof document!=="undefined"){
  const {cards,grid}=conventionData;
  const id=k=>document.getElementById(k);
  const create=(name,text)=>{const node=document.createElement(name);node.textContent=text;return node;};
  const euro=cents=>(cents/100).toLocaleString("fr-FR",{style:"currency",currency:"EUR"});
  const time=m=>Math.floor(m/60)+" h "+String(m%60).padStart(2,"0");
  const views=["fiches","vacation","conges"];
  function selectView(){
    const value=location.hash.slice(1);
    const selected=views.includes(value)?value:"fiches";
    for(const page of views)id(page).hidden=page!==selected;
    for(const button of document.querySelectorAll("[data-view]"))button.setAttribute("aria-pressed",String(selected===button.dataset.view));
  }
  for(const button of document.querySelectorAll("[data-view]"))button.onclick=()=>{
    history.replaceState(null,"","#"+button.dataset.view);selectView();
  };
  window.addEventListener("hashchange",selectView);
  for(const label of new Set(cards.map(c=>c.theme)))id("theme").add(new Option(label,label));
  function search(){
    const items=searchCCN(cards,id("q").value,id("theme").value);
    id("count").textContent=items.length+" fiche"+(items.length===1?"":"s")+" sur 70";
    const list=id("list");list.replaceChildren();
    if(!items.length)list.append(create("p","Aucun résultat. Essayez un mot plus court ou retirez le filtre de thème."));
    for(const item of items){
      const card=document.createElement("details");
      const label=create("summary",item.title);
      label.append(create("small",item.theme+" · "+item.ref));
      const link=create("a","Consulter la source officielle ↗");
      link.href=item.url;link.target="_blank";link.rel="noopener noreferrer";
      card.append(label,create("p",item.body),link);list.append(card);
    }
    if(items.length&&id("q").value.trim().length>1)list.firstElementChild.open=true;
  }
  function query(text){
    history.replaceState(null,"","#fiches");selectView();
    id("theme").value="";id("q").value=text;search();
  }
  id("q").oninput=search;id("theme").onchange=search;
  id("reset").onclick=()=>query("");
  for(const btn of document.querySelectorAll(".topics button"))btn.onclick=()=>query(btn.textContent);
  for(const [job,min] of Object.entries(grid))id("coef").add(new Option(job+" · "+euro(min),String(min),false,job==="Exploitation 140"));
  function line(target,key,value){
    const row=document.createElement("div");
    row.append(create("span",key),create("b",value));target.append(row);
  }
  function calculate(){
    const output=id("totals");output.replaceChildren();
    const v=shiftCCN(id("day").selectedIndex,id("start").value,id("end").value,Number(id("coef").value));
    if(!v){output.textContent="Renseignez deux heures valides et distinctes.";return;}
    if(v.duration>720)output.append(create("p","Plus de 12 h saisies. Vérifiez la durée effective et les limites applicables."));
    line(output,"Durée"+(id("end").value<id("start").value?" · Fin le lendemain":""),time(v.duration));
    line(output,"Nuit · "+time(v.night),euro(v.nightCents));
    line(output,"Dimanche · "+time(v.sunday),euro(v.sundayCents));
    line(output,"Dont heures communes",time(v.common));
    line(output,"Majorations estimées",euro(v.nightCents+v.sundayCents));
  }
  function leave(){
    const out=id("left");out.replaceChildren();
    const v=leaveCCN(id("balance").value,id("planned").value);
    if(v===null){out.textContent="Saisissez deux nombres de 0 à 365 avec au plus deux décimales.";return;}
    line(out,v<0?"Dépassement du solde":"Reste à planifier",Math.abs(v).toLocaleString("fr-FR")+" j");
  }
  id("vacation").oninput=calculate;id("conges").oninput=leave;
  search();calculate();leave();selectView();
}
