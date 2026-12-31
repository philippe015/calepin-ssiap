"use strict";
// Include prereleases: /releases/latest excludes the Android debug previews.
const API="https://api.github.com/repos/philippe015/calepin-ssiap/releases?per_page=30";
const BASE="https://github.com/philippe015/calepin-ssiap";
const FALLBACK=[1,0,0,36];
// A final version sorts after all RCs of the same major/minor/patch.
function compareVersion(a,b){return a[0]-b[0]||a[1]-b[1]||a[2]-b[2]||a[3]-b[3];}
function selectRelease(list){
  if(!Array.isArray(list)) return null;
  const valid=[];
  for(const release of list){
    if(!release||release.draft||typeof release.tag_name!=="string")continue;
    const match=/^android-v(0|[1-9]\d*)\.(0|[1-9]\d*)\.(0|[1-9]\d*)(?:-rc([1-9]\d*))?$/.exec(release.tag_name);
    if(!match||!Array.isArray(release.assets))continue;
    const parts=match.slice(1,4).map(Number);
    if(parts.some(n=>!Number.isSafeInteger(n)))continue;
    const rc=match[4]===undefined?Number.MAX_SAFE_INTEGER:Number(match[4]);
    if(!Number.isSafeInteger(rc)||match[4]!==undefined&&rc>=Number.MAX_SAFE_INTEGER)continue;
    parts.push(rc);
    const version=match.slice(1,4).join(".")+(match[4]===undefined?"":"-rc"+match[4]);
    const file="Calepin-SSIAP-"+version+"-debug.apk";
    const prefix=BASE+"/releases/download/"+release.tag_name+"/";
    const apk=release.assets.find(a=>a&&a.name===file&&a.browser_download_url===prefix+file&&Number.isFinite(a.size)&&a.size>0);
    if(!apk)continue;
    const checksum=release.assets.find(a=>a&&a.name==="SHA256SUMS.txt"&&a.browser_download_url===prefix+"SHA256SUMS.txt");
    valid.push({version,parts,apk:apk.browser_download_url,size:apk.size,release:BASE+"/releases/tag/"+release.tag_name,sha:checksum?checksum.browser_download_url:null});
  }
  valid.sort((a,b)=>compareVersion(b.parts,a.parts));
  return valid[0]||null;
}
async function refresh(){
  const status=document.getElementById("release-status");
  if(!status)return;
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
    // CI evidence is specific to the version actually tested.
    if(compareVersion(release.parts,FALLBACK)>0){
      (document.querySelectorAll("[data-tested]")||[]).forEach(el=>el.textContent="Détails de la v"+release.version);
      (document.querySelectorAll("[data-tests]")||[]).forEach(el=>{el.href=release.release;el.textContent="Consulter la version publiée sur GitHub";});
    }
    status.textContent="Version vérifiée auprès de GitHub : v"+release.version+".";
  }catch(e){status.textContent="Vérification en direct indisponible. Le lien de référence v1.0.0-rc36 reste disponible.";}
}
if(typeof module!=="undefined"&&module.exports)module.exports={selectRelease,compareVersion,FALLBACK};
if(typeof document!=="undefined")refresh();