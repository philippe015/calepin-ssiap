"use strict";
const test=require("node:test");
const assert=require("node:assert/strict");
const {Panel,exercises,functions}=require("../../simulateur-ssi/engine.js");
test("Tous les exercices reviennent en veille après validation, sans perdre le journal",()=>{
  assert.equal(Object.keys(exercises).length,10);
  for(const id of Object.keys(exercises)){
    const p=new Panel(id);
    assert.equal(p.das.length,4);
    if(id==="free"){assert.equal(p.active,false);continue}
    assert.equal(p.active,true);
    p.reset();assert.equal(p.active,true);
    p.advance(360);
    p.finish();assert.ok(p.ended,id);
    p.reset();assert.equal(p.active,false);assert.equal(p.t,360);
    assert.ok(p.log[0].text.includes(exercises[id][0]));
    p.advance(120);assert.equal(p.active,false);
  }
});
test("DAI, retours différés, temporisation et diffusion indépendante du bip",()=>{
  const p=new Panel("store");
  assert.ok(p.fire&&p.buzzer);assert.equal(p.remaining,60);
  p.silence();assert.ok(p.fire&&!p.buzzer);
  p.advance(3);assert.deepEqual(p.das.map(d=>d.state),["safe","moving","idle","idle"]);
  p.advance(3);assert.equal(p.das[1].state,"safe");
  p.acknowledge();p.finish();p.reset();assert.ok(!p.ack&&!p.ended);
  p.advance(53);assert.equal(p.remaining,1);
  p.advance(1);assert.equal(p.uga,"general");assert.equal(p.remaining,300);
  p.advance(299);p.evacuate();p.acknowledge();p.finish();p.reset();
  assert.equal(p.remaining,1);assert.equal(p.uga,"general");
  p.advance(1);assert.equal(p.uga,"finished");assert.ok(p.fire);
});
test("DM distinct des DAI et commande manuelle immédiate",()=>{
  const p=new Panel("manual");
  assert.ok(p.fire&&p.das.every(d=>d.state==="idle"));
  p.evacuate();p.advance(60);assert.equal(p.remaining,240);
  assert.equal(p.deadline,null);
  const free=new Panel();free.evacuate();assert.equal(free.uga,"general");assert.ok(!free.fire);
});
test("Aucun redémarrage de la temporisation au deuxième point",()=>{
  const p=new Panel("double");p.silence();p.advance(12);
  assert.ok(p.buzzer);assert.equal(p.remaining,48);
  assert.equal(p.page,1);p.next();assert.equal(p.page,0);
  assert.equal(p.events.length,2);p.advance(48);assert.equal(p.uga,"general");
  assert.ok(p.das.every(d=>d.state==="safe"));
});
test("Acquittement encadré dans la fenêtre de l'exercice vapeur",()=>{
  const p=new Panel("steam");p.advance(14);p.acknowledge();assert.ok(!p.ack);
  p.advance(1);assert.equal(p.reportState,"received");p.acknowledge();assert.ok(!p.ack);
  assert.ok(p.recordReport());assert.equal(p.remaining,45);p.acknowledge();p.advance(90);
  assert.ok(p.ack&&p.fire);assert.equal(p.uga,"acknowledged");
  p.reset();assert.ok(p.fire);p.finish();p.reset();assert.ok(!p.fire);
  const late=new Panel("steam");late.advance(60);late.acknowledge();assert.equal(late.uga,"general");
});
test("Aucun faux retour de sécurité en cas de défaut",()=>{
  const p=new Panel("blocked");p.advance(6);assert.equal(p.das[3].state,"missing");
  p.command(3);p.advance(6);assert.equal(p.das[3].state,"missing");
  assert.equal(p.das[2].state,"safe");
  const q=new Panel("circuit");q.command(2);q.advance(10);assert.equal(q.das[2].state,"fault");
  for(const id of ["mains","line","circuit"]){
    const fault=new Panel(id);fault.advance(100);
    assert.ok(!fault.fire&&fault.fault);assert.equal(fault.uga,"idle");
  }
  assert.ok(new Panel("mains").mains);
  assert.equal(new Panel("service").events.length,2);
});
test("Commandes UCMC indépendantes et journal borné",()=>{
  functions.forEach((f,i)=>{
    const p=new Panel();p.command(i);p.finish();assert.ok(!p.ended);
    p.advance(6);assert.equal(p.das[i].state,"safe");
    assert.equal(p.das.filter(d=>d.state==="idle").length,3);
    assert.equal(p.uga,"idle");
    for(let n=0;n<250;n++)p.command(i);
    assert.equal(p.log.length,200);
  });
});

