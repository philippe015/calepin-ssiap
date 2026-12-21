"use strict";
// Prévisions du PC. Seules les décisions confirmées (ou la copie à l’écran)
// sont consultées. Aucun incident futur ne sert à conseiller le joueur.
const Effectifs=(Q=>{
  const service=(s,d,k)=>Number(Q.grade(k,s,d)===2);
  function intervals(begin,end,edges,measure){
    const cuts=[begin,...new Set(edges.filter(t=>t>begin&&t<end)),end].sort((a,b)=>a-b);
    const rows=[];
    for(let n=0;n<cuts.length-1;n++){
      const at=cuts[n],counts=measure(at),last=rows.at(-1);
      if(last&&counts.every((x,j)=>last.counts[j]===x))last.until=cuts[n+1];
      else rows.push({at,until:cuts[n+1],counts});
    }
    return rows;
  }
  // Présence d’agents mobiles par service d’affectation, sans double comptage
  // des polyvalents. L’énergie et la qualification de la mission restent
  // contrôlées par le moteur au moment de donner un ordre.
  function watch(s,at,until,records){
    if(!s.desk.active||s.finish||!Number.isFinite(at)||!Number.isFinite(until)||until<=at)return [];
    const day=s.day,agents=[],edges=[],lines=(s.desk.sheets||[]).flatMap(h=>h.lines);
    const busy=new Map();
    function occupy(i,a,b){
      if(i==null||i<0||b<=at||a>=until)return;
      if(!busy.has(i))busy.set(i,[]);
      busy.get(i).push([a,b]);edges.push(a,b);
    }
    for(const r of records){
      if(!r.duration||r.agent==null)continue;
      const a=Q.serviceMinute(r.time||Q.describe(r).time);
      for(const i of [r.agent,r.partner,r.cover])occupy(i,a,a+r.duration);
    }
    for(const p of s.desk.pauses||[]){
      for(const i of [p.i,p.by])occupy(i,p.at,p.at+Q.pauseLength);
    }
    for(const r of lines)if(Number.isInteger(r.relay)){
      const a=Q.shift(s,day,r.k).start*60;
      occupy(r.relay,a,a+r.delay);
    }
    for(const k of Q.slots(s,day)){
      const i=s.plan[day][k];
      if(i<0||Q.fixedSlot(s,day,k))continue;
      const job=Q.shift(s,day,k),delay=lines.find(r=>r.k===k)?.delay||0;
      const start=job.start*60+Math.max(0,delay),end=job.end*60;
      edges.push(start,end);
      agents.push({i,start,end,role:service(s,day,k)});
    }
    return intervals(at,until,edges,t=>{
      const counts=[0,0];
      for(const a of agents)if(a.start<=t&&t<a.end&&!busy.get(a.i)?.some(([x,y])=>x<=t&&t<y))counts[a.role]++;
      return counts;
    });
  }
  // Comparer les périodes de présence prévues, hors pauses et incidents.
  // Une fermeture de poste ne crée pas de besoin fictif.
  function assessment(s){
    const from=s.day+Number(s.desk.active),vacancies=[],thin=[[],[]];
    let net=0,external=0,extra=0;
    for(let d=from;d<s.plan.length;d++){
      const f=Q.forecast(s,d);
      net+=f.net;extra+=f.extraHours;
      const byRole=[[],[]];
      for(const k of Q.slots(s,d)){
        const job=Q.shift(s,d,k),i=s.plan[d][k];
        if(i===Q.EMPTY)vacancies.push({d,k,grade:job.role});
        if(i===Q.TEMP)external++;
        byRole[service(s,d,k)].push({...job,mobile:i>=0&&!Q.fixedSlot(s,d,k)});
      }
      byRole.forEach((jobs,r)=>{
        if(!jobs.length)return;
        const edges=jobs.flatMap(j=>[j.start,j.end]);
        const rows=intervals(Math.min(...edges),Math.max(...edges),edges,t=>{
          const open=jobs.filter(j=>j.start<=t&&t<j.end);
          return [open.length?open.filter(j=>j.mobile).length:-1];
        });
        for(const row of rows)if([0,1].includes(row.counts[0])){
          thin[r].push({d,start:row.at,end:row.until,count:row.counts[0]});
        }
      });
    }
    return {from,net,extra,external,vacancies,thin};
  }
  function baseline(s){
    if(!Q.canAdd(s))return null;
    const plan=Q.balance(s,true).plan;
    return assessment({...s,plan});
  }
  function trial(s,profile){
    if(!Q.canAdd(s)||!Q.profileOK(profile))return null;
    // Le budget libre n’est activé que sur la copie pour chiffrer un essai
    // même lorsque la trésorerie actuelle ne permet pas l’embauche.
    const copy=structuredClone(s);
    copy.freeBudget=true;
    const i=Q.addAgent(copy,profile,true);
    if(i===false||!Q.valid(copy))return null;
    const report=assessment(copy),duties=[];
    for(let d=report.from;d<copy.plan.length;d++){
      const k=copy.plan[d].indexOf(i);
      if(k>=0)duties.push({d,k});
    }
    const fee=Q.hiring[profile.grade],salary=Q.wage(copy,i)*(copy.plan.length-report.from);
    return {...report,net:report.net-fee,fee,salary,duties,totals:Q.totals(copy,i)};
  }
  return {watch,assessment,baseline,trial};
})(typeof module!=="undefined"?require("./direction.js"):Direction);
if(typeof module!=="undefined")module.exports=Effectifs;
