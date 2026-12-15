"use strict";
const test=require("node:test"),assert=require("node:assert/strict"),fs=require("node:fs"),path=require("node:path");
const {buildContactUrl}=require("../presentation/contact.js");
test("Préremplissage GitHub et encodage des accents et caractères réservés",()=>{
 const u=new URL(buildContactUrl("Suggestion","Idée SSIAP & zoom","1.0.0-rc22","Bonjour, ajouter un zoom ? Merci !"));
 assert.equal(u.origin,"https://github.com");
 assert.equal(u.pathname,"/philippe015/calepin-ssiap/issues/new");
 assert.equal(u.searchParams.get("title"),"[Suggestion] Idée SSIAP & zoom");
 assert.match(u.searchParams.get("body"),/Version : 1\.0\.0-rc22/);
 assert.match(u.searchParams.get("body"),/Bonjour, ajouter un zoom \? Merci !/);
});
test("Refuse les champs invalides et les catégories inconnues",()=>{
 for(const args of [["Autre","Sujet","","Un message valide"],["Avis","  ","","Un message valide"],["Avis","Sujet","","  "],["Avis","Sujet","","x".repeat(1201)]])assert.throws(()=>buildContactUrl(...args));
});
test("Préserve les blocs de texte et rend le lien de secours disponible",()=>{
 const u=new URL(buildContactUrl("Question","Sujet","","Texte avec ``` et @utilisateur"));
 assert.match(u.searchParams.get("body"),/````text\nTexte avec ``` et @utilisateur\n````/);
 const html=fs.readFileSync(path.join(__dirname,"../presentation/index.html"),"utf8");
 assert.match(html,/id="contact"/);assert.match(html,/id="developer-contact"/);assert.match(html,/src="contact\.js"/);
 assert.match(html,/https:\/\/github\.com\/philippe015\/calepin-ssiap\/issues\/new/);
 assert.equal((html.match(/data-apk href=/g)||[]).length,3);
 assert.match(html,/<strong>412<\/strong><span>QCM intégrés/);
 assert.match(html,/20 scénarios, 60 questions corrigées/);
 assert.match(html,/Réviser mes cartes/);
 assert.match(html,/Carte mémo/);
 assert.match(html,/Note rapide/);
 assert.match(html,/Backup Pro sans code/);
 assert.match(html,/Planning Pro et le scanner Comète sont retirés/);
 assert.match(html,/Carnet actif, À suivre, Favoris et Archives/);
 assert.match(html,/scanner de documents et l\x27OCR/);
 assert.match(html,/les nouveaux fichiers JSON ne sont pas chiffrés\./);
 assert.match(html,/Toute personne qui y a accès peut les lire\./);
 assert.match(html,/Google Drive/);
 assert.match(html,/data-apk href="https:\/\/github\.com\/philippe015\/calepin-ssiap\/releases\/download\/android-v1\.0\.0-rc22/);
});
