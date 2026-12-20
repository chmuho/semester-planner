package dev.muho.semester;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

final class DBHelper extends SQLiteOpenHelper {
    DBHelper(Context c) { super(c, "semester.db", null, 1); }
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE score(id INTEGER PRIMARY KEY, term INTEGER NOT NULL CHECK(term IN (1,2)), " +
            "subject TEXT NOT NULL, professor TEXT, major INTEGER NOT NULL, credits INTEGER CHECK(credits BETWEEN 1 AND 6), " +
            "grade REAL NOT NULL CHECK(grade BETWEEN 0 AND 4.5), UNIQUE(term,subject))");
        db.execSQL("CREATE TABLE plan(id INTEGER PRIMARY KEY, day TEXT NOT NULL, memo TEXT NOT NULL)");
    }
    public void onUpgrade(SQLiteDatabase db,int from,int to) { throw new IllegalStateException("Missing migration"); }
    long save(long id,int term,String subject,String professor,boolean major,int credits,double grade) {
        if(subject.trim().isEmpty() || !(grade>=0 && grade<=4.5) || credits<1 || credits>6)
            throw new IllegalArgumentException("Invalid course");
        ContentValues v=new ContentValues();
        v.put("term",term); v.put("subject",subject.trim()); v.put("professor",professor.trim());
        v.put("major",major); v.put("credits",credits); v.put("grade",grade);
        if(id==0) return getWritableDatabase().insertOrThrow("score",null,v);
        if(getWritableDatabase().update("score",v,"id=?",new String[]{""+id})!=1)
            throw new IllegalStateException("Missing course");
        return id;
    }
    Cursor courses(int term) {
        return getReadableDatabase().rawQuery("SELECT id,subject,professor,major,credits,grade FROM score WHERE term=? ORDER BY id",new String[]{""+term});
    }
    double average(int term,boolean major) {
        String sql="SELECT SUM(grade*credits)/SUM(credits) FROM score WHERE term=?"+(major?" AND major=1":"");
        try(Cursor c=getReadableDatabase().rawQuery(sql,new String[]{""+term})){
            c.moveToFirst();
            return c.isNull(0)?Double.NaN:c.getDouble(0);
        }
    }
    void addPlan(String day,String memo) {
        if(memo.trim().isEmpty())throw new IllegalArgumentException("Empty plan");
        ContentValues v=new ContentValues();v.put("day",day);v.put("memo",memo.trim());
        getWritableDatabase().insertOrThrow("plan",null,v);
    }
    Cursor plans() {
        return getReadableDatabase().rawQuery("SELECT id,day,memo FROM plan ORDER BY day,id",null);
    }
    void remove(boolean isPlan,long id) {
        getWritableDatabase().delete(isPlan?"plan":"score","id=?",new String[]{""+id});
    }
}
