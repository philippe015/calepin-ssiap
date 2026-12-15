"use strict";
// Maquette pédagogique d'un seul site. Les corrélations ne sont pas universelles.
const SSI = (() => {
  const functions = [
    ["ZC 01","RDC","Portes coupe-feu","Compartimentage"],
    ["ZF 01","RDC","Volets de désenfumage","Désenfumage"],
    ["ZC 02","R+1","Portes coupe-feu","Compartimentage"],
    ["ZF 02","R+1","Volets de désenfumage","Désenfumage"]
  ];
  const exercises = {
    free: ["Veille générale","Explorez le tableau et essayez ses voyants."],
    store: ["Détection en réserve","RDC · Un détecteur signale des fumées."],
    manual: ["Déclencheur manuel","R+1 · Un visiteur donne l’alarme dans le hall."],
    double: ["Deux alarmes successives","Une deuxième zone se signale après 12 s."],
    steam: ["Vapeur en cuisine","Un agent vérifie la cuisine. Son retour radio apparaît à 00:15."],
    blocked: ["Retour de position absent","R+1 · Comparez les deux fonctions commandées."],
    mains: ["Coupure du secteur","Vérifiez l’alimentation et le relais sur batterie."],
    line: ["Dérangement de détection","RDC · Repérez le point concerné sur l’ECS."],
    circuit: ["Dérangement de liaison","R+1 · Relevez le défaut signalé sur l’US."],
    service: ["Maintenance encadrée","Repérez la zone hors service et celle en essai."]
  };
  const time = s => [Math.floor(s/60),s%60].map(n=>String(n).padStart(2,"0")).join(":");
  const points = {
    store:["ZDA 01 · DAI 014","RDC / RÉSERVE",0],
    manual:["ZDM 02 · DM 021","R+1 / HALL",null],
    steam:["ZDA 01 · DAI 017","RDC / CUISINE",0],
    office:["ZDA 02 · DAI 028","R+1 / BUREAU 8",2]
  };
  const radioDelay=15;
  // Only an explicit negative report in this exercise can unlock the UGA.
  const reports={
    steam:{place:"Cuisine · RDC · DAI 017",message:"La vapeur s’est dissipée. Absence d’incendie confirmée.",outcome:"Absence d’incendie confirmée",negative:true},
    store:{place:"Réserve · RDC · DAI 014",message:"Des flammes sont visibles dans la réserve. Incendie confirmé.",outcome:"Incendie confirmé"},
    manual:{place:"Hall · R+1 · DM 021",message:"Le témoin signale une odeur de brûlé. L’origine reste inconnue.",outcome:"Vérification non concluante"},
    double:{place:"Réserve et bureau 8 · RDC et R+1",message:"Fumée visible en réserve. Le second signal au bureau 8 reste à vérifier.",outcome:"Deux zones concernées"},
    blocked:{place:"Bureau 8 · R+1 · DAI 028",message:"Fumée signalée à proximité du bureau. Le retour de position des volets reste absent.",outcome:"Présence de fumée"}
  };
  class Panel {
    constructor(id="free"){
      if(!Object.prototype.hasOwnProperty.call(exercises,id)) throw Error("Exercice inconnu");
      this.id=id;
      this.t=0;
      this.completed=false;
      this.log=[];
      this.events=[];
      this.das=functions.map(()=>({due:null,state:"idle"}));
      this.buzzer=this.ended=this.ack=this.mains=this.maintenance=false;
      this.deadline=this.diffusion=null;
      this.uga="idle";
      this.page=0;
      this.report=reports[id]||null;
      this.reportState=this.report?"waiting":"none";
      this.note("Exercice · "+exercises[id][0]);
      if(id==="store"||id==="double") this.detect("store");
      if(id==="manual"||id==="steam") this.detect(id);
      if(id==="blocked") this.detect("office");
      if(this.waiting) this.note("Levée de doute · vérification demandée, retour radio prévu à 00:15.");
      if(id==="mains"){
        this.mains=true;
        this.event("DÉFAUT","EAE · SECTEUR","BATTERIE ACTIVE");
      }
      if(id==="line") this.event("DÉFAUT","ZDA 01 · DAI 015","RDC / ATELIER");
      if(id==="circuit"){
        this.das[2].state="fault";
        this.event("DÉFAUT","ZC 02 · LIAISON","R+1 / PORTES");
      }
      if(id==="service"){
        this.maintenance=true;
        this.event("HORS SERVICE","ZDA 02 · R+1","BUREAUX");
        this.event("ESSAI","ZDM 01 · RDC","HALL");
      }
    }
    get fire(){return this.events.some(e=>e.kind==="FEU")}
    get fault(){return this.events.some(e=>e.kind==="DÉFAUT")}
    get active(){return !!this.events.length || this.uga!=="idle" || this.das.some(d=>d.state!=="idle")}
    get canFinish(){
      return this.active && !this.ended && this.uga!=="restricted" && this.uga!=="general" &&
        !this.das.some(d=>d.state==="moving");
    }
    get reviewDue(){
      return (this.uga==="finished" || this.uga==="acknowledged") && this.canFinish;
    }
    get remaining(){return (this.deadline || this.diffusion || this.t)-this.t}
    note(text){
      this.log.push({at:time(this.t),text});
      if(this.log.length>200) this.log.shift();
      return text;
    }
    event(kind,zone,place){
      this.buzzer=true;
      this.events.push({kind,zone,place,at:time(this.t)});
      this.page=this.events.length-1;
      this.note(kind+" · "+zone+" · "+place);
    }
    detect(point){
      const [zone,place,pair]=points[point];
      this.event("FEU",zone,place);
      if(this.uga==="idle"){
        this.uga="restricted";
        this.deadline=this.t+60;
        this.note("UGA · alarme restreinte, temporisation de l’exercice 60 s");
      }
      if(pair!==null){
        this.command(pair,true);
        this.command(pair+1,true);
      }
    }
    command(i,auto=false){
      const d=this.das[i], name=functions[i][0];
      if(this.ended) return this.note("Exercice terminé. Réarmez le tableau simulé.");
      if(d.state==="fault") return this.note(name+" · liaison en défaut, position inconnue.");
      if(d.state!=="idle") return this.note(name+" · commande déjà transmise.");
      d.state="moving";
      d.due=this.t+(i%2===0?3:6);
      return this.note(name+" · commande "+(auto?"automatique":"manuelle")+" transmise.");
    }
    evacuate(auto=false){
      if(this.ended) return this.note("Exercice terminé. Réarmez le tableau simulé.");
      if(this.uga==="general") return this.note("Diffusion en cours, durée inchangée.");
      this.deadline=null;
      this.uga="general";
      this.diffusion=this.t+300;
      return this.note("ZA 01 · évacuation générale "+(auto?"automatique":"manuelle")+" simulée.");
    }
    advance(seconds){
      if(!Number.isSafeInteger(seconds)||seconds<0||seconds>3600) throw Error("Durée invalide");
      while(seconds-->0){
        this.t++;
        if(!this.ended && this.id==="double" && this.t===12) this.detect("office");
        if(this.waiting && this.t===radioDelay){
          this.reportState="received";
          this.note("Radio · "+this.report.place+". "+this.report.message);
        }
        this.das.forEach((d,i)=>{
          if(d.due!==this.t) return;
          d.due=null;
          if(this.id==="blocked" && i===3){
            d.state="missing";
            this.event("ANOMALIE","ZF 02 · VOLETS","RETOUR ABSENT");
          }else{
            d.state="safe";
            this.note(functions[i][0]+" · position de sécurité confirmée");
          }
        });
        if(this.deadline===this.t) this.evacuate(true);
        if(this.diffusion===this.t){
          this.diffusion=null;
          this.uga="finished";
          this.note("ZA 01 · fin de la diffusion simulée, état mémorisé");
        }
      }
    }
    silence(){
      if(!this.buzzer) return this.note("Aucun signal local en cours.");
      this.buzzer=false;
      return this.note("Bip local arrêté. Les autres fonctions restent actives.");
    }
    get waiting(){return this.reportState==="waiting"}
    get radioIn(){return this.waiting?radioDelay-this.t:0}
    get cleared(){return this.reportState==="recorded" && this.report.negative===true && !this.ended}
    recordReport(){
      if(this.ended || this.reportState!=="received") return false;
      this.reportState="recorded";
      this.note("PC · levée de doute enregistrée · "+this.report.outcome+".");
      return true;
    }
    acknowledge(){
      if(this.uga!=="restricted") return this.note("Aucune temporisation en cours. La diffusion ne peut pas être interrompue.");
      if(this.waiting) return this.note("Vérification en cours. Retour radio dans "+this.radioIn+" s.");
      if(this.reportState==="received") return this.note("Touchez Levée de doute pour enregistrer le retour radio.");
      if(!this.cleared) return this.note("Acquittement refusé dans cet exercice. Le retour ne confirme pas l’absence de feu.");
      this.uga="acknowledged";
      this.deadline=null;
      this.ack=true;
      return this.note("Processus acquitté pour cet exercice. Le feu reste mémorisé.");
    }
    finish(){
      if(!this.active) return this.note("Tableau déjà en veille.");
      if(this.ended) return this.note("Fin déjà validée. Touchez Réarmer.");
      if(!this.canFinish)
        return this.note("Cycle en cours. Utilisez la vitesse ×10 pour avancer dans l’exercice.");
      this.ended=true;
      return this.note("Formateur · fin d’incident, causes levées et équipements remis en état dans la simulation. Réarmement autorisé.");
    }
    reset(){
      if(!this.active) return this.note("Tableau déjà en veille.");
      if(!this.ended) return this.note("Réarmement bloqué. La fin d’incident doit être validée par le formateur.");
      const {t,log}=this;
      Object.assign(this,new Panel(),{t,log,completed:true});
      return this.note("Réarmement simulé · retour en veille générale");
    }
    next(){if(this.events.length) this.page=(this.page+1)%this.events.length}
  }
  return {Panel,exercises,functions,time,reports,radioDelay};
})();
if(typeof module!=="undefined") module.exports=SSI;
