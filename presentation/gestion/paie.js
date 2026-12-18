"use strict";
const Paie=(()=>{
  // CCN prévention et sécurité, IDCC 1351. Grille conventionnelle 2026 (151,67 h).
  const grid={E120:1883.85,E130:1908.54,E140:1965.78,E150:2039.33,E160:2152.09,E175:2327.04,E190:2502.06,E210:2735.99,E230:2969.36,E250:3202.76,AM150:2234.30,AM160:2357.77,AM170:2480.93,AM185:2666.29,AM200:2851.20,AM215:3036.16,AM235:3282.88,AM255:3529.58,AM275:3776.29};
  const defaultCoefficient=rank=>["AM150","E140","E120"][rank]||"E120";
  const coefficient=(p,rank)=>Object.hasOwn(grid,p?.coefficient)?p.coefficient:defaultCoefficient(rank);
  const euros=n=>n.toLocaleString("fr-FR",{style:"currency",currency:"EUR"});
  const round=n=>Math.round((n+Number.EPSILON)*100)/100;
  const date=(month,d)=>new Date(Date.parse(month+"-01T00:00:00Z")+d*86400000);
  const iso=d=>d.toISOString().slice(0,10);
  function easter(y){
    const a=y%19,b=Math.floor(y/100),c=y%100,d=Math.floor(b/4),e=b%4,f=Math.floor((b+8)/25),g=Math.floor((b-f+1)/3),h=(19*a+b-d-g+15)%30,i=Math.floor(c/4),k=c%4,l=(32+2*e+2*i-h-k)%7,m=Math.floor((a+11*h+22*l)/451),n=h+l-7*m+114;
    return new Date(Date.UTC(y,Math.floor(n/31)-1,n%31+1));
  }
  const cache=new Map();
  function holidays(y){
    if(cache.has(y))return cache.get(y);
    const result=new Map(Object.entries({"01-01":"Jour de l’an","05-01":"Fête du Travail","05-08":"Victoire 1945","07-14":"Fête nationale","08-15":"Assomption","11-01":"Toussaint","11-11":"Armistice","12-25":"Noël"}).map(([k,v])=>[y+"-"+k,v]));
    for(const [offset,name] of [[1,"Lundi de Pâques"],[39,"Ascension"],[50,"Lundi de Pentecôte"]])result.set(iso(new Date(+easter(y)+offset*86400000)),name);
    cache.set(y,result);return result;
  }
  const holiday=(month,d)=>{const t=date(month,d);return holidays(t.getUTCFullYear()).get(iso(t))||"";};
  const dayClass=(month,d)=>(date(month,d).getUTCDay()===0?" sunday":"")+(holiday(month,d)?" holiday":"");
  function shiftPremium(month,d,start,end,rate){
    let night=0,sunday=0,festive=0,may1=0;
    for(let h=start;h<end;h++){
      const day=d+Math.floor(h/24),hour=h%24,t=date(month,day);
      if(hour>=21||hour<6)night++;
      if(t.getUTCDay()===0)sunday++;
      if(holiday(month,day)){festive++;if(iso(t).endsWith("-05-01"))may1++;}
    }
    return {night,sunday,festive,may1,nightPay:night*rate*.1,sundayPay:sunday*rate*.1,holidayPay:festive*rate,nightRest:night*.01};
  }
  const fields=["base","hours","night","sunday","festive","may1","nightPay","sundayPay","holidayPay","nightRest","gross"];
  function report(Q,s,i){
    const r=Object.fromEntries(fields.map(k=>[k,0]));
    const codes=new Set();
    for(let d=0;d<s.plan.length;d++){
      if(Q.mark(s,d,i)==="–")continue;
      const code=coefficient(Q.agentPrefs(s,i,d),Q.rankOf(i)),minimum=grid[code];
      codes.add(code);
      r.base+=minimum*(s.quotas[i]||100)/100/s.plan.length;
      const k=s.plan[d].indexOf(i);
      if(k<0)continue;
      const {start,end,hours}=Q.shift(s,d,k),p=shiftPremium(s.month,d,start,end,minimum/151.67);
      r.hours+=hours;
      Object.keys(p).forEach(key=>r[key]+=p[key]);
    }
    for(const k of ["base","nightPay","sundayPay","holidayPay","nightRest"])r[k]=round(r[k]);
    r.gross=round(r.base+r.nightPay+r.sundayPay+r.holidayPay);
    r.coefficient=[...codes].join(" / ");
    return r;
  }
  const roster=s=>[...new Set([...s.staff,...(s.departures||[]).map(r=>r.i)])];
  function total(reports){return Object.fromEntries(fields.map(k=>[k,round(reports.reduce((n,r)=>n+r[k],0))]));}
  function projectMonth(Q,template,month,carry,seed){
    const staff=template.staff.filter(i=>!Q.leaving(template,i)),rules=template.pendingRules||template.rules;
    const g=Q.prepare(seed,month,rules);
    const size=Math.max(Q.names.length,...staff.map(i=>i+1));
    g.staff=staff.slice();g.excluded=Q.initialStaff().filter(i=>!staff.includes(i));
    g.profiles=Object.fromEntries(Object.entries(template.profiles||{}).filter(([i])=>staff.includes(+i)));
    g.agentPrefs=Object.fromEntries(staff.map(i=>[i,[{from:0,prefs:JSON.parse(JSON.stringify(Q.agentPrefs(template,i,Q.lastDay(template))))}]]));
    g.joined=Array(size).fill(0);g.quotas=Array.from({length:size},(_,i)=>template.quotas[i]||100);
    g.worked=Array(size).fill(0);g.energy=Array.from({length:size},(_,i)=>carry?.energy[i]??100);
    g.night=(carry?.night||[]).filter(i=>staff.includes(i));
    // Pas de prévision aléatoire d'absences pour une année de planning.
    g.calendar.forEach(c=>{c.absent=[];c.rest=[];c.leave=[];});
    g.plan=g.plan.map(row=>row.map(()=>Q.EMPTY));
    g.plan=Q.autoDistribute(g,false,true).plan;
    return g;
  }
  async function annual(Q,template,year,progress=()=>{},includeCurrent=true){
    if(!Number.isInteger(year)||year<2000||year>2099)throw Error("Année invalide");
    const months=[];let carry=null;
    for(let m=1;m<=12;m++){
      const month=year+"-"+String(m).padStart(2,"0");
      progress(m);await new Promise(resolve=>setTimeout(resolve,0));
      const g=includeCurrent&&month===template.month?JSON.parse(JSON.stringify(template)):projectMonth(Q,template,month,carry,year*100+m);
      months.push(g);carry=g.finish?{energy:g.energy,night:g.night}:Q.view(g,g.plan.length);
    }
    return months;
  }
  return {grid,defaultCoefficient,coefficient,euros,date,holiday,holidays,dayClass,shiftPremium,report,roster,total,projectMonth,annual};
})();
if(typeof module!=="undefined")module.exports=Paie;
