'use strict';
(() => {
  if (!globalThis.QuartAndroid) return;
  const save = async a => {
    try {
      const url = new URL(a.href, location.href);
      if (url.protocol !== 'blob:' && url.origin !== location.origin) return;
      const blob = await (await fetch(url.href)).blob();
      if (blob.size > 24*1024*1024) throw Error('Fichier trop volumineux');
      const reader = new FileReader();
      reader.onload = () => QuartAndroid.save(a.download || 'Quart-de-nuit',blob.type || 'application/octet-stream',String(reader.result).split(',')[1]);
      reader.onerror = () => QuartAndroid.error('Lecture du fichier impossible');
      reader.readAsDataURL(blob);
    } catch(e) { QuartAndroid.error(String(e.message || e)); }
  };
  const click=HTMLAnchorElement.prototype.click;
  HTMLAnchorElement.prototype.click=function(){if(this.hasAttribute('download')){save(this);return;}return click.call(this);};
  document.addEventListener('click',e=>{const a=e.target.closest?.('a[download]');if(a){e.preventDefault();save(a);}},true);
  window.print=()=>QuartAndroid.printPage();
})();
