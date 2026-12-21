"use strict";
// Bruitages originaux générés sur l'appareil. Aucun fichier à charger durant le quart.
(()=>{
  const sounds={
    ssi:"Signal incendie simulé",checkSSI:"Compte rendu SSI",closeSSI:"Retour à la veille",
    camera:"Détection vidéo",radio:"Appel radio",support:"Appui demandé",call:"Téléphone du PC",round:"Départ en ronde",
    entry:"Lecture de badge",exit:"Sortie du site",missing:"Badge manquant",fault:"Incident technique",
    verify:"Contrôle technique",finding:"Écart de ronde",review:"Dossier de relève",roll:"Pointage",
    break:"Pause",keys:"Remise de clés",report:"Rapport de vacation",end:"Fin du service"
  };
  function signal(m){
    if(!m)return "report";
    if(m.task==="incident")return m.step===2?"radio":"support";
    if(m.task==="exit"&&m.missing)return "missing";
    if(m.task==="badge"||m.follow)return "review";
    if(m.task==="field")return "radio";
    if(m.task==="attendance")return "roll";
    return Object.hasOwn(sounds,m.task)?m.task:"call";
  }
  function situation(Q,s){
    if(!s?.desk?.active||s.finish)return null;
    if(s.desk.transit!=null)return {cue:null,night:s.desk.transit>=1080||s.desk.transit<360};
    const checkpoint=Q.nextCheckpoint(s);
    if(checkpoint)return {cue:checkpoint.kind,night:!!checkpoint.period};
    const m=Q.dossier(s);
    return {cue:m?.task==="ssi"&&m.fault?"fault":signal(m),night:m?m.night:true};
  }
  function settings(value){
    const level=(n,d)=>Number.isFinite(n)?Math.min(100,Math.max(0,Math.round(n))):d;
    return {enabled:value?.enabled===true,effects:level(value?.effects,55),ambient:level(value?.ambient,30)};
  }

  function mixer(ctx){
    const bus=dest=>{const g=ctx.createGain();g.gain.value=0;g.connect(dest);return g;};
    const master=bus(ctx.destination),fx=bus(master),room=bus(master);
    const noise=ctx.createBuffer(1,ctx.sampleRate*2,ctx.sampleRate),samples=noise.getChannelData(0);
    for(let i=0;i<samples.length;i++)samples[i]=Math.random()*2-1;
    const fade=(node,value,time=.012)=>node.gain.setTargetAtTime(value,ctx.currentTime,time);
    let voice=null,bed=null;
    function levels(prefs,visible){
      fade(master,visible&&prefs.enabled?1:0);
      // Le fond continu reste en retrait même avec les deux curseurs au maximum.
      fade(fx,2*prefs.effects/100);fade(room,.46*prefs.ambient/100,.06);
    }
    function stopVoice(){
      if(voice){fade(voice,0,.006);voice=null;}
    }
    function play(cue){
      stopVoice();
      const out=voice=bus(fx),base=ctx.currentTime+.015;
      out.gain.value=cue==="end"?.58:["break","review","missing","finding","report"].includes(cue)?.8:1;
      function hit(src,delay,length,amp,filter,attack=.006){
        const env=bus(out),start=base+delay;
        if(filter){src.connect(filter);filter.connect(env);}else src.connect(env);
        env.gain.setValueAtTime(0,start);
        env.gain.linearRampToValueAtTime(amp,start+attack);
        env.gain.exponentialRampToValueAtTime(.0001,start+length);
        src.start(start);src.stop(start+length+.01);
      }
      function tone(hz,delay,length=.22,amp=.16,shape="sine",end=hz){
        const osc=ctx.createOscillator();osc.type=shape;
        osc.frequency.setValueAtTime(hz,base+delay);
        osc.frequency.exponentialRampToValueAtTime(end,base+delay+length*.8);
        hit(osc,delay,length,amp,null);
      }
      function rustle(delay,length,hz,amp=.36,q=.8){
        const src=ctx.createBufferSource(),bp=ctx.createBiquadFilter();
        src.buffer=noise;bp.type="bandpass";bp.frequency.value=hz;bp.Q.value=q;
        hit(src,delay,length,amp,bp,.009);
      }
      function scan(start){
        rustle(start,.075,1450,.19);
        tone(970,start+.03,.17,.13);
      }
      function chime(notes,space=.145,decay=.49){
        notes.forEach((hz,i)=>{tone(hz,space*i,decay,.16);tone(hz*2,space*i,decay*.5,.035);});
      }
      switch(cue){
        case "ssi":chime([660,988,660,988],.19,.24);break;
        case "checkSSI":rustle(0,.22,1700,.28);chime([523,659],.17,.24);break;
        case "closeSSI":chime([784,523],.18,.46);break;
        case "camera":chime([523,784,1047],.095,.27);break;
        case "support":case "radio":
          rustle(0,.1,860,.29);rustle(.055,.41,1950,.26);
          tone(810,.09,.19,.16,"triangle");tone(cue==="radio"?1080:620,.205,.19,.17,"triangle");
          if(cue==="support")tone(620,.385,.24,.16,"triangle");
          rustle(cue==="radio"?.44:.62,.17,1700,.27);break;
        case "call":
          for(const d of [0,.16,.50,.66]){
            tone(485,d,.19,.105,"triangle");tone(645,d,.19,.11,"triangle");
          }break;
        case "round":
          for(const d of [0,.34,.67]){
            rustle(d,.18,350,.56);tone(132,d+.016,.15,.18,"sine",68);rustle(d+.055,.16,2200,.075);
          }break;
        case "entry":scan(0);tone(1450,.126,.21,.115);rustle(.29,.12,390,.47);break;
        case "exit":rustle(0,.11,480,.46);chime([980,655],.12,.24);break;
        case "missing":chime([540,405,405],.165,.32);break;
        case "fault":
          for(const d of [0,.34]){tone(470,d,.22,.21,"triangle",355);rustle(d,.1,790,.17);}break;
        case "verify":scan(0);tone(1210,.24,.35,.135);break;
        case "finding":rustle(0,.25,1500,.18);chime([660,494],.19);break;
        case "review":chime([392,523,659]);break;
        case "roll":rustle(0,.105,800,.34);tone(735,.065,.24,.16);break;
        case "break":chime([587,440],.22,.72);break;
        case "keys":
          [1890,1520,2240,1740,2060].forEach((hz,i)=>{rustle(.055*i,.09,3200,.12);tone(hz,.055*i,.23,.059);});break;
        case "report":rustle(0,.45,1650,.17);chime([440,554],.16);break;
        case "end":chime([330,415,494,660],.14,.81);break;
      }
    }
    // Une ventilation diffuse et le roulement lointain d’un véhicule, sans minuteur.
    function ambience(mode){
      if(mode===bed?.mode)return;
      if(bed){
        fade(bed.gain,0,.09);
        for(const node of bed.sources)node.stop(ctx.currentTime+.55);
        bed=null;
      }
      if(!mode)return;
      const gain=bus(room),night=mode==="night",sources=[];
      bed={mode,gain,sources};
      function start(node,dest){sources.push(node);node.connect(dest);node.start();}
      function wave(hz,dest,amp){
        const osc=ctx.createOscillator(),level=bus(dest);
        level.gain.value=amp;osc.frequency.value=hz;start(osc,level);
      }
      function air(freq,volume,rate,period){
        const src=ctx.createBufferSource(),filter=ctx.createBiquadFilter(),level=bus(gain);
        src.buffer=noise;src.loop=true;src.playbackRate.value=rate;
        filter.type="bandpass";filter.frequency.value=freq;filter.Q.value=.85;
        filter.connect(level);level.gain.value=volume;
        wave(1/period,level.gain,volume*.52);start(src,filter);
      }
      wave(night?98:110,gain,.014);wave(night?147.2:165.4,gain,.008);
      air(night?285:410,.245,.79,17);air(night?1180:1750,.043,1.08,9);
      const motor=bus(gain);motor.gain.value=.018;
      wave(1/24,motor.gain,.017);wave(77,motor,1);wave(155,motor,.46);
      fade(gain,1,.42);
    }
    return {play,ambience,levels,stopVoice};
  }
  if(typeof module!=="undefined"&&module.exports){module.exports={signal,sounds,situation,settings,mixer};return;}
  const $=id=>document.getElementById(id),key="quart-de-nuit.audio.1",panel=$("audioPanel");
  const Audio=window.AudioContext||window.webkitAudioContext;
  let prefs=settings(),ctx=null,mix=null,scene=null,failed=false,stored=true;
  try{prefs=settings(JSON.parse(localStorage.getItem(key)));}catch{stored=false;}
  const speech=window.speechSynthesis,radioKey="quart.radio.45";
  let automatic=false,speaking=null,voiceError=false;
  try{automatic=localStorage.getItem(radioKey)==="1";}catch{}
  function frenchVoice(){
    try{return speech?.getVoices().find(v=>v.localService&&/^fr([-_]|$)/i.test(v.lang));}catch{return null;}
  }
  function stopRadio(){
    if(speaking){speaking=null;speech.cancel();}
  }
  function radioStatus(){
    const available=!!frenchVoice()&&!!window.SpeechSynthesisUtterance;
    $("radioAuto45").checked=automatic;
    $("radioAuto45").disabled=!available;
    $("radioTest45").disabled=!available||!prefs.effects;
    $("radioState45").textContent=!available?"Aucune voix française locale détectée. Le journal et les signaux radio restent disponibles.":
      voiceError?"Lecture vocale indisponible. Réessayez avec le bouton de test.":
      !prefs.enabled||!prefs.effects?"Activez le son et augmentez le volume des événements pour entendre la radio.":
      "Voix française locale · Le volume suit celui des événements.";
  }
  function radio(line,manual=false){
    if(!line||document.hidden||!manual&&!automatic)return;
    const voice=frenchVoice();
    if(!prefs.enabled||!prefs.effects||!voice||!window.SpeechSynthesisUtterance){
      if(manual){
        if(prefs.enabled&&prefs.effects)preview("radio");
        refresh();if(!panel.open)panel.showModal();
      }
      return;
    }
    if(!manual&&speaking)return;
    stopRadio();voiceError=false;
    try{
      const msg=new SpeechSynthesisUtterance(line.from.replace(/([JN])(\d+)/g,"$1 $2")+". "+line.text);
      msg.voice=voice;msg.lang=voice.lang;msg.rate=1.04;msg.volume=prefs.effects/100;
      msg.onend=()=>{if(speaking===msg)speaking=null;};
      msg.onerror=()=>{if(speaking===msg){speaking=null;voiceError=true;radioStatus();}};
      speaking=msg;
      if(manual)preview("radio");
      speech.speak(msg);
    }catch{speaking=null;voiceError=true;radioStatus();}
  }
  speech?.addEventListener?.("voiceschanged",radioStatus);
  $("radioAuto45").onchange=ev=>{
    automatic=ev.target.checked;
    try{localStorage.setItem(radioKey,automatic?"1":"0");}catch{}
    if(!automatic)stopRadio();
    radioStatus();
  };
  $("radioTest45").onclick=()=>{
    if(!prefs.enabled){prefs.enabled=true;save();}
    radio({from:"PC",text:"Essai radio. Réception cinq sur cinq."},true);
  };
  function save(){
    try{localStorage.setItem(key,JSON.stringify(prefs));stored=true;}catch{stored=false;}
  }
  function refresh(){
    radioStatus();
    $("audioOpen").classList.toggle("audible",prefs.enabled&&!failed);
    $("audioOpen").setAttribute("aria-label","Réglages du son · "+(prefs.enabled&&!failed?"activé":"coupé"));
    $("audioOn").checked=prefs.enabled;
    for(const id of ["effects","ambient"]){
      $(id).value=prefs[id];$(id+"Value").textContent=prefs[id]+" %";
    }
    $("audioTest").textContent=prefs.enabled?"Écouter":"Activer et écouter";
    $("audioTest").disabled=!Audio||!prefs.effects;
    $("audioOn").disabled=!Audio;
    $("audioState").textContent=!Audio?"Audio indisponible sur ce navigateur.":failed?"Lecture suspendue. Touchez Écouter pour réessayer.":
      !stored?"Les réglages ne sont pas mémorisés sur cet appareil.":!prefs.enabled?"Son coupé. Les alertes visuelles restent actives.":
      !prefs.effects&&!prefs.ambient?"Les deux volumes sont à zéro.":scene?"En service · ambiance de "+(scene.night?"nuit":"jour"):"L’ambiance démarre à la prise de service sur PC site.";
  }
  function unavailable(){
    failed=true;
    if(ctx?.close)ctx.close().catch(()=>{});
    mix=null;ctx=null;refresh();
  }
  function update(cue){
    if(!prefs.enabled||document.hidden||!prefs.effects)stopRadio();
    try{
      if(!prefs.enabled||document.hidden){
        if(mix){mix.stopVoice();mix.ambience(null);mix.levels(prefs,false);}
        if(ctx&&ctx.state==="running")ctx.suspend().catch(()=>{});
        return;
      }
      if(!mix)return;
      mix.levels(prefs,true);
      mix.ambience(scene&&prefs.ambient?(scene.night?"night":"day"):null);
      if(cue&&prefs.effects)mix.play(cue);
    }catch{unavailable();}
  }
  function unlock(){
    if(!Audio||!prefs.enabled||document.hidden)return;
    try{
      if(!ctx||ctx.state==="closed"){ctx=new Audio();mix=mixer(ctx);failed=false;refresh();}
      if(ctx.state!=="running"){
        const current=ctx;
        ctx.resume().catch(()=>{if(ctx===current)unavailable();});
      }
      update();
    }catch{unavailable();}
  }
  function preview(cue){
    if(!prefs.enabled){prefs.enabled=true;save();}
    unlock();update(cue);refresh();
  }
  for(const [id,title] of Object.entries(sounds))$("audioSample").add(new Option(title,id));
  $("audioOpen").onclick=()=>{refresh();panel.showModal();};
  $("audioClose").onclick=()=>panel.close();
  $("audioOn").onchange=ev=>{
    prefs.enabled=ev.target.checked;save();
    if(prefs.enabled)preview(scene?.cue||"radio");else{update();refresh();}
  };
  $("audioTest").onclick=()=>preview($("audioSample").value);
  for(const id of ["effects","ambient"])$(id).oninput=ev=>{
    prefs[id]=Number(ev.target.value);save();update();refresh();
  };
  // La reprise d'une partie ne produit aucun son avant un geste de l'utilisateur.
  document.addEventListener("click",ev=>{
    if(!ev.target.closest("#audioPanel")&&prefs.enabled&&ctx?.state!=="running")unlock();
  },true);
  document.addEventListener("visibilitychange",()=>{
    if(!document.hidden&&ctx&&prefs.enabled)unlock();else update();
  });
  window.addEventListener("pagehide",()=>{
    stopRadio();
    if(ctx){mix.stopVoice();mix.ambience(null);mix.levels(prefs,false);ctx.suspend().catch(()=>{});}
  });
  window.addEventListener("pageshow",()=>{if(ctx&&prefs.enabled)unlock();});
  window.QuartSon={
    radio,
    sync(Q,s,announce){
      if(!s||!s.desk.active||s.finish)stopRadio();
      scene=situation(Q,s);
      update(announce===true?scene?.cue:announce);
    },
    replay(m){if(prefs.enabled&&prefs.effects)preview(signal(m));else{$("audioSample").value=signal(m);refresh();panel.showModal();}}
  };
  refresh();
})();
