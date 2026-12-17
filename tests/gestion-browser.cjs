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
      const state=()=>p.evaluate(()=>JSON.parse(localStorage.getItem("calepin.usine.v1")).game);
      assert(await p.locator(".pin").evaluateAll(pins=>pins.every((p,i)=>{
        const a=p.getBoundingClientRect();
        return pins.slice(i+1).every(q=>{const b=q.getBoundingClientRect();return a.bottom<=b.top||a.right<=b.left||b.bottom<=a.top||b.right<=a.left;});
      })));
      await click("#help");await click("#ok");await click("#budget");await click("#ok");
      await click("[data-agent='3']");assert.equal((await state()).orders[3],-1);
      for(const k of [0,3,1,4])await click("[data-agent='"+k+"']");
      assert.deepEqual((await state()).orders,[0,3,-1,1,5,-1]);
      await click("[data-tab=rota]");assert.equal(await p.locator(".shift").count(),6);
      await click("#advance");assert.equal((await state()).turn,1);
      await p.reload();assert.equal((await state()).turn,1);
      assert.deepEqual((await state()).orders,[0,-1,-1,1,-1,-1]);
      await click("a[href='domaine.html']");await p.waitForSelector(".person");
      assert.equal(await p.locator(".person").count(),4);
      await click("a[href='./']");await p.waitForSelector(".person");assert.equal((await state()).turn,1);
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
          for(const j of [1,2,0,3]){
            const b=p.locator("[data-buy='"+j+"']");
            if((await state()).coins>=[480,620,550,390][j]+220&&await b.isEnabled()){await b.click();await click("#ok");}
          }
          await click("[data-tab=jobs]");
          s=await state();
          for(const j of s.jobs){
            if(s.orders.includes(j.z))continue;
            await click(".pin[data-zone='"+j.z+"']");
            const enabled=await p.locator(".person.can").count();
            if(enabled){
              const agents=await p.locator(".person.can").evaluateAll(nodes=>nodes.map(el=>+el.dataset.agent));
              const k=agents.sort((a,b)=>s.energy[b]-s.energy[a])[0];await click("[data-agent='"+k+"']");
            }
            else if(await p.locator("#reserve").isEnabled())await click("#reserve");
          }
          if(i===9)await p.screenshot({path:"apercus/nuit-"+width+".jpg",fullPage:true,quality:83});
          await click("#advance");
          if((await state()).turn===i&&!(await state()).finish&&!(await state()).break)await click("#ok");
        }
        let end=await state();console.log(width,end.finish,end.hits,end.total);
        assert(end.finish);assert.equal(end.total,86);
        await click("#ok");assert.equal((await state()).turn,0);
      }
      assert.equal(errors.length,0);await p.close();
      console.log("PASS Chrome",width);
    }
  }finally{await browser.close();}
})().catch(err=>{console.error(err);process.exitCode=1;});
