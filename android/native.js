// Loaded only inside the locally bundled Android application.
(function(){
    if(!window.CalepinAndroid)return;
    window.downloadJSON=function(data,name){
        CalepinAndroid.exportJson(name,JSON.stringify(data,null,2));
    };
    window.backupAllNotes=function(){
        if(!flush())return;
        if(!notes.length){showToast('Rien à sauvegarder','error');return;}
        downloadJSON({type:'calepin_full_backup',version:9,user:username,timestamp:Date.now(),count:notes.length,data:notes},'calepin-backup-'+new Date().toISOString().slice(0,10)+'.json');
    };
    window.printCurrentNote=function(){
        if(!hasContent()){showToast('Note vide','error');return;}
        CalepinAndroid.printNote(reportHTML());
    };
    window.toggleDictation=function(){
        if(!confirm('La dictée utilise le service vocal Android. Le mode hors connexion est demandé, mais dépend de ce service. Ne dictez aucune donnée confidentielle. Continuer ?'))return;
        CalepinAndroid.dictate(currentNoteId);
    };
    window.receiveNativeSpeech=function(note,text){
        if(note!==currentNoteId||typeof text!=='string')return;
        const ta=el('note-content');ta.value+=(ta.value?' ':'')+text;changed();
    };
    el('mic-btn').disabled=false;
    el('mic-btn').title='Dictée Android';
    if(window.calepinInitialized===true && typeof currentNoteId==='string' && document.getElementById('note-category').options.length>0){CalepinAndroid.ready();}
})();
