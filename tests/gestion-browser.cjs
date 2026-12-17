const {chromium}=require("playwright-core");
const assert=require("node:assert/strict");
const fs=require("node:fs");
(async()=>{
  fs.mkdirSync("apercus",{recursive:true});
  const browser=await chromium.launch({executablePath:"/usr/bin/google-chrome",args:["--no-sandbox"]});
  try {
    for(const width of [390,1440,320,850,1024,640]){
      const p=await browser.newPage({viewport:{width,height:width>1000?960:840},hasTouch:width<500});
      const errors=[];
      p.on("pageerror",err=>{errors.push(err.message);console.log(err.message);});
      p.setDefaultTimeout(4500);
      await p.route(/^https:/,route=>route.abort());
      await p.goto("http://127.0.0.1:8800/presentation/");
      const click=t=>p.locator(t).click();
      const shot=async n=>{
        await p.screenshot({path:"apercus/"+n+"-"+width+".jpg",fullPage:true,quality:85});
        assert.equal(await p.evaluate(()=>document.body.scrollWidth),width);
      };
      const state=()=>p.evaluate(()=>JSON.parse(localStorage.getItem("calepin.direction.v1")));
      await click(".game-feature");await p.waitForURL("**/gestion/");await p.waitForSelector("#prepare");
      assert.equal(await state(),null);await shot("effectifs");
      await p.locator("#crew-2-0-2").fill("2");await p.locator("#crew-2-0-1").fill("1");
      await p.locator("#crew-2-1-2").fill("0");await click("#linked2");await p.locator("#stop2").selectOption("16");
      await click("#prepare");await shot("validation");await click("#cancel");assert.equal(await state(),null);
      await click("#prepare");await click("#ok");await p.waitForSelector("#delegate");
      assert.deepEqual((await state()).rules.jobs[2].crew,[[0,1,2],[0,0,0]]);
      await click("#manual");await p.waitForSelector("[data-slot='28']");
      assert.equal(await p.locator("[data-slot='5']").count(),0);await shot("multiple");
      await click("[data-slot='28']");await click("#close");
      await click("#reset");await click("#cancelSetup");assert.equal((await state()).rules.jobs[2].stop,16);
      await click("[data-tab=desk]");
      await shot("accueil");await click("[data-tab=month]");await shot("mois");
      await click("[data-config]");await shot("reglages");
      await p.locator("#limit").fill("144");await p.locator("#start0").selectOption("7");
      await p.locator("#stop4").selectOption("14");await p.locator("#crew-4-0-1").fill("0");await p.locator("#crew-4-0-0").fill("1");
      await click("#reviewRules");await click("#ok");assert.equal((await state()).rules.jobs[0].stop,19);
      await click("[data-recruit]");await click("[data-quota='75']");await shot("embauche");
      await click("[data-hire='16']");await click("#ok");assert.equal((await state()).quotas[16],75);
      await click("[data-hire='17']");await click("#ok");
      await click("[data-hire='30']");await click("#ok");
      assert((await state()).staff.includes(30));
      await click("#freeBudget");assert((await state()).freeBudget);
      await click("#autoHire");await shot("simulation");await click("#cancel");assert.equal((await state()).staff.length,25);
      await click("#autoHire");await click("#ok");assert((await state()).staff.length>25);
      assert((await p.locator(".loadBar strong").innerText()).startsWith("0 h"));
      await p.reload();assert.equal((await state()).rules.target,144);
      await click("#reset");await p.locator("#crew-2-0-2").fill("5");await click("#autoStart");
      await click("#prepare");await shot("groupe");
      await click("#budgetChoice");assert(await p.locator("#ok").isDisabled());
      await click("#budgetChoice");await click("#ok");await p.reload();
      assert((await state()).staff.length>28);assert((await state()).freeBudget);assert((await state()).cash<0);
      await p.goto("http://127.0.0.1:8800/presentation/gestion/?qa=1#recruter");await p.waitForSelector("#autoHire");
      await shot("renforts");const hired=(await state()).staff.length;
      await p.locator("[data-hire]").first().click();await click("#ok");
      assert.equal((await state()).staff.length,hired+1);
      await p.goto("http://127.0.0.1:8800/presentation/gestion/");await p.waitForSelector("#delegate");
      await click("#reset");await p.locator("#newMonth").fill("2026-12");await click("#prepare");await click("#ok");
      await click("[data-stats='0']");await click("#close");
      await click("[data-cell='0-0']");await shot("conge");
      await p.locator("#through").selectOption("2");await click("[data-off=C]");await click("#ok");
      assert((await state()).calendar[0].leave.includes(0));await click("#undo");
      assert(!(await state()).calendar[0].leave.includes(0));
      const [download]=await Promise.all([p.waitForEvent("download"),click("#csv")]);
      const csv=fs.readFileSync(await download.path(),"utf8");assert(csv.includes("Aïcha Benali"));assert(csv.includes("Heures réalisées"));
      await click("#clearMonth");await click("#ok");await click("#complete");await click("#ok");
      assert((await state()).plan.at(-1).some(i=>i>=0));
      await click("#reset");await p.locator("#newMonth").fill("2028-02");await click("#prepare");await click("#ok");assert.equal((await state()).plan.length,29);
      if(width<1200){await click("[data-jump='7']");assert(await p.locator("#matrix").evaluate(el=>el.scrollLeft>0));await click("#jumpNow");}
      else assert(await p.locator("#matrix").evaluate(el=>el.scrollWidth===el.clientWidth));
      await click("[data-group='2']");assert.equal(await p.locator(".monthGrid tbody tr").count(),11);await click("[data-group='-1']");
      await click("#clearMonth");await click("#ok");
      await click("[data-cell='0-0']");await click("[data-place='0']");
      await click("[data-cell='1-0']");await click("[data-place='1']");
      await p.locator("[data-date='0']").first().click();await p.waitForSelector(".grid");
      await shot("gestion");
      assert.equal((await state()).staff.length,22);
      await click("#help");await click("#close");
      await click("[data-slot='0']");await click("[data-person='1']");assert.equal((await state()).plan[0][0],1);await click("#undo");
      await click("[data-slot='8']");await shot("choix");
      await click("[data-person='5']");assert.equal((await state()).plan[0][8],5);
      await click("#undo");assert.equal((await state()).plan[0][8],-1);
      await click("#fill");await click("[data-day='1']");await click("#fill");await click("#today");
      await click("[data-tab=staff]");await shot("personnel");assert(await p.locator(".scroll").evaluate(el=>el.clientWidth===el.scrollWidth));await click("[data-train='2']");await click("#ok");
      await click("[data-tab=hire]");await click("[data-hire='16']");await click("#applyHiring");await click("#ok");
      await click("[data-tab=month]");await p.locator("[data-date='0']").first().click();await click("#advance");await click("#cancel");await click("#advance");await click("#ok");
      await p.reload();assert((await state()).desk.active);await shot("appel");
      await p.locator("[data-decision='0']").first().click();await click("#cancel");await click("[data-decision='1']");await click("#ok");
      await p.reload();await shot("rapport");await click("#closeDay");
      await p.reload();assert.equal((await state()).day,1);assert.equal((await state()).staff.length,23);
      await click("[data-tab=history]");await click("summary");await shot("bilan");
      await click("#modes");await click("[href='carte.html']");await p.waitForSelector(".person");assert.equal(await p.locator(".person").count(),6);
      await click("a[href='domaine.html']");await p.waitForSelector(".person");assert.equal(await p.locator(".person").count(),4);
      await click("a[href='./']");await p.waitForSelector("#delegate");assert.equal((await state()).day,1);
      await click("#reset");await p.locator("#newMonth").fill("2026-12");await click("#prepare");await click("#ok");assert.equal((await state()).day,0);await click("#backPC");
      if(width===390||width===1440){
        for(let i=0;i<31;i++){
          await click("#delegate");if(await p.locator("dialog[open]").count())await click("#ok");
          const s=await state();
          const r=await p.locator(".brief .r2").count()?1:0;
          const mobile=p.locator("[data-decision='0']");
          if(s.ratings[r]>=84&&await mobile.count())await mobile.first().click();
          else await click("[data-decision='1']");
          await click("#ok");await click("#closeDay");
        }
        let end=await state();console.log(width,end.finish,end.history.length,end.cash);
        assert.equal(end.finish,"Contrat renouvelé");assert.equal(end.history.length,31);
        await click("#again");await click("#prepare");await click("#ok");assert.equal((await state()).day,0);
      }
      assert.equal(errors.length,0);await p.close();
      console.log("PASS Chrome",width);
    }
  }finally{await browser.close();}
})().catch(err=>{console.error(err);process.exitCode=1;});