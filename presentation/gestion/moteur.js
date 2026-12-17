"use strict";
// Moteur sans DOM. Toutes les valeurs économiques et les durées sont fictives.
const Quart = (() => {
  const zones = ["Hôtel", "Galerie", "Atrium", "Parking", "Quai"];
  const team = ["Aïcha", "Malik", "Linh", "Hugo"];
  const roles = ["SSIAP", "APS"];
  const events = [
    [
      ["Porte coupe-feu bloquée", "La réception signale une cale au troisième étage."],
      ["Détecteur en défaut", "Un voyant technique apparaît au poste de sécurité."],
      ["Couloir encombré", "Des chariots de linge occupent le palier."],
      ["Exercice de nuit", "La direction réclame un bilan de l’exercice incendie."]
    ], [
      ["Accès au spa", "Un groupe se présente après la fermeture."],
      ["Clé perdue", "La réception demande un appui pour un badge égaré."],
      ["Séminaire tardif", "Les derniers invités cherchent leur sortie."],
      ["Bruit à l’étage", "Des clients demandent une médiation."]
    ], [
      ["Stock dans une allée", "Le réassort gêne le passage près des boutiques."],
      ["Contrôle des dégagements", "Une vitrine temporaire modifie les circulations."],
      ["Travaux de nuit", "Une boutique rénove sa devanture ce soir."],
      ["Balisage éteint", "Un commerçant signale une anomalie d’éclairage."]
    ], [
      ["Fermeture des boutiques", "Des clients sont encore présents dans la galerie."],
      ["Alarme de vitrine", "Le gérant demande une présence devant son magasin."],
      ["Objet oublié", "Une boutique signale un sac dans l’espace commun."],
      ["Passage du personnel", "Les équipes de nettoyage arrivent ensemble."]
    ], [
      ["Décor de réception", "Des tentures viennent d’être installées dans le hall."],
      ["Vérification du hall", "Une exposition change la disposition du mobilier."],
      ["Accès aux équipements", "Un stand vient de prendre place devant une armoire."],
      ["Montage de scène", "L’organisateur sollicite le service incendie."]
    ], [
      ["Affluence à l’entrée", "Deux cars de visiteurs arrivent en même temps."],
      ["Invitation manquante", "Un exposant attend à l’accueil sans son invitation."],
      ["Point de rencontre", "Un visiteur cherche son groupe dans le hall."],
      ["Soirée privée", "Le concert se termine, les groupes se croisent."]
    ], [
      ["Accès de secours", "Des plots temporaires viennent d’être déplacés."],
      ["Contrôle des bornes", "Un voyant inhabituel est signalé dans la zone de recharge."],
      ["Local technique", "Une intervention de maintenance se termine au niveau bas."],
      ["Ventilation en défaut", "Un message technique concerne le niveau souterrain."]
    ], [
      ["Barrière en panne", "Des voitures attendent devant la borne de sortie."],
      ["Flux de véhicules", "Un groupe de taxis se présente au dépose-minute."],
      ["Accès réservé", "Un véhicule est annoncé sur une place privative."],
      ["Retour aux véhicules", "Le dernier spectacle vient de se terminer."]
    ], [
      ["Cartons accumulés", "Des emballages restent près du local de tri."],
      ["Réserve encombrée", "Une livraison dépasse la zone de stockage prévue."],
      ["Ronde de fermeture", "Un prestataire termine sa journée au dépôt."],
      ["Porte en défaut", "Le poste signale une anomalie sur la porte de la réserve."]
    ], [
      ["Livraison imprévue", "Un transporteur arrive en dehors de son créneau."],
      ["Badge non reconnu", "Le lecteur du quai refuse un badge prestataire."],
      ["Retrait de matériel", "Une équipe vient récupérer une commande volumineuse."],
      ["Registre incomplet", "Une entreprise a changé la liste de ses intervenants."]
    ]
  ];
  const upgrades = [
    ["Salle de repos", "Une pause rend 2 points d’énergie au lieu de 1.", 480],
    ["Formation d’équipe", "Les missions renforcées ne coûtent plus qu’un point d’énergie.", 560],
    ["Contrat de service", "Chaque mission réussie rapporte 25 € de plus.", 420],
    ["Équipe de réserve", "Les renforts coûtent 90 € au lieu de 210 €.", 350]
  ];
  const hours = ["20 h 00", "22 h 00", "00 h 00", "02 h 00", "04 h 00", "06 h 00", "08 h 00"];
  const counts = [2,2,3,2,3,3, 3,3,3,4,3,4, 3,4,4,3,4,4];
  const night = s => 1 + Math.floor(s.turn/6);
  const relief = s => s.tools[3] ? 90 : 210;
  const price = (s,m) => m && m.hard && !s.tools[1] ? 2 : 1;
  const role = i => Math.floor(i/2);
  const random = s => (s.seed = (Math.imul(s.seed,1664525)+1013904223)>>>0)/4294967296;
  function deal(s) {
    const pool = zones.map((_,i)=>i);
    const first = s.turn===0;
    const start = first ? 0 : Math.floor(random(s)*2);
    const recent = s.jobs;
    s.jobs = Array.from({length:counts[s.turn]}, (_,i)=>{
      const r = (start + (i===3 && [9,14,16].includes(s.turn) ? 0 : i))%2;
      const z = pool.splice(first ? (i===0?0:1) : Math.floor(random(s)*pool.length),1)[0];
      const last = recent.find(m=>m.z===z&&m.r===r);
      let e = first ? 0 : Math.floor(random(s)*4);
      if(last && e===last.e)e=(e+1)%4;
      return {z,r,e,hard: s.turn>=2 && (i===0 || (i===2 && s.turn>=8))};
    });
    s.orders = [-1,-1,-1,-1];
    s.temps = [];
  }
  function create(seed=Date.now()){
    const s = {seed:seed>>>0,turn:0,coins:850,health:[80,80],energy:[3,3,3,3],
      tools:[false,false,false,false], jobs:[],log:[],hits:0,total:0,points:0,finish:"",break:false};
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
    if(s.energy[i]<price(s,m))return "Énergie insuffisante. Laissez cet agent se reposer.";
    return "";
  }
  function assign(s,i,z){
    if(!Number.isInteger(i)||i<0||i>=4||!Number.isInteger(z)||z<0||z>=5||reason(s,i,z))return false;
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
    if(s.finish||!upgrades[i]||s.tools[i]||s.coins-s.temps.length*relief(s)<upgrades[i][2])return false;
    s.tools[i]=true;
    s.coins-=upgrades[i][2];
    s.log.unshift({turn:s.turn,note:upgrades[i][0]+" · −"+upgrades[i][2]+" €"});
    return true;
  }
  function incoming(s){
    if(s.turn%6===5||s.finish||s.break)return [];
    // Preview the same deterministic draw without consuming the campaign seed.
    const copy={...s,turn:s.turn+1};
    deal(copy);
    return copy.jobs;
  }
  function forecast(s){
    const changes=[0,0], misses=[], patrols=[];
    let points=0, income=0;
    for(const j of s.jobs){
      if(covered(s,j.z)){
        changes[j.r]+=2;
        points+=j.hard?150:100;
        income+=(j.hard?85:65)+(s.tools[2]?25:0);
      }else{
        changes[j.r]-=j.hard?18:12;
        misses.push(zones[j.z]);
      }
    }
    const energy=s.orders.map((z,i)=>{
      if(z===-1)return Math.min(3,s.energy[i]+(s.tools[0]?2:1));
      const m=task(s,z);
      if(!m){changes[role(i)]+=3;patrols.push(zones[z]);points+=25;}
      return s.energy[i]-price(s,m);
    });
    const fee=145+s.temps.length*relief(s);
    const health=s.health.map((v,i)=>Math.min(100,Math.max(0,v+changes[i])));
    return {hits:s.jobs.length-misses.length,misses,patrols,energy,health,points,income,fee,net:income-fee};
  }
  function advance(s){
    if(s.finish||s.break)return;
    const f=forecast(s);
    s.log.unshift({turn:s.turn,total:s.jobs.length,hits:f.hits,misses:f.misses,net:f.net,patrols:f.patrols,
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
    s.break=false;s.energy.fill(3);s.turn++;deal(s);
  }
  function valid(s){
    const n=(v,max)=>Number.isInteger(v)&&v>=0&&v<=max;
    const array=(a,len,f)=>Array.isArray(a)&&a.length===len&&a.every(f);
    if(!s||!n(s.turn,17)||!n(s.seed,4294967295)||!n(s.coins+150,10000)||!n(s.points,20000)
      ||!n(s.hits,60)||!n(s.total,60)||!array(s.health,2,v=>n(v,100))||!array(s.energy,4,v=>n(v,3))
      ||!array(s.tools,4,v=>typeof v==="boolean")||!Array.isArray(s.log)||s.log.length>22
      ||!s.log.every(l=>l&&n(l.turn,17)&&(typeof l.note==="string"||(n(l.hits,4)&&n(l.total,4)&&Number.isInteger(l.net)&&Array.isArray(l.misses)&&Array.isArray(l.patrols)&&Array.isArray(l.delta))))
      ||!array(s.jobs,counts[s.turn],j=>j&&n(j.z,4)&&n(j.r,1)&&n(j.e,3)&&typeof j.hard==="boolean")
      ||new Set(s.jobs.map(j=>j.z)).size!==s.jobs.length||typeof s.break!=="boolean"||typeof s.finish!=="string"
      ||!array(s.orders,4,z=>z===-1||n(z,4))||!Array.isArray(s.temps)||!s.temps.every(z=>n(z,4)&&task(s,z)))return false;
    const all=s.orders.filter(z=>z!==-1).concat(s.temps);
    return new Set(all).size===all.length && s.orders.every((z,i)=>z===-1||((!task(s,z)||task(s,z).r===role(i))&&price(s,task(s,z))<=s.energy[i]));
  }
  return {zones,team,roles,events,upgrades,hours,night,relief,price,role,create,task,covered,reason,assign,reserve,buy,incoming,forecast,advance,nextNight,valid};
})();
if(typeof module!=="undefined")module.exports=Quart;
