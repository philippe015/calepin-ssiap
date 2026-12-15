const fs=require('node:fs');
const path=require('node:path');
const root=path.resolve(__dirname,'..');
const dest=path.join(__dirname,'app/src/main/assets');
fs.mkdirSync(dest,{recursive:true});
let html=fs.readFileSync(path.join(root,'index.html'),'utf8');
const cdn=/<script src="https:\/\/cdn\.tailwindcss\.com"><\/script>\s*<script>\s*tailwind\.config\s*=\s*\{ darkMode: 'class' \}\s*<\/script>/;
if(!cdn.test(html))throw new Error('Dépendance Tailwind introuvable : vérifier le modèle HTML');
html=html.replace(cdn,'<link rel="stylesheet" href="calepin.css">');
html=html.replace('<head>','<head><meta http-equiv="Content-Security-Policy" content="default-src \'none\'; script-src \'unsafe-inline\' https://calepin.local; style-src \'unsafe-inline\' https://calepin.local; img-src data: blob:; connect-src \'none\'; base-uri \'none\'; form-action \'none\'">');
html=html.replace('</body>','<script src="native.js"></script></body>');
html=html.replace('v9.1 SSIAP · Carnet de poche','Android v0.5.3 · Carnet de poche');
fs.writeFileSync(path.join(dest,'index.html'),html);
fs.copyFileSync(path.join(__dirname,'native.js'),path.join(dest,'native.js'));
// Bundle the same self-contained panel as the public demonstration.
fs.mkdirSync(path.join(dest,'ssi'),{recursive:true});
for(const file of ['index.html','console.css','engine.js','panel.js']){
    fs.copyFileSync(path.join(root,'simulateur-ssi',file),path.join(dest,'ssi',file));
}
