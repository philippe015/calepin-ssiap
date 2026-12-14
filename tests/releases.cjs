"use strict";
const test=require("node:test"),assert=require("node:assert/strict"),fs=require("node:fs"),path=require("node:path");
const {selectRelease,compareVersion,FALLBACK}=require("../presentation/releases.js");
const BASE="https://github.com/philippe015/calepin-ssiap";
function release(version,opts={}){
 const tag="android-v"+version,file="Calepin-SSIAP-"+version+"-debug.apk",prefix=BASE+"/releases/download/"+tag+"/";
 return {tag_name:tag,draft:false,prerelease:true,assets:[{name:file,browser_download_url:prefix+file,size:105840502},{name:"SHA256SUMS.txt",browser_download_url:prefix+"SHA256SUMS.txt"}],...opts};
}
test("RC numériques, versions finales et changement de version",()=>{
 assert.equal(selectRelease(["0.9.9","1.0.0-rc4","1.0.0-rc9","1.0.0-rc10"].map(v=>release(v))).version,"1.0.0-rc10");
 assert.equal(selectRelease(["1.0.0","1.0.0-rc99"].map(v=>release(v))).version,"1.0.0");
 assert.equal(selectRelease(["1.0.0","1.0.1-rc1"].map(v=>release(v))).version,"1.0.1-rc1");
 assert.ok(compareVersion(selectRelease([release("1.0.0-rc4")]).parts,FALLBACK)<0);
 assert.equal(compareVersion(selectRelease([release("1.0.0-rc9")]).parts,FALLBACK),0);
});
test("Ignore les brouillons, archives incomplètes et liens non conformes",()=>{
 const bad=release("1.0.0-rc11");bad.assets[0].browser_download_url="https://example.com/fake.apk";
 assert.equal(selectRelease([release("1.0.0-rc12",{draft:true}),bad,release("1.0.0-rc10",{assets:[]}),release("1.0.0-rc9")]).version,"1.0.0-rc9");
 assert.equal(selectRelease([release("1.0.0-beta1")]),null);
});
test("Référence RC9 cohérente sur les trois liens et la somme de contrôle",()=>{
 const html=fs.readFileSync(path.join(__dirname,"../presentation/index.html"),"utf8");
 const expected=selectRelease([release("1.0.0-rc9")]);
 assert.equal((html.match(/data-apk href="/g)||[]).length,3);
 for(const m of html.matchAll(/data-apk href="([^"]+)"/g))assert.equal(m[1],expected.apk);
 assert.ok(html.includes('data-release href="'+expected.release+'"'));
 assert.ok(html.includes('data-sha href="'+expected.sha+'"'));
 assert.ok(html.includes("v1.0.0-rc9"));
});
