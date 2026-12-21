"use strict";
// Positions et transmissions dérivées du quart, sans modifier la sauvegarde.
function centre45(Q){
  // Répartition graphique des trois points de chaque circuit.
  const routes=[[5,6,3],[11,2,1],[1,1,3],[5,8,9],[5,5,5],[6,1,0],[0,0,3],[10,9,5]];
  function destination(m){
    if(Q.isIncident(m))return m.area;
    if(Q.isSSI(m))return m.fire&&m.task==="checkSSI"?10:m.area;
    if(Q.video(m))return Q.site.findIndex(x=>x[1].includes(m.sector));
    if(Q.access(m))return 10;
    if(m.route!=null)return routes[m.route][1];
    const text=(m.place||"").toLowerCase();
    const area=Q.site.findIndex(([label])=>text.includes(label.toLowerCase()));
    return area>=0?area:
      /quai|logistique/.test(text)?2:/atelier|production|essais/.test(text)?6:/accueil|bureau|administr|réunion/.test(text)?5:
      /portail|entrée|garde/.test(text)?10:/réserve|stock|galerie|magasin/.test(text)?1:/travaux/.test(text)?0:/technique/.test(text)?3:9;
  }
  function position(m,elapsed){
    if(m.task==="round"){
      const stops=[9,...routes[m.route],9],times=[0,10,25,35,45],i=times.findIndex(x=>x>elapsed);
      return Q.along(Q.sitePath(stops[i-1],stops[i]),(elapsed-times[i-1])/(times[i]-times[i-1]));
    }
    const travel=Q.travel(destination(m));
    return Q.along(travel.path,elapsed/Math.min(m.duration||travel.minutes,travel.minutes));
  }
  function postArea(s,k){
    const id=Q.idAt(Q.settings(s,s.day),k);
    const name=Q.postName(s,s.day,Q.jobIndex(k,Q.settings(s,s.day)));
    return id===0?9:id===2?10:destination({place:name});
  }
  function roundArea(m,elapsed){
    return elapsed>=35?9:routes[m.route][elapsed<10?0:elapsed<25?1:2];
  }
  function lostContact(records,m,current,now){
    if(m.task!=="round")return false;
    if(current&&Q.isRadio(current)&&current.route===m.route&&Q.serviceMinute(current.time)<=now)return true;
    const alert=records.filter(r=>Q.isRadio(r)&&r.route===m.route&&Q.serviceMinute(r.time)<=now).at(-1);
    return !!alert&&Q.radioState(alert,now).state!=="clear";
  }
  function teams(s,records,now=Q.timeNow(s),current=null){
    if(!s.desk.active)return [];
    const day=s.day,row=s.plan[day],sheet=(s.desk.sheets||[]).flatMap(x=>x.lines);
    const jobs=records.map(r=>({r,m:Q.describe(r)})).filter(({r,m})=>
      r.agent!=null&&r.duration&&now>=Q.serviceMinute(m.time)&&now<Q.serviceMinute(m.time)+r.duration);
    const result=[];
    for(const k of Q.slots(s,day)){
      const i=row[k],shift=Q.shift(s,day,k);
      if(i<0||now<shift.start*60||now>=shift.end*60)continue;
      const duty=sheet.find(r=>r.k===k);
      if(duty?.delay>0&&now<shift.start*60+duty.delay)continue;
      const p=s.desk.pauses?.find(x=>(x.i===i||x.by===i)&&now>=x.at&&now<x.at+Q.pauseLength);
      const relay=sheet.find(r=>r.relay===i&&now>=Q.shift(s,day,r.k).start*60&&now<Q.shift(s,day,r.k).start*60+r.delay);
      const job=jobs.find(({r})=>r.agent===i||r.partner===i||r.cover===i);
      let area=postArea(s,k),kind=Q.fixedSlot(s,day,k)?"Fixe":"Mobile",until=shift.end*60,point=null;
      if(p){
        kind=p.i===i?"Pause":"Relève";area=p.i===i?9:postArea(s,p.k);until=p.at+Q.pauseLength;
      }else if(relay){
        kind="Relève";area=postArea(s,relay.k);until=Q.shift(s,day,relay.k).start*60+relay.delay;
      }else if(job){
        const {r,m}=job,elapsed=now-Q.serviceMinute(m.time);
        until=Q.serviceMinute(m.time)+r.duration;
        if(r.cover===i){kind="Relève";area=postArea(s,row.indexOf(r.agent));}
        else if(r.option===6)kind="Au PC";
        else{
          kind=m.task==="round"?"Ronde":"Mission";
          area=m.task==="round"?roundArea(m,elapsed):destination(m);
          if(lostContact(records,m,current,now)){
            kind="Contact perdu";area=routes[m.route][0];point=position(m,10);
          }else point=position(m,elapsed);
        }
      }
      result.push({i,k,area,kind,until,point,role:shift.role,reserve:Q.inReserve(s,i),code:Q.postCode(s,day,k)});
    }
    return result;
  }
  // Aucun message d’arrivée ne doit précéder le retour réellement obtenu.
  function transmissions(s,records,current,now=Q.timeNow(s)){
    const lines=[],code=i=>Q.postCode(s,s.day,s.plan[s.day].indexOf(i));
    const send=(at,from,text)=>{
      if(at<=now)lines.push({at,from,text,id:[at,from,text].join("|")});
    };
    const incoming=m=>{
      if(Q.isIncident(m)&&m.step===0){
        const pair=Q.incidentPair(s);
        send(1090,"PC","Deux alertes simultanées. "+pair.map(x=>x.title).join(". ")+".");
      }else send(Q.serviceMinute(m.time),m.task==="field"?m.tag:"PC",
        m.task==="field"?m.call:Q.isIncident(m)&&m.step===2?m.title+". "+m.call:m.title+". "+m.place+".");
    };
    for(const h of s.desk.sheets||[])send(h.at,"PC",h.period?"Pointage de nuit validé.":"Pointage de jour validé.");
    for(const r of records){
      const m=Q.describe(r),start=Q.serviceMinute(m.time),end=start+(r.duration||0);
      incoming(m);
      if(Q.isRadio(r)){
        const answer=Q.radioState(r,now);
        if(answer.state!=="waiting")send(answer.at,"PC",answer.state==="failed"?"Aucune réponse sur le canal de secours.":"Contact rétabli avec la ronde.");
      }
      if(Q.isIncident(r)&&r.option===2)send(start,"PC",m.choices[2].label+".");
      if(!r.duration||r.option===2)continue;
      const unit=r.agent==null?"Renfort":code(r.agent)+(r.partner!=null?" et "+code(r.partner):"");
      if(r.cover!=null)send(start,code(r.cover),"Je tiens le poste "+code(r.agent)+" jusqu’au retour.");
      if(r.agent==null&&!r.task&&r.option!==5)continue;
      send(start,unit,r.option===6?"Je traite la demande depuis le poste.":(m.task==="round"?"Départ en ronde. ":"Intervention prise en compte. ")+m.place+".");
      if(m.task==="round"){
        for(const [j,t] of [10,25,35].entries()){
          const at=start+t,contact=records.filter(x=>Q.isRadio(x)&&x.route===r.route&&Q.serviceMinute(x.time)<=at).at(-1);
          if(contact&&Q.radioState(contact,at).state!=="clear")continue;
          if(current&&Q.isRadio(current)&&current.route===r.route&&at>=Q.serviceMinute(current.time))continue;
          send(at,unit,"Point "+(j+1)+" sur 3. "+m.points[j]+".");
        }
      }
      if(!Q.isRadio(r)&&m.task!=="camera")send(end,unit,Q.isIncident(m)&&m.step===2?m.choices[r.option].result:"Mission terminée. "+m.place+".");
    }
    if(current)incoming(current);
    return lines.sort((a,b)=>a.at-b.at);
  }
  function monitor(feeds,day){
    const items=feeds.flatMap(f=>f.cases.map(x=>({f,x}))).filter(({x})=>x.d===day||x.ready||x.d===day-1&&x.follow);
    items.sort((a,b)=>Number(b.x.ready)-Number(a.x.ready)||b.x.d-a.x.d);
    return items[0]||null;
  }
  function videoProgress(x,now){
    if(x.state==="checking"&&now>=x.close)return {state:"closed"};
    if(x.state==="sent"&&now>=x.arrival)return {state:"report"};
    if(x.state!=="checking"&&x.state!=="sent")return {state:x.state};
    const sent=x.state==="sent",end=sent?x.arrival:x.close;
    const duration=(sent?x.alert:x.morning||x.field).duration;
    return {state:x.state,duration,remaining:Math.max(0,end-now)};
  }
  function frames(x){
    const out=[{task:"reference",label:"Référence"}];
    if(x)out.push({task:"camera",label:"Alerte · "+x.time});
    if(x?.received)out.push({task:"field",label:"Terrain · "+Q.clockAt(x.arrival)});
    if(x?.morning)out.push({task:"inspection",label:"Relève · "+x.morning.time});
    return out;
  }
  return {lostContact,teams,transmissions,monitor,videoProgress,frames,position,destination};
}
if(typeof module!=="undefined"&&module.exports)module.exports=centre45;
