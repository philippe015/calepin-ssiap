"use strict";
const CONTACT_BASE="https://github.com/philippe015/calepin-ssiap/issues/new";
const CONTACT_TYPES=["Suggestion","Anomalie","Question","Avis"];
function buildContactUrl(category,subject,version,message){
  subject=String(subject||"").trim().replace(/[\r\n]+/g," ");
  version=String(version||"").trim().replace(/[\r\n]+/g," ");
  message=String(message||"").trim();
  if(!CONTACT_TYPES.includes(category)||subject.length<3||subject.length>100||version.length>24||message.length<10||message.length>1200)throw new Error("Vérifiez le sujet, la version et le message.");
  const url=new URL(CONTACT_BASE);
  url.searchParams.set("title","["+category+"] "+subject);
  // A Markdown code fence longer than any supplied run prevents untrusted
  // message text from turning into mentions, images or other Markdown markup.
  const ticks=Math.max(2,...Array.from(message.matchAll(/`+/g),x=>x[0].length))+1;
  const fence="`".repeat(ticks);
  const versionText=version.replace(/[<>`]/g,"");
  url.searchParams.set("body","Type : "+category+"\nVersion : "+(versionText||"Non précisée")+"\n\nMessage :\n"+fence+"text\n"+message+"\n"+fence+"\n\n— Message préparé depuis le site Calepin SSIAP.");
  if(url.href.length>7500)throw new Error("Message trop long pour le transfert. Raccourcissez-le ou utilisez le lien GitHub direct.");
  return url.href;
}
if(typeof module!=="undefined"&&module.exports)module.exports={buildContactUrl};
if(typeof document!=="undefined"){
  const form=document.getElementById("developer-contact");
  if(form){
    const message=document.getElementById("contact-message"),count=document.getElementById("contact-count"),status=document.getElementById("contact-status");
    const updateCount=()=>{count.textContent=message.value.length+" / 1 200 caractères";};
    message.addEventListener("input",updateCount);
    form.addEventListener("submit",event=>{
      event.preventDefault();
      try{
        const url=buildContactUrl(document.getElementById("contact-category").value,document.getElementById("contact-subject").value,document.getElementById("contact-version").value,message.value);
        status.textContent="Ouverture du formulaire GitHub. Confirmez la publication là-bas.";
        window.location.assign(url);
      }catch(error){status.textContent=error.message;}
    });
    form.hidden=false;updateCount();
  }
}
