"use strict";
// Campagne industrielle. Les coûts, les durées et les postes sont des règles de jeu fictives.
const Quart = (() => {
  const zones=["PC incendie","Poste de garde","Énergie","Production","Entrepôt","Quais"];
  const team=["Aïcha","Malik","Jade","Linh","Hugo","Idriss"];
  const roles=["SSIAP","APS"];
  const nights=["Démarrage de ligne","Maintenance de nuit","Expéditions intensives"];
  // Coordonnées en mètres dans l’emprise fictive de 250 × 200 m. Allée transversale à y=90.
  const positions=[[42,134],[125,134],[42,44],[125,44],[208,44],[208,134]];
  const base=[0,0,0,1,1,1];
  const events=[
    [
      ["Veille au PC incendie","Assurez la permanence du PC et la liaison avec les équipes de terrain."],
      ["Relève du PC","Après deux tours au PC, choisissez un autre agent SSIAP ou un renfort."]
    ],[],[],[
      ["Tenue du poste de garde","Maintenez une présence à l’entrée pour accueillir les équipes et les transporteurs."],
      ["Relève de la garde","Après deux tours à l’entrée, choisissez un autre agent APS ou un renfort."]
    ],[
      ["Voyant en défaut","Le service technique demande un appui pour le suivi du tableau du local énergie."],
      ["Fin de chantier","Les travaux de tuyauterie viennent de se terminer. Une visite de fin de chantier est prévue."],
      ["Accès aux équipements","Des caisses encombrent le passage près de la chaufferie."],
      ["Inspection des locaux","L’équipe de maintenance sollicite le service incendie pour sa visite programmée."]
    ],[
      ["Badge de maintenance","Un intervenant attend son référent devant le local des pompes."],
      ["Portillon ouvert","La supervision signale un accès resté ouvert à la fin de la ronde."],
      ["Changement de prestataire","Deux équipes se présentent pour la même intervention."],
      ["Clôture endommagée","Une anomalie a été signalée sur la clôture nord-ouest."]
    ],[
      ["Ligne en démarrage","Le responsable d’atelier attend le passage du service incendie."],
      ["Porte coupe-feu en défaut","Un défaut de fermeture est signalé à la sortie de l’atelier."],
      ["Passage encombré","Un lot de pièces déborde sur une voie de circulation."],
      ["Arrêt technique","La mise à l’arrêt de la ligne modifie le programme de surveillance."]
    ],[
      ["Accès à l’atelier","Le lecteur de badges de l’atelier est indisponible."],
      ["Sortie d’équipe","Un groupe d’intérimaires demande à être orienté vers la sortie."],
      ["Inventaire des outils","Le responsable signale un écart dans son inventaire."],
      ["Départ du sous-traitant","Le chef de ligne demande une présence au départ des prestataires."]
    ],[
      ["Stockage provisoire","Un arrivage de palettes réduit la largeur d’une allée."],
      ["Éclairage en défaut","Un bloc d’éclairage est signalé en défaut dans la réserve."],
      ["Aire de charge","Le service technique a programmé une visite des postes de charge."],
      ["Contrôle des accès de secours","La disposition des rayonnages vient de changer."]
    ],[
      ["Porte de réserve","La fermeture du stock de pièces n’est pas confirmée."],
      ["Retrait exceptionnel","Le magasinier attend un prestataire pour une pièce urgente."],
      ["Colis manquant","Le responsable souhaite une présence pendant un second comptage."],
      ["Badge oublié","Un visiteur a laissé son badge au magasin après son départ."]
    ],[
      ["Voie encombrée","Des emballages sont signalés près de la voie de desserte."],
      ["Quai en travaux","Le responsable demande une visite du chantier avant la reprise."],
      ["Local de tri","Une accumulation de cartons est signalée à la fermeture du local."],
      ["Changement de zone","Un chargement a été déplacé près des équipements de secours."]
    ],[
      ["Livraison hors créneau","Un poids lourd est arrivé en avance. L’exploitation demande un agent sur place."],
      ["Scellé à vérifier","Le transporteur signale un écart sur sa fiche de chargement."],
      ["Affluence aux quais","Trois conducteurs attendent leur emplacement de livraison."],
      ["Départ tardif","Le dernier transporteur attend un accompagnement vers la sortie."]
    ]
  ];
  const upgrades=[
    ["Salle de repos","Une pause rend 3 points d’énergie au lieu de 2.",480],
    ["Véhicule de liaison","Supprime le surcoût en énergie des trajets de plus de 150 m.",620],
    ["Prime de mission","Chaque intervention mobile réussie rapporte 25 € de plus.",550],
    ["Équipe de réserve","Le renfort revient à 110 € au lieu de 210 €.",390]
  ];
  const hours=["20 h 00","22 h 00","00 h 00","02 h 00","04 h 00","06 h 00","08 h 00"];
  const counts=[4,4,4,5,4,5, 4,5,5,4,5,5, 5,5,6,5,5,6];
  const night=s=>1+Math.floor(s.turn/6);
  const relief=s=>s.tools[3]?110:210;
  const role=i=>Math.floor(i/3);
  const distance=(s,i,z)=>{
    const [x,y]=positions[s.last[i]], [u,v]=positions[z];
    return s.last[i]===z?0:Math.abs(x-u)+Math.abs(y-90)+Math.abs(v-90);
  };
  const price=(s,z,i)=>1+Number(!!task(s,z)?.hard)+Number(!s.tools[1]&&distance(s,i,z)>150);
  const random=s=>(s.seed=(Math.imul(s.seed,1664525)+1013904223)>>>0)/4294967296;
  function deal(s){
    const first=s.turn===0, pool=[2,3,4,5], recent=s.jobs;
    s.orders=team.map(()=>-1);
    s.temps=[];
    s.jobs=[0,1].map(r=>{
      const i=s.last.findIndex((z,k)=>z===r&&s.stints[k]>0);
      if(i>=0&&s.stints[i]<2&&s.energy[i]>0)s.orders[i]=r;
      return {z:r,r,e:Number(i>=0&&s.stints[i]===2),hard:false};
    });
    const lead=first?0:Math.floor(random(s)*2);
    for(let i=0;i<counts[s.turn]-2;i++){
      const r=(lead+i)%2;
      const priority=[3,2,5][night(s)-1];
      const z=pool.splice(first?(i?2:1):i===0&&random(s)<.6?pool.indexOf(priority):Math.floor(random(s)*pool.length),1)[0];
      let e=first?0:Math.floor(random(s)*4);
      if(recent.some(m=>m.r===r&&m.z===z&&m.e===e))e=(e+1)%4;
      s.jobs.push({z,r,e,hard:s.turn>=2&&(i===0||i===2&&s.turn>=9)});
    }
  }
  function create(seed=Date.now()){
    const s={seed:seed>>>0,turn:0,coins:850,health:[80,80],energy:team.map(()=>4),
      stints:team.map(()=>0),last:base.slice(),tools:[false,false,false,false],
      jobs:[],log:[],hits:0,total:0,points:0,finish:"",break:false};
    deal(s);
    return s;
  }
  const task = (s,z) => s.jobs.find(j=>j.z===z);
  const covered = (s,z) => s.orders.includes(z)||s.temps.includes(z);
  function reason(s,i,z){
    if(s.finish||s.break)return "La vacation est terminée.";
    if(s.orders[i]===z)return "";
    if(covered(s,z))return "Zone déjà couverte. Retirez d’abord l’affectation.";
    const m=task(s,z);
    if(m && m.r!==role(i))return "Cette mission demande un agent "+roles[m.r]+".";
    if(z<2&&s.stints[i]>=2)return "Relève obligatoire. Choisissez un autre agent pour ce poste.";
    if(s.energy[i]<price(s,z,i))return "Énergie insuffisante. Laissez cet agent se reposer.";
    return "";
  }
  function assign(s,i,z){
    if(!Number.isInteger(i)||i<0||i>=6||!Number.isInteger(z)||z<0||z>=6||reason(s,i,z))return false;
    s.orders[i]=s.orders[i]===z ? -1 : z;
    return true;
  }
  function reserve(s,z){
    if(s.finish||s.break||!task(s,z))return false;
    if(s.temps.includes(z)){s.temps.splice(s.temps.indexOf(z),1);return true;}
    if(covered(s,z)||s.coins<(s.temps.length+1)*relief(s))return false;
    s.temps.push(z);
    return true;
  }
  function buy(s,i){
    if(s.finish||s.break||!upgrades[i]||s.tools[i]||s.coins-s.temps.length*relief(s)<upgrades[i][2])return false;
    s.tools[i]=true;
    s.coins-=upgrades[i][2];
    s.log.unshift({turn:s.turn,note:upgrades[i][0]+" · −"+upgrades[i][2]+" €"});
    return true;
  }
  function handover(s){
    return {stints:s.orders.map((z,i)=>z===role(i)?s.stints[i]+1:0),
      last:s.orders.map((z,i)=>z<0?base[i]:z)};
  }
  function incoming(s){
    if(s.turn%6===5||s.finish||s.break)return [];
    // Preview the same deterministic draw without consuming the campaign seed.
    const copy={...s,...handover(s),energy:forecast(s).energy,turn:s.turn+1};
    deal(copy);
    return copy.jobs;
  }
  function forecast(s){
    const changes=[0,0], misses=[], patrols=[];
    let points=0, income=0;
    for(const j of s.jobs){
      if(covered(s,j.z)){
        changes[j.r]+=j.z<2?1:2;
        points+=j.z<2?50:j.hard?150:100;
        income+=j.z<2?35:(j.hard?85:65)+(s.tools[2]?25:0);
      }else{
        changes[j.r]-=j.z<2?25:j.hard?18:12;
        misses.push(zones[j.z]);
      }
    }
    const energy=s.orders.map((z,i)=>{
      if(z===-1)return Math.min(4,s.energy[i]+(s.tools[0]?3:2));
      const m=task(s,z);
      if(!m){changes[role(i)]+=3;patrols.push(zones[z]);points+=25;}
      return s.energy[i]-price(s,z,i);
    });
    const fee=185+s.temps.length*relief(s);
    const health=s.health.map((v,i)=>Math.min(100,Math.max(0,v+changes[i])));
    return {hits:s.jobs.length-misses.length,misses,patrols,energy,health,points,income,fee,net:income-fee};
  }
  function advance(s){
    if(s.finish||s.break)return;
    const f=forecast(s);
    const roster=s.orders.map((z,i)=>team[i]+" · "+(z<0?"Repos":zones[z]+" ("+distance(s,i,z)+" m)"));
    s.temps.forEach(z=>roster.push("Renfort "+roles[task(s,z).r]+" · "+zones[z]));
    Object.assign(s,handover(s));
    s.log.unshift({turn:s.turn,roster,total:s.jobs.length,hits:f.hits,misses:f.misses,net:f.net,patrols:f.patrols,
      delta:f.health.map((n,i)=>n-s.health[i])});
    s.coins+=f.net;s.health=f.health;s.energy=f.energy;s.points+=f.points;
    s.hits+=f.hits;s.total+=s.jobs.length;
    s.orders.fill(-1);s.temps=[];
    if(s.health.includes(0))s.finish="Service interrompu";
    else if(s.coins<0)s.finish="Budget épuisé";
    else if(s.turn===17)s.finish=s.health.every(v=>v>=60)?"Contrat renouvelé":"Contrat non renouvelé";
    else if(s.turn%6===5)s.break=true;
    else {s.turn++;deal(s);}
    return f;
  }
  function nextNight(s){
    if(!s.break||s.finish)return;
    s.break=false;s.energy.fill(4);s.stints.fill(0);s.last=base.slice();s.turn++;deal(s);
  }
  function valid(s){
    const n=(v,max)=>Number.isInteger(v)&&v>=0&&v<=max;
    const array=(a,len,f)=>Array.isArray(a)&&a.length===len&&a.every(f);
    if(!s||!n(s.turn,17)||!n(s.seed,4294967295)||!n(s.coins+185,10000)||!n(s.points,20000)
      ||!n(s.hits,108)||!n(s.total,108)||!array(s.health,2,v=>n(v,100))||!array(s.energy,6,v=>n(v,4))
      ||!array(s.last,6,z=>n(z,5))||!array(s.stints,6,x=>n(x,2))
      ||!array(s.tools,4,v=>typeof v==="boolean")||!Array.isArray(s.log)||s.log.length>22
      ||!s.log.every(l=>l&&n(l.turn,17)&&(typeof l.note==="string"||(n(l.hits,6)&&n(l.total,6)&&Array.isArray(l.roster)&&Number.isInteger(l.net)&&Array.isArray(l.misses)&&Array.isArray(l.patrols)&&Array.isArray(l.delta))))
      ||!array(s.jobs,counts[s.turn],(j,k)=>j&&n(j.z,5)&&(k<2?j.z===k&&j.r===k&&j.e<2:j.z>=2)&&n(j.r,1)&&n(j.e,3)&&typeof j.hard==="boolean")
      ||new Set(s.jobs.map(j=>j.z)).size!==s.jobs.length||typeof s.break!=="boolean"||typeof s.finish!=="string"
      ||!array(s.orders,6,z=>z===-1||n(z,5))||!Array.isArray(s.temps)||!s.temps.every(z=>n(z,5)&&task(s,z)))return false;
    const all=s.orders.filter(z=>z!==-1).concat(s.temps);
    return new Set(all).size===all.length && s.orders.every((z,i)=>z===-1||((!task(s,z)||task(s,z).r===role(i))&&(z>=2||s.stints[i]<2)&&price(s,z,i)<=s.energy[i]));
  }
  return {nights,positions,distance,zones,team,roles,events,upgrades,hours,night,relief,price,role,create,task,covered,reason,assign,reserve,buy,incoming,forecast,advance,nextNight,valid};
})();
if(typeof module!=="undefined")module.exports=Quart;
