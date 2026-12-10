"use strict";
// Include prereleases: /releases/latest excludes the Android debug previews.
const API="https://api.github.com/repos/philippe015/calepin-ssiap/releases?per_page=30";
const BASE="https://github.com/philippe015/calepin-ssiap";
const status=document.getElementById("release-status");
const FALLBACK=[0,8,7];
function compareVersion(a,b){return a[0]-b[0]||a[1]-b[1]||a[2]-b[2];}
function selectRelease(list){
  if(!Array.isArray(list)) return null;
  const valid=[];
  for(const release of list){
    if(!release||release.draft||typeof release.tag_name!=="string")continue;
    const match=/^android-v(\d+)\.(\d+)\.(\d+)$/.exec(release.tag_name);
    if(!match||!Array.isArray(release.assets))continue;
    const version=match.slice(1).join(".");
    const file="Calepin-SSIAP-"+version+"-debug.apk";
    const prefix=BASE+"/releases/download/"+release.tag_name+"/";
    const apk=release.assets.find(a=>a&&a.name===file&&a.browser_download_url===prefix+file&&Number.isFinite(a.size)&&a.size>0);
    if(!apk)continue;
    const checksum=release.assets.find(a=>a&&a.name==="SHA256SUMS.txt"&&a.browser_download_url===prefix+"SHA256SUMS.txt");
    valid.push({version,parts:match.slice(1).map(Number),apk:apk.browser_download_url,size:apk.size,release:BASE+"/releases/tag/"+release.tag_name,sha:checksum?checksum.browser_download_url:null});
  }
  valid.sort((a,b)=>b.parts[0]-a.parts[0]||b.parts[1]-a.parts[1]||b.parts[2]-a.parts[2]);
  return valid[0]||null;
}
async function refresh(){
  try{
    const controller=new AbortController();
    const timeout=setTimeout(()=>controller.abort(),6000);
    let list;
    try{const response=await fetch(API,{signal:controller.signal,headers:{Accept:"application/vnd.github+json"}});if(!response.ok)throw Error("HTTP "+response.status);list=await response.json();}
    finally{clearTimeout(timeout);}
    const release=selectRelease(list);
    // Never replace a known published fallback with an older API entry.
    if(release && compareVersion(release.parts,FALLBACK)<0)throw Error("Version antérieure à la référence");
    if(!release)throw Error("Aucun APK");
    document.querySelectorAll("[data-version]").forEach(el=>el.textContent="v"+release.version);
    document.querySelectorAll("[data-size]").forEach(el=>el.textContent=new Intl.NumberFormat("fr-FR",{maximumFractionDigits:1}).format(release.size/1000000)+" Mo");
    document.querySelectorAll("[data-apk]").forEach(el=>el.href=release.apk);
    document.querySelectorAll("[data-release]").forEach(el=>el.href=release.release);
    document.querySelectorAll("[data-sha]").forEach(el=>{if(release.sha)el.href=release.sha;else el.hidden=true;});
    status.textContent="Version vérifiée auprès de GitHub : v"+release.version+".";
  }catch(e){status.textContent="Vérification en direct indisponible. Le lien de référence v0.8.7 reste disponible ; consultez toutes les versions.";}
}
refresh();