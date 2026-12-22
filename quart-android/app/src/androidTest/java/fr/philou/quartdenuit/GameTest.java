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
}