test("Un seul retour radio à 00:15, distinct de la saisie PC et de l’acquittement",()=>{
  const p=new Panel("steam");
  assert.equal(p.radioIn,15);assert.equal(p.recordReport(),false);
  p.silence();p.advance(14);assert.equal(p.radioIn,1);p.advance(5);
  assert.equal(p.reportState,"received");assert.equal(p.uga,"restricted");
  const calls=p.log.filter(e=>e.text.startsWith("Radio ·"));
  assert.equal(calls.length,1);assert.equal(calls[0].at,"00:15");
  assert.equal(p.recordReport(),true);assert.equal(p.recordReport(),false);
  assert.equal(p.log.at(-1).at,"00:19");assert.equal(p.ack,false);
  p.advance(41);p.acknowledge();assert.equal(p.uga,"general");
  p.advance(300);p.finish();p.reset();assert.equal(p.reportState,"none");
  for(const id of ["free","service","mains","line","circuit"]){
    const other=new Panel(id);other.advance(15);
    assert.equal(other.reportState,"none");assert.ok(!other.recordReport()&&!other.cleared);
  }
});
test("Une diffusion déjà lancée se poursuit malgré le compte rendu",()=>{
  const p=new Panel("steam");p.evacuate();p.advance(15);
  assert.ok(p.recordReport());p.acknowledge();assert.equal(p.remaining,285);assert.equal(p.uga,"general");
});

test("Chaque alarme a son propre message sans autorisation de faux acquittement",()=>{
  for(const [id,point] of Object.entries({steam:"DAI 017",store:"DAI 014",manual:"DM 021",double:"bureau 8",blocked:"volets"})){
    const p=new Panel(id);
    assert.ok(p.fire&&p.waiting);
    p.advance(14);assert.equal(p.radioIn,1);assert.equal(p.recordReport(),false);
    p.advance(1);assert.equal(p.reportState,"received");assert.equal(p.remaining,45);
    assert.ok(p.log.some(e=>e.at==="00:15" && e.text.startsWith("Radio ·") && e.text.includes(point)),id);
    assert.equal(p.recordReport(),true);assert.equal(p.recordReport(),false);
    p.acknowledge();
    assert.equal(p.ack,id==="steam");
    p.advance(45);
    assert.equal(p.uga,id==="steam"?"acknowledged":"general");
    assert.equal(p.log.filter(e=>e.text.startsWith("Radio ·")).length,1);
  }
});

test("Réserve · la validation devient disponible à 05:19 sans réarmement automatique",()=>{
  const p=new Panel("store");
  const at=t=>p.advance(t-p.t);
  at(8);p.silence();at(15);p.recordReport();at(19);p.evacuate();
  at(46);p.finish();assert.ok(!p.canFinish&&!p.ended);
  at(228);p.reset();assert.ok(p.fire);
  at(309);p.evacuate();at(318);assert.ok(!p.reviewDue);
  at(319);assert.ok(p.reviewDue&&p.canFinish&&p.fire&&!p.ended);
  assert.equal(p.log.at(-1).at,"05:19");
  p.reset();assert.ok(p.fire);
  p.finish();assert.ok(p.ended&&!p.reviewDue&&!p.canFinish);
  p.reset();assert.ok(p.completed&&!p.active&&!p.reviewDue);
  assert.ok(p.log.some(e=>e.text.includes("Incendie confirmé")));
});
test("Le formateur attend le dernier mouvement, sans masquer les retours absents",()=>{
  const p=new Panel("blocked");
  p.advance(359);p.command(1);p.advance(1);
  assert.ok(!p.canFinish&&!p.reviewDue);
  p.advance(5);assert.ok(p.reviewDue);assert.equal(p.das[3].state,"missing");
  p.evacuate();assert.ok(!p.reviewDue);
  const steam=new Panel("steam");
  steam.advance(15);steam.recordReport();assert.ok(!steam.reviewDue);
  steam.acknowledge();assert.ok(steam.reviewDue);
  for(const id of ["free","mains","line","circuit","service"]){
    const q=new Panel(id);assert.ok(!q.reviewDue);
    assert.equal(q.canFinish,id!=="free");
  }
});
