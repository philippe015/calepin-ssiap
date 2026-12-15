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
  p.advance(1);p.acknowledge();p.advance(90);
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
