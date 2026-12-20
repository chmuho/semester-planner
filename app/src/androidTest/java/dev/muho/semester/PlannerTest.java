package dev.muho.semester;

import android.app.Instrumentation;
import android.content.Intent;
import android.database.sqlite.SQLiteConstraintException;
import android.graphics.Bitmap;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;

public class PlannerTest {
    final Instrumentation ins=InstrumentationRegistry.getInstrumentation();
    void capture(String name) throws Exception {
        ins.waitForIdleSync();
        Thread.sleep(600);
        Bitmap frame=ins.getUiAutomation().takeScreenshot();
        assertNotNull(frame);
        File out=new File(ins.getTargetContext().getExternalFilesDir(null),name+".png");
        try(FileOutputStream stream=new FileOutputStream(out)){
            assertTrue(frame.compress(Bitmap.CompressFormat.PNG,100,stream));
        }
        frame.recycle();
    }
    @Test public void semesterFlow() throws Exception {
        MainActivity a=(MainActivity)ins.startActivitySync(new Intent(ins.getTargetContext(),MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        DBHelper db=a.db;
        // Run on a disposable emulator with an empty app database.
        assertTrue(Double.isNaN(db.average(1,false)));
        long key=db.save(0,1,"데이터베이스","",true,3,4.5);
        db.save(0,1,"운영체제","",true,3,3.5);
        db.save(0,1,"글쓰기","",false,2,3);
        assertEquals(3.75,db.average(1,false),.0001);
        assertEquals(4,db.average(1,true),.0001);
        db.save(0,2,"컴퓨터 네트워크","",true,3,4);
        db.save(0,2,"모바일 프로그래밍","",true,3,4.5);
        db.save(0,2,"영어 회화","",false,2,3.5);
        assertEquals(4.25,db.average(2,true),.0001);
        try{ db.save(0,1,"글쓰기","",false,2,3); fail(); }catch(SQLiteConstraintException expected){}
        try{ db.save(0,1,"자료구조","",true,3,5); fail(); }catch(IllegalArgumentException expected){}
        db.addPlan("2026-12-14","네트워크 실습 보고서 제출");
        db.addPlan("2026-12-09","데이터베이스 팀 발표");
        db.addPlan("2026-12-09","모바일 앱 시연 준비");
        try(android.database.Cursor rows=db.plans()){
            assertEquals(3,rows.getCount());rows.moveToFirst();assertEquals("2026-12-09",rows.getString(1));
        }
        ins.runOnMainSync(a::render);capture("term");
        ins.runOnMainSync(()->a.edit(key,"데이터베이스","",true,3,4.5));capture("edit");
        ins.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK);ins.waitForIdleSync();
        ins.runOnMainSync(()->{a.term=2;a.render();});capture("second");
        ins.runOnMainSync(()->{a.day="2026-12-09";a.navigation.getChildAt(1).performClick();});capture("planner");
        ins.runOnMainSync(()->a.navigation.getChildAt(2).performClick());capture("jobs");
        db.save(key,1,"데이터베이스","",true,3,4);
        assertEquals(3.75,db.average(1,true),.0001);
        db.remove(false,key);assertEquals(3.5,db.average(1,true),.0001);
        ins.runOnMainSync(a::finish);
    }
}
