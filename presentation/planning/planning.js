'use strict';
const Q=Direction,P=Paie,$=id=>document.getElementById(id),dialog=document.querySelector('dialog'),key='calepin.planning.pro.v1';
const esc=v=>String(v).replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;').replaceAll('"','&quot;');
const uid=()=>crypto.randomUUID(),pad=n=>String(n).padStart(2,'0'),ym=d=>d.toISOString().slice(0,7),date=(m,d)=>Q.date(m,d).toISOString().slice(0,10);
const monthName=m=>Q.date(m,0).toLocaleDateString('fr-FR',{month:'long',year:'numeric',timeZone:'UTC'});
const roles=['APS','SSIAP 1','SSIAP 2'],tabs=['Planning','Agents et CP','Postes','Année','Salaires'];
const qualified=(a,role)=>a.roles.includes(role);
const positionKey=(post,type,role,index,j)=>[post.id,type,j].join('_')+(role===post.role?'':'_q'+index);
// Les anciennes places de sûreté sont ajoutées après les places APS du même créneau.
function migrateSecurity(input){
 const oldRole='SSIAP2APS';
 let migrated=false;
 for(const month of Object.values(input.months)){
  for(const a of month.agents)if(a.roles.includes(oldRole)){
   a.roles=[...new Set(a.roles.map(r=>r===oldRole?'APS':r))];
   migrated=true;
  }
  const moves=new Map();
  for(const p of month.posts){
   const next={id:p.id,role:p.role===oldRole?'APS':p.role};
   for(const t of p.shifts){
    if(!t.crew){if(p.role===oldRole)migrated=true;continue}
    if(t.crew.length!==4&&p.role!==oldRole)continue;
    if(!Array.isArray(t.crew)||![3,4].includes(t.crew.length)||!t.crew.every(n=>Number.isInteger(n)&&n>=0&&n<=30))throw Error('Effectifs invalides');
    const [aps,one,two,old=0]=t.crew;
    if(old||p.role===oldRole)migrated=true;
    for(const [i,role] of [[0,'APS'],[3,oldRole]]){
     for(let j=0;j<(t.crew[i]||0);j++){
      const key=positionKey(p,t.type,role,i,j),dest=positionKey(next,t.type,'APS',0,i===3?aps+j:j);
      if(key!==dest)moves.set(key,dest);
     }
    }
    t.crew=[aps+old,one,two];
   }
   p.role=next.role;
  }
  for(const field of ['plan','exceptions']){
   const records=month[field];if(!records)continue;
   const entries=Object.entries(records).map(([key,val])=>{
    if(field==='exceptions'&&val?.required===oldRole)val.required='APS';
    const n=key.indexOf('_')+1,suffix=key.slice(n);
    return [moves.has(suffix)?key.slice(0,n)+moves.get(suffix):key,val];
   });
   if(new Set(entries.map(([k])=>k)).size!==entries.length)throw Error('Conflit de places');
   month[field]=Object.fromEntries(entries);
  }
 }
 return migrated;
}
const migrationNote='Les anciennes doubles qualifications de sûreté ont été reprises en APS. Vérifiez les exigences des postes avant la prochaine répartition.';
let db={version:1,months:{},leave:{}},m=new Date().toLocaleDateString('sv-SE',{timeZone:'Europe/Paris'}).slice(0,7),tab=0,blocked=false;
let migratedLocal=false;
try{const raw=localStorage.getItem(key);if(raw){const loaded=JSON.parse(raw);migratedLocal=migrateSecurity(loaded);db=loaded;m=db.current}}catch{blocked=true}
function openMonth(v){
 if(!Q.lengthOf(v))return;
 m=v;db.current=m;
 if(!db.months[m]){
 const keys=Object.keys(db.months).sort(),src=db.months[keys.filter(k=>k<m).at(-1)||keys[0]];
 db.months[m]={agents:structuredClone(src?.agents||[]),posts:structuredClone(src?.posts||[]),plan:{},rest:{},strict:src?.strict??true};
 }
 $('month').value=m;
}
const data=()=>db.months[m],leave=(a,d)=>Q.paidLeave({paidLeave:db.leave[a.id]},m,d);
function save(){
 for(const g of Object.values(db.months))if(g.exceptions){
  for(const [key,e] of Object.entries(g.exceptions))if(!e||e.id!==g.plan[key])delete g.exceptions[key];
 }
 try{if(blocked)throw Error();localStorage.setItem(key,JSON.stringify(db));$('state').textContent='Enregistré sur cet appareil';$('state').className=''}
 catch{$('state').textContent='Sauvegarde locale indisponible · exportez le fichier';$('state').className='warn'}
}
const btn=(name,act,id='',cls='')=>'<button type="button" data-act="'+act+'" data-id="'+esc(id)+'" class="'+cls+'">'+esc(name)+'</button>';
const field=(label,k,v='',type='text',attrs='')=>'<label>'+label+'<input name="'+k+'" type="'+type+'" value="'+esc(v)+'" '+attrs+' required></label>';
const select=(label,k,v,opts)=>'<label>'+label+'<select name="'+k+'">'+opts.map(o=>{let [x,n]=Array.isArray(o)?o:[o,o];return '<option value="'+esc(x)+'" '+(x===v?'selected':'')+'>'+esc(n)+'</option>'}).join('')+'</select></label>';
const check=(label,k,on)=>'<label class="check"><input type="checkbox" name="'+k+'" '+(on?'checked':'')+'>'+label+'</label>';
const grid=x=>'<div class="grid">'+x+'</div>',panel=x=>'<div class="panel">'+x+'</div>',tools=x=>'<div class="tools bar">'+x+'</div>';
function modal(title,body,action,ok='Enregistrer'){
 $('form').innerHTML='<h2>'+esc(title)+'</h2>'+body+'<p id="error" role="alert"></p><div class="actions">'+btn(action?'Annuler':'Fermer','close')+(action?'<button class="primary">'+ok+'</button>':'')+'</div>';
 $('form').onsubmit=e=>{e.preventDefault();try{if(action)action(new FormData(e.target));dialog.close();save();render()}catch(error){$('error').textContent=error.message}};
 if(!dialog.open)dialog.showModal();dialog.scrollTop=0;
}
const active=(x)=>x.active!==false;
// Les anciennes sauvegardes associaient une seule qualification à tout le poste.
function crew(p,t){
 return roles.map((r,i)=>t.crew?(t.crew[i]??0):(r===p.role?t.count:0));
}
// Numérotation avant filtrage : une place garde son code tous les jours du mois.
function positions(g=data()){
 const seq={J:0,N:0},out=[];
 for(const p of g.posts.filter(active))for(const t of p.shifts){
  const numbers=crew(p,t);
  for(const [index,role] of roles.entries())for(let j=0;j<numbers[index];j++){
   const suffix=positionKey(p,t.type,role,index,j);
   out.push({...t,postId:p.id,suffix,name:p.name,role,code:t.type+(++seq[t.type])});
  }
 }
 return out;
}
// Les identifiants et dates restent en heure civile. Les durées utilisent les instants réels à Paris.
const parisClock=new Intl.DateTimeFormat('fr-FR',{timeZone:'Europe/Paris',hour:'2-digit',hourCycle:'h23'});
const offsetCache=new Map();
function parisOffset(utc){
 const key=Math.floor(utc/HOUR);
 if(!offsetCache.has(key))offsetCache.set(key,(Number(parisClock.formatToParts(key*HOUR).find(v=>v.type==='hour').value)-(key%24)+24)%24*HOUR);
 return offsetCache.get(key);
}
function instant(wall){
 // Lors du retour à l'heure d'hiver, retenir la première occurrence de 02:xx.
 const early=wall-2*HOUR;
 if(parisOffset(early)===2*HOUR)return early;
 const late=wall-HOUR;
 if(parisOffset(late)===HOUR)return late;
 // Borne de tranche horaire dans l'heure sautée.
 return Math.floor(late/HOUR)*HOUR;
}
function elapsedShift(t,startMs){
 const endMs=startMs+minutes(t.hours)*60000;
 const begin=instant(startMs),finish=instant(endMs),pause=(t.pause||0)*60000;
 const from=t.pauseOffset==null?begin+Math.floor((finish-begin-pause)/120000)*60000:instant(startMs+t.pauseOffset*60000);
 const nonexistent=v=>instant(v)+parisOffset(instant(v))!==v;
 const invalid=nonexistent(startMs)||nonexistent(endMs)||pause>=finish-begin||
  (pause>0&&(from+pause>finish||t.pauseOffset!=null&&nonexistent(startMs+t.pauseOffset*60000)));
 return {startMs,endMs,begin,finish,from,until:from+pause,invalid,hours:Math.max(0,finish-begin-pause)/HOUR};
}
function paidSpan(x,from,to){
 const start=Math.max(from,x.begin),end=Math.min(to,x.finish);
 return Math.max(0,end-start)-Math.max(0,Math.min(x.until,end)-Math.max(x.from,start));
}
function clockNotice(list){
 const affected=list.filter(x=>x.invalid||minutes(x.hours)!==minutes(paidHours(x)));
 if(!affected.length)return '';
 return '<p class="note">Changement d’heure à Paris · '+affected.map(x=>shortDate(x.startMs)+' '+x.code+' · '+(x.invalid?'Horaire ou pause à corriger':duration(x.hours)+' payées')).join(' / ')+'</p>';
}
function slots(month=m){
 const g=db.months[month],out=[],places=positions(g);
 for(let d=0;d<Q.lengthOf(month);d++){
  const weekday=Q.weekday(month,d),we=weekday>=5,holiday=Q.holiday(month,d),midnight=+Q.date(month,d);
  for(const t of places){
   const normal=t.days==='both'||(t.days==='monSat'&&weekday<6)||t.days===(we?'weekend':'weekday');
   if(!(holiday&&t.holiday!=='normal'?t.holiday==='yes':normal))continue;
   const id=d+'_'+t.suffix,start=midnight+60000*minutes(t.start);
   out.push({...t,...elapsedShift(t,start),d,id,who:g.plan[id]});
  }
 }
 return out;
}
const siteName=()=>db.siteName||'Mon site';
function editSite(){
 modal('Nom du site',field('Nom affiché sur le planning','siteName',db.siteName||'','text','maxlength="60" autocomplete="off"')+
  '<p class="note">Ce nom apparaît sur tous les mois de cette sauvegarde, les PDF et les exports CSV. Les affectations restent inchangées.</p>',f=>{
  const name=f.get('siteName').trim();
  if(!name||name.length>60)throw Error('Indiquez un nom de site de 1 à 60 caractères.');
  db.siteName=name;
 });
}
const staff=()=>data().agents.filter(active);
const previous=month=>ym(Q.date(month,-1)),following=month=>ym(Q.date(month,Q.lengthOf(month)));
function context(){
 const list=slots(),near=[previous(m),following(m)].filter(k=>db.months[k]).flatMap(k=>slots(k).filter(x=>x.who));
 return {list,near};
}
// Heures de planning, sur la même horloge civile que les vacations.
const HOUR=3600000,WEEK=168*HOUR,WEEK_LIMIT=48;
const monday=ms=>Math.floor((ms+72*HOUR)/WEEK)*WEEK-72*HOUR;
function inWeek(x,w){
 if(x.begin!==undefined)return paidSpan(x,instant(w),instant(w+WEEK))/HOUR;
 const overlap=(a,b)=>Math.max(0,Math.min(b,w+WEEK)-Math.max(a,w));
 const gross=overlap(x.startMs,x.endMs);
 if(!gross||!x.pause)return gross/HOUR;
 const start=x.startMs+breakOffset(x)*60000;
 return (gross-overlap(start,start+x.pause*60000))/HOUR;
}
const shortDate=ms=>new Date(ms).toLocaleDateString('fr-FR',{day:'2-digit',month:'2-digit',timeZone:'UTC'});
const weekLabel=w=>shortDate(w)+' – '+shortDate(w+WEEK-24*HOUR);
function weeklyConflict(a,x,c){
 for(let w=monday(x.startMs);w<x.endMs;w+=WEEK){
  let total=inWeek(x,w);
  for(const group of [c.list,c.near])for(const y of group){
   if(y===x||y.who!==a.id)continue;
   total+=inWeek(y,w);
  }
  if(minutes(total)>WEEK_LIMIT*60)return 'Semaine du '+weekLabel(w)+' · '+duration(total)+' prévues, maximum 48 h';
 }
 return '';
}
function weeklySummary(){
 const c=context(),weeks=[];
 for(let w=monday(+Q.date(m,0));w<+Q.date(m,Q.lengthOf(m));w+=WEEK)weeks.push(w);
 const team=staff(),totals=new Map(team.map(a=>[a.id,weeks.map(()=>0)]));
 for(const x of [...c.near,...c.list]){
  const line=totals.get(x.who);if(!line)continue;
  weeks.forEach((w,i)=>line[i]=minutes(line[i]+inWeek(x,w))/60);
 }
 const excess=[...totals.values()].flat().filter(h=>h>WEEK_LIMIT).length;
 const note='<p class="note">Pauses non payées déduites. Maximum 48 h par agent du lundi au dimanche, tous postes confondus. Les nuits du dimanche sont réparties à minuit. Les mois voisins enregistrés sont inclus.</p>';
 if(!team.length)return note;
 return note+'<details '+(excess?'open':'')+'><summary>Heures par semaine · tout le site'+(excess?' · <b class="warn">'+excess+' dépassement(s) à corriger</b>':'')+'</summary>'+
 (excess?'<p class="warn">Vérifiez les affectations existantes. Relancez la répartition pour tout le site ou modifiez les vacations concernées.</p>':'')+
 table(['Agent',...weeks.map(weekLabel)],team.map(a=>[esc(a.name),...totals.get(a.id).map(h=>'<b class="'+(h>48?'warn':h===48?'good':'')+'">'+duration(h)+'</b>')]))+'</details>';
}
function exceptionFor(x){
 const e=data().exceptions?.[x.id];
 return e&&x.who&&e.id===x.who&&e.required===x.role&&e.start===x.start&&e.end===x.end?e:null;
}
function oppositeShift(a,x){
 return a.type!=='both'&&a.type!==x.type&&!a.shiftRef&&!a.only&&!a.only0714;
}
function exceptionLabel(x){
 const e=exceptionFor(x);
 return [e.period?(x.type==='N'?'Nuit exceptionnelle':'Jour exceptionnel'):'',e.role?'Qualification '+x.role+' à vérifier':'',e.rest?'Repos planifié levé':''].filter(Boolean).join(' · ');
}
function reason(a,x,c,checkWeek=true){
 if(x.invalid)return 'Changement d’heure · vérifiez les horaires et la pause';
 const e=a&&x.who===a.id?exceptionFor(x):null;
 if(!a||!active(a)||(!e?.role&&!qualified(a,x.role)))return 'Qualification indisponible';
 if(a.blockWeekend||a.blockHoliday){
  for(let d=x.d;d<=x.d+(x.end>24?1:0);d++){
   if(a.blockWeekend&&Q.weekday(m,d)>=5)return 'Week-end bloqué · '+date(m,d);
   if(a.blockHoliday&&Q.holiday(m,d))return 'Jour férié bloqué · '+Q.holiday(m,d);
  }
 }
 if(a.type!=='both'&&a.type!==x.type&&!(e?.period&&oppositeShift(a,x)))return a.type==='J'?'Jour uniquement':'Nuit uniquement';
 if(a.shiftRef){
  const source=linkedShift(a.shiftRef);
  if(!source)return 'Horaire de référence indisponible · modifier la fiche agent';
  if(source.type!==x.type||source.start!==x.start||source.end!==x.end)return 'Horaire autorisé · '+hours(source);
 }
 if(a.only0714&&(x.type!=='J'||x.start!==7||x.end!==14||Q.weekday(m,x.d)===6))return 'Uniquement 07 h – 14 h du lundi au samedi';
 if(a.only&&(x.start!==6||x.end!==18))return 'Horaires incompatibles';
 if(leave(a,x.d)||x.end>24&&leave(a,x.d+1))return 'Congés payés';
 if(!e?.rest&&data().rest[a.id+'_'+x.d])return 'Repos';
 if(a.days!=='both'&&[x.d,...(x.end>24?[x.d+1]:[])].some(d=>(Q.weekday(m,d)>=5)!==(a.days==='weekend')))return 'Jours non autorisés';
 const day=Q.cycleDay(a,m,x.d);if(day==='R'?!e?.rest:day!=='T'&&day!==x.type)return 'Cycle';
 if(c.list.some(y=>y.id!==x.id&&y.who===a.id&&y.d===x.d))return 'Déjà affecté';
 const conflict=y=>y.who===a.id&&(x.begin??x.startMs)<(y.finish??y.endMs)+11*HOUR&&(y.begin??y.startMs)<(x.finish??x.endMs)+11*HOUR;
 if(c.list.some(y=>y.id!==x.id&&conflict(y))||c.near.some(conflict))return 'Repos inférieur à 11 h';
 return checkWeek?weeklyConflict(a,x,c):'';
}
function set(x,id){x.who=id;if(id)data().plan[x.id]=id;else delete data().plan[x.id]}
function clean(c,checkWeek=false){
 const old=Object.keys(data().plan).length;data().plan={};
 for(const x of c.list)if(x.who)set(x,reason(staff().find(a=>a.id===x.who),x,c,checkWeek)?null:x.who);
 return old-Object.keys(data().plan).length;
}
function distribute(c,filter=()=>true,extra=false,pattern=""){
 const team=staff().map((a,i)=>({a,phase:Math.floor(i/2)+(i%2)*Math.floor(pattern.length/2),list:c.list.filter(x=>x.who===a.id),near:c.near.filter(x=>x.who===a.id),options:0}));
 const jobs=c.list.filter(x=>!x.who&&filter(x)).map(x=>{
  const pool=team.filter(p=>!reason(p.a,x,p));
  for(const p of pool)p.options++;
  return {x,pool};
 }).sort((a,b)=>a.pool.length-b.pool.length||a.x.d-b.x.d);
 // Seules les vacations initialement libres peuvent être déplacées.
 const movable=new Map(jobs.map(j=>[j.x,j]));
 const kinds=Array.from({length:Q.lengthOf(m)},(_,d)=>[Q.weekday(m,d)===6,!!Q.holiday(m,d)]);
 const total=p=>p.list.reduce((n,y)=>n+y.hours,0);
 function score(p,x){
  const h=total(p),over=minutes(h+x.hours)/60-p.a.limit;
  const load=p.list.reduce((n,y)=>n+Number(x.type==='N'&&y.type==='N')+
   Number(kinds[x.d][0]&&kinds[y.d][0])+Number(kinds[x.d][1]&&kinds[y.d][1]),0);
  return rhythmPenalty(p,x,pattern)+(over>0?100+over:h/p.a.limit)+load*.035+p.options/Math.max(1,jobs.length)*.04;
 }
 function put(p,x){p.list.push(x);set(x,p.a.id)}
 function place(job,allowExtra,depth,visited,budget){
  const {x,pool}=job;
  const available=pool.filter(p=>!visited.has(p));
  const fits=p=>(allowExtra||minutes(total(p)+x.hours)/60<=p.a.limit)&&!reason(p.a,x,p);
  const best=available.filter(fits).map(p=>({p,s:score(p,x)})).sort((a,b)=>a.s-b.s)[0];
  if(best){put(best.p,x);return true}
  if(!depth)return false;
  for(const p of available){
   const choices=p.list.filter(y=>movable.has(y)&&movable.get(y).pool.length>1)
    .sort((a,b)=>Math.abs(a.d-x.d)-Math.abs(b.d-x.d));
   for(const y of choices){
    if(--budget.left<0)return false;
    const i=p.list.indexOf(y);
    p.list.splice(i,1);set(y,null);
    // L'agent réservé à x ne participe plus à la chaîne de remplacements.
    if(fits(p)&&place(movable.get(y),allowExtra,depth-1,new Set([...visited,p]),budget)){
     put(p,x);return true;
    }
    p.list.splice(i,0,y);set(y,p.a.id);
   }
  }
  return false;
 }
 for(const allowExtra of (extra||!data().strict?[false,true]:[false])){
  for(const depth of [0,2])for(const j of jobs)if(!j.x.who)place(j,allowExtra,depth,new Set(),{left:120});
 }
 return jobs.filter(j=>j.x.who).length;
}
function explainGap(id){
 const c=context(),x=c.list.find(y=>y.id===id&&!y.who);
 if(!x)return;
 const rows=staff().filter(a=>qualified(a,x.role)).map(a=>{
  const h=c.list.reduce((n,y)=>n+(y.who===a.id?y.hours:0),0);
  const change=oppositeShift(a,x);
  const why=reason(change?{...a,type:'both'}:a,x,c)||(change?(a.type==='J'?'Jour uniquement':'Nuit uniquement')+' · exception manuelle à confirmer':'')||(minutes(h+x.hours)/60>a.limit&&data().strict?'Cible mensuelle dépassée · possible en supplément':'Disponible');
  return [esc(a.name),esc(why)];
 });
 modal(x.code+' · '+date(m,x.d),'<p>'+esc(x.name)+' · '+esc(x.role)+' · '+hours(x)+'</p>'+
  (rows.length?table(['Agent qualifié','Situation actuelle'],rows):'<p>Aucun agent actif avec cette qualification.</p>'));
}
const cpRow=(r={})=>'<div class="cpRow">'+field('Du','start',r.start,'date','min="2000-01-01" max="2099-12-31"')+field('Au inclus','end',r.end,'date','min="2000-01-01" max="2099-12-31"')+btn('Retirer','delcp')+'</div>';
let report=migratedLocal?migrationNote:'';
// La référence reste stable si la numérotation J/N change.
function linkedShift(ref,g=data()){
 const post=g.posts.find(p=>active(p)&&p.id===ref.slice(1));
 return post?.shifts.find(t=>t.type===ref[0]);
}
function scheduleOptions(a){
 const options=[['free','Selon les jours et vacations choisis']];
 const groups=new Map();
 for(const x of positions()){
  const ref=x.type+x.postId;
  if(!groups.has(ref))groups.set(ref,{x,last:x.code});
  groups.get(ref).last=x.code;
 }
 for(const [ref,{x,last}] of groups){
  const codes=x.code===last?last:x.code+' à '+last;
  options.push([ref,hours(x)+' · '+codes+' · '+x.name]);
 }
 if(a.shiftRef&&!groups.has(a.shiftRef))options.push([a.shiftRef,'Horaire indisponible · choisir un autre créneau']);
 options.push(['0618','Fixe · 06:00 – 18:00'],['0714','Fixe · 07:00 – 14:00 du lundi au samedi']);
 return options;
}
// N’appliquer que les disponibilités. Chaque mois garde ses contrats, cycles et affectations compatibles.
function availability(a){
 return {shiftRef:a.shiftRef,only:!!a.only,only0714:!!a.only0714,type:a.type,days:a.days,blockWeekend:!!a.blockWeekend,blockHoliday:!!a.blockHoliday};
}
// Tenter un échange le même jour avant de chercher un remplaçant libre.
function exchangeLinkedShift(a,x,c){
 if(!a.shiftRef||data().exceptions?.[x.id])return;
 const fits=(b,job)=>!reason(b,job,c)&&(!data().strict||
  c.list.reduce((n,y)=>n+(y.who===b.id?minutes(y.hours):0),minutes(job.hours))<=minutes(b.limit));
 for(const y of c.list){
  if(y.d!==x.d||y.type+y.postId!==a.shiftRef||!y.who||y.who===a.id||exceptionFor(y)||!fits(a,y))continue;
  const other=staff().find(t=>t.id===y.who);
  if(!other)continue;
  set(y,null);
  if(fits(other,x)){
   set(y,a.id);set(x,other.id);return y;
  }
  set(y,other.id);
 }
}
function saveAgent(a,values,cp,carry,replace){
 const current=m,original=db,changed=JSON.stringify(cp)!==JSON.stringify(db.leave[a.id]||[]);
 const prefs=availability(values),updated=[],skipped=[],lines=[];
 let released=0,unfilled=0,swaps=0;
 // Préparer les changements sur une copie pour pouvoir annuler sans altérer la sauvegarde.
 if(carry)db=structuredClone(db);
 try{
  const target=data().agents.find(b=>b.id===a.id);
  if(target)Object.assign(target,values);
  else data().agents.push({...a,...values});
  db.leave[a.id]=cp;
  for(const k of Object.keys(db.months).sort()){
   const g=db.months[k],b=g.agents.find(t=>t.id===a.id);
   if(!b)continue;
   const copy=carry&&k>current&&JSON.stringify(availability(b))!==JSON.stringify(prefs);
   const unavailable=copy&&prefs.shiftRef&&!linkedShift(prefs.shiftRef,g);
   if(unavailable)skipped.push(monthName(k));
   else if(copy){Object.assign(b,prefs);updated.push(monthName(k))}
   if(k!==current&&!changed&&(!copy||unavailable))continue;
   m=k;
   const c=context(),lost=c.list.filter(x=>x.who===a.id&&reason(b,x,c,false));
   for(const x of lost)set(x,null);
   if(replace&&lost.length){
    if(carry&&k>=current)for(const x of lost){
     const y=exchangeLinkedShift(b,x,c);
     if(y){swaps++;lines.push(date(m,y.d)+' · '+y.code+' → '+b.name)}
    }
    distribute(c,x=>lost.includes(x));
   }
   if(k>=current){released+=lost.length;unfilled+=lost.filter(x=>!x.who).length}
   for(const x of lost)lines.push(date(m,x.d)+' · '+x.code+' → '+(staff().find(t=>t.id===x.who)?.name||'À pourvoir'));
  }
  const summary=[];
  if(updated.length)summary.push('Disponibilités de '+values.name+' reprises sur '+updated.join(', ')+'.');
  if(skipped.length)summary.push('Horaire indisponible, réglages conservés pour '+skipped.join(', ')+'.');
  if(carry&&(summary.length||swaps)){
   if(released)summary.push('Sur le mois affiché et les suivants, '+released+' vacation(s) incompatibles, '+swaps+' échange(s) le même jour et '+unfilled+' vacation(s) laissées à pourvoir.');
   if(!window.confirm(summary.join('\n')+'\nConfirmer les modifications ?'))throw Error('Aucune modification enregistrée. Décochez le report pour modifier ce mois uniquement.');
  }
  report=[...summary,...lines].join('\n')||'Agent enregistré';
 }catch(error){db=original;throw error}
 finally{m=current}
}
// Les anciens mois préparés avant l’ajout des blocages peuvent avoir perdu le lien au poste.
function priorSchedule(a){
 if(a.shiftRef||a.only||a.only0714||a.blockWeekend!=null||a.blockHoliday!=null)return;
 for(const k of Object.keys(db.months).filter(k=>k<m).sort().reverse()){
  const b=db.months[k].agents.find(t=>t.id===a.id);
  if(!b||!active(b)||a.type!==b.type||a.days!==b.days)return;
  if(b.shiftRef&&linkedShift(b.shiftRef))return {k,b};
  if(b.only||b.only0714||b.shiftRef||b.blockWeekend!=null||b.blockHoliday!=null)return;
 }
}
function scheduleRecovery(){
 return staff().map(a=>{
  const prior=priorSchedule(a);
  if(!prior)return '';
  const label=scheduleOptions(prior.b).find(([ref])=>ref===prior.b.shiftRef)[1];
  return panel('<b>'+esc(a.name)+'</b> · Horaire de '+monthName(prior.k)+' absent de cette fiche. '+esc(label)+' '+btn('Reprendre les réglages','recover',a.id));
 }).join('');
}
function agent(id,recover=false){
 const a=data().agents.find(x=>x.id===id)||{id:uid(),roles:['APS'],days:'both',type:'both',limit:152,coefficient:'E120'};
 const prior=recover&&priorSchedule(a);
 const settings=prior?{...a,...availability(prior.b)}:a;
 const future=id&&Object.keys(db.months).some(k=>k>m&&db.months[k].agents.some(t=>t.id===a.id));
 modal(id?'Paramètres de l’agent':'Ajouter un agent',field('Nom ou identifiant','name',a.name,'text','maxlength="60"')+'<fieldset><legend>Qualifications autorisées</legend>'+tools(roles.map(r=>check(r,r,a.roles.includes(r))).join(''))+'</fieldset>'+
 select('Horaires autorisés','hoursMode',settings.shiftRef||(settings.only0714?'0714':settings.only?'0618':'free'),scheduleOptions(settings))+
 '<small id="scheduleHint" aria-live="polite" style="overflow-wrap:anywhere"></small>'+
 grid(select('Vacations','type',a.type,[['both','Jour et nuit'],['J','Jour'],['N','Nuit']])+days(a.days,'days')+field('Cible mensuelle (h)','limit',a.limit,'number','min="1" max="240" step="0.01"')+select('Coefficient indicatif','coeff',a.coefficient,Object.keys(P.grid)))+
 '<fieldset><legend>Jours bloqués</legend>'+
 check('Bloquer les jours fériés','blockHoliday',settings.blockHoliday)+
 check('Bloquer les week-ends (samedi et dimanche)','blockWeekend',settings.blockWeekend)+
 '<small>Ces blocages sont prioritaires sur les horaires et les règles du poste. Ils incluent les nuits qui empiètent sur un jour bloqué.</small></fieldset>'+
 (future?check('Reporter les horaires, jours et blocages sur les mois suivants déjà préparés','carry',true)+'<small>Vous pourrez confirmer les mois concernés avant l’enregistrement. Avec la recherche de remplaçants, un échange le même jour sur le poste choisi est proposé en priorité.</small>':'')+
 '<fieldset><legend>Congés payés</legend><div id="periods">'+(db.leave[a.id]||[]).map(cpRow).join('')+'</div>'+btn('Ajouter une période de CP','addcp')+'<p class="note">Dates incluses sur tous les mois de cet agent. Les nuits qui empiètent sur les CP sont également bloquées.</p></fieldset>'+
 '<details '+(a.cycle?'open':'')+'><summary>Cycle de travail</summary>'+grid('<label>Motif facultatif<input name="pattern" maxlength="42" value="'+esc(a.cycle?.pattern||'')+'" placeholder="TTRRTTTRRTTRRR"></label>'+field('Premier jour','anchor',a.cycle?.anchor||m+'-01','date'))+'<small>T = disponible, J = jour, N = nuit, R = repos.</small></details>'+check('Chercher des remplaçants pour les vacations libérées','replace',true)+'<small>Chaque nouveau mois reprend la fiche du dernier mois préparé qui le précède.</small>',f=>{
 const name=f.get('name').trim(),qual=roles.filter(r=>f.has(r)),cp=f.getAll('start').map((start,i)=>({start,end:f.getAll('end')[i]})),pattern=f.get('pattern').trim().toUpperCase(),cycle=pattern?{pattern,anchor:f.get('anchor')}:undefined;
 if(!name||!qual.length||data().agents.some(b=>b.id!==a.id&&b.name.toLowerCase()===name.toLowerCase()))throw Error('Vérifiez le nom unique et les qualifications.');
 if(!Q.paidLeaveOK(cp))throw Error('Vérifiez les dates et les chevauchements des CP.');
 if(!Q.cycleOK(cycle))throw Error('Cycle invalide. Saisissez de 2 à 42 lettres T, J, N ou R.');
 const only=f.get('hoursMode')==='0618',only0714=f.get('hoursMode')==='0714';
 const modeValue=f.get('hoursMode')||'free';
 const shiftRef=['free','0618','0714'].includes(modeValue)?undefined:modeValue;
 if(shiftRef&&!linkedShift(shiftRef)&&a.shiftRef!==shiftRef)throw Error('Sélectionnez un horaire disponible.');
 const blockWeekend=f.has('blockWeekend'),blockHoliday=f.has('blockHoliday');
 if(blockWeekend&&!only0714&&f.get('days')==='weekend')throw Error('Le week-end est bloqué. Dans « Jours », choisissez « Tous les jours » ou « Lundi au vendredi ».');
 saveAgent(a,{name,roles:qual,blockWeekend,blockHoliday,shiftRef,type:shiftRef?shiftRef[0]:only||only0714?'J':f.get('type'),only,only0714,days:only0714?'both':f.get('days'),limit:+f.get('limit'),cycle,coefficient:f.get('coeff')},cp,f.has('carry'),f.has('replace'));
 });
 const controls=$('form').elements,mode=controls?.namedItem('hoursMode');
 if(mode){
  mode.onchange=()=>{
   const source=linkedShift(mode.value);
   $('scheduleHint').textContent=source?mode.selectedOptions[0].textContent+' · Les horaires suivent les modifications de ce poste. Les autres postes aux mêmes heures restent possibles selon les jours et qualifications autorisés.':
    mode.value==='free'?'Choisissez un créneau du mois ou définissez les jours et vacations ci-dessous.':
    ['0618','0714'].includes(mode.value)?'Cet horaire fixe ne suit pas les modifications des postes.':'Aucune affectation possible tant que cet horaire est indisponible.';
   controls.namedItem('type').closest('label').style.display=mode.value==='free'?'':'none';
   controls.namedItem('days').closest('label').style.display=mode.value==='0714'?'none':'';
  };
  mode.onchange();
 }
}
function days(v,k,forPost=false){return select('Jours',k,v,[['both','Tous les jours'],['weekday','Lundi au vendredi'],...(forPost?[['monSat','Lundi au samedi']]:[]),['weekend','Samedi et dimanche']])}
const minutes=h=>Math.round(h*60);
const minuteAligned=h=>Number.isFinite(h)&&Math.abs(h*60-minutes(h))<1e-7;
const clock=h=>pad(Math.floor(minutes(h)/60)%24)+':'+pad(minutes(h)%60);
const duration=h=>Math.floor(minutes(h)/60)+' h'+(minutes(h)%60?' '+pad(minutes(h)%60):'');
const compact=h=>minutes(h)%60?Math.floor(minutes(h)/60)+':'+pad(minutes(h)%60):minutes(h)/60;
function readTime(v){
 if(Number.isInteger(v)&&v>=0&&v<24)return v*60;
 if(!/^([01]\d|2[0-3]):[0-5]\d$/.test(v))throw Error('Saisissez une heure et des minutes, par exemple 06:30.');
 const [h,min]=v.split(':').map(Number);
 return h*60+min;
}
// Les postes gardent leur amplitude. Les vacations comptabilisent les minutes payées.
const spanMinutes=x=>minutes(x.end)-minutes(x.start);
const paidHours=x=>(spanMinutes(x)-(x.pause||0))/60;
const breakOffset=x=>x.pauseOffset??Math.floor((spanMinutes(x)-x.pause)/2);
function validPause(x){
 const n=x.pause??0;
 return Number.isInteger(n)&&n>=0&&n<spanMinutes(x)&&
  (x.pauseOffset==null||Number.isInteger(x.pauseOffset)&&x.pauseOffset>=0&&x.pauseOffset+n<=spanMinutes(x));
}
function post(id){
 const p=data().posts.find(x=>x.id===id)||{id:uid(),number:Math.max(0,...data().posts.map(x=>x.number))+1,role:'APS',shifts:[]};
 modal(id?'Paramètres du poste':'Ajouter un poste',grid(field('Nom du poste','name',p.name,'text','maxlength="60"'))+
 '<p class="note">Indiquez le nombre d’agents par qualification. Laissez tous les effectifs à zéro pour fermer la vacation. Une pause de 0 minute ne change rien. Sans heure précisée, la pause est centrée sur la vacation pour le calcul des heures et majorations.</p>'+
 ['J','N'].map(t=>{const x=p.shifts.find(z=>z.type===t),j=t==='J',counts=x?crew(p,x):roles.map(()=>0);return '<fieldset><legend>'+(j?'Jour · J':'Nuit · N')+'</legend><strong>Qualifications des agents</strong><div class="crew">'+roles.map((r,i)=>field(r,t+'q'+i,counts[i],'number','min="0" max="'+(i===0?60:30)+'" inputmode="numeric" aria-label="'+r+' · '+(j?'Jour':'Nuit')+'"')).join('')+'</div>'+grid(field('Début (hh:mm)',t+'start',clock(x?.start??(j?6:18)),'time','step="60"')+field('Fin (hh:mm)',t+'end',clock(x?.end??(j?18:6)),'time','step="60"')+
 field('Pause non payée (min)',t+'pause',x?.pause??0,'number','min="0" max="719" step="1" inputmode="numeric"')+
 '<label>Début de pause (facultatif)<input type="time" step="60" name="'+t+'pauseStart" value="'+(x?.pauseOffset!=null?clock(x.start+x.pauseOffset/60):'')+'"></label>'+
 days(x?.days||'both',t+'days',true)+select('Jours fériés',t+'holiday',x?.holiday||'normal',[['normal','Calendrier habituel'],['yes','Toujours planifier'],['no','Ne pas planifier']]))+'</fieldset>'}).join('')+'<small>Les nuits sont rattachées au jour de départ. Les affectations incompatibles seront libérées.</small>',f=>{
 const shifts=[];for(const type of ['J','N']){
 const crew=roles.map((_,i)=>Number(f.get(type+'q'+i))),count=crew.reduce((n,v)=>n+v,0);
 if(crew.some((v,i)=>!Number.isInteger(v)||v<0||v>(i===0?60:30)))throw Error('Effectif entier attendu, de 0 à 60 en APS et de 0 à 30 en SSIAP.');
 if(!count)continue;
 const begin=readTime(f.get(type+'start')),finish=readTime(f.get(type+'end'));
 const stop=finish+(finish<=begin?1440:0),start=begin/60,end=stop/60,hours=(stop-begin)/60;
 if(hours<1||hours>12||type==='J'&&end>24)throw Error('Vérifiez les horaires. Chaque vacation doit durer de 1 à 12 h. Seule la nuit peut dépasser minuit.');
 const pause=Number(f.get(type+'pause')||0),at=f.get(type+'pauseStart');
 const pauseOffset=pause&&at?(readTime(at)-begin+1440)%1440:null;
 if(!validPause({start,end,pause,pauseOffset}))throw Error((type==='J'?'Jour':'Nuit')+' · La pause doit être plus courte que la vacation et entièrement comprise dans ses horaires.');
 shifts.push({count,crew,start,end,hours,pause,pauseOffset,type,days:f.get(type+'days'),holiday:f.get(type+'holiday')});
 }
 if(!shifts.length||!f.get('name').trim())throw Error('Saisissez un nom et au moins un agent requis.');
 Object.assign(p,{name:f.get('name').trim(),shifts});if(!id)data().posts.push(p);report=clean(context(),true)+' affectation(s) libérée(s).';
 });
}
const hours=x=>clock(x.start)+' – '+clock(x.end)+(x.pause?' · Pause non payée '+x.pause+' min':'')+(x.pause||x.begin!==undefined&&minutes(x.hours)!==minutes(paidHours(x))?' · '+duration(x.begin===undefined?paidHours(x):x.hours)+' payées':'');
const badge=x=>'<span class="chip '+(x.type==='J'?'day':'night')+'">'+x.code+'</span>';
const table=(titles,rows)=>'<div class="scroll"><table><thead><tr>'+titles.map(x=>'<th>'+x+'</th>').join('')+'</tr></thead><tbody>'+rows.map(row=>'<tr>'+row.map(cell=>'<td>'+cell+'</td>').join('')+'</tr>').join('')+'</tbody></table></div>';
function matrix(list){
 const ds=Array.from({length:Q.lengthOf(m)},(_,d)=>d),dayList=ds.map(d=>list.filter(x=>x.d===d));
 const team=staff();
 return [['Agent',...ds.map(d=>date(m,d)),'Heures'],['À pourvoir',...dayList.map(xs=>xs.filter(x=>!x.who).length),''],...team.map(a=>[a.name,...dayList.map((xs,d)=>xs.find(x=>x.who===a.id)?.code||(leave(a,d)?'CP':data().rest[a.id+'_'+d]||Q.cycleDay(a,m,d)==='R'?'R':'·')),compact(list.reduce((n,x)=>n+(x.who===a.id?x.hours:0),0))])]
}
function monthlyGrid(list){
 const team=staff(),days=Array.from({length:Q.lengthOf(m)},(_,d)=>d);
 const byDay=days.map(d=>list.filter(x=>x.d===d));
 const cls=d=>Q.holiday(m,d)?'holiday':Q.weekday(m,d)>4?'we':'';
 const header=(label,cell)=>'<tr><th scope="row">'+label+'</th>'+days.map(d=>'<td class="'+cls(d)+'">'+cell(d)+'</td>').join('')+'</tr>';
 const dates=header('Agent · Heures',d=>'<button data-act="day" data-id="'+d+'" title="'+date(m,d)+' '+Q.holiday(m,d)+'"><small>'+['Lu','Ma','Me','Je','Ve','Sa','Di'][Q.weekday(m,d)]+'</small>'+(d+1)+(Q.holiday(m,d)?' ★':'')+'</button>');
 const gaps=header('À pourvoir',d=>{const n=byDay[d].filter(x=>!x.who).length;return btn(n||'✓','day',d,n?'warn':'good')});
 const totals=header('Heures agents',d=>compact(byDay[d].reduce((sum,x)=>sum+(x.who?x.hours:0),0)));
 const all=list;
 const rows=team.map(a=>{
  const assigned=all.filter(x=>x.who===a.id),sum=xs=>xs.reduce((n,x)=>n+x.hours,0);
  const name='<button class="identity" data-act="agent" data-id="'+esc(a.id)+'"><span><strong>'+esc(a.name)+'</strong><small>'+a.roles.join(' · ')+'</small></span><b class="'+(minutes(sum(assigned))/60>a.limit?'warn':'')+'">'+duration(sum(assigned))+'<small>'+(assigned.filter(x=>x.type==='N').length+' N')+'</small></b></button>';
  return header(name,d=>{
   const x=assigned.find(y=>y.d===d);
   const code=x?x.code+(exceptionFor(x)?'*':''):leave(a,d)?'CP':data().rest[a.id+'_'+d]||Q.cycleDay(a,m,d)==='R'?'R':'·';
   const info=a.name+' · '+date(m,d)+' · '+(x?x.code+' · '+x.name+' · '+x.role+' · '+hours(x):({CP:'Congés payés',R:'Repos','·':'Libre'})[code]);
   return '<button class="cell '+(x?x.type==='J'?'day':'night':code==='CP'?'cp':code==='R'?'rest':'free')+'" data-act="day" data-id="'+d+'" title="'+esc(info)+'" aria-label="'+esc(info)+'">'+code+'</button>';
  });
 }).join('');
 return '<div class="scroll schedule" tabindex="0" aria-label="Planning du mois"><table><thead>'+dates+gaps+totals+'</thead><tbody>'+rows+'</tbody></table></div>';
}
function legend(){
 const places=positions();
 return panel('<strong>Légende des postes</strong><div class="grid">'+['J','N'].map(type=>{
  const rows=places.filter(x=>x.type===type);
  return rows.length?'<section><h3>'+(type==='J'?'J · Jour':'N · Nuit')+'</h3>'+rows.map(x=>'<div class="keyRow">'+badge(x)+'<span><strong>'+esc(x.name)+'</strong><small>'+x.role+' · '+hours(x)+'</small></span></div>').join('')+'</section>':'';
 }).join('')+'</div><small>* · Exception manuelle &nbsp; CP · Congés payés &nbsp; R · Repos &nbsp; ★ · Jour férié &nbsp; · Libre </small>');
}
function exportRows(){
 const rows=matrix(slots()),team=staff();
 rows.forEach((row,i)=>row.splice(1,0,i===0?'Qualifications':i===1?'':team[i-2].roles.join(' / ')));
 const exceptions=slots().filter(x=>exceptionFor(x));
 if(exceptions.length)rows.push([],['Date','Code','Agent','Exception manuelle'],...exceptions.map(x=>[date(m,x.d),x.code,staff().find(a=>a.id===x.who)?.name,exceptionLabel(x)]));
 return [...(db.siteName?[['Site',siteName(),'Mois',m],[]]:[]),...rows,[],['Code','Poste','Qualification','Horaires'],...positions().map(x=>[x.code,x.name,x.role,hours(x)])];
}
// Ne déplacer un agent déjà planifié que si sa vacation peut être reprise immédiatement.
function improveCoverage(c,extra){
 const team=staff(),totals=new Map(team.map(a=>[a.id,0]));
 for(const x of c.list)if(x.who)totals.set(x.who,totals.get(x.who)+minutes(x.hours));
 const allowed=(a,delta)=>extra||!data().strict||delta<=0||totals.get(a.id)+delta<=minutes(a.limit);
 for(const x of c.list.filter(x=>!x.who)){
  let best=null;
  for(const y of c.list){
   if(y.d!==x.d||!y.who||exceptionFor(y))continue;
   const a=team.find(t=>t.id===y.who),delta=minutes(x.hours)-minutes(y.hours);
   if(!a||!qualified(a,x.role)||!allowed(a,delta))continue;
   set(y,null);
   if(!reason(a,x,c)){
    for(const b of team){
     if(b===a||!allowed(b,minutes(y.hours))||reason(b,y,c))continue;
     const score=totals.get(b.id)+minutes(y.hours)-minutes(b.limit);
     if(!best||score<best.score)best={y,a,b,delta,score};
    }
   }
   set(y,a.id);
  }
  if(best){
   const {y,a,b,delta}=best;
   set(x,a.id);set(y,b.id);
   totals.set(a.id,totals.get(a.id)+delta);
   totals.set(b.id,totals.get(b.id)+minutes(y.hours));
  }
 }
}
// Ne proposer un changement du mois précédent que pour la semaine commune.
// La simulation se fait sur des créneaux temporaires, jamais sur les plans enregistrés.
function boundarySwap(){
 const current=m,prior=previous(m);
 if(!db.months[prior]||Q.weekday(m,0)===0)return null;
 const c=context(),w=monday(+Q.date(m,0)),team=staff(),strict=data().strict;
 const gaps=c.list.filter(x=>!x.who&&monday(x.startMs)===w);
 if(!gaps.length)return null;
 const total=(list,id)=>list.reduce((n,x)=>n+(x.who===id?minutes(x.hours):0),0);
 let best=null;
 for(const x of gaps)for(const y of c.near){
  if(y.startMs>=+Q.date(m,0)||!inWeek(y,w))continue;
  const a=team.find(t=>t.id===y.who);
  if(!a||!qualified(a,x.role))continue;
  const projected=total(c.list,a.id)+minutes(x.hours);
  if(strict&&projected>minutes(a.limit))continue;
  const without={list:c.list,near:c.near.filter(z=>z!==y)};
  if(reason(a,x,without))continue;
  try{
   m=prior;
   const pc=context(),source=pc.list.find(z=>z.id===y.id);
   if(!source||source.who!==a.id||exceptionFor(source))continue;
   for(const b of staff()){
    if(a.id===b.id||reason(b,source,pc))continue;
    const next=total(pc.list,b.id)+minutes(source.hours);
    if(data().strict&&next>minutes(b.limit))continue;
    const score=next-minutes(b.limit)+projected-minutes(a.limit);
    if(!best||score<best.score)best={score,current,prior,x,y,a,b,projected,next};
   }
  }finally{m=current}
 }
 return best;
}
function swapPreview(){
 const move=boundarySwap();
 if(!move)return modal('Semaine à cheval sur deux mois','<p>Aucun échange simple compatible trouvé. Les deux mois restent inchangés.</p>');
 const {current,prior,x,y,a,b,projected,next}=move;
 const details='<p>Pour couvrir '+x.code+' le '+shortDate(x.startMs)+', une vacation du mois précédent doit changer de titulaire.</p>'+
  '<p><b>'+shortDate(y.startMs)+' · '+y.code+'</b> · '+esc(a.name)+' → '+esc(b.name)+' ('+duration(next/60)+' sur '+monthName(prior)+')</p>'+
  '<p><b>'+shortDate(x.startMs)+' · '+x.code+'</b> · '+esc(a.name)+' ('+duration(projected/60)+' sur '+monthName(current)+')</p>'+
  '<small>Les totaux indiqués incluent les changements proposés. Les qualifications, les repos et le plafond hebdomadaire sont vérifiés.</small>'+
  check('Je confirme les deux modifications, y compris celle du mois précédent','bothMonths',false);
 modal('Échange entre deux mois',details,f=>{
  if(!f.has('bothMonths'))throw Error('Confirmez les deux changements pour continuer.');
  db.months[prior].plan[y.id]=b.id;
  db.months[current].plan[x.id]=a.id;
  report='Vacations mises à jour · '+shortDate(y.startMs)+' '+y.code+' et '+shortDate(x.startMs)+' '+x.code;
 },'Appliquer aux deux mois');
}
// Optimisation facultative. Chaque transfert réduit la dispersion des écarts
// sans augmenter les dépassements cumulés et sans découvrir une vacation.
function balancePlan(){
 const c=context(),team=staff(),old=data().plan,plan={...old};
 const totals=new Map(team.map(a=>[a.id,0]));
 for(const x of c.list)if(x.who)totals.set(x.who,totals.get(x.who)+minutes(x.hours));
 const before=new Map(totals);
 data().plan=plan;
 try{
  for(let pass=0;pass<12;pass++){
   let best=null;
   for(const x of c.list){
    if(!x.who||exceptionFor(x)||plan[x.id]!==old[x.id])continue;
    const a=team.find(t=>t.id===x.who);
    if(!a)continue;
    const h=minutes(x.hours),surplus=totals.get(a.id)-minutes(a.limit);
    if(surplus<=0)continue;
    for(const b of team){
     const gap=minutes(b.limit)-totals.get(b.id);
     if(surplus+gap<=h||data().strict&&gap<h||!qualified(b,x.role))continue;
     const gain=h*(surplus+gap-h);
     if((best&&gain<=best.gain)||reason(b,x,c))continue;
     best={x,a,b,h,gain};
    }
   }
   if(!best)break;
   const {x,a,b,h}=best;
   set(x,b.id);totals.set(a.id,totals.get(a.id)-h);totals.set(b.id,totals.get(b.id)+h);
  }
 }finally{data().plan=old}
 const changes=c.list.filter(x=>x.who&&x.who!==old[x.id]);
 return {plan,before,totals,changes};
}
function balancePreview(){
 const {plan,before,totals,changes}=balancePlan(),team=staff();
 if(!changes.length)return modal('Équilibrer les heures','<p>Aucun transfert simple ne réduit les écarts avec les contraintes actuelles. Le planning reste inchangé.</p>');
 const name=id=>esc(team.find(a=>a.id===id).name);
 const rows=team.filter(a=>before.get(a.id)!==totals.get(a.id)).map(a=>[name(a.id),duration(before.get(a.id)/60),duration(totals.get(a.id)/60),duration(a.limit)]);
 modal('Équilibrer les heures · '+monthName(m),'<p>'+changes.length+' changement(s) proposé(s). La couverture et les exceptions sont conservées. Les saisies manuelles ordinaires peuvent changer.</p>'+
  table(['Agent','Avant','Après','Cible'],rows)+'<ul>'+changes.map(x=>'<li>'+shortDate(x.startMs)+' '+x.code+' · '+name(data().plan[x.id])+' → '+name(x.who)+'</li>').join('')+'</ul>',
  ()=>{data().plan=plan;report=changes.length+' vacation(s) réattribuée(s) sans perte de couverture.'},'Appliquer');
}
function automaticPreview(extra=false){
 const initial=context(),current=indicators(initial),original=data().plan;
 if(initial.list.length&&!current.gaps.length)return modal('Planning complet · '+monthName(m),'<p>Les '+current.covered+' vacations sont couvertes. Les affectations sont conservées.</p><p>Pour étudier une autre organisation, utilisez « Comparer les rythmes » ou « Équilibrer les heures ».</p>'+btn('Équilibrer les heures','balance'));
 if(!staff().length||!initial.list.length)return modal('Planning à préparer','<p>Ajoutez un agent et un poste actif pour le site.</p>');
 const candidates=[];
 try{
  for(const pattern of [null,...rhythms.map(r=>r.pattern)]){
   const plan={...original};data().plan=plan;
   const c=context();
   if(pattern!==null)for(const x of c.list)if(!exceptionFor(x))set(x,null);
   distribute(c,undefined,extra,pattern||'');
   improveCoverage(c,extra);
   const changed=c.list.filter(x=>(original[x.id]||null)!==(x.who||null));
   candidates.push({plan,changed,...indicators(c)});
   if(pattern===null&&current.covered&&c.list.length===current.covered+changed.filter(x=>!original[x.id]).length&&changed.length)break;
  }
 }finally{data().plan=original}
 const viable=candidates.filter(r=>r.covered>=current.covered&&r.changed.length);
 viable.sort((a,b)=>b.covered-a.covered||a.over-b.over||a.changed.length-b.changed.length||a.longRuns-b.longRuns||a.switches-b.switches);
 const best=viable.find(r=>r.covered>current.covered||r.over<current.over);
 const allowMore=data().strict&&!extra&&(best||current).gaps.length;
 const next=allowMore?'<p>Les cibles mensuelles limitent les nouvelles affectations.</p>'+btn('Simuler avec heures supplémentaires','autoExtra'):'';
 const who=id=>esc(staff().find(a=>a.id===id)?.name||'À pourvoir');
 const title=siteName()+' · '+monthName(m);
 const summary='<p>Planning actuel · '+current.covered+' / '+initial.list.length+' vacations couvertes</p>';
 const swap=current.gaps.length&&boundarySwap()?btn('Voir un échange entre deux mois','boundary'):'';
 if(!best)return modal(title,summary+'<p>Aucune amélioration trouvée sur ce seul mois. Votre planning est conservé.</p>'+swap+next);
 const moves=best.changed.map(x=>'<li>'+shortDate(x.startMs)+' · '+x.code+' · '+who(original[x.id])+' → '+who(x.who)+'</li>').join('');
 const confirm=extra&&data().strict;
 modal(title,summary+'<p class="good">Proposition · '+best.covered+' / '+initial.list.length+' vacations couvertes · '+best.gaps.length+' à pourvoir</p>'+
  '<p>Les exceptions confirmées sont conservées. Vérifiez les changements avant validation, y compris les affectations manuelles.</p>'+
  swap+'<details '+(best.changed.length<=6?'open':'')+'><summary>'+best.changed.length+' changement(s)</summary><ul>'+moves+'</ul></details>'+
  '<p>Dépassements cumulés des cibles mensuelles · '+duration(current.over/60)+' → '+duration(best.over/60)+'</p>'+
  (confirm?check('Autoriser les dépassements de cible pour cette proposition uniquement','allowExtra',false):'')+
  '<small>Maximum 48 h par semaine. Les qualifications, les repos et les disponibilités sont vérifiés.</small>'+next,
  f=>{
   if(confirm&&!f.has('allowExtra'))throw Error('Confirmez les dépassements de cible pour appliquer cette proposition.');
   data().plan=best.plan;report=best.covered+' vacations couvertes · '+best.gaps.length+' à pourvoir';
  },'Appliquer');
}
function extraPreview(){
 const c=context(),gaps=c.list.filter(x=>!x.who);
 if(!gaps.length)return modal('Heures supplémentaires','<p>Aucune vacation à pourvoir ce mois-ci.</p>');
 const original=data().plan,proposal={...original};
 data().plan=proposal;
 try{distribute(c,undefined,true)}finally{data().plan=original}
 const added=gaps.filter(x=>x.who),left=gaps.length-added.length;
 if(!added.length)return modal('Heures supplémentaires','<p>Aucun agent disponible et qualifié pour les '+left+' vacations restantes avec les contraintes actuelles.</p>'+btn('Rechercher des permutations','autoExtra'));
 const rows=[];
 for(const a of staff()){
  const jobs=added.filter(x=>x.who===a.id);
  if(!jobs.length)continue;
  const total=c.list.reduce((n,x)=>n+(x.who===a.id?x.hours:0),0);
  const delta=jobs.reduce((n,x)=>n+x.hours,0);
  rows.push([esc(a.name),duration(delta),duration(total),duration(Math.max(0,total-a.limit))]);
 }
 const summary=added.length+' vacation(s) ajoutée(s) · '+left+' à pourvoir';
 modal('Heures supplémentaires · '+siteName()+' · '+monthName(m),
  '<p>'+summary+'</p><p>Les affectations existantes sont conservées. La cible mensuelle peut être dépassée pour cette opération. Le plafond de 48 h par semaine et les repos restent obligatoires.</p>'+
  table(['Agent','Ajout','Total mensuel','Au-delà de la cible'],rows)+
  '<small>Totaux tous postes confondus. Le dépassement de cible ne détermine pas les majorations de paie.</small>'+
  '<details><summary>Voir les vacations proposées</summary>'+added.map(x=>'<p>'+date(m,x.d)+' · '+esc(x.code)+' · '+esc(x.name)+' · '+hours(x)+' → '+esc(staff().find(a=>a.id===x.who).name)+'</p>').join('')+'</details>',
  ()=>{data().plan=proposal;report=summary},'Appliquer');
}
// Les rythmes orientent le classement des candidats, sans modifier leurs disponibilités.
const rhythms=[
 {name:'Équilibré',desc:'Répartir les heures, les nuits et les dimanches.',pattern:''},
 {name:'2 jours / 2 repos',desc:'Deux jours travaillés, puis deux jours de repos.',pattern:'TTRR'},
 {name:'Alternance 2 et 3 jours',desc:'Sur 14 jours, alterner les blocs de travail et les repos longs.',pattern:'TTRRTTTRRTTRRR'}
];
function rhythmPenalty(p,x,pattern){
 if(!pattern||p.a.cycle?.pattern)return 0;
 const index=Math.floor(x.startMs/(24*HOUR))+p.phase;
 const preferred=pattern[index%pattern.length]==='T';
 const consecutive=p.list.filter(y=>Math.abs(x.d-y.d)===1);
 return (preferred?0:.65)+(consecutive.some(y=>y.type!==x.type)?.18:0);
}
function indicators(c){
 const chosen=c.list,gaps=chosen.filter(x=>!x.who);
 let over=0,longest=0,longRuns=0,switches=0;
 for(const a of staff()){
  const work=c.list.filter(x=>x.who===a.id);
  over+=Math.max(0,work.reduce((s,x)=>s+minutes(x.hours),0)-minutes(a.limit));
  let run=0,last=null;
  for(const x of work){
   run=last&&x.d===last.d+1?run+1:1;
   if(last&&x.type!==last.type)switches++;
   if(run>3)longRuns++;
   longest=Math.max(longest,run);
   last=x;
  }
 }
 return {gaps,covered:chosen.length-gaps.length,over,longest,longRuns,switches};
}
function compareRhythms(rebuild){
 const original=data().plan,results=[];
 try{
  for(const rhythm of rhythms){
   const plan={...original};data().plan=plan;
   const c=context();
   if(rebuild)for(const x of c.list)if(!exceptionFor(x))set(x,null);
   distribute(c,undefined,false,rhythm.pattern);
   const changed=c.list.filter(x=>(original[x.id]||null)!==(x.who||null));
   results.push({rhythm,plan,changed,...indicators(c)});
  }
 }finally{data().plan=original}
 return results.sort((a,b)=>a.gaps.length-b.gaps.length||a.over-b.over||a.longRuns-b.longRuns||a.switches-b.switches||a.changed.length-b.changed.length);
}
function rhythmPanel(list,missing){
 if(!list.length||!staff().length)return '';
 const lead=missing[0];
 let advice='Toutes les vacations sont couvertes. Comparez les rythmes avant de modifier les affectations.';
 if(lead){
  const count=staff().filter(a=>qualified(a,lead.role)).length;
  const need=missing.filter(x=>x.role===lead.role&&x.type===lead.type).length;
  advice=count?need+' vacation'+(need>1?'s':'')+' de '+(lead.type==='J'?'jour':'nuit')+' en '+lead.role+' à couvrir. Vérifiez les disponibilités pour '+lead.code+' le '+shortDate(lead.startMs)+'.':
   'Aucun agent actif qualifié pour '+lead.code+'. Vérifiez les fiches ou prévoyez un renfort '+lead.role+'.';
 }
 return '<section class="coach"><div><strong>Conseil de planification</strong><p>'+esc(advice)+'</p></div><div class="coachBtns">'+
 btn('Comparer les rythmes','rhythms',missing.length?'fill':'rebuild','primary')+
 (lead?btn('Examiner '+lead.code+' · '+shortDate(lead.startMs),'gap',lead.id):btn('Équilibrer les heures','balance'))+'</div></section>';
}
function rhythmDialog(rebuild){
 const old=data().plan,now=indicators(context()),results=compareRhythms(rebuild);
 const best=results[0];
 const same=results.every(r=>Object.keys(r.plan).length===Object.keys(best.plan).length&&Object.keys(r.plan).every(id=>r.plan[id]===best.plan[id]));
 const worse=best.covered<now.covered;
 const advice=worse?'Gardez le planning actuel. Même le meilleur essai laisserait '+best.gaps.length+' vacations à pourvoir, contre '+now.gaps.length+' actuellement.':
  !best.changed.length?'Conservez les affectations actuelles.'+(now.gaps.length?' Consultez « Pourquoi ? » pour les vacations restantes.':''):
  same?'Les trois rythmes donnent les mêmes affectations avec ces contraintes.':
  'Choix conseillé · '+best.rhythm.name+' — '+best.covered+' vacations couvertes sur '+(now.covered+now.gaps.length)+'.';
 const who=id=>esc(staff().find(a=>a.id===id)?.name||'À pourvoir');
 const cards=results.map((r,i)=>{
  const pattern=r.rhythm.pattern;
  const strip=Array.from(pattern,c=>'<i class="'+(c==='T'?'on':'')+'">'+c+'</i>').join('');
  return '<label class="rhythm"><input type="radio" name="pace" value="'+i+'" '+(i===0?'checked':'')+'><span><b>'+r.rhythm.name+'</b>'+
   (!i&&!worse&&!same&&best.changed.length?'<em>Conseillé</em>':'')+'<small>'+r.rhythm.desc+'</small>'+(strip?'<span class="strip">'+strip+'</span>':'')+
   '<span class="figures">'+r.gaps.length+' à pourvoir · '+duration(r.over/60)+' au-delà des cibles · '+r.longest+' j consécutifs max. · '+r.switches+' alternances jour/nuit</span></span></label>';
 }).join('');
 const details=results.map((r,i)=>{
  const change=r.changed.map(x=>'<li>'+shortDate(x.startMs)+' · '+x.code+' · '+who(old[x.id])+' → '+who(x.who)+'</li>').join('');
  const gaps=r.gaps.slice(0,5).map(x=>shortDate(x.startMs)+' '+x.code+' ('+x.role+')').join(', ');
  return '<div class="paceDetails pace'+i+'"><strong>'+r.covered+' vacations couvertes, contre '+now.covered+' actuellement.</strong>'+
   (r.covered<now.covered?'<p class="warn">Cette proposition réduit la couverture.</p>':'')+
   (gaps?'<p>À pourvoir · '+esc(gaps)+(r.gaps.length>5?'…':'')+'</p>':'')+
   (change?'<details><summary>Vérifier les changements ('+r.changed.length+')</summary><ul>'+change+'</ul></details>':'<p>Aucun changement avec ce choix.</p>')+'</div>';
 }).join('');
 modal('Choisir un rythme','<p>'+monthName(m)+' · '+esc(siteName())+'</p>'+
  '<div class="paceMode"><strong>'+(rebuild?'Recalcul du site':'Compléter uniquement')+'</strong><p>'+(rebuild?'Les affectations du site peuvent changer, y compris les saisies manuelles. Les exceptions confirmées sont conservées.':'Les affectations actuelles sont conservées.')+'</p>'+
  (now.covered&&now.gaps.length?btn(rebuild?'Conserver les affectations':'Simuler aussi une nouvelle répartition','rhythms',rebuild?'fill':'rebuild'):'')+'</div>'+
  '<p class="'+(worse?'warn':'good')+'">'+esc(advice)+'</p><small>'+(data().strict?'Cibles mensuelles bloquées pour les nouvelles affectations.':'Dépassements des cibles mensuelles autorisés.')+'</small>'+
  '<p class="note">Priorité à la couverture, puis aux dépassements de cible, aux séries de plus de trois jours et aux changements jour/nuit. Les indicateurs des agents incluent toutes leurs vacations du mois.</p>'+
  '<div class="paces">'+cards+details+'</div>'+(results.some(r=>r.covered<now.covered)?check('J’accepte de couvrir moins de vacations avec ce choix','acceptLoss',false):'')+'<small>T = travail, R = repos. Les rythmes sont indicatifs. Les cycles individuels, les congés, les repos et les 48 h par semaine restent prioritaires.</small>',
  f=>{
   const r=results[Number(f.get('pace'))];
   if(!r)throw Error('Choisissez un rythme.');
   if(r.covered<now.covered&&!f.has('acceptLoss'))throw Error('Cette proposition laisse plus de vacations libres. Confirmez la baisse de couverture ou annulez.');
   data().plan=r.plan;
   report=r.rhythm.name+' · '+r.changed.length+' modification(s) · '+r.gaps.length+' à pourvoir';
  },'Appliquer le choix');
}
function planning(){
 const list=slots(),filled=list.filter(x=>x.who),missing=list.filter(x=>!x.who);
 const stats=[['Agents actifs',staff().length],['Vacations couvertes',filled.length+' / '+list.length],['À pourvoir',missing.length],['Heures affectées',duration(filled.reduce((n,x)=>n+x.hours,0))]];
 return '<div class="bar between siteHeading"><div><small>'+monthName(m)+'</small><h2>'+esc(siteName())+'</h2></div>'+btn(db.siteName?'Modifier le nom du site':'Nommer le site','site')+'</div>'+'<div class="stats">'+stats.map(([t,v])=>'<div><small>'+t+'</small><strong>'+v+'</strong></div>').join('')+'</div>'+
 clockNotice(list)+rhythmPanel(list,missing)+tools(btn('Ajouter un agent','agent')+btn('Ajouter un poste','post')+btn('Compléter les vacations','fill')+btn('Répartir en heures supplémentaires','extra')+btn('Répartition automatique','auto','','primary')+btn('Vider le mois','clear'))+
 '<div class="tools">'+check('Bloquer les dépassements de la cible mensuelle','strict',data().strict)+'</div>'+weeklySummary()+
 (!staff().length||!data().posts.some(active)?panel('<h3>Préparer votre planning</h3><p>Ajoutez vos agents et vos postes, puis lancez la répartition automatique. Vous pouvez aussi affecter les vacations en touchant une date.</p>'):'')+
 filled.filter(exceptionFor).map(x=>'<p class="warn">⚠ '+date(m,x.d)+' · '+x.code+' · '+esc(staff().find(a=>a.id===x.who)?.name||'')+' · '+exceptionLabel(x)+'</p>').join('')+
 (list.length?monthlyGrid(list)+legend():'')+
 (missing.length?'<details><summary>'+missing.length+' vacations à pourvoir</summary>'+missing.map(x=>'<p>'+btn('Affecter · '+date(m,x.d)+' · '+x.code+' · '+x.name+' · '+x.role,'day',x.d)+' '+btn('Pourquoi ?','gap',x.id)+'</p>').join('')+'</details>':'');
}
function day(d){
 const xs=slots().filter(x=>x.d===d),team=staff();
 const fields=xs.map((x,i)=>{
  const options=team.filter(a=>!x.who||x.who===a.id||qualified(a,x.role)).map(a=>{
   const rest=data().rest[a.id+'_'+d]||Q.cycleDay(a,m,d)==='R';
   return [a.id,a.name+' · '+a.roles.join(' / ')+(qualified(a,x.role)?'':' · ⚠ qualification à vérifier')+(rest?' · Repos':'')+(oppositeShift(a,x)?(a.type==='J'?' · Jour uniquement':' · Nuit uniquement'):'')];
  });
  return select(x.code+' · '+esc(x.name)+' · '+hours(x)+' · '+x.role,'job'+i,x.who||'',[['','À pourvoir'],...options])+
   (!x.who?check('Confirmer une exception jour/nuit, de repos planifié ou de qualification pour '+x.code,'except'+i,false):
   exceptionFor(x)?'<small class="warn">⚠ '+exceptionLabel(x)+'</small>':'');
 }).join('<br>');
 modal(date(m,d)+' · Affectations',fields+
 '<p class="note">Une exception vaut pour cette vacation uniquement. Vérifiez les habilitations requises avant la prise de poste. Le plafond de 48 h par semaine et les 11 h entre vacations restent obligatoires. La cible mensuelle peut être dépassée.</p><details><summary>Repos individuels</summary>'+team.filter(a=>!leave(a,d)).map(a=>check(esc(a.name),'r'+a.id,data().rest[a.id+'_'+d])).join('')+'</details>',f=>{
 const before=structuredClone(data()),c=context();
 try{
 for(const a of team)if(!leave(a,d))data().rest[a.id+'_'+d]=f.has('r'+a.id);
 xs.forEach((original,i)=>{
  const x=c.list.find(y=>y.id===original.id),id=f.get('job'+i);
  if(id===x.who)return;
  delete (data().exceptions??={})[x.id];
  set(x,id);
  if(!id||original.who)return;
  const a=team.find(t=>t.id===id);
  const role=!qualified(a,x.role),rest=!!data().rest[id+'_'+d]||Q.cycleDay(a,m,d)==='R';
  const period=oppositeShift(a,x);
  if(!role&&!rest&&!period)return;
  if(!f.has('except'+i))throw Error(x.code+' · '+a.name+' · '+(period?(a.type==='J'?'Jour uniquement. ':'Nuit uniquement. '):'')+'Cochez la confirmation pour cette exception.');
  data().exceptions[x.id]={id,role,rest,period,required:x.role,start:x.start,end:x.end};
 });
 for(const x of c.list.filter(x=>x.d===d&&x.who)){const a=team.find(a=>a.id===x.who),why=reason(a,x,c);if(why)throw Error(x.code+' · '+a.name+' · '+why)}
 }catch(error){db.months[m]=before;throw error}
 });
}
function timedPremium(x,rate){
 const result={night:0,sunday:0,festive:0};
 const end=minutes(x.end),midnight=+Q.date(m,x.d);
 const span=x.begin===undefined?elapsedShift({...x,hours:(end-minutes(x.start))/60},midnight+minutes(x.start)*60000):x;
 for(let t=minutes(x.start);t<end;){
  const hour=Math.floor(t/60),next=Math.min(end,(hour+1)*60);
  const paid=paidSpan(span,instant(midnight+t*60000),instant(midnight+next*60000))/60000;
  const p=P.shiftPremium(m,x.d,hour,hour+1,rate);
  for(const key of Object.keys(result))result[key]+=p[key]*paid;
  t=next;
 }
 for(const key of Object.keys(result))result[key]/=60;
 return result;
}
function pay(){
 return table(['Agent','Coeff.','Heures payées','Pauses non payées','Nuit','Dimanche','Férié','Brut estimé'],staff().map(a=>{
 const rate=P.grid[a.coefficient]/151.67;let total=0,n=0,s=0,f=0,pauses=0;
 for(const x of slots().filter(x=>x.who===a.id)){const p=timedPremium(x,rate);total+=x.hours;pauses+=x.pause||0;n+=p.night;s+=p.sunday;f+=p.festive}
 return [esc(a.name),a.coefficient,duration(total),duration(pauses/60),duration(n),duration(s),duration(f),P.euros(P.grid[a.coefficient]+rate*(n*.1+s*.1+f))];
 }))+'<p>Estimation sur une base mensuelle à temps plein, grille 2026 de la V26. Hors temps partiel, heures supplémentaires, indemnisation des CP et autres ajustements. Les nuits sont comptées au mois de départ. Les pauses non payées sont exclues des heures et des majorations. La base mensuelle reste fixe.</p>';
}
function render(){
 const prev=document.querySelector('.schedule'),left=prev?.scrollLeft||0,top=prev?.scrollTop||0;
 $('tabs').innerHTML=tabs.map((x,i)=>btn(x,'tab',i,i===tab?'active':'')).join('');
 const g=data();let html='';
 if(tab===0)html=planning();
 if(tab===1||tab===2){
 const people=tab===1,k=people?'agent':'post',list=people?g.agents:g.posts;
 html='<div class="bar between"><h2>'+tabs[tab]+' · '+monthName(m)+'</h2>'+btn(people?'Ajouter un agent':'Ajouter un poste',k,'','primary')+'</div><p class="note">Les nouveaux mois reprennent les paramètres du mois précédent. '+(people?'Les horaires, jours et blocages peuvent aussi être reportés sur les mois déjà préparés. Les CP sont communs à tous les mois.':'')+'</p>'+
 (list.length?list.map(a=>panel('<div class="bar between"><strong>'+esc(a.name)+(active(a)?'':' · Inactif')+'</strong>'+tools(btn('Paramètres',k,a.id)+btn(active(a)?'Désactiver':'Réactiver','toggle',a.id))+'</div>'+(people?'<p>'+a.roles.join(' / ')+(a.shiftRef?' · '+esc(scheduleOptions(a).find(([ref])=>ref===a.shiftRef)[1]):a.only0714?' · 07 h – 14 h du lundi au samedi':a.only?' · 06 h – 18 h':'')+' · '+a.limit+' h · '+a.coefficient+(a.blockHoliday?' · Fériés bloqués':'')+(a.blockWeekend?' · Week-ends bloqués':'')+'</p>'+ (db.leave[a.id]||[]).map(r=>'<span class="chip cp">CP</span> '+r.start+' → '+r.end).join('<br>'):(active(a)?positions().filter(x=>x.postId===a.id):positions({posts:[{...a,active:true}]})).map(x=>'<p>'+(active(a)?badge(x):x.type==='J'?'Jour':'Nuit')+' '+hours(x)+' · '+x.role+' · '+(x.days==='monSat'?'Lundi au samedi':Q.serviceDayLabel(x.days))+' · '+Q.holidayLabel(x.holiday)+'</p>').join('')))).join(''):panel('Aucun élément enregistré pour ce mois.'));
 }
 if(tab===3)html='<h2>Planning annuel · '+m.slice(0,4)+'</h2>'+table(['Mois','Agents','Vacations couvertes','À pourvoir','Heures'],Array.from({length:12},(_,i)=>{
 const v=m.slice(0,5)+pad(i+1),h=db.months[v],link=btn(monthName(v),'month',v);if(!h)return [link,'À préparer','—','—','—'];
 const list=slots(v),taken=list.filter(x=>x.who);return [link,h.agents.filter(active).length,taken.length+' / '+list.length,list.length-taken.length,compact(taken.reduce((n,x)=>n+x.hours,0))]
 }))+'<p>Ouvrez un mois pour le préparer à partir de la dernière équipe enregistrée.</p>';
 if(tab===4)html='<h2>Salaires · '+monthName(m)+'</h2>'+pay();
 if(tab===0||tab===1)html=scheduleRecovery()+html;
 $('view').innerHTML=(report?panel('<div style="white-space:pre-line" role="status">'+esc(report)+'</div>'):'')+html;report='';
 const current=document.querySelector('.schedule');if(current){current.scrollLeft=left;current.scrollTop=top;}
}
function download(name,content,type){
 const a=document.createElement('a');a.href=URL.createObjectURL(new Blob([content],{type}));a.download=name;a.click();setTimeout(()=>URL.revokeObjectURL(a.href),3000);
}
function changeMonth(v){if(!Q.lengthOf(v)){$('month').value=m;return}openMonth(v);tab=0;save();render()}
$('month').onchange=e=>changeMonth(e.target.value);
document.onchange=e=>{if(e.target.name==='strict'){data().strict=e.target.checked;save()}};
document.onclick=e=>{
 const b=e.target.closest('button[data-act]');if(!b)return;const {act,id}=b.dataset;
 if(act==='close')return dialog.close();
 if(act==='addcp')return $('periods').insertAdjacentHTML('beforeend',cpRow());
 if(act==='delcp')return b.closest('.cpRow').remove();
 if(act==='agent'||act==='recover')return agent(id,act==='recover');
 if(act==='post')return post(id);
 if(act==='day')return day(+id);
 if(act==='prev'||act==='next'||act==='month')return changeMonth(act==='prev'?previous(m):act==='next'?following(m):id);
 if(act==='print')return window.print();
 if(act==='tab'){tab=+id}
 if(act==='balance')return balancePreview();
 if(act==='boundary')return swapPreview();
 if(act==='site')return editSite();
 if(act==='toggle'){
 const x=(tab===1?data().agents:data().posts).find(a=>a.id===id);
 return modal((active(x)?'Désactiver ':'Réactiver ')+x.name,'<p>Pour '+monthName(m)+', les vacations incompatibles seront libérées.</p>',()=>{x.active=!active(x);report=clean(context())+' affectation(s) libérée(s).'},'Confirmer');
 }
 if(act==='rhythms')return rhythmDialog(id==='rebuild');
 if(act==='gap')return explainGap(id);
 if(act==='extra')return extraPreview();
 if(act==='auto'||act==='autoExtra')return automaticPreview(act==='autoExtra');

 if(['fill','clear'].includes(act)){
 if(!staff().length||!slots().length)return modal('Planning à préparer','<p>Ajoutez un agent et un poste actif pour le site.</p>');
 const before=structuredClone(data().plan),c=context(),xs=c.list;
 const proposal={...before};data().plan=proposal;
 try{
  if(act==='clear')xs.forEach(x=>set(x,null));
  if(act!=='clear')distribute(c);
 }finally{data().plan=before}
 const missing=xs.filter(x=>!x.who).length;
 return modal(siteName()+' · '+monthName(m),'<p>'+(act==='clear'?'Les vacations du mois seront libérées.':'Les affectations en place sont conservées.')+'</p><p>'+ (xs.length-missing)+' / '+xs.length+' vacations couvertes · '+missing+' à pourvoir</p><small>48 h maximum par semaine, un seul poste par jour, repos de 11 h entre vacations, selon les qualifications et disponibilités saisies.</small>',()=>{data().plan=proposal},'Appliquer');
 }
 if(act==='backup')return download('Planning-Pro-'+m+'.json',JSON.stringify(db),'application/json');
 if(act==='restore')return $('file').click();
 if(act==='csv')return download('Planning-'+m+'.csv','\uFEFF'+exportRows().map(row=>row.map(v=>'"'+String(v).replace(/^[=+@-]/,"'$&").replaceAll('"','""')+'"').join(';')).join('\r\n'),'text/csv');
 render();save();
};
$('file').onchange=async e=>{
 const f=e.target.files[0];if(!f)return;e.target.value='';
 try{
 const x=JSON.parse(await f.text()),migrated=migrateSecurity(x);
 const validID=v=>typeof v==='string'&&/^[a-f0-9-]{36}$/.test(v);
 for(const g of Object.values(x.months)){
  if(!g.agents.every(a=>validID(a.id)&&(a.shiftRef===undefined||typeof a.shiftRef==='string'&&a.shiftRef[0]===a.type&&validID(a.shiftRef.slice(1)))&&Array.isArray(a.roles)&&['both','weekday','weekend'].includes(a.days)&&['both','J','N'].includes(a.type))||
   !g.posts.every(p=>validID(p.id)&&typeof p.name==='string'&&p.shifts.every(t=>['normal','yes','no'].includes(t.holiday)&&['both','weekday','weekend','monSat'].includes(t.days)&&validPause(t)&&minutes(t.hours)===minutes(t.end)-minutes(t.start)&&t.hours>=1&&(t.type!=='J'||t.end<=24)&&t.hours<=12&&t.start>=0&&t.start<24))||
   !Object.values(g.plan).every(v=>g.agents.some(a=>a.id===v)))throw Error();
 }
 if((x.siteName!==undefined&&(typeof x.siteName!=='string'||x.siteName.length>60))||x.version!==1||!Q.lengthOf(x.current)||!x.months[x.current]||!Object.values(x.leave).every(Q.paidLeaveOK))throw Error();
 for(const [v,g] of Object.entries(x.months)){
 if(!Q.lengthOf(v)||!g.rest||!g.plan||!g.agents.every(a=>typeof a.name==='string'&&a.roles.every(r=>roles.includes(r))&&Q.cycleOK(a.cycle)&&Object.hasOwn(P.grid,a.coefficient)&&Number.isFinite(a.limit))||!g.posts.every(p=>roles.includes(p.role)&&Number.isInteger(p.number)&&p.shifts.every(t=>['J','N'].includes(t.type)&&[t.start,t.end,t.hours].every(minuteAligned)&&Number.isInteger(t.count)&&t.count>0&&(t.crew===undefined?t.count<=30:Array.isArray(t.crew)&&t.crew.length===roles.length&&t.crew.every((n,i)=>Number.isInteger(n)&&n>=0&&n<=(i===0?60:30))&&t.crew.reduce((a,b)=>a+b,0)===t.count))))throw Error();
 }
 modal('Restaurer la sauvegarde',(migrated?'<p>'+migrationNote+'</p>':'')+'<p>Les '+Object.keys(x.months).length+' mois du fichier remplaceront les données locales de Planning professionnel.</p>',()=>{db=x;blocked=false;openMonth(db.current);tab=0},'Restaurer');
 }catch{modal('Fichier non reconnu','<p>Choisissez une sauvegarde JSON de Planning professionnel.</p>')}
};
openMonth(m);render();save();

