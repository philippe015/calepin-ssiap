"use strict";
(() => {
  const player=document.getElementById("demo");
  const game=document.getElementById("film-quart");
  if(game&&player){
    game.addEventListener("play",()=>player.pause());
    player.addEventListener("play",()=>game.pause());
  }
  const chapters=document.getElementById("chapters");
  if(!player || !chapters || typeof player.play!=="function")return;
  const buttons=Array.from(chapters.querySelectorAll("[data-start]"));
  const message=document.getElementById("movie-error");
  let pending=null;
  function highlight(){
    let current=buttons[0];
    for(const button of buttons){
      if(Number(button.dataset.start)<=player.currentTime)current=button;
    }
    for(const button of buttons){
      if(button===current)button.setAttribute("aria-current","true");
      else button.removeAttribute("aria-current");
    }
  }
  function seek(){
    if(pending!==null && player.readyState>=1){
      player.currentTime=pending;
      pending=null;
    }
  }
  function playAt(seconds){
    pending=seconds;
    message.hidden=true;
    seek();
    const result=player.play();
    if(result)result.catch(error=>{
      if(error.name!=="AbortError")message.hidden=false;
    });
  }
  player.addEventListener("loadedmetadata",seek);
  player.addEventListener("timeupdate",highlight);
  player.addEventListener("playing",()=>{message.hidden=true;});
  player.addEventListener("error",()=>{message.hidden=false;});
  for(const button of buttons){
    button.setAttribute("aria-controls","demo");
    button.addEventListener("click",()=>{
      playAt(Number(button.dataset.start));
      const bounds=player.getBoundingClientRect();
      if(bounds.top<0 || bounds.bottom>window.innerHeight)player.scrollIntoView({block:"center"});
    });
  }
  for(const link of document.querySelectorAll("[data-play-film]")){
    link.addEventListener("click",event=>{
      if(event.defaultPrevented || event.ctrlKey || event.metaKey || event.shiftKey || event.altKey)return;
      playAt(player.ended?0:player.currentTime);
    });
  }
  chapters.hidden=false;
  highlight();
})();
