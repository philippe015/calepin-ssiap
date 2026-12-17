const {chromium}=require("playwright-core");
const assert=require("node:assert/strict");
const fs=require("node:fs");
(async()=>{
  fs.mkdirSync("apercus",{recursive:true});
  const browser=await chromium.launch({executablePath:"/usr/bin/google-chrome",args:["--no-sandbox"]});
  try {
    for(const width of [390,1440,320,850,1024]){
      const p=await browser.newPage({viewport:{width,height:width>1000?960:840},hasTouch:width<500});
      const errors=[];
      p.on("pageerror",err=>{errors.push(err.message);console.log(err.message);});
      p.setDefaultTimeout(4500);
      await p.route(/^https:/,route=>route.abort());
      await p.goto("http://127.0.0.1:8800/presentation/");
      await p.locator(".game-feature").scrollIntoViewIfNeeded();
      if(width===1440||width===390)await p.locator(".game-feature").screenshot({path:"apercus/lien-"+width+".jpg"});
      await p.locator(".game-feature").click();
      await p.waitForURL("**/gestion/");
      await p.waitForSelector(".person");
      await p.screenshot({path:"apercus/jeu-"+width+".jpg",fullPage:true,quality:84});
      const dims=await p.evaluate(()=>[document.body.scrollWidth,document.body.scrollHeight,document.querySelector(".city").naturalWidth]);
      console.log(width,dims);
      assert.equal(dims[0],width);assert.equal(dims[2],1536);
      const click=t=>p.locator(t).click();
      const state=()=>p.evaluate(()=>JSON.parse(localStorage.getItem("calepin.quart.v1")).game);
      await click("#help");await click("#ok");await click("#budget");await click("#ok");
      await click("[data-agent='2']");assert.equal((await state()).orders[2],-1);
      await click("[data-agent='0']");await click("[data-agent='2']");
      assert.deepEqual((await state()).orders,[0,-1,2,-1]);
      await click(".pin[data-zone='3']");await click("[data-agent='1']");
      await click("#advance");assert.equal((await state()).turn,1);
      await p.reload();assert.equal((await state()).turn,1);
      await click("[data-tab=shop]");await click("[data-buy='2']");await click("#ok");
      await click("[data-tab=jobs]");await click("#reserve");
      assert.equal((await state()).temps.length,1);
      await click("#advance");await click("#cancel");assert.equal((await state()).turn,1);
      await click("[data-tab=log]");await p.locator("article").first().waitFor();
      await click("#restart");await click("#ok");assert.equal((await state()).turn,0);
      if(width===390||width===1440){
        for(let i=0;i<18;i++){
          let s=await state();
          if(s.finish)break;
          if(s.break)await click("#ok");
          await click("[data-tab=shop]");
          for(const j of [2,0,1,3]){
            const b=p.locator("[data-buy='"+j+"']");
            if(await b.isEnabled()){await b.click();await click("#ok");}
          }
          await click("[data-tab=jobs]");
          s=await state();
          for(const j of s.jobs){
            await click(".pin[data-zone='"+j.z+"']");
            const enabled=await p.locator(".person.can").count();
            if(enabled)await p.locator(".person.can").first().click();
            else if(await p.locator("#reserve").isEnabled())await click("#reserve");
          }
          if(i===9)await p.screenshot({path:"apercus/nuit-"+width+".jpg",fullPage:true,quality:83});
          await click("#advance");
          if((await state()).turn===i&&!(await state()).finish&&!(await state()).break)await click("#ok");
        }
        let end=await state();console.log(width,end.finish,end.hits,end.total);
        assert(end.finish);assert.equal(end.total,57);
        await click("#ok");assert.equal((await state()).turn,0);
      }
      assert.equal(errors.length,0);await p.close();
      console.log("PASS Chrome",width);
    }
  }finally{await browser.close();}
})().catch(err=>{console.error(err);process.exitCode=1;});