// Feuilles A4 indépendantes du défilement de la grille à l’écran.
function printMonth(){
 const all=slots(),list=all,team=staff(),places=positions();
 const days=Array.from({length:Q.lengthOf(m)},(_,d)=>d);
 const byDay=days.map(d=>list.filter(x=>x.d===d));
 const total=xs=>compact(xs.reduce((n,x)=>n+x.hours,0));
 const cols=days.map(d=>Q.holiday(m,d)?'fest':Q.weekday(m,d)>=5?'off':'');
 const row=(cls,label,role,cell,end)=>'<tr class="'+cls+'"><td class="who"><b>'+label+'</b></td><td class="role">'+role+'</td>'+days.map(d=>{
  const [value,style='']=cell(d);
  return '<td class="'+cols[d]+' '+style+'">'+value+'</td>';
 }).join('')+'<td><b>'+end+'</b></td></tr>';
 const header='<table><colgroup><col style="width:39mm"><col style="width:18mm"><col span="'+days.length+'"><col style="width:12mm"></colgroup><thead><tr><th>Agent</th><th>Qualification</th>'+
 days.map(d=>'<th class="'+cols[d]+'">'+['Lu','Ma','Me','Je','Ve','Sa','Di'][Q.weekday(m,d)]+'<br>'+pad(d+1)+(Q.holiday(m,d)?'†':'')+'</th>').join('')+'<th>Heures</th></tr></thead><tbody>';
 const gaps=list.filter(x=>!x.who);
 const openRow=row('sum','À pourvoir','Vacations',d=>[byDay[d].filter(x=>!x.who).length||'–','open'],gaps.length);
 const totalRow=row('sum','Heures payées','Site',d=>[total(byDay[d].filter(x=>x.who))],total(list.filter(x=>x.who)));
 const rows=team.map(a=>{
  const jobs=all.filter(x=>x.who===a.id);
  return row('person',esc(a.name),a.roles.map(esc).join('<br>'),d=>{
   const x=jobs.find(y=>y.d===d);
   if(x)return ['<b>'+x.code+(exceptionFor(x)?'*':'')+'</b><br>'+clock(x.start)+'<br>'+clock(x.end),'shift '+(x.type==='J'?'dayJob':'nightJob')];
   if(leave(a,d))return ['CP','leave'];
   return [data().rest[a.id+'_'+d]||Q.cycleDay(a,m,d)==='R'?'R':''];
  },total(jobs));
 });
 const stamp=new Date().toLocaleString('fr-FR',{timeZone:'Europe/Paris',dateStyle:'short',timeStyle:'short'});
 const keys=places.map(x=>'<div class="'+(x.type==='N'?'nkey':'')+'"><b>'+x.code+'</b> · '+esc(x.name)+' · '+esc(x.role)+' · '+hours(x)+'</div>');
 const tail='<div class="tail">'+clockNotice(list).replace('<p class="note">','').replace('</p>','<br>')+'J · Jour &nbsp; N · Nuit &nbsp; CP · Congés payés &nbsp; R · Repos &nbsp; † · Férié &nbsp; * · Exception manuelle, vérifier les habilitations  &nbsp; | &nbsp; Totaux du site sur toutes les pages. Nuits au jour de départ.</div>';
 const lines=places.reduce((n,x,i)=>i%3?n:n+Math.max(...places.slice(i,i+3).map(t=>Math.ceil((t.name.length+28+(t.pause?45:0))/52))),0);
 const capacity=Math.max(1,Math.min(14,15-Math.ceil(lines/3)-(team.some(a=>a.name.length>49)?2:0)));
 const pages=Math.max(1,Math.ceil(rows.length/capacity)),size=Math.ceil(rows.length/pages);
 return Array.from({length:pages},(_,i)=>'<section class="sheet"><div class="mast"><span>CALEPIN SSIAP<br><strong>'+esc(siteName())+'</strong></span><b>Planning · '+monthName(m)+'</b><span>Page '+(i+1)+' / '+pages+'<br>Édité le '+stamp+'</span></div>'+header+openRow+rows.slice(i*size,(i+1)*size).join('')+totalRow+'</tbody></table><div class="keys">'+keys.join('')+'</div>'+tail+'</section>').join('');
}
if(typeof window!=='undefined'){
 window.addEventListener('beforeprint',()=>{$('paper').innerHTML=tab===0?printMonth():''});
 window.addEventListener('afterprint',()=>{$('paper').innerHTML=''});
}
