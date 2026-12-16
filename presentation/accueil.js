"use strict";
(() => {
  const scenes=Array.from(document.querySelectorAll("#scenes .scene"));
  const controls=document.querySelector(".preview .arrows");
  if(controls && scenes.length>1){
    let current=0;
    controls.hidden=false;
    for(const button of controls.querySelectorAll("[data-step]")){
      button.addEventListener("click",()=>{
        scenes[current].hidden=true;
        current=(current+Number(button.dataset.step)+scenes.length)%scenes.length;
        scenes[current].hidden=false;
      });
    }
  }
})();
