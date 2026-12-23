package fr.philou.quartdenuit;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

@RunWith(AndroidJUnit4.class)
public class GameTest {
    private String js(ActivityScenario<GameActivity> a,String code) throws Exception {
        CountDownLatch latch=new CountDownLatch(1);
        AtomicReference<String> result=new AtomicReference<>();
        a.onActivity(activity->activity.web.evaluateJavascript(code,v->{result.set(v);latch.countDown();}));
        assertTrue(latch.await(10,TimeUnit.SECONDS));
        return result.get();
    }
    private void waitReady(ActivityScenario<GameActivity> a) throws Exception {
        for(int i=0;i<60;i++){
            if("true".equals(js(a,"typeof Direction==='object' && !!document.querySelector('#screen')?.innerHTML && !!globalThis.QuartRust")))return;
            Thread.sleep(500);
        }
        fail("Le jeu ne se charge pas");
    }
    @Test public void offlineGameAndRestore() throws Exception {
        try(ActivityScenario<GameActivity> a=ActivityScenario.launch(GameActivity.class)){
            waitReady(a);
            String check="(()=>{let s=Direction.prepare(94,'2027-01',Direction.defaults({})); return Direction.valid(s)&&JSON.stringify(Direction.bulkTotals(s))===JSON.stringify(s.energy.map((_,i)=>Direction.totals(s,i)))&&!!Sauvegarde.read(JSON.stringify(Sauvegarde.capture({setup:false,game:s,day:s.day,tab:'desk'},'Test Android')));})()";
            assertEquals("true", js(a,check));
            assertEquals("true",js(a,"(()=>{let s=Direction.prepare(94,'2027-01',Direction.defaults({}));NavigationMois.save(localStorage,s);return !!localStorage.getItem('calepin.direction.v1');})()"));
            a.recreate();waitReady(a);
            assertEquals("true",js(a,"(()=>{let s=JSON.parse(localStorage.getItem('calepin.direction.v1'));return s.month==='2027-01'&&Direction.valid(s)})()"));
            assertEquals("true",js(a,"(()=>{document.querySelector('#manualSave').click();return document.querySelector('#modal').open;})()"));
        }
    }
    @Test public void completeCareerMenuAndBack() throws Exception {
        try(ActivityScenario<GameActivity> a=ActivityScenario.launch(GameActivity.class)){
            waitReady(a);
            String fixture="(()=>{let jan=Direction.prepare(94,'2027-01',Direction.defaults({}));if(!Direction.careerAct47(jan,2,'stage',0)||!Direction.advance(jan))return false;NavigationMois.save(localStorage,jan);let feb=Direction.prepare(123,'2027-02',Direction.defaults({}));NavigationMois.save(localStorage,feb);let raw=CareerArchive.capture(localStorage);let v=CareerArchive.read(raw);if(!v)return false;CareerArchive.restore(localStorage,raw);return CareerArchive.summary(v).months.some(g=>g.month==='2027-01')&&Direction.career47(JSON.parse(localStorage.getItem(NavigationMois.monthKey('2027-01'))),2).xp===15;})()";
            assertEquals("true",js(a,fixture));
            a.recreate();waitReady(a);
            assertEquals("true",js(a,"(()=>{document.querySelector('#careerOpen').click();return document.querySelector('#careerPanel').open&&document.querySelector('#careerMonths').textContent.includes('2027-01')})()"));
            a.onActivity(activity->activity.onBackPressed());
            Thread.sleep(500);
            assertEquals("true",js(a,"!document.querySelector('#careerPanel').open"));
            assertEquals("true",js(a,"(()=>{document.querySelector('#careerOpen').click();[...document.querySelectorAll('#careerMonths button')].find(b=>b.textContent.includes('2027-01')).click();return !document.querySelector('#careerConfirm').hidden})()"));
            js(a,"document.querySelector('#careerConfirm').click()");
            Thread.sleep(700);waitReady(a);
            assertEquals("true",js(a,"JSON.parse(localStorage.getItem(NavigationMois.key)).month==='2027-01'"));
        }
    }

    @Test public void automaticModeToggleAndStop() throws Exception {
        try(ActivityScenario<GameActivity> a=ActivityScenario.launch(GameActivity.class)){
            waitReady(a);
            assertEquals("true",js(a,"(()=>{let s=Direction.prepare(94,'2027-02',Direction.defaults({}));Object.assign(s.desk,{extendedVideo:false,dual:false,incidents46:false,ssi:false});NavigationMois.save(localStorage,s);return true})()"));
            a.recreate();waitReady(a);
            assertEquals("true",js(a,"(()=>{let b=document.querySelector('#autoQuartToggle');b.click();return b.getAttribute('aria-pressed')==='true'})()"));
            Thread.sleep(2000);
            assertEquals("true",js(a,"(()=>{let s=JSON.parse(localStorage.getItem(NavigationMois.key));return s.desk.active&&document.querySelector('#autoQuartToggle').getAttribute('aria-pressed')==='true'})()"));
            assertEquals("true",js(a,"(()=>{let b=document.querySelector('#autoQuartToggle');b.click();return b.getAttribute('aria-pressed')==='false'})()"));
            // The ordinary clock can still run after manual takeover; no more automatic orders.
            String count=js(a,"JSON.parse(localStorage.getItem(NavigationMois.key)).desk.records.length");
            Thread.sleep(2000);
            assertEquals(count,js(a,"JSON.parse(localStorage.getItem(NavigationMois.key)).desk.records.length"));
            a.recreate();waitReady(a);
            assertEquals("true",js(a,"document.querySelector('#autoQuartToggle').getAttribute('aria-pressed')==='false'"));
        }
    }

}
