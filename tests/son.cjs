"use strict";
const test=require("node:test"),assert=require("node:assert/strict");
const Q=require("../presentation/gestion/direction.js");
const {signal,sounds,situation,settings,mixer}=require("../presentation/gestion/son.js");

test("Muet par défaut, volume des événements borné, ambiance désactivée",()=>{
 assert.deepEqual(settings(null),{enabled:false,effects:55,ambient:0});
 assert.deepEqual(settings({enabled:"true",effects:NaN,ambient:"45"}),settings());
 assert.deepEqual(settings({enabled:true,effects:135,ambient:-1}),{enabled:true,effects:100,ambient:0});
 assert.deepEqual(settings({enabled:true,effects:0,ambient:74}),{enabled:true,effects:0,ambient:0});
});
test("Les incidents, appels et dossiers du matin utilisent leur propre signal",()=>{
 for(const cue of ["radio","support","round","entry","exit","fault","verify","finding","review","break","roll"])
  assert.equal(signal({task:cue}),cue);
 assert.equal(signal({task:"exit",missing:true}),"missing");
 assert.equal(signal({task:"badge"}),"review");
 assert.equal(signal({task:"attendance"}),"roll");
 assert.equal(signal({id:3,follow:true}),"review");
 assert.equal(signal({id:3}),"call");
 assert.equal(signal(null),"report");
});
test("Le pointage et la pause ont priorité sur les missions, de jour puis de nuit",()=>{
 const s=Q.prepare(94,"2027-01",Q.defaults({}));
 Object.assign(s.desk,{chief:true,attendance:true,pauseMode:true,double:true,radio:true,maintenance:true,visits:true});
 assert.equal(situation(Q,s),null);assert(Q.launch(s,true));
 for(const period of [0,1]){
  const night=!!period;
  assert.deepEqual(situation(Q,s),{cue:"roll",night});
  const h=Q.rollCall(s);
  for(const r of h.lines)if(r.delay>0)r.relay=true;
  assert(Q.confirmRoll(s,h.lines));assert.deepEqual(situation(Q,s),{cue:"break",night});
  assert(Q.confirmBreaks(s,Q.suggestBreaks(s)));
  assert.deepEqual(situation(Q,s),{cue:night?"entry":"call",night});
  assert(Q.decide(s,night?1:2));
 }
 assert.deepEqual(situation(Q,s),{cue:"fault",night:true});
 const before=JSON.stringify(s);situation(Q,s);assert.equal(JSON.stringify(s),before);
 while(Q.dossier(s))assert(Q.decide(s,1));
 assert.equal(situation(Q,s).cue,"report");assert(Q.advance(s));assert.equal(situation(Q,s),null);
});
test("Chaque bruitage se termine et aucun fond continu n’est créé",()=>{
 const nodes=[];
 const param=()=>({setValueAtTime(){},linearRampToValueAtTime(){},exponentialRampToValueAtTime(){},setTargetAtTime(){}});
 const source=()=>{const n={connect(){},frequency:param(),playbackRate:param(),start(at=0){this.begin=at;},stop(at){this.end=at;}};
  nodes.push(n);return n;};
 const x=mixer({currentTime:0,sampleRate:44100,createGain:()=>({gain:param(),connect(){}}),
  createOscillator:source,createBufferSource:source,createBiquadFilter:()=>({connect(){},frequency:param(),Q:param()}),
  createBuffer:(channels,size)=>({getChannelData:()=>new Float32Array(size)})});
 for(const cue of Object.keys(sounds)){
  const a=nodes.length;x.play(cue);
  assert(nodes.length>a,cue);assert(nodes.slice(a).every(n=>n.begin<n.end&&n.end<2),cue);
 }
 const count=nodes.length;x.ambience("night");assert.equal(nodes.length,count);
 x.ambience("night");assert.equal(nodes.length,count);
 x.ambience("day");assert.equal(nodes.length,count);
 assert(nodes.slice(0,count).every(n=>n.end>0));
 x.ambience(null);assert(nodes.every(n=>n.end>0));
});
